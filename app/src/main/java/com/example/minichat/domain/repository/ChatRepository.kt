package com.example.minichat.domain.repository

import com.example.minichat.domain.model.ChatMessage
import com.example.minichat.domain.model.User
import com.example.minichat.utils.Response
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun insertMessageToFirebase(
        chatRoomUUID: String,
        messageContent: String,
        registerUUID: String,
        oneSignalUserId: String
    ): Flow<Response<Boolean>>

    suspend fun loadMessagesFromFirebase(
        chatRoomUUID: String,
        opponentUUID: String,
        registerUUID: String
    ): Flow<Response<List<ChatMessage>>>

    suspend fun loadOpponentProfileFromFirebase(opponentUUID: String): Flow<Response<User>>

    suspend fun blockFriendToFirebase(registerUUID: String): Flow<Response<Boolean>>
}