package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.nimmaguru.app.R
import com.nimmaguru.app.adapters.ChatAdapter
import com.nimmaguru.app.databinding.FragmentChatBinding
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.User
import com.nimmaguru.app.utils.PreferenceManager
import com.nimmaguru.app.viewmodels.ChatViewModel

class ChatFragment : Fragment() {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ChatViewModel
    private lateinit var adapter: ChatAdapter
    private var otherUser: User? = null

    companion object {
        private const val ARG_MENTOR = "mentor"
        fun newInstance(mentor: User) = ChatFragment().apply {
            arguments = Bundle().apply {
                putSerializable(ARG_MENTOR, mentor)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        otherUser = arguments?.getSerializable(ARG_MENTOR) as? User
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(ChatViewModel::class.java)

        setupUI()
        setupRecyclerView()
        observeViewModel()

        val preferenceManager = PreferenceManager(requireContext())
        val currentUserId = preferenceManager.getUser()?.uid ?: ""
        val otherUserId = otherUser?.uid ?: ""
        viewModel.startChatListener(currentUserId, otherUserId)
    }

    private fun setupUI() {
        otherUser?.let {
            binding.tvUserName.text = it.fullName
            Glide.with(this)
                .load(it.profileImageUrl)
                .placeholder(R.drawable.ic_profile_placeholder)
                .into(binding.ivUserPhoto)
        }

        binding.btnSend.setOnClickListener {
            val messageText = binding.etMessage.text.toString()
            val preferenceManager = PreferenceManager(requireContext())
            val currentUserId = preferenceManager.getUser()?.uid ?: ""
            val otherUserId = otherUser?.uid ?: ""
            
            viewModel.sendMessage(messageText, currentUserId, otherUserId)
            binding.etMessage.setText("")
        }
    }

    private fun setupRecyclerView() {
        val preferenceManager = PreferenceManager(requireContext())
        val currentUserId = preferenceManager.getUser()?.uid ?: ""
        adapter = ChatAdapter(currentUserId)
        binding.rvMessages.apply {
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }
            adapter = this@ChatFragment.adapter
            setHasFixedSize(true)
        }
    }

    private fun observeViewModel() {
        viewModel.messages.observe(viewLifecycleOwner) { messages ->
            adapter.submitList(messages) {
                if (messages.isNotEmpty()) {
                    binding.rvMessages.post {
                        binding.rvMessages.smoothScrollToPosition(messages.size - 1)
                    }
                }
            }
        }

        viewModel.onlineStatus.observe(viewLifecycleOwner) { isOnline ->
            binding.tvOnlineStatus.text = if (isOnline) "Online" else "Offline"
            binding.tvOnlineStatus.setTextColor(
                if (isOnline) ContextCompat.getColor(requireContext(), R.color.primary) 
                else ContextCompat.getColor(requireContext(), R.color.gray)
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
