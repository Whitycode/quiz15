package com.example.quiz15.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "question")
@IdClass(value = QuestionId.class) // 標記 複合式 PK寫到哪裡
public class Question {

	@Id
	@Column(name = "quiz_id")
	private int quizId;
	
	@Id
	@Column(name = "question_id")
	private int questionId;
	
	@Column(name = "question")
	private String question;
	
	@Column(name = "type")
	private String type;
	
	@Column(name = "is_required")
	private boolean required;
	
	// MySQL沒有 List，所以選項全部轉成字串交接
	@Column(name = "options")
	private String options;

	//
	
	public int getQuizId() {
		return quizId;
	}

	public void setQuizId(int quizId) {
		this.quizId = quizId;
	}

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

	public String getOptions() {
		return options;
	}

	public void setOptions(String options) {
		this.options = options;
	}
	
	
}
