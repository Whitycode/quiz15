package com.example.quiz15.vo;

import java.time.LocalDate;
import java.util.List;

// 自己寫的
public class QuizRes {
	// quiz 表
	private int quizId;
	
	private String quizName;
	
	private String description;
	
	private LocalDate startDate;
	
	private LocalDate endDate;

	private boolean published;
	// user表
	private String userName;
	private String phone;
	private String email;
	private int age;
	// question 屬性包
	private List<QuestionDetailRes> options;

	
	
	
	
}
