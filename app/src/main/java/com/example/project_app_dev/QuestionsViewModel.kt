package com.example.project_app_dev

import android.animation.ObjectAnimator
import android.app.Application
import android.view.View
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class QuestionsViewModel(application: Application) : AndroidViewModel(application) {

    private val questionDao = AppDatabase.getDatabase(application, viewModelScope).questionDatabaseDao
    val questionsList = questionDao.getAllQuestions()

    fun addQuestion(question: String, answer: String) {
        viewModelScope.launch {
            questionDao.insert(QuestionEntity(question = question, answer = answer))
        }
    }

    fun deleteQuestion(question: QuestionEntity) {
        viewModelScope.launch {
            questionDao.delete(question)
        }
    }

}