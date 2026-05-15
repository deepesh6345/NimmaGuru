package com.nimmaguru.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.ItemAppreciationBinding
import com.nimmaguru.app.models.Appreciation

class AppreciationAdapter : ListAdapter<Appreciation, AppreciationAdapter.AppreciationViewHolder>(AppreciationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppreciationViewHolder {
        val binding = ItemAppreciationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AppreciationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AppreciationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AppreciationViewHolder(private val binding: ItemAppreciationBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(appreciation: Appreciation) {
            binding.apply {
                tvStudentName.text = appreciation.studentName
                tvMentorName.text = "to ${appreciation.mentorName}"
                tvMessage.text = "\"${appreciation.message}\""
                ratingBar.rating = appreciation.rating
                
                Glide.with(ivMentorPhoto.context)
                    .load(appreciation.mentorPhotoUrl)
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(ivMentorPhoto)
            }
        }
    }

    class AppreciationDiffCallback : DiffUtil.ItemCallback<Appreciation>() {
        override fun areItemsTheSame(oldItem: Appreciation, newItem: Appreciation): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Appreciation, newItem: Appreciation): Boolean {
            return oldItem == newItem
        }
    }
}
