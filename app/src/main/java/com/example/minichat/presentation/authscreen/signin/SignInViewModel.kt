package com.example.minichat.presentation.authscreen.signin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minichat.domain.usecases.auth.SignIn
import com.example.minichat.utils.Response
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val signIn: SignIn
) : ViewModel() {
    private val _signInState = MutableStateFlow<Response<Boolean>>(Response.Success(false))
    val signInState: StateFlow<Response<Boolean>> = _signInState

    fun signInWithEmailPassword(email: String, password: String) {
        viewModelScope.launch {
            signIn(email, password).collect { response ->
                _signInState.value = response
            }
        }
    }

    fun signInWithGoogle() {
        _signInState.value = Response.Error("Google Sign-In chưa được triển khai")
    }

    fun resetSignInState() {
        _signInState.value = Response.Success(false)
    }
}
