package com.example.project_app_dev

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PrefetchedQuestionDatabaseDao {

    @Query("SELECT * FROM prefetched_questions")
    fun getAllPrefetchedQuestions(): LiveData<List<PrefetchedQuestionEntity>>

    @Query("SELECT * FROM prefetched_questions")
    suspend fun getAllPrefetchedQuestionsList(): List<PrefetchedQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<PrefetchedQuestionEntity>)

    @Delete
    suspend fun delete(question: PrefetchedQuestionEntity)
}