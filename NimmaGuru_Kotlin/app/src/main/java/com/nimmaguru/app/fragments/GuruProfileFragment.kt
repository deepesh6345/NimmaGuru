package com.nimmaguru.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import com.nimmaguru.app.R
import com.nimmaguru.app.activities.LoginActivity
import com.nimmaguru.app.adapters.SkillAdapter
import com.nimmaguru.app.databinding.FragmentGuruProfileBinding
import com.nimmaguru.app.models.User
import com.nimmaguru.app.utils.PreferenceManager
import com.nimmaguru.app.utils.applyClickAnimation
import com.nimmaguru.app.utils.toast
import com.nimmaguru.app.viewmodels.GuruProfileViewModel

class GuruProfileFragment : Fragment() {

    private var _binding: FragmentGuruProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: GuruProfileViewModel
    private lateinit var skillAdapter: SkillAdapter
    private var subjectsList = mutableListOf<String>()
    private var skillsList = mutableListOf<String>()
    private var currentUser: User? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGuruProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(GuruProfileViewModel::class.java)

        setupRecyclerView()
        setupObservers()
        setupListeners()
        
        val preferenceManager = PreferenceManager(requireContext())
        val currentUserId = preferenceManager.getUser()?.uid ?: ""
        viewModel.loadProfile(currentUserId)
    }

    private fun setupRecyclerView() {
        skillAdapter = SkillAdapter(skillsList) { position ->
            skillsList.removeAt(position)
            skillAdapter.notifyDataSetChanged()
        }
        binding.rvSkills.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvSkills.adapter = skillAdapter
    }

    private fun setupObservers() {
        viewModel.guruProfile.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                currentUser = user
                populateFields(user)
            }
        }

        viewModel.saveStatus.observe(viewLifecycleOwner) { success ->
            if (success) {
                toast("Profile saved successfully!")
            } else {
                toast("Failed to save profile.")
            }
        }
    }

    private fun setupListeners() {
        binding.btnSaveProfile.setOnClickListener {
            it.applyClickAnimation()
            saveProfileData()
        }

        binding.btnLogout.setOnClickListener {
            it.applyClickAnimation()
            val preferenceManager = PreferenceManager(requireContext())
            preferenceManager.clear()
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        binding.btnAddSkill.setOnClickListener {
            it.applyClickAnimation()
            // Logic: add to skills (RV)
            val newSkill = "New Skill"
            skillsList.add(newSkill)
            skillAdapter.notifyDataSetChanged()
        }

        binding.fabEditPhoto.setOnClickListener {
            toast("Photo upload coming soon!")
        }
    }

    private fun populateFields(user: User) {
        binding.etName.setText(user.fullName)
        binding.etVillage.setText(user.village)
        binding.etExperience.setText(user.experience)
        binding.etLanguages.setText(user.languages.joinToString(", "))
        binding.etAvailability.setText(user.hours)
        binding.etWeekendDetails.setText(user.grade)
        binding.etBio.setText(user.bio)

        // Populate skills (RecyclerView)
        skillsList.clear()
        skillsList.addAll(user.skills) 
        skillAdapter.notifyDataSetChanged()

        if (!user.profileImageUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(user.profileImageUrl)
                .placeholder(R.drawable.ic_profile_placeholder)
                .into(binding.ivGuruProfile)
        } else {
            binding.ivGuruProfile.setImageResource(R.drawable.ic_profile_placeholder)
        }
    }

    private fun saveProfileData() {
        val name = binding.etName.text.toString().trim()
        if (name.isEmpty()) {
            toast("Please enter your name")
            return
        }

        val updatedUser = currentUser?.copy(
            fullName = name,
            village = binding.etVillage.text.toString().trim(),
            experience = binding.etExperience.text.toString().trim(),
            languages = binding.etLanguages.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() },
            hours = binding.etAvailability.text.toString().trim(),
            grade = binding.etWeekendDetails.text.toString().trim(),
            bio = binding.etBio.text.toString().trim(),
            skills = skillsList
        ) ?: User(fullName = name, role = "Guru")

        val preferenceManager = PreferenceManager(requireContext())
        val currentUserId = preferenceManager.getUser()?.uid ?: ""
        viewModel.saveProfile(currentUserId, updatedUser)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
