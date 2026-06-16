package com.example.minichat.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.minichat.presentation.authscreen.signin.SignInScreen
import com.example.minichat.presentation.authscreen.signin.SignInViewModel
import com.example.minichat.presentation.chatscreen.ChatDetailScreen
import com.example.minichat.presentation.chatscreen.ChatDetailViewModel
import com.example.minichat.presentation.mainscreen.MainScreen
import com.example.minichat.presentation.splashscreen.SplashScreen
import com.example.minichat.presentation.splashscreen.SplashViewModel

object NavRoutes {
    const val SPLASH = "splash"
    const val SIGN_IN = "signIn"
    const val MAIN = "main"
    const val CHAT_DETAIL = "chatDetail/{chatRoomUUID}/{friendUUID}/{registerUUID}/{oneSignalUserId}"
}

fun chatDetailRoute(
    chatRoomUUID: String,
    friendUUID: String,
    registerUUID: String,
    oneSignalUserId: String
): String {
    return "chatDetail/${Uri.encode(chatRoomUUID)}/${Uri.encode(friendUUID)}/${Uri.encode(registerUUID)}/${Uri.encode(oneSignalUserId)}"
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val splashViewModel: SplashViewModel = hiltViewModel()
    val authState by splashViewModel.authState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.SPLASH,
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Màn hình Splash
        composable(NavRoutes.SPLASH) {
            SplashScreen(
                authState = authState,
                onNavigateToSignIn = {
                    navController.navigate(NavRoutes.SIGN_IN) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToMain = {
                    navController.navigate(NavRoutes.MAIN) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // 2. Màn hình Đăng Nhập
        composable(NavRoutes.SIGN_IN) {
            val viewModel: SignInViewModel = hiltViewModel()
            SignInScreen(
                viewModel = viewModel,
                onSignInSuccess = {
                    navController.navigate(NavRoutes.MAIN) {
                        popUpTo(NavRoutes.SIGN_IN) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    // Tạm thời để trống, làm màn Login trước
                }
            )
        }

        // 3. Màn hình Chính (Danh sách Chat/Bạn bè)
        composable(NavRoutes.MAIN) {
            MainScreen(
                onNavigateToChat = { friend ->
                    navController.navigate(
                        chatDetailRoute(
                            chatRoomUUID = friend.chatRoomUUID,
                            friendUUID = friend.userUUID,
                            registerUUID = friend.registerUUID,
                            oneSignalUserId = friend.oneSignalUserId
                        )
                    )
                },
                onNavigateToSignIn = {
                    navController.navigate(NavRoutes.SIGN_IN) {
                        popUpTo(NavRoutes.MAIN) { inclusive = true }
                    }
                }
            )
        }

        // 4. Màn hình Nhắn tin chi tiết
        composable(NavRoutes.CHAT_DETAIL) { backStackEntry ->
            val chatRoomUUID = backStackEntry.arguments?.getString("chatRoomUUID")?.let(Uri::decode).orEmpty()
            val friendUUID = backStackEntry.arguments?.getString("friendUUID")?.let(Uri::decode).orEmpty()
            val registerUUID = backStackEntry.arguments?.getString("registerUUID")?.let(Uri::decode).orEmpty()
            val oneSignalUserId = backStackEntry.arguments?.getString("oneSignalUserId")?.let(Uri::decode).orEmpty()
            val viewModel: ChatDetailViewModel = hiltViewModel()

            ChatDetailScreen(
                viewModel = viewModel,
                chatRoomUUID = chatRoomUUID,
                friendUUID = friendUUID,
                registerUUID = registerUUID,
                oneSignalUserId = oneSignalUserId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}