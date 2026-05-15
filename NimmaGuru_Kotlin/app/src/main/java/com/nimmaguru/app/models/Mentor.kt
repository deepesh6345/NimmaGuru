package com.nimmaguru.app.models

import java.io.Serializable

data class Mentor(
    val id: String = "",
    val name: String = "",
    val specialty: String = "", // Primary subject
    val bio: String = "",
    val profileImageUrl: String = "",
    val rating: Double = 0.0,
    val reviewsCount: Int = 0,
    val availability: List<String> = emptyList(), // e.g., ["Mon 10am-12pm", "Wed 2pm-4pm"]
    val village: String = "",
    val experience: String = "",
    val languages: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
    val weekendDetails: String = ""
) : Serializable
