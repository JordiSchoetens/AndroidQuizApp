package com.example.project_app_dev

import android.app.Application
import android.app.NotificationManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val questionDao = AppDatabase.getDatabase(application, viewModelScope).questionDatabaseDao
    val questionsList = questionDao.getAllQuestions()
    var currentQuestion: String? = null
    var currentAnswer: String? = null

    init {
        nextQuestion()

        val notificationManager = ContextCompat.getSystemService(application, NotificationManager::class.java)
                as NotificationManager
        notificationManager.sendNotification(application.getString(R.string.quiz), application)

    }

    fun nextQuestion() {
        val list = questionsList.value
        if (!list.isNullOrEmpty()) {
            val randomQuestion = list.random()
            currentQuestion = randomQuestion.question
            currentAnswer = randomQuestion.answer
        } else {
            currentQuestion = null
            currentAnswer = null
        }

    }

    fun checkAnswer(userAnswer: String): Boolean {
        return userAnswer.lowercase() == currentAnswer?.lowercase()
    }
}

