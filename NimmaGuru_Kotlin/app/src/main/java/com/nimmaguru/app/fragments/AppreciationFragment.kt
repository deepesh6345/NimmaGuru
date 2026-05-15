package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.nimmaguru.app.databinding.FragmentAppreciationBinding
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.Appreciation
import com.nimmaguru.app.models.User
import com.nimmaguru.app.utils.toast
import com.nimmaguru.app.viewmodels.AppreciationViewModel

class AppreciationFragment : Fragment() {

    private var _binding: FragmentAppreciationBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AppreciationViewModel
    private var mentor: User? = null

    companion object {
        private const val ARG_MENTOR = "mentor"
        fun newInstance(mentor: User) = AppreciationFragment().apply {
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
        _binding = FragmentAppreciationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(AppreciationViewModel::class.java)

        mentor?.let {
            binding.tvAppreciateTitle.text = "Say Thank You to ${it.fullName}"
        }

        binding.btnSubmitAppreciation.setOnClickListener {
            submitAppreciation()
        }
    }

    private fun submitAppreciation() {
        val mentor = this.mentor ?: return
        val message = binding.etAppreciationMessage.text.toString().trim()
        val rating = binding.ratingBar.rating

        if (message.isEmpty()) {
            toast("Please write a small thank-you note.")
            return
        }

        val studentName = FirebaseManager.auth.currentUser?.displayName ?: "A Student"
        
        val appreciation = Appreciation(
            mentorId = mentor.uid,
            mentorName = mentor.fullName,
            mentorPhotoUrl = mentor.profileImageUrl,
            studentName = studentName,
            message = message,
            rating = rating
        )

        binding.pbAppreciation.visibility = View.VISIBLE
        binding.btnSubmitAppreciation.isEnabled = false

        viewModel.postAppreciation(appreciation) { success ->
            binding.pbAppreciation.visibility = View.GONE
            if (success) {
                toast("Thank you for your appreciation!")
                parentFragmentManager.popBackStack()
            } else {
                binding.btnSubmitAppreciation.isEnabled = true
                toast("Failed to post appreciation. Try again.")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
