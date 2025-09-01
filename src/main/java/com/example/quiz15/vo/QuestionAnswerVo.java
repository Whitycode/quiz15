package com.example.quiz15.vo;

import java.util.List;

// 問卷單題樣式 給 FeedbackRes
// vo主要拿來當傳遞傳遞資料的容器
public class QuestionAnswerVo {

	private int questionId;

	private String question;

	private String type;

	private boolean required;

	private List<String> answerList; // 為了複選題 有多個答案使用

	//

	public String getQuestion() {
		return question;
	}

	public QuestionAnswerVo() {
		super();
		// TODO Auto-generated constructor stub
	}
	// 有建構方法就不用 一個一個 變數A.set(變數B.get)
	public QuestionAnswerVo(int questionId, String question, String type, boolean required, List<String> answerList) {
		super();
		this.questionId = questionId;
		this.question = question;
		this.type = type;
		this.required = required;
		this.answerList = answerList;
	}

	public int getQuestionId() {
		return questionId;
	}

	public void setQuestionId(int questionId) {
		this.questionId = questionId;
	}

	public void setQuestion(String question) {
		this.question = question;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public boolean isRequired() {
		return required;
	}

	public void setRequired(boolean required) {
		this.required = required;
	}

	public List<String> getAnswerList() {
		return answerList;
	}

	public void setAnswerList(List<String> answerList) {
		this.answerList = answerList;
	}

}
