package com.example.minichat.presentation.mainscreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.minichat.domain.model.FriendListRow
import com.example.minichat.presentation.chatscreen.ChatListScreen
import com.example.minichat.presentation.chatscreen.ChatListViewModel
import com.example.minichat.presentation.contactscreen.ContactScreen
import com.example.minichat.presentation.contactscreen.ContactViewModel
import com.example.minichat.presentation.profilescreen.ProfileScreen
import com.example.minichat.presentation.profilescreen.ProfileViewModel

enum class BottomNavItem(val title: String) {
    CHAT("Tin nhắn"),
    CONTACT("Liên hệ"),
    PROFILE("Hồ sơ")
}

@Composable
fun MainScreen(
    onNavigateToChat: (FriendListRow) -> Unit,
    onNavigateToSignIn: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(BottomNavItem.CHAT) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Content - fills remaining space
        Box(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            when (selectedTab) {
                BottomNavItem.CHAT -> {
                    val viewModel: ChatListViewModel = hiltViewModel()
                    ChatListScreen(
                        viewModel = viewModel,
                        onFriendClick = { friend ->
                            onNavigateToChat(friend)
                        }
                    )
                }
                BottomNavItem.CONTACT -> {
                    val viewModel: ContactViewModel = hiltViewModel()
                    ContactScreen(viewModel = viewModel)
                }
                BottomNavItem.PROFILE -> {
                    val viewModel: ProfileViewModel = hiltViewModel()
                    ProfileScreen(
                        viewModel = viewModel,
                        onNavigateToSignIn = onNavigateToSignIn
                    )
                }
            }
        }

        // Bottom Navigation - fixed at bottom
        NavigationBar {
            BottomNavItem.values().forEach { item ->
                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = when (item) {
                                BottomNavItem.CHAT -> Icons.Default.ChatBubble
                                BottomNavItem.CONTACT -> Icons.Default.Contacts
                                BottomNavItem.PROFILE -> Icons.Default.Person
                            },
                            contentDescription = item.title
                        )
                    },
                    label = { Text(item.title) },
                    selected = selectedTab == item,
                    onClick = { selectedTab = item }
                )
            }
        }
    }
}
