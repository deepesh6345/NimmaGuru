package com.nimmaguru.app.models

data class Appreciation(
    val id: String = "",
    val mentorId: String = "",
    val mentorName: String = "",
    val mentorPhotoUrl: String = "",
    val studentName: String = "",
    val message: String = "",
    val rating: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
)
