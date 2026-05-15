package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.nimmaguru.app.adapters.AIChatAdapter
import com.nimmaguru.app.databinding.FragmentAiAssistantBinding
import com.nimmaguru.app.models.AIChatMessage
import com.nimmaguru.app.viewmodels.AIViewModel

class AIAssistantFragment : Fragment() {

    private var _binding: FragmentAiAssistantBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AIViewModel
    private lateinit var adapter: AIChatAdapter
    private var currentMode = "Study Help"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAiAssistantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(AIViewModel::class.java)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private val currentMessages = mutableListOf<AIChatMessage>()

    private fun setupRecyclerView() {
        adapter = AIChatAdapter()
        binding.rvAIChat.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@AIAssistantFragment.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupListeners() {
        binding.cgModes.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            currentMode = chip?.text.toString()
        }

        binding.btnAISend.setOnClickListener {
            val userText = binding.etAIMessage.text.toString().trim()
            if (userText.isNotEmpty()) {
                val userMessage = AIChatMessage(userText, true)
                currentMessages.add(userMessage)
                adapter.submitList(currentMessages.toList()) {
                    binding.rvAIChat.smoothScrollToPosition(adapter.itemCount - 1)
                }
                
                viewModel.getAIResponse(userText, currentMode)
                binding.etAIMessage.setText("")
            }
        }
    }

    private fun observeViewModel() {
        viewModel.aiResponse.observe(viewLifecycleOwner) { aiMessage ->
            currentMessages.add(aiMessage)
            adapter.submitList(currentMessages.toList()) {
                binding.rvAIChat.smoothScrollToPosition(adapter.itemCount - 1)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.pbLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnAISend.isEnabled = !isLoading
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
