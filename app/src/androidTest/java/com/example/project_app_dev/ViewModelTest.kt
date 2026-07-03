package com.example.project_app_dev

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class ViewModelTest {
    data class QuestionEntity(
        val question: String,
        val answer: String
    )

    class FakeQuestionRepository{
        private val questions = mutableListOf<QuestionEntity>()
        private val observableQuestions = MutableLiveData<List<QuestionEntity>>(questions)

        suspend fun insert(question: QuestionEntity) {
            questions.add(question)
            observableQuestions.postValue(questions)
        }

        suspend fun delete(question: QuestionEntity) {
            questions.remove(question)
            observableQuestions.postValue(questions)
        }

        fun getAllQuestions(): LiveData<List<QuestionEntity>> {
            return observableQuestions
        }
    }

    class QuestionsViewModel(private val repository: FakeQuestionRepository) {
        val questionsList: LiveData<List<QuestionEntity>> = repository.getAllQuestions()

        fun addQuestion(question: String, answer: String) {
            runBlocking {
                repository.insert(QuestionEntity(question, answer))
            }
        }

        fun deleteQuestion(question: QuestionEntity) {
            runBlocking {
                repository.delete(question)
            }
        }
    }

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

    @Test
    fun InsertQuestion() {
        val fakeRepository = FakeQuestionRepository()
        val viewModel = QuestionsViewModel(fakeRepository)

        viewModel.addQuestion("FakeQ1", "FakeA1")

        val list = viewModel.questionsList.getOrAwaitValue()
        assertEquals(1, list.size)
        assertEquals("FakeQ1", list[0].question)
        assertEquals("FakeA1", list[0].answer)
    }

    @Test
    fun DeleteQuestion() {
        val fakeRepository = FakeQuestionRepository()
        val viewModel = QuestionsViewModel(fakeRepository)

        val question = QuestionEntity(question = "FakeQ2", answer = "FakeA2")
        runBlocking {
            fakeRepository.insert(question)
        }

        val initialList = viewModel.questionsList.getOrAwaitValue()
        assertEquals(1, initialList.size)

        viewModel.deleteQuestion(initialList[0])

        val updatedList = viewModel.questionsList.getOrAwaitValue()
        assertEquals(0, updatedList.size)
    }
}
