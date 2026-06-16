package com.example.minichat.presentation.splashscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minichat.domain.usecases.auth.IsUserAuthenticatedInFirebase
import com.example.minichat.utils.Response
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val isUserAuthenticatedInFirebase: IsUserAuthenticatedInFirebase
) : ViewModel() {
    // State flow to track authentication status
    private val _authState = MutableStateFlow<Response<Boolean>>(Response.Loading)
    val authState: StateFlow<Response<Boolean>> = _authState

    init {
        checkUserAuthentication()
    }

    /**
     * Kiểm tra xem người dùng đã đăng nhập hay chưa
     * Nếu đã đăng nhập trước đó thì sẽ tự động điều hướng sang MainScreen
     * Nếu chưa đăng nhập thì sẽ điều hướng sang SignIn/SignUp
     */
    private fun checkUserAuthentication() {
        viewModelScope.launch {
            isUserAuthenticatedInFirebase().collect { response ->
                _authState.value = response
            }
        }
    }
}
