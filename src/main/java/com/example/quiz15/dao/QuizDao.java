package com.example.quiz15.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.quiz15.entity.Quiz;

import jakarta.transaction.Transactional;

@Repository // 記得託管成 存儲庫
public interface QuizDao extends JpaRepository<Quiz, Integer> {

	// 之後練習 @Param 寫法
	// 建立問卷的標題內容 & 時間
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO quiz(name,description,start_date, "//
			+ " end_date, is_published) VALUES " + " (?1,?2,?3,?4,?5)", nativeQuery = true)
	public void insert(String name, String description, LocalDate startDate, //
			LocalDate endDate, boolean published);
	// 因為不可能再請求階段就把問卷ID寫進去，會有多人連線衝突問題

	// 捞資料庫裡面最新的 問卷id 編號
	@Query(value = "SELECT max(id) FROM quiz ", nativeQuery = true)
	public int getMaxQuizId();

	@Query(value = "SELECT COUNT(id) FROM quiz WHERE id = ?1", nativeQuery = true)
	public int getCountByQuizId(int quizId);

	// 這邊 update 用 int 是檢查是否更新成功
	@Modifying
	@Transactional
	@Query(value = "UPDATE quiz SET name = ?2, description = ?3, start_date = ?4, "
			+ " end_date = ?5, is_published = ?6 WHERE id = ?1", nativeQuery = true)
	public int update(int id, String name, String description, LocalDate startDate, //
			LocalDate endDate, boolean published);

	@Query(value = "SELECT * FROM quiz ", nativeQuery = true)
	public List<Quiz> getAll();

	// 模糊搜尋
	@Query(value = "SELECT * FROM quiz WHERE name LIKE %?1% AND start_date >= ?2 "//
			+ " and end_date <= ?3", nativeQuery = true)
	public List<Quiz> getAll(String quizName, LocalDate startDate, LocalDate endDate);
	// ServiceImpl search方法 名字用 quizName, 因為 search 的要求 SearchReq 裡面的參數用quizName
	// 要改的話，這裡 & SearchReq & ServiceImpl 的 quizName & get set都要改 
	

	// 只搜尋已發佈的
	// is_published = True 可以寫成 is_published is True (布林值的欄位專用)
	@Query(value = "SELECT * FROM quiz WHERE name LIKE %?1% AND start_date >= ?2 "//
			+ " AND end_date <= ?3 AND is_published = True", nativeQuery = true)
	public List<Quiz> getAllPublished(String name, LocalDate startDate, //
			LocalDate endDate);

	@Modifying
	@Transactional
	@Query(value = "DELETE FROM quiz WHERE id =?", nativeQuery = true)
	public void deleteById(int id);

	
	@Query(value = "SELECT * FROM quiz WHERE id =?", nativeQuery = true)
	public Quiz getById(int id);
	
	// 問卷檢查是否可填寫
	@Query(value = "SELECT COUNT(id) FROM quiz WHERE id =?1 AND ?2>= start_date "
			+ " AND ?2 <= end_date AND is_published = true", nativeQuery = true)
	public int selectCountById(int id, LocalDate now); // checkQuizById
	
}
