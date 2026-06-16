package com.example.minichat.domain.usecases.chat

import com.example.minichat.domain.repository.ChatRepository
import javax.inject.Inject

class LoadOpponentProfileFromFirebase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(registerUUID: String) = chatRepository.loadOpponentProfileFromFirebase(registerUUID)
}