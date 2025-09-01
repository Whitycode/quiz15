package com.example.quiz15.vo;

// Dto 只存放資料庫裡撈出來的資料
// 這邊是用於捞 使用者填寫問題的答案
public class QuestionAnswerDto {

	private int questionId;

	private String question;

	private String type;

	private boolean required;
	
	// SQL 撈回來的回答字串(因為SQL沒有 List可以用)
	private String answerStr; 

	public QuestionAnswerDto() {
		super();
		// TODO Auto-generated constructor stub
	}

	public QuestionAnswerDto(int questionId, String question, String type, boolean required, String answerStr) {
		super();
		this.questionId = questionId;
		this.question = question;
		this.type = type;
		this.required = required;
		this.answerStr = answerStr;
	}

	//

	public int getQuestionId() {
		return questionId;
	}

	public void setQuestionId(int questionId) {
		this.questionId = questionId;
	}

	public String getQuestion() {
		return question;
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

	public String getAnswerStr() {
		return answerStr;
	}

	public void setAnswerStr(String answerStr) {
		this.answerStr = answerStr;
	}

}
