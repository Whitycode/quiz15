package com.example.quiz15.vo;

// BasicRes 基本報錯回應
public class BasicRes {

	// code : HTTP狀態碼
	private int code;
	private String message;

	// 預設建構方法 無參數 & 有參數建構子
	public BasicRes() {
		super();
		// TODO Auto-generated constructor stub
	}

	public BasicRes(int code, String message) {
		super();
		this.code = code;
		this.message = message;
	}
	
	// 方法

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
