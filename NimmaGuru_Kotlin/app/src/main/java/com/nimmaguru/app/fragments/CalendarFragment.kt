package com.nimmaguru.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.nimmaguru.app.R
import com.nimmaguru.app.adapters.UpcomingClassAdapter
import com.nimmaguru.app.databinding.FragmentCalendarBinding
import com.nimmaguru.app.models.UpcomingClass
import com.nimmaguru.app.utils.toast
import com.nimmaguru.app.viewmodels.CalendarViewModel
import java.util.*

class CalendarFragment : Fragment() {
    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: CalendarViewModel
    private lateinit var adapter: UpcomingClassAdapter
    private var allEvents = listOf<UpcomingClass>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(CalendarViewModel::class.java)

        setupRecyclerView()
        setupCalendar()
        setupListeners()
        observeViewModel()
        
        viewModel.loadEvents()
    }

    private fun setupRecyclerView() {
        adapter = UpcomingClassAdapter { item ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, ClassDetailsFragment.newInstance(item))
                .addToBackStack(null)
                .commit()
        }
        binding.rvCalendarEvents.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@CalendarFragment.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupCalendar() {
        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val selectedDate = String.format("%02d/%02d/%d", dayOfMonth, month + 1, year)
            filterEventsByDate(selectedDate)
        }
    }

    private fun setupListeners() {
        binding.fabAddClass.setOnClickListener {
            // Simplified: could show a dialog to collect class details
            showAddClassDialog()
        }
    }

    private fun showAddClassDialog() {
        // For demonstration, adding a mock class
        // In a real app, use a bottom sheet or dialog to get user input
        val newClass = UpcomingClass(
            mentorName = "Expert Guru",
            subject = "New Learning Session",
            time = "11:00 AM",
            date = "25/10/2023",
            location = "Village School"
        )
        viewModel.addClass(newClass)
        toast("New class added to calendar!")
    }

    private fun observeViewModel() {
        viewModel.events.observe(viewLifecycleOwner) { events ->
            allEvents = events
            // Initially show all or today's events
            adapter.submitList(events)
        }
    }

    private fun filterEventsByDate(date: String) {
        // In UpcomingClass model, format might vary. Assuming simple string match for now.
        val filtered = allEvents.filter { it.date.contains(date) || date.contains(it.date) }
        adapter.submitList(filtered)
        
        if (filtered.isEmpty()) {
            toast("No classes scheduled for $date")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
