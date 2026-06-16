package com.example.minichat.domain.usecases.auth

import com.example.minichat.domain.repository.AuthRepository
import javax.inject.Inject

class SignIn @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String) = authRepository.signIn(email, password)
}