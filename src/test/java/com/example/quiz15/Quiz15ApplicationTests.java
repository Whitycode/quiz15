package com.example.quiz15;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.quiz15.service.ifs.UserService;
import com.example.quiz15.vo.AddInfoReq;

@SpringBootTest
class Quiz15ApplicationTests {

	@Autowired
	UserService uService;

	@Test
	void contextLoads() {
		
	}

	@Test
	public void addInfoTest() {
		// AddInfoReq 父曾繼承了子繼層 User，變數都在裡面 要把它撈出來填
		AddInfoReq test = new AddInfoReq();
		test.setName("padma");
		test.setPhone("0912345678");
		test.setEmail("test@gmail.com");
		test.setAge(0);
		test.setPassword("test1234");
		System.out.println("Test");
		// 記得填寫的資料回傳進 Service 做處理
		uService.addInfo(test);
	}
	
	@Test
	public void Test4() { // 可以篩選
		List<String> answerList = new ArrayList<>(List.of("A","B","A","C","A"));
		int size = answerList.size();
		System.out.println("size: "+size);
		answerList.removeAll(List.of("C"));
		int newSize = answerList.size();
		System.out.println(answerList);
		
	}
	
}
