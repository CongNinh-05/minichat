package com.example.minichat.presentation.splashscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minichat.theme.MiniChatTheme
import com.example.minichat.utils.Response

@Composable
fun SplashScreen(
    authState: Response<Boolean>,
    onNavigateToSignIn: () -> Unit,
    onNavigateToMain: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        when (authState) {
            is Response.Loading -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(50.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "MiniChat",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            is Response.Success -> {
                // Nếu đã xác thực, điều hướng sang MainScreen
                LaunchedEffect(authState.data) {
                    if (authState.data) {
                        onNavigateToMain()
                    } else {
                        onNavigateToSignIn()
                    }
                }
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(50.dp)
                )
            }
            is Response.Error -> {
                // Nếu có lỗi, mặc định điều hướng sang SignIn
                LaunchedEffect(Unit) {
                    onNavigateToSignIn()
                }
                Text(
                    text = "Error: ${authState.message}",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    MiniChatTheme {
        SplashScreen(
            authState = Response.Loading,
            onNavigateToSignIn = {},
            onNavigateToMain = {}
        )
    }
}


