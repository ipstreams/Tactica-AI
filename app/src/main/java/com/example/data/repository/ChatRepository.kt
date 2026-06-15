package com.example.data.repository

import com.example.data.db.ChatDao
import com.example.data.db.ChatSessionEntity
import com.example.data.db.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

class ChatRepository(private val chatDao: ChatDao) {
    val allSessions: Flow<List<ChatSessionEntity>> = chatDao.getAllSessions()

    suspend fun createNewSession(title: String): Int {
        val session = ChatSessionEntity(title = title)
        return chatDao.insertSession(session).toInt()
    }

    suspend fun deleteSession(sessionId: Int) {
        chatDao.deleteMessagesForSession(sessionId)
        chatDao.deleteSessionById(sessionId)
    }

    fun getMessagesForSession(sessionId: Int): Flow<List<ChatMessageEntity>> {
        return chatDao.getMessagesForSession(sessionId)
    }

    suspend fun addMessage(sessionId: Int, role: String, content: String) {
        val msg = ChatMessageEntity(sessionId = sessionId, role = role, content = content)
        chatDao.insertMessage(msg)
    }
}
