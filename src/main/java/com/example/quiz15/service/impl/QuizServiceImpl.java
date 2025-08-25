package com.example.quiz15.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.quiz15.constants.QuestionType;
import com.example.quiz15.constants.ResCodeMessage;
import com.example.quiz15.dao.QuestionDao;
import com.example.quiz15.dao.QuizDao;
import com.example.quiz15.entity.Question;
import com.example.quiz15.entity.Quiz;
import com.example.quiz15.service.ifs.QuizService;
import com.example.quiz15.vo.BasicRes;
import com.example.quiz15.vo.QuestionRes;
import com.example.quiz15.vo.QuestionVo;
import com.example.quiz15.vo.QuizCreateReq;
import com.example.quiz15.vo.QuizUpdateReq;
import com.example.quiz15.vo.SearchReq;
import com.example.quiz15.vo.SearchRes;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;

@Service
public class QuizServiceImpl implements QuizService {

	// 提供 類別(或 JSON 格式) 與 java物件之間的轉換
	private ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private QuizDao quizDao;

	@Autowired
	private QuestionDao questionDao;

	// @Transactional: 事務(交易)
	// 當一個方法中有執行多個 Dao 時(跨表或視同一張表寫多筆資料)，這些行動應該算同一次行為
	// 所有問題都應填寫完畢才可以將問卷上傳至資料庫
	// @Transactional 預設只會回朔到 RuntimeException
	// 若不是發生在 RuntimeException 的子層裡的 Exception例外，不會擷取
	// 所以抓取到所有例外判斷，需要指定 Exception(例外的父層)，提高原本在 RuntimeException的層級
	@Transactional(rollbackOn = Exception.class) // 整筆交易(事務)處理完才會新增問卷
	@Override
	public BasicRes create(QuizCreateReq req) throws Exception {
		// 參數檢查已透過 @Valid 驗證了
		try {
			// 檢查日期 (排除法)
			BasicRes checkRes = checkDate(req.getStartDate(), req.getEndDate());
			if (checkRes != null) {
				return checkRes;
			}
			// 1.開始日期不能比結束日期晚 2.開始日期也不能比今天早
			// 新增問卷
			// 開始日期比結束日期晚時 or 開始日期比當前日期早 => 報錯
			// LocalDate.now() => 取得當前日期
			if (req.getStartDate().isAfter(req.getEndDate())//
					|| req.getStartDate().isBefore(LocalDate.now())) {
				return new BasicRes(ResCodeMessage.DATE_FORMAT_ERROR.getCode(), //
						ResCodeMessage.DATE_FORMAT_ERROR.getMessage());
			}
			quizDao.insert(req.getName(), req.getDescription(), req.getStartDate(), //
					req.getEndDate(), req.isPublished());
			// 新增完問卷後，才可以取得問卷的流水號
			// 雖然因為 @Transactional 尚未將資料提交(commit)進資料庫
			// 但實際上SQL語法已經執行完畢，依然可以取得對應的值
			int quizId = quizDao.getMaxQuizId();
			// 新增問題
			// 取出問卷中的所有問題
			List<QuestionVo> questionVoList = req.getQuestionList();
			// 處理新增問卷中的 每個一題問題
			for (QuestionVo vo : questionVoList) {

				// 依序 檢查 每個題目類型 & 選項
				checkRes = checkQuestionType(vo);
				// 呼叫 checkQuestionType方法 得到的 res 若是 null 時
				// 表示檢查都沒有問題，因為方法成功是 return null
				if (checkRes != null) { // 下面 checkQuestionType方法檢查發生錯誤時
//					return checkRes;
					// 因為前面已經執行了 quizDao.insert 了，所以這邊要拋出 Exception
					// 才會讓 @Transactional 生效
					throw new Exception(checkRes.getMessage());
				}

				// 因為 MySQL 沒有 List 資料格式
				// 所以要把 options 資料格式 從 List<String> 轉成 String
				List<String> optionsList = vo.getOptions();
				String str = mapper.writeValueAsString(optionsList);
				// 要把記得設定 quizId，把問卷的流水號 id填回來
				questionDao.insert(quizId, vo.getQuestionId(), vo.getQuestion(), //
						vo.getType(), vo.isRequired(), str);
			}
		} catch (Exception e) {
			// 不能 return BasicRes 而是要將發生的異常拋出去
			// 這樣 @Transactional 才會生效
			throw e;
		}
		return new BasicRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage());
	}

	// 拿來當作 副方法做 外接使用
	private BasicRes checkQuestionType(QuestionVo vo) {
		// 1. 檢查 type 是否是問題裡面規定的(單 複 輸入框)類型
		String type = vo.getType();
		// 假設從 vo 撈出來的type 不符合規定 => 報錯
		// .equalsIgnoreCase() 不區分大小寫的
		if (!type.equalsIgnoreCase(QuestionType.SINGLE.getType())
				&& !type.equalsIgnoreCase(QuestionType.MULTI.getType())//
				&& !type.equalsIgnoreCase(QuestionType.TEXT.getType())) {
			return new BasicRes(ResCodeMessage.QUESTION_TYPE_ERROR.getCode(), //
					ResCodeMessage.QUESTION_TYPE_ERROR.getMessage());
		}
		// 2. type 是 單選&多選的時候 至少要兩個選項
		// 假設 type不是 簡答 Text 時 => type 等於 單選&多選 (上面已篩選)
		if (!type.equalsIgnoreCase(QuestionType.TEXT.getType())) {
			// 單選 & 多選時，選項至少要兩個
			if (vo.getOptions().size() < 2) { // option 是 List 用.size
				return new BasicRes(ResCodeMessage.OPTIONS_INSUFFICIENT.getCode(), //
						ResCodeMessage.OPTIONS_INSUFFICIENT.getMessage());
			}
		} else { // type 等於 簡答時
			// else --> type 是 text --> 選項應該是 null 或是 size = 0
			// 應要 排除 簡答題不能有值(應該等於 null) 或 排除選項中的 list有值
			if (vo.getOptions() != null && vo.getOptions().size() > 0) {
				return new BasicRes(ResCodeMessage.TEXT_HAS_OPTIONS_ERROR.getCode(), //
						ResCodeMessage.TEXT_HAS_OPTIONS_ERROR.getMessage());
			}
		}
		return null;
	}

	private BasicRes checkDate(LocalDate startDate, LocalDate endDate) {
		// 1.開始日期不能比結束日期晚 2.開始日期也不能比今天早
		// 新增問卷
		// 開始日期比結束日期晚時 or 開始日期比當前日期早 => 報錯
		// LocalDate.now() => 取得當前日期
		if (startDate.isAfter(endDate) || startDate.isBefore(LocalDate.now())) {
			return new BasicRes(ResCodeMessage.DATE_FORMAT_ERROR.getCode(), //
					ResCodeMessage.DATE_FORMAT_ERROR.getMessage());
		}
		return null;
	}

	@Transactional(rollbackOn = Exception.class) // 整筆交易(事務)處理完才會新增問卷
	@Override
	public BasicRes update(QuizUpdateReq req) throws Exception {
		// 參數檢查已透過 @Valid 驗證了

		// 更新是對已存在的問卷進行修改
		try {
			// 1. 檢查 quizId是否存在
			int quizId = req.getQuizId(); // 取出 quiz 的 id (常用所以定義)
			int count = quizDao.getCountByQuizId(quizId);

			if (count != 1) {
				return new BasicRes(ResCodeMessage.NOT_FOUND.getCode(), //
						ResCodeMessage.NOT_FOUND.getMessage());

			}
			// 2. 檢查日期
			BasicRes checkRes = checkDate(req.getStartDate(), req.getEndDate());
			if (checkRes != null) {
				return checkRes;
			}
			// 3. 更新問卷
			int updateRes = quizDao.update(quizId, req.getName(), req.getDescription(), //
					req.getStartDate(), req.getEndDate(), req.isPublished());
			if (updateRes != 1) { // 不等於代表資料沒更新
				return new BasicRes(ResCodeMessage.QUIZ_UPDATE_FAILED.getCode(), //
						ResCodeMessage.QUIZ_UPDATE_FAILED.getMessage());

			}
			// 4. 先刪除問卷的所有問題，再來新增，讓問題可以按照順序排序
			questionDao.deleteByQuizId(quizId);
			// 5. 檢查問題
			List<QuestionVo> questionVoList = req.getQuestionList();
			// 處理新增問卷中的 每個一題問題
			for (QuestionVo vo : questionVoList) {

				// 依序 檢查 每個題目類型 & 選項
				checkRes = checkQuestionType(vo);
				// 因為 checkQuestionType方法 檢查到最後成功時是 return null
				if (checkRes != null) {
					// 因為前面已經執行了 quizDao.insert 了，所以這邊要拋出 Exception
					// 才會讓 @Transactional 生效
					throw new Exception(checkRes.getMessage());
				}
				// 因為 MySQL 沒有 List 資料格式
				// 所以要把 options 資料格式 從 List<String> 轉成 String
				List<String> optionsList = vo.getOptions();
				String str = mapper.writeValueAsString(optionsList);
				// 要把記得設定 quizId，把問卷的流水號 id填回來
				questionDao.insert(quizId, vo.getQuestionId(), vo.getQuestion(), //
						vo.getType(), vo.isRequired(), str);
			}
		} catch (Exception e) {
			// 不能 return BasicRes 而是要將發生的異常拋出去
			// 這樣 @Transactional 才會生效
			throw e;
		}

		return null;
	}

	@Override
	public SearchRes getAllQuizs() {
		// 把整個問卷列表撈出來
		List<Quiz> list = quizDao.getAll();
		return new SearchRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage(), list);
	}

	@Override
	public QuestionRes getQuizByQuizId(int quizId) {
		if (quizId < 0) {
			return new QuestionRes(ResCodeMessage.QUIZ_ID_ERROR.getCode(), //
					ResCodeMessage.QUIZ_ID_ERROR.getMessage());
		}
		List<QuestionVo> questionVoList = new ArrayList<>();
		List<Question> list = questionDao.getQuestionsByQuizId(quizId);
		// 把每題選項的資料型態 從 String 轉換成 List<String>
		for (Question item : list) {
			String str = item.getOptions();
			try {
				List<String> optionList = mapper.readValue(str, new TypeReference<>() {
				});
				// 每有一題問題，新建一次建構式
				// 將DB取得的每一筆資料(Question item) 的每個欄位的值，放到 QuestionVo中，以便返回給使用者
				// Question 和 QuestionVo 的差別在於 選項 的資料型態
				// 把每個 vo 放到 questionVoList中
				QuestionVo vo = new QuestionVo(item.getQuizId(), item.getQuestionId(), //
						item.getQuestion(), item.getType(), item.isRequired(), optionList);

				questionVoList.add(vo);

			} catch (Exception e) {
				// 這裡不寫
				return new QuestionRes(ResCodeMessage.OPTIONS_TRANSFER_ERROR.getCode(), //
						ResCodeMessage.OPTIONS_TRANSFER_ERROR.getMessage());
			}

		}
		return new QuestionRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage(), questionVoList);
	}

	// 要搜尋的問卷名稱(模糊搜尋)
	@Override
	public SearchRes search(SearchReq req) {
		// 要搜尋的問卷名稱，轉換req的值
		// 若 quizName 是 Null，轉成空字串
		// =========== 起頭 ==========
		String quizName = req.getQuizName();
		if (quizName == null) {
			quizName = "";
		} else { // 多餘的，但為了理解下面的 3元運算子而寫
			quizName = quizName;
		}
		// 3元運算子
		// 用法 : 變數名稱 = 條件判斷式 ? 判斷結果為 true 時要賦予的值 : 判斷結果為 false 時要賦予的值;
		quizName = quizName == null ? "" : quizName; // true "" , false quizName
		// =========== 尾巴 ==========
		// 上面的判斷式可以精簡成 這樣的 3元運算子
		String quizName1 = req.getQuizName() == null ? "" : req.getQuizName();
		// ===========================================
		// 轉換 開始日期
		// 沒有選日期 限制日期為 1970-01-01，有日期照舊
		LocalDate startDate = req.getStartDate() == null ? LocalDate.of(1970, 1, 1)//
				: req.getStartDate();

		LocalDate endDate = req.getEndDate() == null ? LocalDate.of(2999, 12, 31)//
				: req.getEndDate();

		// 判斷是 後台 還是 前台(只捞已發佈的)
		List<Quiz> list = new ArrayList<>();
		if (req.isPublished()) {
			list = quizDao.getAllPublished(quizName, startDate, endDate);
		}else {
			list = quizDao.getAll(quizName, startDate, endDate);
		}
		return new SearchRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage(), list); // 記得回傳 List<>
	}

	// 刪除問卷，包含問題有2個 Dao操作
	// 操作到2個以上的 Dao 時，記得用事務判斷
	@Transactional(rollbackOn = Exception.class)
	@Override
	public BasicRes delete(int quizId) throws Exception {
		// 檢查
		if (quizId <= 0) {
			return new BasicRes(ResCodeMessage.QUIZ_ID_ERROR.getCode(), //
					ResCodeMessage.QUIZ_ID_ERROR.getMessage());
		}
		try {
			quizDao.deleteById(quizId);
			questionDao.deleteByQuizId(quizId);
		} catch (Exception e) {
			// 不能 return BasicRes 而是要將發生的異常拋出去
			// 這樣 @Transactional 才會生效
			throw e;
		}

		return null;
	}
}
