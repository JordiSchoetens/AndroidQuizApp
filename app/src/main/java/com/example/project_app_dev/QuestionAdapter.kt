package com.example.project_app_dev
import android.animation.ObjectAnimator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


class QuestionsAdapter(
    private val questions: List<QuestionEntity>,
    private val onEdit: (QuestionEntity) -> Unit,
    private val onDelete: (QuestionEntity) -> Unit
) : RecyclerView.Adapter<QuestionsAdapter.QuestionViewHolder>() {

    class QuestionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val questionText: TextView = itemView.findViewById(R.id.tv_question)
        val answerText: TextView = itemView.findViewById(R.id.tv_answer)
        val editButton: Button = itemView.findViewById(R.id.btn_edit)
        val deleteButton: Button = itemView.findViewById(R.id.btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.question_item, parent, false)
        return QuestionViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuestionViewHolder, position: Int) {
        val question = questions[position]
        holder.questionText.text = question.question
        holder.answerText.text = question.answer
        holder.editButton.setOnClickListener { onEdit(question) }
        holder.deleteButton.setOnClickListener { 
            val animator = ObjectAnimator.ofFloat(holder.itemView, View.ALPHA, 0f)
            animator.duration = 500
            animator.start()
            
            //delay delete until after animation
            holder.itemView.postDelayed({
                onDelete(question)
            }, 500)
        }
    }

    override fun getItemCount() = questions.size
}