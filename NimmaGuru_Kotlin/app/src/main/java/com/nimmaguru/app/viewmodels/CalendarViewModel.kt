package com.nimmaguru.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.UpcomingClass
import com.nimmaguru.app.utils.Constants

class CalendarViewModel : ViewModel() {

    private val _events = MutableLiveData<List<UpcomingClass>>()
    val events: LiveData<List<UpcomingClass>> = _events

    private val _saveStatus = MutableLiveData<Boolean>()
    val saveStatus: LiveData<Boolean> = _saveStatus

    /**
     * Load all classes from Firestore.
     */
    fun loadEvents() {
        FirebaseManager.firestore.collection(Constants.CLASSES_COLLECTION)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val classList = querySnapshot.toObjects(UpcomingClass::class.java)
                _events.value = classList
            }
            .addOnFailureListener {
                _events.value = emptyList()
            }
    }

    /**
     * Add a new class to the community calendar.
     */
    fun addClass(upcomingClass: UpcomingClass) {
        val classRef = FirebaseManager.firestore.collection(Constants.CLASSES_COLLECTION).document()
        val classWithId = upcomingClass.copy(id = classRef.id)

        classRef.set(classWithId)
            .addOnSuccessListener {
                _saveStatus.value = true
                loadEvents() // Refresh the list
            }
            .addOnFailureListener {
                _saveStatus.value = false
            }
    }
}
