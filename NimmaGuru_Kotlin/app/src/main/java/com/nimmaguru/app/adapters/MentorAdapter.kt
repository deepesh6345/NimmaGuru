package com.nimmaguru.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.android.material.chip.Chip
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.ItemMentorBinding
import com.nimmaguru.app.models.User

class MentorAdapter(private val onItemClick: (User) -> Unit) :
    ListAdapter<User, MentorAdapter.MentorViewHolder>(MentorDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MentorViewHolder {
        val binding = ItemMentorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MentorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MentorViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MentorViewHolder(private val binding: ItemMentorBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(mentor: User) {
            binding.apply {
                tvName.text = mentor.fullName
                tvSpecialty.text = mentor.skills.firstOrNull() ?: "Guru"
                tvVillage.text = mentor.village
                tvSkills.text = mentor.skills.joinToString(", ")
                tvRating.text = "${mentor.rating} ★"

                // Setup Language Chips
                cgLanguages.removeAllViews()
                mentor.languages.forEach { lang ->
                    val chip = Chip(cgLanguages.context).apply {
                        text = lang
                        chipMinHeight = 24f
                        setChipBackgroundColorResource(R.color.soft_blue)
                        setTextColor(context.getColor(R.color.primary))
                        setTextAppearance(R.style.ChipTextAppearance)
                        chipStrokeWidth = 0f
                        isClickable = false
                        isCheckable = false
                    }
                    cgLanguages.addView(chip)
                }
                
                if (!mentor.profileImageUrl.isNullOrEmpty()) {
                    Glide.with(ivProfile.context)
                        .load(mentor.profileImageUrl)
                        .placeholder(R.drawable.ic_profile_placeholder)
                        .error(R.drawable.ic_profile_placeholder)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .into(ivProfile)
                } else {
                    ivProfile.setImageResource(R.drawable.ic_profile_placeholder)
                }

                root.setOnClickListener {
                    onItemClick(mentor)
                }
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
