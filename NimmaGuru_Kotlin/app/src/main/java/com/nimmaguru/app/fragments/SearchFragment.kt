package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.nimmaguru.app.adapters.MentorAdapter
import com.nimmaguru.app.databinding.FragmentSearchBinding
import com.nimmaguru.app.models.User
import com.nimmaguru.app.viewmodels.MentorViewModel

class SearchFragment : Fragment() {
    companion object {
        private const val ARG_QUERY = "arg_query"

        fun newInstance(query: String? = null): SearchFragment {
            val fragment = SearchFragment()
            val args = Bundle()
            args.putString(ARG_QUERY, query)
            fragment.arguments = args
            return fragment
        }
    }

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MentorViewModel
    private lateinit var adapter: MentorAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(MentorViewModel::class.java)

        setupRecyclerView()
        setupSearch()
        setupFilters()
        observeViewModel()

        // Handle initial query if passed
        arguments?.getString(ARG_QUERY)?.let { query ->
            binding.etSearch.setText(query)
            viewModel.searchMentors(query)
        }
    }

    private fun setupRecyclerView() {
        adapter = MentorAdapter { mentor ->
            val detailFragment = MentorDetailsFragment.newInstance(mentor)
            parentFragmentManager.beginTransaction()
                .replace(com.nimmaguru.app.R.id.nav_host_fragment, detailFragment)
                .addToBackStack(null)
                .commit()
        }
        binding.rvSearchResults.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@SearchFragment.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { text ->
            val query = text.toString()
            viewModel.searchMentors(query)
            
            if (query.isNotEmpty()) {
                binding.layoutSuggestions.visibility = View.GONE
            } else {
                binding.layoutSuggestions.visibility = View.VISIBLE
            }
        }
    }

    private fun setupFilters() {
        binding.cgFilters.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                com.nimmaguru.app.R.id.chipAll -> viewModel.loadMentors()
                com.nimmaguru.app.R.id.chipMath -> viewModel.searchMentors("Mathematics")
                com.nimmaguru.app.R.id.chipScience -> viewModel.searchMentors("Science")
                com.nimmaguru.app.R.id.chipComputer -> viewModel.searchMentors("Computer")
                com.nimmaguru.app.R.id.chipEnglish -> viewModel.searchMentors("English")
            }
        }

        // Village suggestions
        for (i in 0 until binding.cgVillageSuggestions.childCount) {
            val chip = binding.cgVillageSuggestions.getChildAt(i) as? com.google.android.material.chip.Chip
            chip?.setOnClickListener {
                binding.etSearch.setText(chip.text)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.mentors.observe(viewLifecycleOwner) { mentors ->
            updateUI(mentors)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.pbSearch.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun updateUI(mentors: List<User>) {
        adapter.submitList(mentors)
        
        // Show/Hide Empty State
        if (mentors.isEmpty()) {
            binding.layoutEmpty.visibility = View.VISIBLE
            binding.rvSearchResults.visibility = View.GONE
            binding.tvResultsCount.text = "0 results found"
        } else {
            binding.layoutEmpty.visibility = View.GONE
            binding.rvSearchResults.visibility = View.VISIBLE
            binding.tvResultsCount.text = "${mentors.size} Gurus found"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
