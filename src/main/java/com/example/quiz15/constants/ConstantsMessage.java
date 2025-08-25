package com.example.quiz15.constants;

public class ConstantsMessage {

	// 為了外面能使用 用 public
	// 並且為了讓他在程式執行階段都在 用 static : 程式執行階段都會建立記憶體位址給它
	// final: 表示此數值不再變更，資料驗證中需要使用常數 (恆常不變的數)
	// static: 這樣就可以透過類別名稱 ConstantsMessage.ACCOUNT_ERROR 取得值 "Account Error!!"
	
	public final static String NAME_ERROR ="Name Error!!";
	// format 格式錯誤
	public final static String PHONE_FORMAT_ERROR ="Phone format Error!!";
	public final static String EMAIL_ERROR ="Email Error!!";
	public final static String AGE_ERROR ="Age Error!!";
	public final static String PASSWORD_ERROR ="Password Error!!";
	
	public final static String NOT_NULL ="Not Null!!";
	
	// 問卷專用
	public final static String QUIZ_ID_ERROR ="Quiz Id Error!!";
	public final static String QUIZ_ERROR ="Quiz Error!!";
	public final static String QUIZ_DESCRIPTION_ERROR ="Quiz Description Error!!";
	public final static String QUIZ_START_DATE_ERROR ="Quiz Start Date Error!!";
	public final static String QUIZ_END_DATE_ERROR ="Quiz End Date Error!!";
	// 題目專用
	public final static String QUESTION_ID_ERROR ="Question Id Error!!";
	public final static String QUESTION_ERROR ="Question Error!!";
	public final static String QUESTION_TYPE_ERROR ="Question Type Error!!";
	public final static String QUESTION_VO_ERROR ="Question Vo Error!!";

	
	

	
	
}
