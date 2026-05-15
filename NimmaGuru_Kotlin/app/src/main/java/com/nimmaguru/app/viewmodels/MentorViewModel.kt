package com.nimmaguru.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nimmaguru.app.models.User
import com.nimmaguru.app.repositories.AppRepository

class MentorViewModel : ViewModel() {
    private val repository = AppRepository()
    
    private val _mentors = MutableLiveData<List<User>>()
    val mentors: LiveData<List<User>> = _mentors

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        loadMentors()
    }

    fun loadMentors() {
        _isLoading.value = true
        _error.value = null
        repository.getAllMentors { mentorList ->
            _isLoading.value = false
            _mentors.value = mentorList
        }
    }

    fun searchMentors(query: String) {
        _isLoading.value = true
        repository.searchMentors(query) { mentorList ->
            _isLoading.value = false
            _mentors.value = mentorList
        }
    }
}
