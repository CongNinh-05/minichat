package com.example.minichat.domain.usecases.auth

import com.example.minichat.domain.repository.AuthRepository
import javax.inject.Inject

class IsUserAuthenticatedInFirebase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke() = authRepository.isUserAuthenticatedInFirebase()
}