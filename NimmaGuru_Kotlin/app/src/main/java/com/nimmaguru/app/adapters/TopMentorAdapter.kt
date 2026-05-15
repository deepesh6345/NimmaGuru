package com.nimmaguru.app.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.ItemTopMentorBinding
import com.nimmaguru.app.models.User

class TopMentorAdapter(private val onItemClick: (User) -> Unit) :
    ListAdapter<User, TopMentorAdapter.TopMentorViewHolder>(MentorDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopMentorViewHolder {
        val binding = ItemTopMentorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TopMentorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TopMentorViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class TopMentorViewHolder(private val binding: ItemTopMentorBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(mentor: User, position: Int) {
            binding.apply {
                tvRankBadge.text = (position + 1).toString()
                tvMentorName.text = mentor.fullName
                tvSpecialty.text = mentor.skills.firstOrNull() ?: "Guru"
                tvRating.text = mentor.rating.toString()
                tvAppreciation.text = "${mentor.reviewsCount} Thanks"
                
                if (!mentor.profileImageUrl.isNullOrEmpty()) {
                    Glide.with(ivMentorPhoto.context)
                        .load(mentor.profileImageUrl)
                        .placeholder(R.drawable.ic_profile_placeholder)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .into(ivMentorPhoto)
                } else {
                    ivMentorPhoto.setImageResource(R.drawable.ic_profile_placeholder)
                }

                val badgeColor = when (position) {
                    0 -> 0xFFFFD700.toInt() // Gold
                    1 -> 0xFFC0C0C0.toInt() // Silver
                    2 -> 0xFFCD7F32.toInt() // Bronze
                    else -> 0xFF1A73E8.toInt() // Blue
                }
                tvRankBadge.backgroundTintList = ColorStateList.valueOf(badgeColor)

                root.setOnClickListener { onItemClick(mentor) }
            }
        }
    }

    class MentorDiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem.uid == newItem.uid
        }

        override fun areContentsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem == newItem
        }
    }
}
