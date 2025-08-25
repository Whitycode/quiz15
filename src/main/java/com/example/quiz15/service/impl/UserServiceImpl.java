package com.example.quiz15.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.quiz15.constants.ResCodeMessage;
import com.example.quiz15.dao.UserDao;
import com.example.quiz15.entity.User;
import com.example.quiz15.service.ifs.UserService;
import com.example.quiz15.vo.AddInfoReq;
import com.example.quiz15.vo.BasicRes;
import com.example.quiz15.vo.LoginReq;

@Service
public class UserServiceImpl implements UserService {

	private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	@Autowired
	UserDao userDao;

	@Override
	public BasicRes addInfo(AddInfoReq req) {
		// req 的參數 已經在 Entity 透過資料驗證 @Valid() 檢查完了
		// 1. 檢查帳號使否已存在
		int count = userDao.getCountByEmail(req.getEmail());
		if (count == 1) { // email 是 PK，唯有 0和1
			System.out.println("Email exists!!");
			return new BasicRes(ResCodeMessage.EMAIL_EXSITS.getCode(), //
					ResCodeMessage.EMAIL_EXSITS.getMessage());
		}
		// 2. 新增資訊
		try {
			userDao.addInfo(req.getName(), req.getPhone(), req.getEmail(), //
					req.getAge(), encoder.encode(req.getPassword()));
			return new BasicRes(ResCodeMessage.SUCCESS.getCode(), //
					ResCodeMessage.SUCCESS.getMessage());
		} catch (Exception e) {
			return new BasicRes(ResCodeMessage.ADD_INFO_ERROR.getCode(), //
					ResCodeMessage.ADD_INFO_ERROR.getMessage());
		}

	}


	@Override
	public BasicRes login(LoginReq req) {
		
		// 確認 email 是否存在於 DB
		// getByEmail()是用 SQL 撈整筆資料
		// 所以底下都可以 user.getXXX() 欄位資料
		User user = userDao.getByEmail(req.getEmail());
		// 透過 email 取得一筆資料，email不存在會得到 null
		if (user == null) { // email 是 PK，唯有 0和1
			System.out.println("Not find!!");
			return new BasicRes(ResCodeMessage.NOT_FOUND.getCode(), //
					ResCodeMessage.NOT_FOUND.getMessage());
		}
		// 比對密碼: 如果密碼不正確執行下面
		if(!encoder.matches(req.getPassword(), user.getPassword())) {
			return new BasicRes(ResCodeMessage.PASSWORD_MISMATCH.getCode(), //
					ResCodeMessage.PASSWORD_MISMATCH.getMessage());
		}
		// 密碼正確
		return new BasicRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage());
	
	}

}
