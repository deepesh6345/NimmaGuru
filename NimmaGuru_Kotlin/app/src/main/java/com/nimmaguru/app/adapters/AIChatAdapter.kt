package com.nimmaguru.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nimmaguru.app.databinding.ItemChatMessageReceivedBinding
import com.nimmaguru.app.databinding.ItemChatMessageSentBinding
import com.nimmaguru.app.models.AIChatMessage
import java.text.SimpleDateFormat
import java.util.*

class AIChatAdapter : ListAdapter<AIChatMessage, RecyclerView.ViewHolder>(AIChatMessageDiffCallback()) {

    companion object {
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_AI = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position).isUser) VIEW_TYPE_USER else VIEW_TYPE_AI
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_USER) {
            val binding = ItemChatMessageSentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            UserViewHolder(binding)
        } else {
            val binding = ItemChatMessageReceivedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            AIViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = getItem(position)
        if (holder is UserViewHolder) holder.bind(message)
        else if (holder is AIViewHolder) holder.bind(message)
    }

    inner class UserViewHolder(private val binding: ItemChatMessageSentBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: AIChatMessage) {
            binding.tvMessage.text = message.content
            binding.tvTimestamp.text = formatTimestamp(message.timestamp)
        }
    }

    inner class AIViewHolder(private val binding: ItemChatMessageReceivedBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: AIChatMessage) {
            binding.tvMessage.text = message.content
            binding.tvTimestamp.text = formatTimestamp(message.timestamp)
        }
    }

    private fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    class AIChatMessageDiffCallback : DiffUtil.ItemCallback<AIChatMessage>() {
        override fun areItemsTheSame(oldItem: AIChatMessage, newItem: AIChatMessage): Boolean {
            return oldItem.timestamp == newItem.timestamp && oldItem.isUser == newItem.isUser
        }

        override fun areContentsTheSame(oldItem: AIChatMessage, newItem: AIChatMessage): Boolean {
            return oldItem == newItem
        }
    }
}
