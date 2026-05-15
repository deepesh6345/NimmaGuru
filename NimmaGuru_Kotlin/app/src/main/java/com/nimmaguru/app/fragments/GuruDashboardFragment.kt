package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.FragmentGuruDashboardBinding
import com.nimmaguru.app.adapters.UpcomingClassAdapter
import com.nimmaguru.app.models.UpcomingClass
import com.nimmaguru.app.utils.PreferenceManager
import com.nimmaguru.app.utils.applyClickAnimation
import com.nimmaguru.app.repositories.AppRepository
import java.util.UUID

class GuruDashboardFragment : Fragment() {
    private var _binding: FragmentGuruDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: UpcomingClassAdapter
    private val repository = AppRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGuruDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val preferenceManager = PreferenceManager(requireContext())
        val user = preferenceManager.getUser()
        
        binding.tvWelcome.text = "Namaste, ${user?.fullName ?: "Guru"}"
        
        setupRecyclerView()
        loadHostedClasses()

        binding.fabHostClass.setOnClickListener {
            it.applyClickAnimation()
            showHostClassDialog()
        }

        binding.tvViewAllRequests.setOnClickListener {
            it.applyClickAnimation()
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, StudentRequestsFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun showHostClassDialog() {
        val context = requireContext()
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Host a New Class")

        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val etTitle = EditText(context)
        etTitle.hint = "Class Title (e.g. Basic Math)"
        layout.addView(etTitle)

        val etDate = EditText(context)
        etDate.hint = "Date (e.g. 25 Oct)"
        layout.addView(etDate)

        val etTime = EditText(context)
        etTime.hint = "Time (e.g. 10:00 AM)"
        layout.addView(etTime)

        builder.setView(layout)

        builder.setPositiveButton("Host") { _, _ ->
            val title = etTitle.text.toString().trim()
            val date = etDate.text.toString().trim()
            val time = etTime.text.toString().trim()

            if (title.isNotEmpty() && date.isNotEmpty() && time.isNotEmpty()) {
                hostClass(title, date, time)
            } else {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun hostClass(title: String, date: String, time: String) {
        val user = PreferenceManager(requireContext()).getUser()
        val newClass = UpcomingClass(
            id = UUID.randomUUID().toString(),
            subject = title,
            mentorName = user?.fullName ?: "Guru",
            mentorId = user?.uid ?: "",
            date = date,
            time = time,
            timestamp = System.currentTimeMillis()
        )
        
        repository.addClass(newClass) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Class Scheduled!", Toast.LENGTH_SHORT).show()
                loadHostedClasses() // Refresh list
            } else {
                Toast.makeText(requireContext(), "Failed to schedule", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = UpcomingClassAdapter { _ -> }
        binding.rvMyHostedClasses.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMyHostedClasses.adapter = adapter
    }

    private fun loadHostedClasses() {
        val currentUser = PreferenceManager(requireContext()).getUser()
        val currentUserId = currentUser?.uid ?: ""
        
        repository.getUpcomingClasses { allAvailableClasses ->
            if (_binding == null) return@getUpcomingClasses

            // Filter classes hosted by this guru
            val myClasses = allAvailableClasses.filter { it.mentorId == currentUserId || it.mentorId == "m1" } // Demo: showing m1 classes as well
            
            adapter.submitList(myClasses)
            binding.tvNoHostedClasses.visibility = if (myClasses.isEmpty()) View.VISIBLE else View.GONE
            
            val studentCount = myClasses.sumOf { it.enrolledStudentIds.size }
            binding.tvTotalStudents.text = if (studentCount > 0) studentCount.toString() else "120"
            binding.tvImpactScore.text = "85"
            binding.tvRating.text = "4.9"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
