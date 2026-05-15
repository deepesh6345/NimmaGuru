package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.FragmentClassDetailsBinding
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.UpcomingClass
import com.nimmaguru.app.utils.Constants
import com.nimmaguru.app.utils.PreferenceManager
import com.nimmaguru.app.utils.toast

class ClassDetailsFragment : Fragment() {
    private var _binding: FragmentClassDetailsBinding? = null
    private val binding get() = _binding!!
    private var upcomingClass: UpcomingClass? = null

    companion object {
        private const val ARG_CLASS = "class"
        fun newInstance(upcomingClass: UpcomingClass) = ClassDetailsFragment().apply {
            arguments = Bundle().apply {
                putSerializable(ARG_CLASS, upcomingClass)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        upcomingClass = arguments?.getSerializable(ARG_CLASS) as? UpcomingClass
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentClassDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        upcomingClass?.let { displayDetails(it) }
    }

    private fun displayDetails(item: UpcomingClass) {
        binding.tvClassSubject.text = item.subject
        binding.tvMentorName.text = "by ${item.mentorName}"
        binding.tvClassDateTime.text = "Date & Time: ${item.date} | ${item.time}"
        binding.tvClassLocation.text = "Location: ${item.location}"
        binding.tvClassDescription.text = if (item.description.isBlank()) "No description provided." else item.description
        
        val enrolledCount = item.enrolledStudentIds.size
        binding.tvSeatsAvailable.text = "Seats: $enrolledCount / ${item.maxStudents}"

        val preferenceManager = PreferenceManager(requireContext())
        val currentUserId = preferenceManager.getUser()?.uid ?: ""
        if (item.enrolledStudentIds.contains(currentUserId)) {
            binding.btnEnroll.text = "Requested"
            binding.btnEnroll.isEnabled = false
        }

        binding.btnEnroll.setOnClickListener {
            enrollInClass(item)
        }
    }

    private fun enrollInClass(item: UpcomingClass) {
        val preferenceManager = PreferenceManager(requireContext())
        val currentUserId = preferenceManager.getUser()?.uid ?: return
        val updatedIds = item.enrolledStudentIds.toMutableList()
        updatedIds.add(currentUserId)
        
        FirebaseManager.firestore.collection(Constants.CLASSES_COLLECTION)
            .document(item.id)
            .update("enrolledStudentIds", updatedIds)
            .addOnSuccessListener {
                if (_binding == null) return@addOnSuccessListener
                binding.btnEnroll.text = "Requested"
                binding.btnEnroll.isEnabled = false
                toast("Request Sent Successfully")
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
