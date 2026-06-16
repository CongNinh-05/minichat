package com.example.minichat.domain.usecases.userlist

import com.example.minichat.domain.repository.UserListRepository
import javax.inject.Inject

class CreateFriendListRegisterToFirebase @Inject constructor(
    private val userListRepository: UserListRepository
) {
    suspend operator fun invoke(
        chatRoomUUID: String,
        acceptorEmail: String,
        acceptorUUID: String,
        acceptorOneSignalUserId: String
    ) = userListRepository.createFriendListRegisterToFirebase(
        chatRoomUUID,
        acceptorEmail,
        acceptorUUID,
        acceptorOneSignalUserId
    )
}