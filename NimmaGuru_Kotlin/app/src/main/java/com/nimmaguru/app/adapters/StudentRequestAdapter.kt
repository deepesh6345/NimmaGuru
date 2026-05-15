package com.nimmaguru.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nimmaguru.app.databinding.ItemStudentRequestBinding
import com.nimmaguru.app.models.StudentRequest

class StudentRequestAdapter(
    private val onAccept: (StudentRequest) -> Unit,
    private val onDecline: (StudentRequest) -> Unit
) : ListAdapter<StudentRequest, StudentRequestAdapter.RequestViewHolder>(RequestDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val binding = ItemStudentRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RequestViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RequestViewHolder(private val binding: ItemStudentRequestBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(request: StudentRequest) {
            binding.apply {
                tvStudentName.text = request.studentName
                tvRequestMessage.text = request.message
                tvStudentLocation.text = "Location: ${request.studentLocation}"

                btnAccept.setOnClickListener { onAccept(request) }
                btnDecline.setOnClickListener { onDecline(request) }
            }
        }
    }

    class RequestDiffCallback : DiffUtil.ItemCallback<StudentRequest>() {
        override fun areItemsTheSame(oldItem: StudentRequest, newItem: StudentRequest): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: StudentRequest, newItem: StudentRequest): Boolean {
            return oldItem == newItem
        }
    }
}
