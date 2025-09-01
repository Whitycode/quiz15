package com.example.quiz15.vo;

import java.util.List;


// 傳送 DB 問卷問題樣板
public class QuestionDetailRes {
	
    private int questionId;
    private String question;
    private String type;
    private boolean required;
    private List<String> options; // 問題的所有答案
    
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
	public List<String> getOptions() {
		return options;
	}
	public void setOptions(List<String> options) {
		this.options = options;
	}
    
    
    
}
