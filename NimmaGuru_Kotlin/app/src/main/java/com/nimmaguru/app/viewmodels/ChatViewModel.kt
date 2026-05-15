package com.nimmaguru.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.Query
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.ChatMessage
import com.nimmaguru.app.utils.Constants

class ChatViewModel : ViewModel() {

    private val _messages = MutableLiveData<List<ChatMessage>>()
    val messages: LiveData<List<ChatMessage>> = _messages

    private val _onlineStatus = MutableLiveData<Boolean>()
    val onlineStatus: LiveData<Boolean> = _onlineStatus

    /**
     * Listens for real-time chat messages between two users.
     */
    fun startChatListener(currentUserId: String, otherUserId: String) {
        if (currentUserId.isEmpty() || otherUserId.isEmpty()) return
        
        val chatId = getChatId(currentUserId, otherUserId)
        
        FirebaseManager.firestore.collection(Constants.CHATS_COLLECTION)
            .document(chatId)
            .collection(Constants.MESSAGES_SUB_COLLECTION)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    _messages.value = emptyList()
                    return@addSnapshotListener
                }
                
                try {
                    val messageList = snapshot?.toObjects(ChatMessage::class.java) ?: emptyList()
                    _messages.value = messageList
                } catch (ex: Exception) {
                    _messages.value = emptyList()
                }
            }

        // Listen for other user's online status
        FirebaseManager.firestore.collection(Constants.USERS_COLLECTION)
            .document(otherUserId)
            .addSnapshotListener { snapshot, _ ->
                val status = snapshot?.getBoolean("isOnline") ?: false
                _onlineStatus.value = status
            }
    }

    /**
     * Sends a message to Firestore.
     */
    fun sendMessage(messageText: String, senderId: String, receiverId: String) {
        if (messageText.trim().isEmpty()) return

        val chatId = getChatId(senderId, receiverId)
        val chatMessage = ChatMessage(senderId, receiverId, messageText)

        FirebaseManager.firestore.collection(Constants.CHATS_COLLECTION)
            .document(chatId)
            .collection(Constants.MESSAGES_SUB_COLLECTION)
            .add(chatMessage)
    }

    /**
     * Generates a unique chat ID for two users.
     */
    private fun getChatId(u1: String, u2: String): String {
        return if (u1 < u2) "${u1}_${u2}" else "${u2}_${u1}"
    }
}
