package com.example.project_app_dev

import androidx.room.Entity
import androidx.room.PrimaryKey

//same as migration file
@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val question: String,
    val answer: String
)