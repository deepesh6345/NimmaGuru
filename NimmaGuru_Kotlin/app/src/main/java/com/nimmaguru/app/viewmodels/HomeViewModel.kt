package com.nimmaguru.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nimmaguru.app.models.UpcomingClass
import com.nimmaguru.app.models.User
import com.nimmaguru.app.repositories.AppRepository

class HomeViewModel : ViewModel() {
    private val repository = AppRepository()

    private val _mentors = MutableLiveData<List<User>>()
    val mentors: LiveData<List<User>> = _mentors

    private val _classes = MutableLiveData<List<UpcomingClass>>()
    val classes: LiveData<List<UpcomingClass>> = _classes

    private val _userData = MutableLiveData<User?>()
    val userData: LiveData<User?> = _userData

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        loadData()
    }

    fun setUserData(user: User?) {
        _userData.value = user
    }

    fun loadData() {
        _isLoading.value = true
        repository.getAllMentors { mentorList ->
            _mentors.value = mentorList
            
            repository.getUpcomingClasses { classList ->
                _classes.value = classList
                _isLoading.value = false
            }
        }
    }
}
