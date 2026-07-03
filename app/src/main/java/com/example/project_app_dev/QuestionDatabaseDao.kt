package com.example.project_app_dev

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface QuestionDatabaseDao {

    @Insert
    suspend fun insert(question: QuestionEntity)

    @Query("SELECT * FROM questions")
    fun getAllQuestions(): LiveData<List<QuestionEntity>>

    @Delete
    suspend fun delete(question: QuestionEntity)

    @Query("SELECT * FROM questions WHERE id = :questionId")
    suspend fun getQuestionById(questionId: Int): QuestionEntity?

    @Query("UPDATE questions SET question = :newQuestion, answer = :newAnswer WHERE id = :questionId")
    suspend fun updateQuestion(questionId: Int, newQuestion: String, newAnswer: String)
}