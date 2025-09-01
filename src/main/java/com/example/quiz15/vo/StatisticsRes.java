package com.example.quiz15.vo;

import java.util.List;

// Res要帶參數，生成建構式為了 .set(.get) 方便用
// 統計圖表顯示用 
public class StatisticsRes extends BasicRes {

	private List<StatisticsVo> StatisticsVoList;

	//

	public StatisticsRes() {
		super();
		// TODO Auto-generated constructor stub
	}

	public StatisticsRes(int code, String message) {
		super(code, message);
		// TODO Auto-generated constructor stub
	}

	public StatisticsRes(int code, String message, List<StatisticsVo> statisticsVoList) {
		super(code, message);
		StatisticsVoList = statisticsVoList;
	}

	public List<StatisticsVo> getStatisticsVoList() {
		return StatisticsVoList;
	}

}
