package com.nimmaguru.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.Appreciation
import com.nimmaguru.app.repositories.AppRepository
import com.nimmaguru.app.utils.Constants

class AppreciationViewModel : ViewModel() {
    private val repository = AppRepository()

    private val _appreciations = MutableLiveData<List<Appreciation>>()
    val appreciations: LiveData<List<Appreciation>> = _appreciations

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        loadAppreciations()
    }

    fun loadAppreciations() {
        _isLoading.value = true
        repository.getAppreciations { list ->
            _isLoading.value = false
            _appreciations.value = list
        }
    }

    fun postAppreciation(appreciation: Appreciation, onComplete: (Boolean) -> Unit) {
        val ref = FirebaseManager.firestore.collection(Constants.APPRECIATIONS_COLLECTION).document()
        val finalAppreciation = appreciation.copy(id = ref.id, timestamp = System.currentTimeMillis())
        
        ref.set(finalAppreciation)
            .addOnSuccessListener {
                loadAppreciations()
                onComplete(true)
            }
            .addOnFailureListener {
                onComplete(false)
            }
    }
}
