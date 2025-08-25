package com.example.quiz15.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import com.example.quiz15.entity.User;

@Repository
public interface UserDao extends JpaRepository<User, String> {

	// 計算帳號是否存在
	@Query(value = "SELECT COUNT(email) FROM user WHERE email = ?1", //
			nativeQuery = true)
	public int getCountByEmail(String email);

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO user(name,phone,email,age,password) "//
			+ " VALUES (?1,?2,?3,?4,?5)", //
			nativeQuery = true)
	public void addInfo(String name, String phone, String email, int age, String password);
	
	// 登入 
	// 1.驗證 email是否存在 2.再到 ServiceImpl做密碼驗證
	@Query(value = "SELECT * FROM user WHERE email = ?1", nativeQuery = true)
	public User getByEmail(String email);

}
