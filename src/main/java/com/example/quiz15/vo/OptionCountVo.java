package com.example.quiz15.vo;

public class OptionCountVo {

	private String option; // SQL option 是關鍵字，Dao沒用到的話沒關係
	
	private int count;

	//
	
	public OptionCountVo() {
		super();
		// TODO Auto-generated constructor stub
	}

	public OptionCountVo(String option, int count) {
		super();
		this.option = option;
		this.count = count;
	}

	public String getOption() {
		return option;
	}

	public int getCount() {
		return count;
	}

	public void setOption(String option) {
		this.option = option;
	}

	public void setCount(int count) {
		this.count = count;
	}
	
	
}
