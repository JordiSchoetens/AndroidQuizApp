package com.example.project_app_dev

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class EditQuestionFragment : Fragment() {

    private val questionDao by lazy { AppDatabase.getDatabase(requireContext(), lifecycleScope).questionDatabaseDao }
    private var questionId: Int = 0
    private var question: QuestionEntity? = null
    private lateinit var rootView: View

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        rootView = inflater.inflate(R.layout.fragment_edit_question, container, false)

        questionId = arguments?.getInt("questionId") ?: 0

        // https://developer.android.com/topic/libraries/architecture/coroutines
        // suspend function can only be called on a coroutine or another suspend function, this launches a coroutine
        viewLifecycleOwner.lifecycleScope.launch {
            question = questionDao.getQuestionById(questionId)
            question?.let {
                rootView.findViewById<EditText>(R.id.ET_Question).setText(it.question)
                rootView.findViewById<EditText>(R.id.ET_Answer).setText(it.answer)
            }
        }

        rootView.findViewById<Button>(R.id.Edit_Question).setOnClickListener {
            val newQuestion = rootView.findViewById<EditText>(R.id.ET_Question).text.toString()
            val newAnswer = rootView.findViewById<EditText>(R.id.ET_Answer).text.toString()

            if (newQuestion.isBlank() || newAnswer.isBlank()) {
                Toast.makeText(requireContext(), "Both fields must be filled", Toast.LENGTH_SHORT).show()
                return@setOnClickListener   // used to exit only the onclick listener
            }

            lifecycleScope.launch {
                questionDao.updateQuestion(questionId, newQuestion, newAnswer)
                Toast.makeText(requireContext(), "Question updated successfully", Toast.LENGTH_SHORT).show()
                // Navigate back to the previous fragment
                requireActivity().onBackPressed()
            }
        }

        return rootView
    }
}