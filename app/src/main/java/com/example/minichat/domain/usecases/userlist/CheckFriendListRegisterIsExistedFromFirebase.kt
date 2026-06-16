package com.example.minichat.domain.usecases.userlist

import com.example.minichat.domain.repository.UserListRepository
import javax.inject.Inject

class CheckFriendListRegisterIsExistedFromFirebase @Inject constructor(
    private val userListRepository: UserListRepository
) {
    suspend operator fun invoke(
        acceptorEmail: String,
        acceptorUUID: String
    ) = userListRepository.checkFriendListRegisterIsExistedFromFirebase(
        acceptorEmail,
        acceptorUUID
    )
}