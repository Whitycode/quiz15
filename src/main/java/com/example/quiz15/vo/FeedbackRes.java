package com.example.quiz15.vo;

import java.util.List;

// 問卷回饋，剛好是整張表單的樣式
public class FeedbackRes extends BasicRes {

	private List<QuestionAnswerVo> questionAnswerVoList;

	//

	public FeedbackRes() {
		super();
		// TODO Auto-generated constructor stub
	}

	public FeedbackRes(int code, String message) {
		super(code, message);
		// TODO Auto-generated constructor stub
	}

	public FeedbackRes(int code, String message, List<QuestionAnswerVo> questionAnswerVoList) {
		super(code, message);
		this.questionAnswerVoList = questionAnswerVoList;
	}

	public List<QuestionAnswerVo> getQuestionAnswerVoList() {
		return questionAnswerVoList;
	}

	public void setQuestionAnswerVoList(List<QuestionAnswerVo> questionAnswerVoList) {
		this.questionAnswerVoList = questionAnswerVoList;
	}

}
