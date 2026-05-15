package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.nimmaguru.app.R
import com.nimmaguru.app.adapters.UpcomingClassAdapter
import com.nimmaguru.app.databinding.FragmentEnrolledClassesBinding
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.UpcomingClass
import com.nimmaguru.app.utils.Constants
import com.nimmaguru.app.utils.PreferenceManager

class EnrolledClassesFragment : Fragment() {
    private var _binding: FragmentEnrolledClassesBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: UpcomingClassAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEnrolledClassesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        loadEnrolledClasses()
    }

    private fun setupRecyclerView() {
        adapter = UpcomingClassAdapter { item ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, ClassDetailsFragment.newInstance(item))
                .addToBackStack(null)
                .commit()
        }
        binding.rvEnrolledClasses.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEnrolledClasses.adapter = adapter
    }

    private fun loadEnrolledClasses() {
        val preferenceManager = PreferenceManager(requireContext())
        val currentUserId = preferenceManager.getUser()?.uid ?: ""
        
        FirebaseManager.firestore.collection(Constants.CLASSES_COLLECTION)
            .get()
            .addOnCompleteListener { task ->
                if (_binding == null) return@addOnCompleteListener

                val enrolled = if (task.isSuccessful && !task.result.isEmpty) {
                    task.result.toObjects(UpcomingClass::class.java).filter { 
                        it.enrolledStudentIds.contains(currentUserId) 
                    }
                } else {
                    // DEMO FALLBACK: Show mock enrolled classes
                    listOf(
                        UpcomingClass(
                            id = "demo_c1",
                            mentorName = "Prof. Ramesh Kulkarni",
                            subject = "Mathematics Basics",
                            time = "10:00 AM",
                            date = "25 Oct",
                            location = "Village Library",
                            enrolledStudentIds = listOf(currentUserId)
                        )
                    )
                }
                
                adapter.submitList(enrolled)
                binding.tvEmptyEnrolled.visibility = if (enrolled.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
