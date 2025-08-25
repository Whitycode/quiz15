package com.example.quiz15.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.quiz15.service.ifs.UserService;
import com.example.quiz15.vo.AddInfoReq;
import com.example.quiz15.vo.BasicRes;
import com.example.quiz15.vo.LoginReq;

import jakarta.validation.Valid;

/**
 * @CrossOrigin<br>
 * 不同專案下，雖然在同一台電腦，還是屬於跨域
 * 前端呼叫API後端會屬於跨域
 */

@CrossOrigin // 跨域資源共享
@RestController
public class UserController {
	
	@Autowired UserService userService;
	
	// 新建資料
	@PostMapping(value = "user/add_info")
	public BasicRes addInfo(@Valid @RequestBody AddInfoReq req) {
		return userService.addInfo(req); // 回傳給使用者代碼訊息，訊息在 BasicRes 
	}
	// 登入帳號
	@PostMapping(value = "user/login")
	public BasicRes login(@Valid @RequestBody LoginReq req) {
		return userService.login(req);
	}

}
