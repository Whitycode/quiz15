package com.example.quiz15.vo;

import java.util.List;

public class FeedbackUserRes extends BasicRes {

	private int quizId;

	// 一張問卷會有多人填寫，所以帶多人的樣式參數
	private List<UserVo> userVoList;

	//

	public FeedbackUserRes() {
		super();
		// TODO Auto-generated constructor stub
	}

	public FeedbackUserRes(int code, String message) {
		super(code, message);
		// TODO Auto-generated constructor stub
	}

	public FeedbackUserRes(int code, String message, int quizId, List<UserVo> userVoList) {
		super(code, message);
		this.quizId = quizId;
		this.userVoList = userVoList;
	}

	public int getQuizId() {
		return quizId;
	}

	public void setQuizId(int quizId) {
		this.quizId = quizId;
	}

	public List<UserVo> getUserVoList() {
		return userVoList;
	}

	public void setUserVoList(List<UserVo> userVoList) {
		this.userVoList = userVoList;
	}

}
