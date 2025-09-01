package com.example.quiz15.vo;

import java.util.List;

import com.example.quiz15.constants.ConstantsMessage;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

// QuestionVo 代表 一個問題的 單題基本樣式
public class QuestionVo {

	// 不帶問卷的編號是因為問卷編號是自動生成的流水號，所以暫時無法確定其問卷編號是多少
	// 所以檢查就跳過
	// QuestionVo 被使用在 QuizCreateReq 和 QuestionRes 2個類別中
	// 當使用在 QuizCreateReq，建立問卷時流水號是自動生成所以無作用
	// 當使用在 QuestionRes 時則必須要有問卷編號的值

	private int quizId;

	@Min(value = 1, message = ConstantsMessage.QUESTION_ID_ERROR)
	private int questionId;

	@NotBlank(message = ConstantsMessage.QUESTION_ERROR)
	private String question;

	@NotBlank(message = ConstantsMessage.QUESTION_TYPE_ERROR)
	private String type;

	private boolean required; // 是否必填

	// 因為是對應 單選、多選、簡答題 這三個選項，簡答題沒選項所以不檢查
	@Valid // 嵌套驗證: QuestionVo 也有使用 資料驗證，再補上 @Valid
	@NotEmpty(message = ConstantsMessage.QUESTION_VO_ERROR)
	private List<String> options;

	//

	public int getQuestionId() {
		return questionId;
	}

	public QuestionVo() {
		super();
		// TODO Auto-generated constructor stub
	}

	public QuestionVo(int questionId, String question, String type, boolean required, List<String> options) {
		super();
		this.questionId = questionId;
		this.question = question;
		this.type = type;
		this.required = required;
		this.options = options;
	}

	public QuestionVo(int quizId, int questionId, String question, String type, boolean required,
			List<String> options) {
		super();
		this.quizId = quizId;
		this.questionId = questionId;
		this.question = question;
		this.type = type;
		this.required = required;
		this.options = options;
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

	public List<String> getOptions() {
		return options;
	}

	public void setOptions(List<String> options) {
		this.options = options;
	}

	//

	public int getQuizId() {
		return quizId;
	}

	public void setQuizId(int quizId) {
		this.quizId = quizId;
	}

}
