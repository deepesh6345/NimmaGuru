package com.nimmaguru.app.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseManager {
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun updateFcmToken(token: String) {
        val uid = getCurrentUserId() ?: return
        firestore.collection("users").document(uid)
            .update("fcmToken", token)
    }
}
