package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.nimmaguru.app.adapters.StudentRequestAdapter
import com.nimmaguru.app.databinding.FragmentStudentRequestsBinding
import com.nimmaguru.app.models.StudentRequest
import com.nimmaguru.app.utils.toast

class StudentRequestsFragment : Fragment() {
    private var _binding: FragmentStudentRequestsBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: StudentRequestAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStudentRequestsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        loadRequests()
    }

    private fun setupRecyclerView() {
        adapter = StudentRequestAdapter(
            onAccept = { request ->
                toast("Accepted request from ${request.studentName}")
                // In a real app, update DB. For demo, just remove from list.
                val currentList = adapter.currentList.toMutableList()
                currentList.remove(request)
                adapter.submitList(currentList)
            },
            onDecline = { request ->
                toast("Declined request from ${request.studentName}")
                val currentList = adapter.currentList.toMutableList()
                currentList.remove(request)
                adapter.submitList(currentList)
            }
        )
        binding.rvStudentRequests.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStudentRequests.adapter = adapter
    }

    private fun loadRequests() {
        // Mock data for demo
        val mockRequests = listOf(
            StudentRequest("r1", "s1", "Rahul M.", "Halligudi", "Wants to join Algebra Basics", System.currentTimeMillis()),
            StudentRequest("r2", "s2", "Sneha K.", "Sirsi", "Requesting mentorship for English speaking", System.currentTimeMillis()),
            StudentRequest("r3", "s3", "Kiran P.", "Dharwad", "Interested in your Organic Farming class", System.currentTimeMillis()),
            StudentRequest("r4", "s4", "Priyanka S.", "Mysuru", "Needs help with Physics numericals", System.currentTimeMillis())
        )
        
        adapter.submitList(mockRequests)
        binding.tvNoRequests.visibility = if (mockRequests.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
