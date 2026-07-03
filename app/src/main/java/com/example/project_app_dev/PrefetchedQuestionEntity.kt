package com.example.project_app_dev

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prefetched_questions")
data class PrefetchedQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val question: String,
    val answer: String
)
