package com.example.minichat.domain.usecases.profile

import com.example.minichat.domain.repository.ProfileRepository
import javax.inject.Inject

class SignOut @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke() = profileRepository.signOut()
}