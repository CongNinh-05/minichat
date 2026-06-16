package com.example.minichat.domain.usecases.userlist

import com.example.minichat.domain.repository.UserListRepository
import javax.inject.Inject

class LoadAcceptedFriendRequestListFromFirebase @Inject constructor(
    private val userListRepository: UserListRepository
) {
    suspend operator fun invoke() = userListRepository.loadAcceptedFriendRequestListFromFirebase()
}