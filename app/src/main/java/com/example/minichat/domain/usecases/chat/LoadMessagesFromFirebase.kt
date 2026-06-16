package com.example.minichat.domain.usecases.chat

import com.example.minichat.domain.repository.ChatRepository
import javax.inject.Inject

class LoadMessagesFromFirebase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(
        chatRoomUUID: String,
        opponentUUID: String,
        registerUUID: String
    ) = chatRepository.loadMessagesFromFirebase(
        chatRoomUUID,
        opponentUUID,
        registerUUID
    )
}