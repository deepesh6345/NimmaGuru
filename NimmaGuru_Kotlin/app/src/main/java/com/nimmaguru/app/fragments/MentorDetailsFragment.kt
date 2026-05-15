package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.FragmentMentorDetailsBinding
import com.nimmaguru.app.models.User
import com.nimmaguru.app.utils.toast

class MentorDetailsFragment : Fragment() {
    private var _binding: FragmentMentorDetailsBinding? = null
    private val binding get() = _binding!!
    private var mentor: User? = null

    companion object {
        private const val ARG_MENTOR = "mentor"
        fun newInstance(mentor: User) = MentorDetailsFragment().apply {
            arguments = Bundle().apply {
                putSerializable(ARG_MENTOR, mentor)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            mentor = it.getSerializable(ARG_MENTOR) as? User
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMentorDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mentor?.let { displayMentorDetails(it) }
    }

    private fun displayMentorDetails(mentor: User) {
        binding.tvName.text = mentor.fullName
        binding.tvVillage.text = "Village: ${mentor.village}"
        binding.tvRating.text = "${mentor.rating} ★"
        binding.tvAppreciationCount.text = "${mentor.reviewsCount} Appreciations"
        binding.tvExperience.text = mentor.experience
        binding.tvAvailability.text = mentor.hours
        binding.tvLanguages.text = mentor.languages.joinToString(", ")
        binding.tvBio.text = mentor.bio

        // Display Skills as Chips
        binding.cgSkills.removeAllViews()
        mentor.skills.forEach { skill ->
            val chip = Chip(requireContext()).apply {
                text = skill
                isClickable = false
            }
            binding.cgSkills.addView(chip)
        }

        Glide.with(this)
            .load(mentor.profileImageUrl)
            .placeholder(R.drawable.ic_profile_placeholder)
            .into(binding.ivProfile)

        // Button Click Listeners
        binding.btnRequest.setOnClickListener {
            toast("Mentorship request sent to ${mentor.fullName}!")
        }

        binding.btnAppreciate.setOnClickListener {
            val appreciationFragment = AppreciationFragment.newInstance(mentor)
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, appreciationFragment)
                .addToBackStack(null)
                .commit()
        }

        binding.btnContact.setOnClickListener {
            val chatFragment = ChatFragment.newInstance(mentor)
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, chatFragment)
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
