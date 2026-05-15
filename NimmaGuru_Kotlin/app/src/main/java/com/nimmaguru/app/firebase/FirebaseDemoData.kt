package com.nimmaguru.app.firebase

import com.nimmaguru.app.models.Appreciation
import com.nimmaguru.app.models.User
import com.nimmaguru.app.models.UpcomingClass
import com.nimmaguru.app.utils.Constants

object FirebaseDemoData {

    fun generateAllDemoData() {
        generateDemoMentors()
        generateDemoClasses()
        generateDemoAppreciations()
    }

    private fun generateDemoMentors() {
        val mentors = listOf(
            User(
                uid = "m1",
                fullName = "Prof. Ramesh Kulkarni",
                role = "Guru",
                bio = "Expert in teaching basic computing and MS Office to rural students.",
                profileImageUrl = "",
                rating = 4.8,
                reviewsCount = 15,
                hours = "Mon 10:00 - 12:00, Fri 14:00 - 16:00",
                village = "Halligudi",
                experience = "15+ years",
                languages = listOf("Kannada", "English"),
                skills = listOf("Excel", "Word", "Coding Basics")
            ),
            User(
                uid = "m2",
                fullName = "Ms. Suma Hegde",
                role = "Guru",
                bio = "Helping students improve their communication skills and spoken English.",
                profileImageUrl = "",
                rating = 4.9,
                reviewsCount = 22,
                hours = "Tue 16:00 - 18:00, Sat 10:00 - 12:00",
                village = "Sirsi",
                experience = "8 years",
                languages = listOf("Kannada", "English", "Hindi"),
                skills = listOf("Spoken English", "Grammar", "Confidence Building")
            ),
            User(
                uid = "m3",
                fullName = "Mr. Mallesh Gowda",
                role = "Guru",
                bio = "Modern farming techniques and organic agriculture specialist.",
                profileImageUrl = "",
                rating = 4.7,
                reviewsCount = 30,
                hours = "Sun 09:00 - 11:00",
                village = "Mandya",
                experience = "20 years",
                languages = listOf("Kannada"),
                skills = listOf("Organic Farming", "Crop Rotation", "Soil Health")
            )
        )

        val db = FirebaseManager.firestore
        for (mentor in mentors) {
            db.collection(Constants.USERS_COLLECTION).document(mentor.uid).set(mentor)
        }
    }

    private fun generateDemoClasses() {
        val currentTime = System.currentTimeMillis()
        val classes = listOf(
            UpcomingClass(
                id = "c1",
                mentorId = "m1",
                mentorName = "Prof. Ramesh Kulkarni",
                subject = "Introduction to Computers",
                time = "10:00 AM",
                date = "25 Oct",
                timestamp = currentTime + 86400000, // +1 day
                location = "Village Library"
            ),
            UpcomingClass(
                id = "c2",
                mentorId = "m2",
                mentorName = "Ms. Suma Hegde",
                subject = "Spoken English Basics",
                time = "04:00 PM",
                date = "26 Oct",
                timestamp = currentTime + 172800000, // +2 days
                location = "Community Hall"
            ),
            UpcomingClass(
                id = "c3",
                mentorId = "m3",
                mentorName = "Mr. Mallesh Gowda",
                subject = "Organic Farming Workshop",
                time = "09:00 AM",
                date = "27 Oct",
                timestamp = currentTime + 259200000, // +3 days
                location = "Mallesh's Farm"
            )
        )

        val db = FirebaseManager.firestore
        for (item in classes) {
            db.collection(Constants.CLASSES_COLLECTION).document(item.id).set(item)
        }
    }

    private fun generateDemoAppreciations() {
        val appreciations = listOf(
            Appreciation(
                id = "a1",
                studentName = "Rahul M.",
                mentorName = "Prof. Ramesh Kulkarni",
                message = "Thank you sir for teaching me how to use Excel. It helped me in my job!",
                rating = 5.0f,
                timestamp = System.currentTimeMillis()
            ),
            Appreciation(
                id = "a2",
                studentName = "Sneha K.",
                mentorName = "Ms. Suma Hegde",
                message = "I am now more confident while speaking English. Great teaching!",
                rating = 4.8f,
                timestamp = System.currentTimeMillis()
            )
        )

        val db = FirebaseManager.firestore
        for (item in appreciations) {
            db.collection(Constants.APPRECIATIONS_COLLECTION).document(item.id).set(item)
        }
    }
}
