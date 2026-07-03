package com.example.project_app_dev

import com.squareup.moshi.Json

data class Question(
    val type: String,
    val difficulty: String,
    val category: String,
    val question: String,
    @Json(name="correct_answer") val correctAnswer: String,
    @Json(name="incorrect_answers") val incorrectAnswers: List<String>,
)
