package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.RatingBar
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.textfield.TextInputEditText
import com.nimmaguru.app.R
import com.nimmaguru.app.adapters.AppreciationAdapter
import com.nimmaguru.app.adapters.TopMentorAdapter
import com.nimmaguru.app.databinding.FragmentWallOfFameBinding
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.Appreciation
import com.nimmaguru.app.models.User
import com.nimmaguru.app.utils.Constants
import com.nimmaguru.app.utils.toast
import com.nimmaguru.app.viewmodels.AppreciationViewModel
import com.nimmaguru.app.viewmodels.MentorViewModel

class WallOfFameFragment : Fragment() {
    private var _binding: FragmentWallOfFameBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var appreciationViewModel: AppreciationViewModel
    private lateinit var mentorViewModel: MentorViewModel
    
    private lateinit var appreciationAdapter: AppreciationAdapter
    private lateinit var topMentorAdapter: TopMentorAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentWallOfFameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        appreciationViewModel = ViewModelProvider(this).get(AppreciationViewModel::class.java)
        mentorViewModel = ViewModelProvider(this).get(MentorViewModel::class.java)

        setupRecyclers()
        setupListeners()
        observeViewModels()
        
        appreciationViewModel.loadAppreciations()
        mentorViewModel.loadMentors()
    }

    private fun setupRecyclers() {
        appreciationAdapter = AppreciationAdapter()
        binding.rvAppreciations.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAppreciations.adapter = appreciationAdapter

        topMentorAdapter = TopMentorAdapter { mentor ->
            val detailFragment = MentorDetailsFragment.newInstance(mentor)
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, detailFragment)
                .addToBackStack(null)
                .commit()
        }
        binding.rvTopMentors.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvTopMentors.adapter = topMentorAdapter
    }

    private fun setupListeners() {
        binding.fabPostNote.setOnClickListener {
            showThankYouDialog()
        }
    }

    private fun showThankYouDialog() {
        val gurus = mentorViewModel.mentors.value ?: emptyList()
        if (gurus.isEmpty()) {
            toast("No Gurus found to appreciate.")
            return
        }

        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_appreciation, null)
        val acGuruList = dialogView.findViewById<AutoCompleteTextView>(R.id.acGuruList)
        val rbRating = dialogView.findViewById<RatingBar>(R.id.dialogRatingBar)
        val etMsg = dialogView.findViewById<TextInputEditText>(R.id.etAppreciationMessage)

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, gurus.map { it.fullName })
        acGuruList.setAdapter(adapter)

        var selectedGuru: User? = null
        acGuruList.setOnItemClickListener { _, _, position, _ ->
            selectedGuru = gurus[position]
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Say Thank You")
            .setView(dialogView)
            .setPositiveButton("Submit") { _, _ ->
                val guru = selectedGuru
                val msg = etMsg.text.toString()
                if (guru != null && msg.isNotBlank()) {
                    submitAppreciation(guru, msg, rbRating.rating)
                } else {
                    toast("Please select a Guru and write a message.")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun submitAppreciation(mentor: User, message: String, rating: Float) {
        val studentName = FirebaseManager.auth.currentUser?.displayName ?: "A Student"
        val appreciation = Appreciation(
            mentorId = mentor.uid,
            mentorName = mentor.fullName,
            mentorPhotoUrl = mentor.profileImageUrl,
            studentName = studentName,
            message = message,
            rating = rating,
            timestamp = System.currentTimeMillis()
        )
        
        appreciationViewModel.postAppreciation(appreciation) { success ->
            if (success) {
                toast("Thank you for your appreciation!")
                appreciationViewModel.loadAppreciations()
            }
        }
    }

    private fun observeViewModels() {
        appreciationViewModel.appreciations.observe(viewLifecycleOwner) { list ->
            appreciationAdapter.submitList(list)
        }

        mentorViewModel.mentors.observe(viewLifecycleOwner) { mentors ->
            val topMentors = mentors.sortedByDescending { it.rating * 10 + it.reviewsCount }.take(5)
            topMentorAdapter.submitList(topMentors)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
