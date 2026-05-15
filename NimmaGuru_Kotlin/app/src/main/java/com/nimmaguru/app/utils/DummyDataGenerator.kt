package com.nimmaguru.app.utils

import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.Appreciation
import com.nimmaguru.app.models.User
import com.nimmaguru.app.models.UpcomingClass

/**
 * Utility to generate and upload dummy data to Firestore for testing.
 */
object DummyDataGenerator {

    fun generateAll() {
        generateMentors()
        generateClasses()
        generateAppreciations()
    }

    private fun generateMentors() {
        val mentors = listOf(
            User("m1", "Prof. Kulkarni", "kulkarni@example.com", "", "Rampur", "", "Guru", true, "Experienced high school teacher.", listOf("Mathematics", "Vedic Maths"), emptyList(), "10th Standard", "Mon 5pm-7pm", listOf("Kannada", "English"), "25 Years", "Rampur", 4.8, 120),
            User("m2", "Ms. Suma", "suma@example.com", "", "Shivapur", "", "Guru", true, "Native speaker focusing on grammar.", listOf("English", "Literature"), emptyList(), "All Levels", "Tue 4pm-6pm", listOf("English", "Kannada"), "10 Years", "Shivapur", 4.5, 85),
            User("m3", "Mr. Raju", "raju@example.com", "", "Gokul", "", "Guru", true, "Master craftsman for 30 years.", listOf("Carpentry", "Woodworking"), emptyList(), "Vocational", "Weekends", listOf("Kannada"), "30 Years", "Gokul", 4.9, 210)
        )

        val batch = FirebaseManager.firestore.batch()
        mentors.forEach { mentor ->
            val docRef = FirebaseManager.firestore.collection(Constants.USERS_COLLECTION).document(mentor.uid)
            batch.set(docRef, mentor)
        }
        batch.commit()
    }

    private fun generateClasses() {
        val classes = listOf(
            UpcomingClass("c1", "m1", "Prof. Kulkarni", "Geometry Masterclass", "10:00 AM", "20/05/2026", System.currentTimeMillis() + 86400000, "Rampur High School"),
            UpcomingClass("c2", "m2", "Ms. Suma", "Basic English Grammar", "04:00 PM", "21/05/2026", System.currentTimeMillis() + 172800000, "Village Library")
        )

        val batch = FirebaseManager.firestore.batch()
        classes.forEach { c ->
            val docRef = FirebaseManager.firestore.collection(Constants.CLASSES_COLLECTION).document(c.id)
            batch.set(docRef, c)
        }
        batch.commit()
    }

    private fun generateAppreciations() {
        val names = listOf("Rahul", "Sneha", "Kiran", "Megha")
        val messages = listOf("Thank you Guru for the amazing class!", "Best mentor in our village!")

        val appreciations = mutableListOf<Appreciation>()
        for (i in 1..5) {
            val mentorId = "m${(1..3).random()}"
            appreciations.add(Appreciation(
                id = "a$i",
                mentorId = mentorId,
                mentorName = "Guru ${mentorId.substring(1)}",
                studentName = names.random(),
                message = messages.random(),
                rating = (4..5).random().toFloat(),
                timestamp = System.currentTimeMillis() - (1..10).random() * 86400000
            ))
        }

        val batch = FirebaseManager.firestore.batch()
        appreciations.forEach { a ->
            val docRef = FirebaseManager.firestore.collection(Constants.APPRECIATIONS_COLLECTION).document(a.id)
            batch.set(docRef, a)
        }
        batch.commit()
    }
}
