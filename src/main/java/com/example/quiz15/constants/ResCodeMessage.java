package com.example.quiz15.constants;

public enum ResCodeMessage {
	
	SUCCESS(200,"Success!!"), //
	NAME_ERROR(400,"Name Error!!"), //
	EMAIL_EXSITS(400, "Email Exists!!"), //
	ADD_INFO_ERROR(400, "Add Info Error!!"),//
	
	NOT_FOUND(400, "Not Found!!"),//
	PASSWORD_MISMATCH(400, "Password Mismatch!!"),//
	QUIZ_ID_ERROR(400, "Quiz Id Error!!"),//
	QUIZ_CRATE_ERROR(400, "Quiz Crate Erro!!"),//
	QUIZ_UPDATE_FAILED(400, "Quiz Update Failed!!"),//
	DATE_FORMAT_ERROR(400,"Date Format Error"),//
	QUIZ_CANNOT_BE_EDITED(400,"Quiz Cannot Be Edited"),
	
	QUESTION_TYPE_ERROR(400,"Question Type Error"),//
	OPTIONS_INSUFFICIENT(400, "Options Insufficient!!"),//
	TEXT_HAS_OPTIONS_ERROR(400, "Text Has Options Error!!"),//
	OPTIONS_TRANSFER_ERROR(400, "Options Transfer Error!!"),//

	ANSWER_REQUIRED(400,"Answer Required"),//
	QUESTION_TYPE_IS_SINGLE(400,"Question Type Is Single"),//
	OPTION_ANSWER_MISMATCH(400, "Option Answer Mismatch!!"),//
	EMAIL_DUPLICATED(400, "Email Duplicated!!"),//
	OBJECTMAPPER_PROCESSING_ERROR(400, "ObjectMapper Processing Error!!"),//


	
	// 舊專案還沒用到的
	PASSWORD_ERROR(400,"Password Error!!"),//
	BALANCE_ERROR(400, "Balance Error!!"),//
	AMOUNT_ERROR(400, "Amount Error!!"),//
	
	PASSWORD_UPDATE_FAILED(400, "password Update Failed!!"),//
	PASSWORD_UPDATE_ERROR(400, "password Update Error!!"),//
	BALANCE_INSUFFICIENT(400, "Balance insufficient!!"),
	BALANCE_UPDATE_FAILED(400, "Balance Update Failed!!"),//
	BALANCE_UPDATE_ERROR(400, "Balance Update Error!!");
	
	
	private int code;
	
	private String message;

	// enum 沒有預設建構方法
	// 帶有參數的建構方法一定要有
	private ResCodeMessage(int code, String message) {
		this.code = code;
		this.message = message;
	}
	
	//
	
	public int getCode() {
		return code;
	}

	public void setCode(int code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
	
	
}
