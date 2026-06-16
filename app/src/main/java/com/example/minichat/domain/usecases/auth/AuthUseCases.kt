package com.example.minichat.domain.usecases.auth

data class AuthUseCases (
    val isUserAuthenticatedInFirebase : IsUserAuthenticatedInFirebase,
    val signIn : SignIn,
    val signUp : SignUp
)