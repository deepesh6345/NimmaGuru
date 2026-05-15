package com.nimmaguru.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.User
import com.nimmaguru.app.utils.Constants

class GuruProfileViewModel : ViewModel() {

    private val _guruProfile = MutableLiveData<User?>()
    val guruProfile: LiveData<User?> = _guruProfile

    private val _saveStatus = MutableLiveData<Boolean>()
    val saveStatus: LiveData<Boolean> = _saveStatus

    /**
     * Load the current Guru's profile from Firestore.
     */
    fun loadProfile(userId: String) {
        if (userId.isEmpty()) return
        
        // Profiles are stored in the common users collection
        FirebaseManager.firestore.collection(Constants.USERS_COLLECTION)
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    _guruProfile.value = document.toObject(User::class.java)
                } else {
                    _guruProfile.value = null
                }
            }
            .addOnFailureListener {
                _guruProfile.value = null
            }
    }

    /**
     * Save or update the Guru's profile.
     */
    fun saveProfile(userId: String, user: User) {
        if (userId.isEmpty()) return
        val updatedUser = user.copy(uid = userId)

        FirebaseManager.firestore.collection(Constants.USERS_COLLECTION)
            .document(userId)
            .set(updatedUser)
            .addOnSuccessListener {
                _saveStatus.value = true
            }
            .addOnFailureListener {
                _saveStatus.value = false
            }
    }
}
