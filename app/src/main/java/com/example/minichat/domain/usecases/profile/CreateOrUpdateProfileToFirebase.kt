package com.example.minichat.domain.usecases.profile

import com.example.minichat.domain.model.User
import com.example.minichat.domain.repository.ProfileRepository
import javax.inject.Inject

class CreateOrUpdateProfileToFirebase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(user: User) = profileRepository.createOrUpdateProfileToFirebase(user)
}