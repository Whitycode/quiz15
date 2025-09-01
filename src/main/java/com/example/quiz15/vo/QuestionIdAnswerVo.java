package com.example.quiz15.vo;

import java.util.ArrayList;
import java.util.List;

import com.example.quiz15.constants.ConstantsMessage;

import jakarta.validation.constraints.Min;

// 問卷的答案可能會有多個，將問題與編號綁定
public class QuestionIdAnswerVo {
	
	@Min(value = 1,message = ConstantsMessage.QUESTION_ID_ERROR)
	private int questionId;

	// 給定預設值: answerList 的預設值會從 null 變成 空的 List
	private List<String> answerList = new ArrayList<>(); 

	//

	public int getQuestionId() {
		return questionId;
	}

	public void setQuestionId(int questionId) {
		this.questionId = questionId;
	}

	public List<String> getAnswerList() {
		return answerList;
	}

	public void setAnswerList(List<String> answerList) {
		this.answerList = answerList;
	}

}
