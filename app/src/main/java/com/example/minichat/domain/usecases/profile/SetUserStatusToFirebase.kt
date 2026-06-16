package com.example.minichat.domain.usecases.profile

import com.example.minichat.domain.model.UserStatus
import com.example.minichat.domain.repository.ProfileRepository
import javax.inject.Inject

class SetUserStatusToFirebase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(userStatus: UserStatus) = profileRepository.setUserStatusToFirebase(userStatus)
}