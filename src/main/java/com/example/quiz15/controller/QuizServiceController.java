package com.example.quiz15.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.quiz15.service.ifs.QuizService;
import com.example.quiz15.vo.BasicRes;
import com.example.quiz15.vo.QuestionRes;
import com.example.quiz15.vo.QuizCreateReq;
import com.example.quiz15.vo.QuizUpdateReq;
import com.example.quiz15.vo.SearchReq;
import com.example.quiz15.vo.SearchRes;

import jakarta.validation.Valid;

@CrossOrigin
@RestController
public class QuizServiceController {

	@Autowired 
	private QuizService quizService;
	
	@PostMapping(value = "quiz/create")
	public BasicRes create(@Valid @RequestBody QuizCreateReq req) throws Exception {
		return quizService.create(req);
	}
	
	@PostMapping(value = "quiz/update")
	public BasicRes update(@Valid @RequestBody QuizUpdateReq req) throws Exception{
		return quizService.update(req);
	}
	
	@GetMapping(value = "quiz/getAll")
	public SearchRes getAllQuizs() {
		return quizService.getAllQuizs();
	}

	// API 的路徑: http://localhost:8080/quiz/get_questions?quizId=1
	// ?後面的 quizId 必需要和 @RequestParam("quizId") 括弧中的字串一樣
	@PostMapping(value = "quiz/get_questions")
	public QuestionRes getQuizByQuizId(@RequestParam("quizId") int quizId) {
		return quizService.getQuizByQuizId(quizId);
	}
	
	@PostMapping(value = "quiz/search")
	public SearchRes search(@RequestBody SearchReq req) {
		return quizService.search(req);
	}
	
	// API 的路徑: http://localhost:8080/quiz/delete?quizId=1
		// ?後面的 quizId 必需要和 @RequestParam("quizId") 括弧中的字串一樣
	@PostMapping(value = "quiz/delete")
	public BasicRes delete(@RequestParam("quizId")int quizId) throws Exception{
		return quizService.delete(quizId);
	}

	
	// postman Josn 格式
//	{
//	    "name": "問卷名稱",
//	    "description": "問卷說明",
//	    "startDate": "2025-09-10",
//	    "endDate": "2025-09-20",
//	    "published": "true",
//	    "questionList": [
//	        {
//	            "questionId": 1,
//	            "question": "問題1",
//	            "type": "Single",
//	            "required": true,
//	            "options": ["選項1","選項2","選項3"]
//	        }, {
//	            "questionId": 2,
//	            "question": "問題1",
//	            "type": "Single",
//	            "required": true,
//	            "options": ["選項1","選項2","選項3"]
//	        }
//	    ]
//	}
}
