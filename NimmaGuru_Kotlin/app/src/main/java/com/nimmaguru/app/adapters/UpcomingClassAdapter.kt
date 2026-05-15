package com.nimmaguru.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nimmaguru.app.databinding.ItemUpcomingClassBinding
import com.nimmaguru.app.models.UpcomingClass
import com.nimmaguru.app.utils.toast

class UpcomingClassAdapter(private val onItemClick: ((UpcomingClass) -> Unit)? = null) : ListAdapter<UpcomingClass, UpcomingClassAdapter.ClassViewHolder>(ClassDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassViewHolder {
        val binding = ItemUpcomingClassBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ClassViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ClassViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ClassViewHolder(private val binding: ItemUpcomingClassBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(upcomingClass: UpcomingClass) {
            binding.apply {
                tvSubject.text = upcomingClass.subject
                tvMentorName.text = "by ${upcomingClass.mentorName}"
                tvDateTime.text = "${upcomingClass.date} | ${upcomingClass.time}"
                tvLocation.text = upcomingClass.location
                tvSeats.text = "${upcomingClass.maxStudents - upcomingClass.enrolledStudentIds.size} Seats Left"

                btnSetReminder.setOnClickListener {
                    it.context.toast("Opening Class Details...")
                    onItemClick?.invoke(upcomingClass)
                }
                
                root.setOnClickListener {
                    onItemClick?.invoke(upcomingClass)
                }
            }
        }
    }

    class ClassDiffCallback : DiffUtil.ItemCallback<UpcomingClass>() {
        override fun areItemsTheSame(oldItem: UpcomingClass, newItem: UpcomingClass): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: UpcomingClass, newItem: UpcomingClass): Boolean {
            return oldItem == newItem
        }
    }
}
