package com.nimmaguru.app.models

import com.google.firebase.firestore.PropertyName
import java.io.Serializable

/**
 * Unified User model for both Students and Gurus.
 */
data class User(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val village: String = "",
    val profileImageUrl: String = "",
    val role: String = "", // "Guru" or "Student"
    val profileCompleted: Boolean = false,
    val bio: String = "",
    val skills: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
    val grade: String = "",
    val hours: String = "",
    val languages: List<String> = emptyList(),
    val experience: String = "",
    val location: String = "",
    val rating: Double = 5.0,
    val reviewsCount: Int = 0,
    
    @get:PropertyName("isOnline")
    var online: Boolean = false,

    val fcmToken: String = ""
) : Serializable
