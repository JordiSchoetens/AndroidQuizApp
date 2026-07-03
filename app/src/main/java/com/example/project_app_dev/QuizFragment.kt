package com.example.project_app_dev

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.os.Build
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import kotlin.collections.get

class QuizFragment : Fragment() {

    private lateinit var  viewModel: QuizViewModel
    private lateinit var rootView: View
    private val tv : TextView
        get() = rootView.findViewById(R.id.tv_question)



    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this).get(QuizViewModel::class.java)
        rootView = inflater.inflate(R.layout.fragment_quiz, container, false)

        // Observe questionsList to update the UI when data is available
        viewModel.questionsList.observe(viewLifecycleOwner) { list ->
            if (!list.isNullOrEmpty()) {
                viewModel.nextQuestion()
                tv.text = viewModel.currentQuestion
            }
        }

        rootView.findViewById<Button>(R.id.btn_next).setOnClickListener {
            viewModel.nextQuestion()
            tv.text = viewModel.currentQuestion
            rootView.findViewById<TextView>(R.id.et_answer).text = ""
            rootView.findViewById<Button>(R.id.btn_check).isEnabled = true
        }

        rootView.findViewById<Button>(R.id.btn_check).setOnClickListener {
            val userAnswer = rootView.findViewById<TextView>(R.id.et_answer).text.toString()
            if (viewModel.checkAnswer(userAnswer)) {
                tv.text = "Correct!"
            } else {
                tv.text = "Incorrect! The correct answer is: ${viewModel.currentAnswer}"
            }
            rootView.findViewById<Button>(R.id.btn_check).isEnabled = false
        }

        rootView.findViewById<Button>(R.id.end_quiz).setOnClickListener {
            val action = QuizFragmentDirections.actionQuizFragmentToHomeFragment()
            findNavController().navigate(action)
        }

        return rootView
    }

    override fun onDestroyView() {
        super.onDestroyView()
        val notificationManager = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(0)
    }

}