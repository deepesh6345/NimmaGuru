package com.nimmaguru.app.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.User
import com.nimmaguru.app.utils.Constants

class MentorRepository {
    private val firestore = FirebaseManager.firestore
    private val usersCollection = firestore.collection(Constants.USERS_COLLECTION)

    fun getAllMentors(callback: (List<User>) -> Unit) {
        usersCollection.whereEqualTo("role", "Guru").get()
            .addOnSuccessListener { querySnapshot ->
                try {
                    val mentors = querySnapshot.toObjects(User::class.java)
                    callback(mentors)
                } catch (e: Exception) {
                    callback(emptyList())
                }
            }
            .addOnFailureListener {
                callback(emptyList())
            }
    }

    fun searchMentors(query: String, callback: (List<User>) -> Unit) {
        val searchQuery = query.trim()
        if (searchQuery.isEmpty()) {
            getAllMentors(callback)
            return
        }

        usersCollection.whereEqualTo("role", "Guru").get()
            .addOnSuccessListener { querySnapshot ->
                try {
                    val allMentors = querySnapshot.toObjects(User::class.java)
                    val filtered = allMentors.filter { mentor ->
                        mentor.fullName.contains(searchQuery, ignoreCase = true) ||
                        mentor.village.contains(searchQuery, ignoreCase = true) ||
                        mentor.skills.any { it.contains(searchQuery, ignoreCase = true) } ||
                        mentor.languages.any { it.contains(searchQuery, ignoreCase = true) }
                    }
                    callback(filtered)
                } catch (e: Exception) {
                    callback(emptyList())
                }
            }
            .addOnFailureListener {
                callback(emptyList())
            }
    }

    fun filterBySubject(subject: String, callback: (List<User>) -> Unit) {
        usersCollection.whereEqualTo("role", "Guru")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val list = querySnapshot.toObjects(User::class.java)
                val filtered = list.filter { it.skills.contains(subject) }
                callback(filtered)
            }
            .addOnFailureListener { callback(emptyList()) }
    }
}
