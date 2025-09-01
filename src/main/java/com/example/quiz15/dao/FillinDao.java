package com.example.quiz15.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.quiz15.entity.Fillin;
import com.example.quiz15.entity.FillinId;
import com.example.quiz15.vo.QuestionAnswerDto;
import com.example.quiz15.vo.UserVo;

import jakarta.transaction.Transactional;

@Repository
public interface FillinDao extends JpaRepository<Fillin, FillinId> {

	// 匯入使用者輸入資訊
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO fillin (quiz_id,question_id,email, " //
			+ " answer, fillin_date) VALUES (?1,?2,?3,?4,?5)", //
			nativeQuery = true)
	public void insert(int quizId, int questionId, String email, String answer, LocalDate now);

	// 判斷是否有人重複填寫
	@Query(value = "SELECT COUNT(email) FROM fillin WHERE quiz_id = ?1 AND email = ?2", //
			nativeQuery = true)
	public int selectCountByQuizIdAndEmail(int quizId, String email);

	/**
	 * nativeQuery 當你可以將資料回傳到 DB 的某張表時 (@Entity 有 mapping 某張 @Table)，才使用 true<br>
	 * 1. 無法將 select 的攔位無法只用特定一張表 ( 裝載資料的@Entity ) 來裝載資料時，nativeQuery 要等於 false<br>
	 * 所以要用 SQL 的 Join 語法 2. nativeQuery = false 時，SQL語法中 <br>
	 * 2. 無法使用 * 來代表所有攔位，只能把攔位依序寫出來<br>
	 * 
	 * 2.1. select 的 欄位名稱 會變成 所需要的各個 Entity class 中的屬性變數名稱 <br>
	 * 2.2. On 後面的欄位名稱是 Entity class 中的 "屬性變數名稱"，選擇兩表中共同的 FK 做連結  <br>
	 * 2.3. Form 後面 "表的名稱" 會變成 Entity class 名稱 <br>
	 * 2.4. select 後面的欄位在 後端還要透過 new 建構方法的方式來塞值，UserVo 中也要有對應的建構方法<br>
	 * 2.5. UserVo 要給定完整的路徑: com.example.quiz15.vo.UserVo<br>
	 * 
	 * 3. select distinct: 將 select 出所有攔位的值，重複的結果給予刪除，只保留一筆資料
	 * 4. U.變數名稱: 這裡用的是 from User as U，而非UserVo中的變數名稱
	 */

	// on 綁定兩張表相同的 ID 做連接 
	// 提供給 問卷回饋頁面用
	@Query(value = "SELECT distinct NEW com.example.quiz15.vo.UserVo("
			+ " U.name, U.email, U.phone, U.age, F.fillinDate) "//
			+ " FROM User AS U "//
			+ " JOIN Fillin AS F ON U.email = F.email " //
			+ " WHERE F.quizId = ?1", //
			nativeQuery = false)
	public List<UserVo> selectUserVoList(int quizId);
	
	// 從資料庫裡撈 使用者填寫該問卷中的所有題號
	@Query(value = "SELECT new com.example.quiz15.vo.QuestionAnswerDto( " //
			+ " Qu.questionId, Qu.question, Qu.type, Qu.required, F.answer) " // 最後使用者輸入的每題答案
			+ " FROM Question as Qu "// Question 是主表
			+ " LEFT JOIN Fillin AS F "// 因為使用者不一定會填所有問卷
			+ " ON Qu.questionId = F.questionId AND F.quizId = ?1 AND F.email = ?2" // 依序比對撈出 使用者輸入的每題答案
			+ " WHERE Qu.quizId = ?1 ", //
			nativeQuery = false)
	public List<QuestionAnswerDto> selectQuestionAnswerList( int quizId, String email); 
	
	// 給統計用 需要所有填寫者的資料
	// 所以只需哪張問卷ID，不指定 email
	// 有填寫的欄位才顯示 Join就好
	@Query(value = "SELECT new com.example.quiz15.vo.QuestionAnswerDto( " //
			+ " Qu.questionId, Qu.question, Qu.type, Qu.required, F.answer) " // 最後使用者輸入的每題答案
			+ " FROM Question as Qu "// Question 是主表
			+ " JOIN Fillin AS F "// 因為使用者不一定會填所有問卷
			+ " ON Qu.questionId = F.questionId AND F.quizId = ?1" // 依序比對撈出 使用者輸入的每題答案
			+ " WHERE Qu.quizId = ?1 ", //
			nativeQuery = false)
	public List<QuestionAnswerDto> selectQuestionAnswerList( int quizId); 
		 
	
	
}
