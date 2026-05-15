package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.nimmaguru.app.databinding.FragmentEarningsBinding

class EarningsFragment : Fragment() {
    private var _binding: FragmentEarningsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEarningsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // In a real app, we would fetch data from a ViewModel
        setupDummyData()
    }

    private fun setupDummyData() {
        binding.tvTotalEarnings.text = "₹12,500"
        binding.tvClassesCount.text = "24"
        binding.tvStudentsCount.text = "120"
        binding.pbImpact.progress = 85
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
