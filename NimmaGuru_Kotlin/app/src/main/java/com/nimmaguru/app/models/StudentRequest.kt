package com.nimmaguru.app.models

import java.io.Serializable

data class StudentRequest(
    val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val studentLocation: String = "",
    val message: String = "",
    val timestamp: Long = 0L,
    val status: String = "pending" // pending, accepted, declined
) : Serializable
