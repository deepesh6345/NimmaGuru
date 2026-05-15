package com.nimmaguru.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.nimmaguru.app.models.AIChatMessage
import kotlinx.coroutines.launch

class AIViewModel : ViewModel() {

    // IMPORTANT: Replace with your actual Gemini API Key
    private val apiKey = "YOUR_GEMINI_API_KEY"
    
    private val generativeModel = GenerativeModel(
        modelName = "gemini-pro",
        apiKey = apiKey
    )

    private val _aiResponse = MutableLiveData<AIChatMessage>()
    val aiResponse: LiveData<AIChatMessage> = _aiResponse

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun getAIResponse(userPrompt: String, mode: String) {
        val systemPrompt = when (mode) {
            "Study Help" -> "You are a helpful study assistant. Explain concepts clearly for a student."
            "Homework" -> "You are a homework helper. Guide the student to find the answer without giving it directly if possible."
            "Career" -> "You are a career counselor. Provide guidance on different career paths in India."
            "Grammar" -> "You are an English grammar expert. Correct the user's grammar and explain the mistakes."
            "Translate" -> "You are a translator. Translate the given Kannada text to English or vice-versa accurately."
            else -> "You are a helpful educational assistant."
        }

        val fullPrompt = "$systemPrompt\nUser: $userPrompt"

        _isLoading.value = true
        viewModelScope.launch {
            try {
                // For demo purposes, provide local responses if API key is missing
                if (apiKey == "YOUR_GEMINI_API_KEY") {
                    val demoResponse = when {
                        userPrompt.contains("Newton", true) -> "Newton's first law states that every object will remain at rest or in uniform motion in a straight line unless compelled to change its state by the action of an external force."
                        userPrompt.contains("Math", true) -> "Mathematics is the study of numbers, shapes, and patterns. It includes algebra, geometry, and calculus."
                        userPrompt.contains("Kannada", true) -> "Kannada is one of the oldest Dravidian languages, primarily spoken in the state of Karnataka."
                        else -> "That's a great question! As your Guru AI, I'm here to help you learn about subjects like Science, Math, and History. Feel free to ask more!"
                    }
                    kotlinx.coroutines.delay(1000) // Simulate thinking
                    _aiResponse.postValue(AIChatMessage(demoResponse, false))
                    return@launch
                }
                val response = generativeModel.generateContent(fullPrompt)
                val aiMessage = AIChatMessage(response.text ?: "I'm sorry, I couldn't process that.", false)
                _aiResponse.postValue(aiMessage)
            } catch (e: Exception) {
                // Fallback to local demo response on error
                val demoResponse = "I'm currently operating in offline mode. Let's study something basic! What would you like to know about?"
                _aiResponse.postValue(AIChatMessage(demoResponse, false))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}
