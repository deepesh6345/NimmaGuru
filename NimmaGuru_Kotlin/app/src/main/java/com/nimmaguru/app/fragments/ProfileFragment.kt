package com.nimmaguru.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.nimmaguru.app.R
import com.nimmaguru.app.activities.LoginActivity
import com.nimmaguru.app.databinding.FragmentProfileBinding
import com.nimmaguru.app.models.User
import com.nimmaguru.app.utils.LocaleHelper
import com.nimmaguru.app.utils.PreferenceManager
import com.nimmaguru.app.utils.ThemeHelper
import com.nimmaguru.app.utils.applyClickAnimation
import com.nimmaguru.app.utils.toast

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var preferenceManager: PreferenceManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    private var isEditMode = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferenceManager = PreferenceManager(requireContext())
        
        loadUserData()
        setupThemeToggle()

        binding.btnUpdateProfile.setOnClickListener {
            it.applyClickAnimation()
            if (isEditMode) {
                updateProfile()
            } else {
                setEditMode(true)
            }
        }

        binding.btnChangeLanguage.setOnClickListener {
            it.applyClickAnimation()
            showLanguageDialog()
        }

        binding.btnManageGuru.setOnClickListener {
            it.applyClickAnimation()
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, GuruProfileFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnAboutApp.setOnClickListener {
            it.applyClickAnimation()
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, AboutAppFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnLogout.setOnClickListener {
            it.applyClickAnimation()
            preferenceManager.clear()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        binding.fabEditPhoto.setOnClickListener {
            toast("Photo upload feature coming soon!")
        }
    }

    private fun setEditMode(enabled: Boolean) {
        isEditMode = enabled
        binding.etFullName.isEnabled = enabled
        binding.etPhone.isEnabled = enabled
        binding.etVillage.isEnabled = enabled
        binding.btnUpdateProfile.text = if (enabled) "SAVE PROFILE" else "EDIT PROFILE"
    }

    private fun setupThemeToggle() {
        binding.switchDarkMode.isChecked = ThemeHelper.isDarkMode(requireContext())
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            ThemeHelper.setDarkMode(requireContext(), isChecked)
        }
    }

    private fun loadUserData() {
        val cachedUser = preferenceManager.getUser()
        if (cachedUser != null) {
            displayUser(cachedUser)
        }
    }

    private fun displayUser(user: User) {
        binding.tvName.text = if (user.fullName.isNotEmpty()) user.fullName else "User Name"
        binding.etFullName.setText(user.fullName)
        binding.etPhone.setText(user.phoneNumber)
        binding.etVillage.setText(user.village)
        binding.tvEmail.text = user.email
        
        binding.btnManageGuru.visibility = if (user.role.equals("Guru", ignoreCase = true)) View.VISIBLE else View.GONE

        if (!user.profileImageUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(user.profileImageUrl)
                .placeholder(R.drawable.ic_profile_placeholder)
                .into(binding.ivProfile)
        } else {
            binding.ivProfile.setImageResource(R.drawable.ic_profile_placeholder)
        }
    }

    private fun updateProfile() {
        val currentUser = preferenceManager.getUser() ?: return
        val name = binding.etFullName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val village = binding.etVillage.text.toString().trim()

        if (name.isEmpty()) {
            toast("Name cannot be empty")
            return
        }

        val updatedUser = currentUser.copy(
            fullName = name,
            phoneNumber = phone,
            village = village
        )

        preferenceManager.saveUser(updatedUser)
        setEditMode(false)
        toast("Profile updated successfully")
        binding.tvName.text = name
    }

    private fun showLanguageDialog() {
        val languages = arrayOf("English", "ಕನ್ನಡ (Kannada)", "हिंदी (Hindi)", "தமிழ் (Tamil)", "తెలుగు (Telugu)")
        val languageCodes = arrayOf("en", "kn", "hi", "ta", "te")

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(R.string.select_language)
            .setItems(languages) { _, which ->
                val selectedLang = languageCodes[which]
                preferenceManager.setLanguage(selectedLang)
                LocaleHelper.setLocale(requireContext(), selectedLang)
                requireActivity().recreate()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
