package com.example.project_app_dev

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizViewModelTest {

    @Test
    fun CheckCorrect() {
        val vm = QuizViewModel(ApplicationProvider.getApplicationContext())
        vm.currentAnswer = "Blue"
        assertTrue(vm.checkAnswer("bLUe"))
    }

    @Test
    fun CheckWrong() {
        val vm = QuizViewModel(ApplicationProvider.getApplicationContext())
        vm.currentAnswer = "Blue"
        assertFalse(vm.checkAnswer("green"))
    }
}
