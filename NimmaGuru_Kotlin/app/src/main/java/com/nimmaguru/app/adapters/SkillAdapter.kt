package com.nimmaguru.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nimmaguru.app.databinding.ItemSkillBinding

class SkillAdapter(
    private var skills: MutableList<String>,
    private val onRemoveClick: (Int) -> Unit
) : RecyclerView.Adapter<SkillAdapter.SkillViewHolder>() {

    inner class SkillViewHolder(private val binding: ItemSkillBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(skill: String, position: Int) {
            binding.tvSkillName.text = skill
            binding.ivRemove.setOnClickListener { onRemoveClick(position) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SkillViewHolder {
        val binding = ItemSkillBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SkillViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SkillViewHolder, position: Int) {
        holder.bind(skills[position], position)
    }

    override fun getItemCount(): Int = skills.size

    fun updateData(newSkills: List<String>) {
        skills.clear()
        skills.addAll(newSkills)
        notifyDataSetChanged()
    }
}
