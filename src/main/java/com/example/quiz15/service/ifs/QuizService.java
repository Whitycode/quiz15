package com.example.quiz15.service.ifs;



import com.example.quiz15.vo.BasicRes;
import com.example.quiz15.vo.FeedbackRes;
import com.example.quiz15.vo.FeedbackUserRes;
import com.example.quiz15.vo.FillinReq;
import com.example.quiz15.vo.QuestionRes;
import com.example.quiz15.vo.QuizCreateReq;
import com.example.quiz15.vo.QuizUpdateReq;
import com.example.quiz15.vo.SearchReq;
import com.example.quiz15.vo.SearchRes;
import com.example.quiz15.vo.StatisticsRes;

public interface QuizService {

	public BasicRes create(QuizCreateReq req) throws Exception;

	public BasicRes update(QuizUpdateReq req) throws Exception;
	
	public SearchRes getAllQuizs();
	
	public QuestionRes getQuizByQuizId(int quizId);
	
	// 模糊搜尋
	public SearchRes search(SearchReq req);
	// 刪除問卷
	public BasicRes delete(int quizId) throws Exception;
	// 使用者輸入的問卷資料
	public BasicRes fillin(FillinReq req) throws Exception;
	// 回饋列表
	public FeedbackUserRes feedbackList(int quizId);
	// 問卷回饋 除了 fillinReq 還有 question的
	public FeedbackRes feedback(int quizId, String email);
	// 統計數據
	public StatisticsRes statistics(int quizId);
	
}
