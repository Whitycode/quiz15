package com.example.quiz15.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.quiz15.constants.QuestionType;
import com.example.quiz15.constants.ResCodeMessage;
import com.example.quiz15.dao.FillinDao;
import com.example.quiz15.dao.QuestionDao;
import com.example.quiz15.dao.QuizDao;
import com.example.quiz15.entity.Question;
import com.example.quiz15.entity.Quiz;
import com.example.quiz15.service.ifs.QuizService;
import com.example.quiz15.vo.BasicRes;
import com.example.quiz15.vo.FeedbackRes;
import com.example.quiz15.vo.FeedbackUserRes;
import com.example.quiz15.vo.FillinReq;
import com.example.quiz15.vo.OptionCountVo;
import com.example.quiz15.vo.QuestionAnswerDto;
import com.example.quiz15.vo.QuestionAnswerVo;
import com.example.quiz15.vo.QuestionIdAnswerVo;
import com.example.quiz15.vo.QuestionRes;
import com.example.quiz15.vo.QuestionVo;
import com.example.quiz15.vo.QuizCreateReq;
import com.example.quiz15.vo.QuizUpdateReq;
import com.example.quiz15.vo.SearchReq;
import com.example.quiz15.vo.SearchRes;
import com.example.quiz15.vo.StatisticsRes;
import com.example.quiz15.vo.StatisticsVo;
import com.example.quiz15.vo.UserVo;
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

	@Autowired
	private FillinDao fillinDao;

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
		return null; // 檢查 checkQuestionType(方法回傳 null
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

	// 修改尚未開始的問卷
	private BasicRes checkStatus(LocalDate startDate, boolean isPublished) {
		// 條件 1: 尚未發佈
		// 條件 2: 已發佈+尚未開始 (重點解析 還沒開始的問卷才可以修改)
		// 1. && 和 || 擺在一起時，&& 優先合併判斷
		// 原判斷式 if(!isPublished || isPublished && startDate.isAfter(LocalDate.now()))
		// 所以可以看成 || 前後分別是 獨立的條件，所以是 條件1 or 條件2
		// 但因為 isPublished 預設發佈的值為 True ，所以可以節省判斷已發佈的區塊
		if (!isPublished || startDate.isAfter(LocalDate.now())) {
			// 返回成功表示問卷允許被修改
			return new BasicRes(ResCodeMessage.SUCCESS.getCode(), //
					ResCodeMessage.SUCCESS.getMessage());
		}
		return new BasicRes(ResCodeMessage.QUIZ_CANNOT_BE_EDITED.getCode(), //
				ResCodeMessage.QUIZ_CANNOT_BE_EDITED.getMessage());
	}

	@Transactional(rollbackOn = Exception.class) // 整筆交易(事務)處理完才會新增問卷
	@Override
	public BasicRes update(QuizUpdateReq req) throws Exception {
		// 參數檢查已透過 @Valid 驗證了

		// 更新是對已存在的問卷進行修改
		try {
			// 1. 檢查 quizId是否存在
			int quizId = req.getQuizId(); // 取出 quiz 的 id (常用所以定義)
//			int count = quizDao.getCountByQuizId(quizId);
			// 不使用 count，而是取出整筆資料的原因，是因為後續還會使用到資料庫中的資料
			Quiz quiz = quizDao.getById(quizId);
			if (quiz == null) {
				return new BasicRes(ResCodeMessage.NOT_FOUND.getCode(), //
						ResCodeMessage.NOT_FOUND.getMessage());
			}
			// 2. 檢查日期
			BasicRes checkRes = checkDate(req.getStartDate(), req.getEndDate());
			if (checkRes != null) {
				return checkRes;
			}
			// 3. 檢查 存放在DB資料庫的問卷 狀態 是否可被更新
			checkRes = checkStatus(quiz.getStartDate(), quiz.isPublished());
			if (checkRes.getCode() != 200) { // 不等於 200 表示問卷
				return checkRes;
			}
			// 3-1. 更新問卷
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
		for (Quiz quiz : list) {
			int quizId = quiz.getId();
			List<Question> questions = questionDao.getQuestionsByQuizId(quizId);
			quiz.setQuestionList(questions);
		}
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
		} else {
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

		if (quizId <= 0) {
			return new BasicRes(ResCodeMessage.QUIZ_ID_ERROR.getCode(), //
					ResCodeMessage.QUIZ_ID_ERROR.getMessage());
		}
		Quiz quiz = quizDao.getById(quizId);
		// 要判斷 quiz 是否為 null
		if (quiz == null) {
			return new BasicRes(ResCodeMessage.NOT_FOUND.getCode(), //
					ResCodeMessage.NOT_FOUND.getMessage());
		}
		// 檢查問卷狀態是否可被更新
		BasicRes checkRes = checkStatus(quiz.getStartDate(), quiz.isPublished());
		if (checkRes.getCode() != 200) {
			return checkRes;
		}
		try {
			quizDao.deleteById(quizId);
			questionDao.deleteByQuizId(quizId);
		} catch (Exception e) {
			// 不能 return BasicRes 而是要將發生的異常拋出去
			// 這樣 @Transactional 才會生效
			throw e;
		}
		return null; // delete 不知道有沒有要回傳訊息，姑且放置
	}

	// 操作到2個以上的 Dao 時，記得用事務判斷
	@Transactional(rollbackOn = Exception.class)
	@Override
	public BasicRes fillin(FillinReq req) throws Exception {
		// 檢查填寫的問卷(quiz) ( 是否是可以填寫的狀態
		// 1. 是否已發佈 2. 當下填寫的日期日否可以填寫(當天是否介於 開始日期和結束日期之間，掛機竄改)
		// 3. 一人只能填寫一次，不能重複填寫
		int count = quizDao.selectCountById(req.getQuizId(), LocalDate.now());
		if (count == 0) {
			return new BasicRes(ResCodeMessage.QUIZ_CANNOT_BE_EDITED.getCode(), //
					ResCodeMessage.QUIZ_CANNOT_BE_EDITED.getMessage());
		}
	
		// 檢查一個 email 只能填寫同一份問卷
		int emailCount = fillinDao.selectCountByQuizIdAndEmail(req.getQuizId(), req.getEmail());
		if (emailCount != 0) { // 如果查到 >0，代表已填過
		    return new BasicRes(ResCodeMessage.EMAIL_DUPLICATED.getCode(),
		        ResCodeMessage.EMAIL_DUPLICATED.getMessage());
		}
		
		// 檢查題目
		// 1. 檢查必填的有沒有填 2. 單選但有多個答案 3. 答案跟 問卷裡面的選項是否一樣
		// List01: 取得一張問卷的所有題目
		// List02: 取得 使用者填寫的所有題目 (還有非必填要考慮，List01 .size 可能會比較短)
		List<Question> questionList = questionDao.getQuestionsByQuizId(req.getQuizId());
		List<QuestionIdAnswerVo> questionAnswerVoList = req.getQuestionAnswerVoList();
		// 將問題編號 & 答題答案 轉換成 Map， 就是將 QuestionAnswerVo 裡面的 2個屬性轉成 Map

		Map<Integer, List<String>> answerMap = new HashMap<>();
		for (QuestionIdAnswerVo vo : questionAnswerVoList) {
			// 把問題遍歷出來
			// Map 有點像是把多個選項，打包成一個選項，讓迴圈執行的層數變少
			// Map格式 answerMap<Key:voId , value: voAnswer>
			answerMap.put(vo.getQuestionId(), vo.getAnswerList());
		}
		// 檢查每一題
		for (Question question : questionList) {
			int questionId = question.getQuestionId();
			String type = question.getType();
			boolean required = question.isRequired(); // 是否必填
			// 1. 檢查必填 但沒有答案 => 必填 && 使用者沒有回答必填題號(必填的 questionId 不存在)
			if (required && !answerMap.containsKey(questionId)) {
				return new BasicRes(ResCodeMessage.ANSWER_REQUIRED.getCode(), //
						ResCodeMessage.ANSWER_REQUIRED.getMessage());
			}
			// 2. 檢查單選 但有多個答案 .equalsIgnoreCase 比較字串是否相同(大小寫都可)
			if (type.equalsIgnoreCase(QuestionType.SINGLE.getType())) {
				List<String> answerList = answerMap.get(questionId);
				if (answerList.size() > 1) {
					return new BasicRes(ResCodeMessage.QUESTION_TYPE_IS_SINGLE.getCode(), //
							ResCodeMessage.QUESTION_TYPE_IS_SINGLE.getMessage());
				}
			}
			// 簡答題沒有選項要跳過
			if (type.equalsIgnoreCase(QuestionType.TEXT.getType())) {
				continue;
			}
			// 3. 比對當前問卷 的 單選複選 選項 與 使用者輸入的答案 是否一樣的(答案必須是選項之一)
			String optionsStr = question.getOptions();
			List<String> answerList = answerMap.get(questionId);
			for (String answer : answerList) {
				// 將每個答案比對 是否包含在選項字串裡
				if (!optionsStr.contains(answer)) {
					return new BasicRes(ResCodeMessage.OPTION_ANSWER_MISMATCH.getCode(), //
							ResCodeMessage.OPTION_ANSWER_MISMATCH.getMessage());
				}
			}
		}
		// 存 使用者輸入資料: 一題存成一筆資料
		for (QuestionIdAnswerVo vo : questionAnswerVoList) {
			// 把 answerList 轉成字串型態
			try {
				String str = mapper.writeValueAsString(vo.getAnswerList()); // 回答 List字串
				fillinDao.insert(req.getQuizId(), vo.getQuestionId(), req.getEmail(), //
						str, LocalDate.now());
			} catch (Exception e) {
				throw e;
			}
		}
		return new BasicRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage());
	}

	public BasicRes fillin_test(FillinReq req) {
		// 檢查填寫的問卷(quiz) ( 是否是可以填寫的狀態
		// 1. 是否已發佈 2. 當下填寫的日期日否可以填寫(當天是否介於 開始日期和結束日期之間，掛機竄改)
		int count = quizDao.selectCountById(req.getQuizId(), LocalDate.now());
		if (count != 1) {
			return new BasicRes(ResCodeMessage.QUIZ_ID_ERROR.getCode(), //
					ResCodeMessage.QUIZ_ID_ERROR.getMessage());
		}
		// 檢查題目
		// 1. 檢查必填的有沒有填 2. 單選但有多個答案 3. 答案跟 問卷裡面的選項是否一樣
		// List01: 取得一張問卷的所有題目
		// List02: 取得 使用者填寫的所有題目 (還有非必填要考慮，List01 .size 可能會比較短)
		List<Question> questionList = questionDao.getQuestionsByQuizId(req.getQuizId());
		List<QuestionIdAnswerVo> questionAnswerVoList = req.getQuestionAnswerVoList();
		// 因為要知道每一題是否必填 & 單複選，這樣才可以拿使用者填寫的資料做比對
		// 所以用迴圈遍歷比對時，要將問卷的所有題型當外層迴圈(基準點)使用

		// 1.先把問卷理必填的題號 questionId 集中放到一個 List 中
		List<Integer> questionIdLyist = new ArrayList<>();
		for (Question question : questionList) {
			if (question.isRequired()) {
				questionIdLyist.add(question.getQuestionId());
			}
		}
		for (Question question : questionList) {
			int questionId = question.getQuestionId();
			String type = question.getType();
			boolean required = question.isRequired();
			// 該題是必填 但是 => 使用者有沒有回答必填的問題編號
			for (QuestionIdAnswerVo vo : questionAnswerVoList) {
				int voQuestionId = vo.getQuestionId();
				// 該題勢必填 但題目編號不包含在 questionIdList，回傳錯誤
				if (required && !questionIdLyist.contains(questionIdLyist)) {
					return new BasicRes(ResCodeMessage.ANSWER_REQUIRED.getCode(), //
							ResCodeMessage.ANSWER_REQUIRED.getMessage());
				}
				List<String> answerList = vo.getAnswerList(); // 使用者的答案 List
				// 檢查相同的問題 questionId，是必填但沒有答案 => 回傳錯誤
				// CollectionUtils.isEmpty() 有判斷到 null ，不然 Req送 null 會報錯
				// 可以讓原本判斷的類別，賦予預設值，就不會判斷到 null
				// 寫法查看 QuestionAnswerVo
				if (questionId == voQuestionId && required //
						&& answerList.isEmpty()) {
					return new BasicRes(ResCodeMessage.ANSWER_REQUIRED.getCode(), //
							ResCodeMessage.ANSWER_REQUIRED.getMessage());
				}
				// 檢查相同的 questionId，排除 單選但有多個答案
				if (questionId == voQuestionId && type == QuestionType.SINGLE.getType()//
						&& answerList.size() > 1) {
					return new BasicRes(ResCodeMessage.QUESTION_TYPE_IS_SINGLE.getCode(), //
							ResCodeMessage.QUESTION_TYPE_IS_SINGLE.getMessage());
				}

			}

		}

		return null;
	}

	// 搜尋問卷有誰填表
	@Override
	public FeedbackUserRes feedbackList(int quizId) {
		if (quizId <= 0) {
			return new FeedbackUserRes(ResCodeMessage.QUIZ_ID_ERROR.getCode(), //
					ResCodeMessage.QUIZ_ID_ERROR.getMessage());
		}
		List<UserVo> userVoList = fillinDao.selectUserVoList(quizId);

		return new FeedbackUserRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage(), quizId, userVoList);
	}

	@Override 
	public FeedbackRes feedback(int quizId, String email) {
		if (quizId <= 0) {
			return new FeedbackRes(ResCodeMessage.QUIZ_ID_ERROR.getCode(), //
					ResCodeMessage.QUIZ_ID_ERROR.getMessage());
		}
		List<QuestionAnswerDto> dtoList = fillinDao.selectQuestionAnswerList(quizId, email);
		List<QuestionAnswerVo> voList = new ArrayList<>(); // 宣告空 List
		// 將 QuestionAnswerDto 轉換成 QuestionAnswerVo
		for (QuestionAnswerDto dto : dtoList) {
			// 將 Dto 中的 answerStr 轉換成 List<String>
			List<String> answerList = new ArrayList<>();
			// List 互相轉換 String 很容易在轉換過程出錯，所以綁定 try catch
			try {
				answerList = mapper.readValue(dto.getAnswerStr(), new TypeReference<>() {
				});
				// 依序 將 dto 的資料設定到 vo 中
				// 在將 vo 轉換完的資料加到 List<>裡面
				QuestionAnswerVo vo = new QuestionAnswerVo(//
						dto.getQuestionId(), //
						dto.getQuestion(), //
						dto.getType(), //
						dto.isRequired(), answerList);

				voList.add(vo);
			} catch (Exception e) {
				// 不需要 throw 因為沒有使用 @Transactional,就只有 取資料而已
				// 所以可以 return 自定義的錯誤資訊
				return new FeedbackRes(ResCodeMessage.OBJECTMAPPER_PROCESSING_ERROR.getCode(), //
						ResCodeMessage.OBJECTMAPPER_PROCESSING_ERROR.getMessage());
			}
		

		}

		return new FeedbackRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage(), voList);
	}

	// 統計圖表
	@Override
	public StatisticsRes statistics(int quizId) {

		if (quizId <= 0) {
			return new StatisticsRes(ResCodeMessage.QUIZ_ID_ERROR.getCode(), //
					ResCodeMessage.QUIZ_ID_ERROR.getMessage());
		}
		// 1.取得問題與 所有答題者作答的資料
		List<QuestionAnswerDto> dtoList = fillinDao.selectQuestionAnswerList(quizId);
		// 2. 建立 Map 蒐集選擇題相同題號的所有作答 : 作答也是選項 ，使用者的選項會重複，所以用 List<> 集合包裝
		// Map< Key:問題編號, Value: 所有人的作答(一個回答一個List) >
		Map<Integer, List<String>> quIdAnswerMap = new HashMap<>();
		for (QuestionAnswerDto dto : dtoList) {

			// 跳過簡答題
			if (dto.getType().equalsIgnoreCase(QuestionType.TEXT.getType())) {
				continue;
			}

			try {
				// 將 QuestionAnswerDto 中的 answerStr 從 String 轉換成 List<String>
				List<String> answerList = mapper.readValue(dto.getAnswerStr(), new TypeReference<>() {
				});
				// Map中，當有相同的 key，value會被後蓋前(覆蓋)
				// 若 quIdAnswerMap 中已有存在 Key(問題編號)，則把對應的 value 取出來後，將取得的值往後相加
				if (quIdAnswerMap.containsKey(dto.getQuestionId())) { // .containsKey 有相同 Key 傳 True

					// 找出有相同 Key的 問題編號的 Map() 添加選項
					// oldList 放單一題目，所有回答的人的選項統整包
					List<String> oldList = quIdAnswerMap.get(dto.getQuestionId());

					// 把 answerList( 一個作答者的回答包 ) 加入 oldList中
					// 再把新的 List 放回到 quIdAnswerMap中，讓單題的選項後蓋錢
					oldList.addAll(answerList);
					quIdAnswerMap.put(dto.getQuestionId(), oldList);
				} else {
					// quIdAnswerMap 中，不存在的 Key(不同的問題)，會新建一組 key-value
					// (key:沒有重複的編號, value: (該題第一次拿到 answerList)
					// 問題編號,使用者作答List<> 放到 quIdAnswerMap 中
					quIdAnswerMap.put(dto.getQuestionId(), answerList);
				}
			} catch (Exception e) {
				// 不需要 throw 因為沒有使用 @Transactional,就只有 取資料而已
				return new StatisticsRes(ResCodeMessage.OBJECTMAPPER_PROCESSING_ERROR.getCode(), //
						ResCodeMessage.OBJECTMAPPER_PROCESSING_ERROR.getMessage());
			}
		}
		// 3. 取得問卷中的每一題的選項
		// 建立題號和選項次數Vo陣列的 map: Map<題號,選項次數List>
		List<Question> questionList = questionDao.getQuestionsByQuizId(quizId);
		Map<Integer, List<OptionCountVo>> quIdOptionVoListMap = new HashMap<>();

		for (Question question : questionList) {

			try {
				// 簡答題沒有選項，跳過簡答題
				if (question.getType().equalsIgnoreCase(QuestionType.TEXT.getType())) {
					continue;
				}
				// 將 Question 中的 options 從 String 轉換成 List<String>
				List<String> optionList = mapper.readValue(question.getOptions(), new TypeReference<>() {
				});
				// 把 optionList 中的每個選項轉換成 List<OptionCountVo>
				List<OptionCountVo> voList = new ArrayList<>();
				for (String op : optionList) {
					// 每個 op 就是一個選項
					OptionCountVo vo = new OptionCountVo(op, 0); // 該題選項,計算次數(??? index??? )
					voList.add(vo);
				}

				// 把每題對應的選項List 放到 Map中
				// 不需要判斷 quIdOptionListMap 的 Key 是否已經存在
				// 因為同張問卷 不會有相同的問題編號
				quIdOptionVoListMap.put(question.getQuestionId(), voList);
			} catch (Exception e) {
				return new StatisticsRes(ResCodeMessage.OBJECTMAPPER_PROCESSING_ERROR.getCode(), //
						ResCodeMessage.OBJECTMAPPER_PROCESSING_ERROR.getMessage());
			}
		}
		// 4. 計算每題每個選項的次數
		// .entrySet() 取出每一筆 Map(Key:Value) 用 foreach 迴圈 map 是 item
		for (Entry<Integer, List<OptionCountVo>> map : quIdOptionVoListMap.entrySet()) {
			int questionId = map.getKey();
			// List(選項次數,選項List)
			List<OptionCountVo> voList = map.getValue();
			// 1. 從 quIdAnswerMap 中，取得相同 key 對應的 value ex.( 題號1, 題號1 所有人田的選項)
			List<String> answerList = quIdAnswerMap.get(questionId);

			for (OptionCountVo vo : voList) {
				// 1. 紀錄 answerList 的選項有多少，因為每次迴圈跑完 answerList 應該都會變更(如果選項沒人選的話)
				// 2. 移除 在 answerList 中 符合的選項 => 得到剩餘選項的size長度 併記錄

				int size = answerList.size();
				String option = vo.getOption();
				answerList.removeAll(List.of(option));
				int newSize = answerList.size();
				// 把原本size 跟 扣掉該選項長度的size
				// 推回該選項的計算次數，設定回 OptionCountVo 中
				int count = size - newSize;
				vo.setCount(count);
			}

		}
		// 5.設定 Res
		List<StatisticsVo> statisticsVoList = new ArrayList<>();
		for (Entry<Integer, List<OptionCountVo>> map : quIdOptionVoListMap.entrySet()) {
			// 將從 DB 取得的資料 .set 到 vo
			for(QuestionAnswerDto dto:dtoList) {
				// 設定相同題號的資料
				if(map.getKey() == dto.getQuestionId()) {
					StatisticsVo vo = new StatisticsVo(//
							dto.getQuestionId(),//
							dto.getQuestion(),//
							dto.getType(),//
							dto.isRequired(),//
							map.getValue()//
							);
					statisticsVoList.add(vo);
				}
			}
			
			
		}
		return new StatisticsRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage(),statisticsVoList);
	}

}
