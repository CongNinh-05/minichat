package com.example.minichat.domain.usecases.chat

import com.example.minichat.domain.repository.ChatRepository
import javax.inject.Inject

class InsertMessageToFirebase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(
        chatRoomUUID: String,
        messageContent: String,
        registerUUID: String,
        oneSignalUserId: String
    )
    = chatRepository.insertMessageToFirebase(
        chatRoomUUID,
        messageContent,
        registerUUID,
        oneSignalUserId
    )
}