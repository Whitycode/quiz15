package com.example.quiz15.vo;

import java.util.List;


// 要給 StatisticsRes 統計圖表用的 單一問題樣式
public class StatisticsVo {

	private int questionId;

	private String question;

	private String type;

	private boolean required;

	private List<OptionCountVo> OptionCountVoList;

	//

	public StatisticsVo() {
		super();
		// TODO Auto-generated constructor stub
	}

	public StatisticsVo(int questionId, String question, String type, boolean required,
			List<OptionCountVo> optionCountVoList) {
		super();
		this.questionId = questionId;
		this.question = question;
		this.type = type;
		this.required = required;
		OptionCountVoList = optionCountVoList;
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

	public List<OptionCountVo> getOptionCountVoList() {
		return OptionCountVoList;
	}

	public void setOptionCountVoList(List<OptionCountVo> optionCountVoList) {
		OptionCountVoList = optionCountVoList;
	}

}
