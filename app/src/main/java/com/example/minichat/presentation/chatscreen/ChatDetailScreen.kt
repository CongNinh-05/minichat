package com.example.minichat.presentation.chatscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.minichat.domain.model.ChatMessage
import com.example.minichat.utils.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    viewModel: ChatDetailViewModel,
    chatRoomUUID: String,
    friendUUID: String,
    registerUUID: String,
    oneSignalUserId: String,
    onNavigateBack: () -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showUnfriendDialog by remember { mutableStateOf(false) }

    val messagesState by viewModel.messages.collectAsState()
    val opponentProfileState by viewModel.opponentProfile.collectAsState()
    val blockFriendState by viewModel.blockFriendState.collectAsState()
    val currentUserUUID = viewModel.currentUserUUID

    LaunchedEffect(chatRoomUUID, friendUUID, registerUUID) {
        if (chatRoomUUID.isNotBlank() && friendUUID.isNotBlank() && registerUUID.isNotBlank()) {
            viewModel.loadOpponentProfile(friendUUID)
            viewModel.loadMessages(chatRoomUUID, friendUUID, registerUUID)
        }
    }

    LaunchedEffect(blockFriendState) {
        if (blockFriendState is Response.Success && (blockFriendState as Response.Success).data) {
            onNavigateBack()
        }
    }

    if (showBlockDialog) {
        ConfirmFriendActionDialog(
            title = "Chặn người bạn?",
            message = "Bạn chắc chắn muốn chặn người này không?",
            confirmText = "Chặn",
            onConfirm = {
                viewModel.blockFriend(registerUUID)
                showBlockDialog = false
            },
            onDismiss = { showBlockDialog = false }
        )
    }

    if (showUnfriendDialog) {
        ConfirmFriendActionDialog(
            title = "Hủy kết bạn?",
            message = "Bạn chắc chắn muốn hủy kết bạn với người này không?",
            confirmText = "Hủy kết bạn",
            onConfirm = {
                viewModel.blockFriend(registerUUID)
                showUnfriendDialog = false
            },
            onDismiss = { showUnfriendDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ChatHeader(
            friendEmail = when (opponentProfileState) {
                is Response.Success -> (opponentProfileState as Response.Success).data.userEmail
                is Response.Error -> "Không tải được hồ sơ"
                else -> "Đang tải..."
            },
            onBackClick = onNavigateBack,
            onBlockClick = { showBlockDialog = true },
            onUnfriendClick = { showUnfriendDialog = true }
        )

        when (messagesState) {
            is Response.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is Response.Success -> {
                val messages = (messagesState as Response.Success).data
                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Chưa có tin nhắn. Hãy bắt đầu cuộc trò chuyện!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        reverseLayout = true
                    ) {
                        items(messages.reversed()) { message ->
                            ChatMessageItem(
                                message = message,
                                isCurrentUser = message.profileUUID == currentUserUUID
                            )
                        }
                    }
                }
            }
            is Response.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Lỗi tải tin nhắn",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        ChatMessageInput(
            messageInput = messageInput,
            onMessageChange = { messageInput = it },
            onSendClick = {
                val content = messageInput.trim()
                if (content.isNotEmpty()) {
                    viewModel.sendMessage(
                        chatRoomUUID = chatRoomUUID,
                        messageContent = content,
                        registerUUID = registerUUID,
                        oneSignalUserId = oneSignalUserId
                    )
                    messageInput = ""
                }
            }
        )
    }
}

@Composable
private fun ConfirmFriendActionDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatHeader(
    friendEmail: String,
    onBackClick: () -> Unit,
    onBlockClick: () -> Unit,
    onUnfriendClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Column {
                Text(
                    text = friendEmail,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Hoạt động",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Quay lại")
            }
        },
        actions = {
            IconButton(onClick = { showMenu = true }) {
                Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Tùy chọn")
            }
            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                DropdownMenuItem(
                    text = { Text("Hủy kết bạn") },
                    onClick = {
                        onUnfriendClick()
                        showMenu = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Chặn") },
                    onClick = {
                        onBlockClick()
                        showMenu = false
                    }
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    isCurrentUser: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isCurrentUser) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = message.message,
                    color = if (isCurrentUser) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.date)),
                    color = if (isCurrentUser) {
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun ChatMessageInput(
    messageInput: String,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = messageInput,
            onValueChange = onMessageChange,
            placeholder = { Text("Tin nhắn...") },
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = onSendClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Gửi",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}
