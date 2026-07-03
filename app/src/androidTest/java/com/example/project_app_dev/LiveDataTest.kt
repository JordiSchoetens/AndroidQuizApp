// kotlin
package com.example.project_app_dev

import android.app.Application
import android.util.Log
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.resetMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class QuestionsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private fun <T> LiveData<T>.getOrAwaitValue(
        time: Long = 2,
        timeUnit: TimeUnit = TimeUnit.SECONDS
    ): T {
        var data: T? = null
        val latch = CountDownLatch(1)
        val observer = object : Observer<T> {
            override fun onChanged(t: T) {
                data = t
                latch.countDown()
                this@getOrAwaitValue.removeObserver(this)
            }
        }

        this.observeForever(observer)
        try {
            if (!latch.await(time, timeUnit)) {
                throw RuntimeException("LiveData value was never set.")
            }
        } finally {
            this.removeObserver(observer)
        }
        @Suppress("UNCHECKED_CAST")
        return data as T
    }


    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun AddQuestion() {
        val vm = QuestionsViewModel(ApplicationProvider.getApplicationContext())

        vm.addQuestion("Q1", "A1")

        val list = vm.questionsList.getOrAwaitValue()

        Log.d("QuestionsViewModelTest", "List after adding question: $list") // Debugging log

        assertEquals(1, list.size)
        assertEquals("Q1", list[0].question)
        assertEquals("A1", list[0].answer)
    }
}
