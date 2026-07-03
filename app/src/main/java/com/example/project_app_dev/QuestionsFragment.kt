package com.example.project_app_dev

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.Callback
import retrofit2.Response
import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.core.text.HtmlCompat

private const val BASE_URL = "https://opentdb.com/"

//https://stackoverflow.com/questions/59920487/opentdb-weird-characters

class QuestionsFragment : Fragment() {

    interface OpentdbApiService {
        @GET("api.php?amount=50&difficulty=easy")
        fun getProperties() : Call<ApiResponse>
    }

    object OpentdbApi {

        private val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        private val retrofit = Retrofit.Builder()
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .baseUrl(BASE_URL)
            .build()
        val retrofitService: QuestionsFragment.OpentdbApiService by lazy {
            retrofit.create(QuestionsFragment.OpentdbApiService::class.java)
        }
    }

    private val _response = MutableLiveData<String>()
    private val viewModel: QuestionsViewModel by viewModels()
    lateinit var recyclerView: RecyclerView
    lateinit var btnAddQuestion: Button
    lateinit var btnRandomQuestion: Button
    lateinit var startQuizFab : Button
    lateinit var rootView: View

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        rootView = inflater.inflate(R.layout.fragment_questions, container, false)

        recyclerView = rootView.findViewById(R.id.recyclerView_questions)
        btnAddQuestion = rootView.findViewById(R.id.Submit_Question)
        btnRandomQuestion = rootView.findViewById(R.id.Random_Question)
        startQuizFab = rootView.findViewById(R.id.start_quiz_FAB)


        recyclerView.layoutManager = LinearLayoutManager(requireContext())


        viewModel.questionsList.observe(viewLifecycleOwner, Observer { list ->
            recyclerView.adapter = QuestionsAdapter(
                list,
                onEdit = { question ->
                    val action = QuestionsFragmentDirections.actionQuestionsFragmentToEditQuestionFragment(question.id)
                    findNavController().navigate(action)
                },
                onDelete = { question ->
                    viewModel.deleteQuestion(question)
                }
            )
        })

        btnRandomQuestion.setOnClickListener {
            val db = AppDatabase.getDatabase(requireContext(), viewLifecycleOwner.lifecycleScope)
            lifecycleScope.launch {
                val prefetchedList = db.prefetchedQuestionDatabaseDao.getAllPrefetchedQuestionsList()
                if (prefetchedList.isNotEmpty()) {
                    Log.d("Prefetched", "Using prefetched question")
                    val firstPrefetched = prefetchedList.first()
                    viewModel.addQuestion(firstPrefetched.question, firstPrefetched.answer)
                    db.prefetchedQuestionDatabaseDao.delete(firstPrefetched)
                } else {
                    OpentdbApi.retrofitService.getProperties().enqueue(object : Callback<ApiResponse> {
                        override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                            Log.d("Failure", t.message.toString())
                            if (t.message == "Unable to resolve host \"opentdb.com\": No address associated with hostname") {
                                Toast.makeText(requireContext(), "No internet connection", Toast.LENGTH_SHORT).show()
                                return
                            }
                            Toast.makeText(requireContext(), "An error occurred", Toast.LENGTH_SHORT).show()
                        }
                        override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                            Log.d("Success", "API call successful")
                            val results = response.body()?.results
                            val questionRaw = results?.getOrNull(0)?.question
                            val answerRaw = results?.getOrNull(0)?.correctAnswer
                            if (questionRaw == null || answerRaw == null) {
                                Toast.makeText(requireContext(), "An error occurred", Toast.LENGTH_SHORT).show()
                                return
                            }
                            val question = HtmlCompat.fromHtml(questionRaw, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
                            val answer = HtmlCompat.fromHtml(answerRaw, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
                            viewModel.addQuestion(question, answer)

                            val remaining = results.drop(1).map {
                                PrefetchedQuestionEntity(question = HtmlCompat.fromHtml(it.question, HtmlCompat.FROM_HTML_MODE_LEGACY).toString(),
                                    answer = HtmlCompat.fromHtml(it.correctAnswer, HtmlCompat.FROM_HTML_MODE_LEGACY).toString())
                            }
                            if (remaining.isNotEmpty()) {
                                lifecycleScope.launch {
                                    db.prefetchedQuestionDatabaseDao.insertAll(remaining)
                                }
                            }
                        }
                    })
                }
            }
        }

        btnAddQuestion.setOnClickListener {
            val inputQuestion = rootView.findViewById<EditText>(R.id.ET_Question).text.toString()
            val inputAnswer = rootView.findViewById<EditText>(R.id.ET_Answer).text.toString()

            if (inputQuestion.isBlank() || inputAnswer.isBlank()) {
                Toast.makeText(requireContext(), "Both fields must be filled", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.addQuestion(inputQuestion, inputAnswer)
            rootView.findViewById<EditText>(R.id.ET_Question).text.clear()
            rootView.findViewById<EditText>(R.id.ET_Answer).text.clear()
        }

        startQuizFab.setOnClickListener {
            val action = QuestionsFragmentDirections.actionQuestionsFragmentToQuizFragment()
            val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 8f)
            val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 16f)
            val animator = ObjectAnimator.ofPropertyValuesHolder(startQuizFab, scaleX, scaleY)
            animator.duration = 1750

            val centererX = ObjectAnimator.ofFloat(startQuizFab, View.TRANSLATION_X, 0f, -370f)
            val centererY = ObjectAnimator.ofFloat(startQuizFab, View.TRANSLATION_Y, 0f, -850f)

            startQuizFab.postDelayed({
                startQuizFab.text = ""
                animator.start()
            }, 250)

            centererX.duration = 1500
            centererY.duration = 1500
            centererY.start()
            centererX.start()


            startQuizFab.postDelayed({
                findNavController().navigate(action)
            }, 2100)

        }

        return rootView
    }
}