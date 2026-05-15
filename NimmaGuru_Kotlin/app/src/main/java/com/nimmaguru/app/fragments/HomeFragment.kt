package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.nimmaguru.app.R
import com.nimmaguru.app.adapters.CategoryAdapter
import com.nimmaguru.app.adapters.MentorAdapter
import com.nimmaguru.app.adapters.UpcomingClassAdapter
import com.nimmaguru.app.databinding.FragmentHomeBinding
import com.nimmaguru.app.models.Category
import com.nimmaguru.app.utils.PreferenceManager
import com.nimmaguru.app.viewmodels.HomeViewModel

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var mentorAdapter: MentorAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var upcomingClassAdapter: UpcomingClassAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        homeViewModel = ViewModelProvider(this).get(HomeViewModel::class.java)

        val preferenceManager = PreferenceManager(requireContext())
        homeViewModel.setUserData(preferenceManager.getUser())

        setupCategories()
        setupUpcomingClasses()
        setupMentorRecyclerView()
        observeViewModel()

        binding.ivProfile.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, ProfileFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupCategories() {
        val categories = listOf(
            Category("1", "Mathematics", android.R.drawable.ic_menu_edit),
            Category("2", "Science", android.R.drawable.ic_menu_compass),
            Category("3", "English", android.R.drawable.ic_menu_sort_alphabetically),
            Category("4", "Computer", android.R.drawable.ic_menu_view),
            Category("5", "Agriculture", android.R.drawable.ic_menu_day),
            Category("6", "Vocational", android.R.drawable.ic_menu_manage),
            Category("7", "Yoga & Health", android.R.drawable.ic_menu_today),
            Category("8", "Arts & Music", android.R.drawable.ic_menu_gallery)
        )
        
        categoryAdapter = CategoryAdapter { category ->
            // Open search with category pre-filled
            val searchFragment = SearchFragment.newInstance(category.name)
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, searchFragment)
                .addToBackStack(null)
                .commit()
        }
        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter
        }
        categoryAdapter.submitList(categories)
    }

    private fun setupUpcomingClasses() {
        upcomingClassAdapter = UpcomingClassAdapter { item ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, ClassDetailsFragment.newInstance(item))
                .addToBackStack(null)
                .commit()
        }
        binding.rvUpcomingClasses.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = upcomingClassAdapter
        }
    }

    private fun setupMentorRecyclerView() {
        mentorAdapter = MentorAdapter { mentor ->
            val detailFragment = MentorDetailsFragment.newInstance(mentor)
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, detailFragment)
                .addToBackStack(null)
                .commit()
        }
        binding.rvMentors.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = mentorAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun observeViewModel() {
        homeViewModel.userData.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.tvWelcome.text = getString(R.string.namaste)
                binding.tvUserName.text = user.fullName
                if (!user.profileImageUrl.isNullOrEmpty()) {
                    Glide.with(this)
                        .load(user.profileImageUrl)
                        .placeholder(R.drawable.ic_profile_placeholder)
                        .into(binding.ivProfile)
                }
            }
        }

        homeViewModel.mentors.observe(viewLifecycleOwner) { mentors ->
            mentorAdapter.submitList(mentors)
        }

        homeViewModel.classes.observe(viewLifecycleOwner) { classes ->
            upcomingClassAdapter.submitList(classes)
        }

        homeViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) {
                binding.shimmerMentors.startShimmer()
                binding.shimmerMentors.visibility = View.VISIBLE
                binding.rvMentors.visibility = View.GONE
            } else {
                binding.shimmerMentors.stopShimmer()
                binding.shimmerMentors.visibility = View.GONE
                binding.rvMentors.visibility = View.VISIBLE
            }
            binding.pbHome.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
