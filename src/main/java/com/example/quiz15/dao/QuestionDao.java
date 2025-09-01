package com.example.quiz15.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.quiz15.entity.Question;
import com.example.quiz15.entity.QuestionId;

import jakarta.transaction.Transactional;

@Repository // QuestionId 是 Question 裡面為了雙PK建立的資料型態
public interface QuestionDao extends JpaRepository<Question, QuestionId> {

	// 建立問卷的
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO question (quiz_id,question_id,question, "
			+ " type, is_required,options) VALUES (?1,?2,?3,?4,?5,?6)", nativeQuery = true)
	public void insert(int quizId,int questionId, String question, String type, //
			boolean isRequired, String options); //
	
	// 刪除全部問題
	@Modifying
	@Transactional
	@Query(value = "DELETE FROM question WHERE quiz_id =?1", nativeQuery = true)
	public void deleteByQuizId(int quizId);
	
	// 提取問卷中的所有題目，question 表
	@Query(value = "SELECT * FROM question WHERE quiz_id =?1", nativeQuery = true)
	public List<Question> getQuestionsByQuizId(int quizId);
	
	
	
}
