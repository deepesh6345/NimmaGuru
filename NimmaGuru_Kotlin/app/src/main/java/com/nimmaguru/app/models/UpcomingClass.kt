package com.nimmaguru.app.models

import java.io.Serializable

data class UpcomingClass(
    val id: String = "",
    val mentorId: String = "",
    val mentorName: String = "",
    val subject: String = "",
    val time: String = "",
    val date: String = "",
    val timestamp: Long = 0L,
    val location: String = "",
    val description: String = "",
    val maxStudents: Int = 20,
    val enrolledStudentIds: List<String> = emptyList()
) : Serializable
