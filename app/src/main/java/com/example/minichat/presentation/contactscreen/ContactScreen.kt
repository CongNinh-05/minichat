package com.example.minichat.presentation.contactscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.minichat.domain.model.FriendListRegister
import com.example.minichat.domain.model.User
import com.example.minichat.utils.Response

@Composable
fun ContactScreen(
    viewModel: ContactViewModel
) {
    var searchQuery by remember { mutableStateOf("") }

    val searchResult by viewModel.searchResult.collectAsState()
    val pendingRequests by viewModel.pendingRequests.collectAsState()
    val sendFriendRequestState by viewModel.sendFriendRequestState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = "Liên hệ",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(16.dp)
        )

        SearchContactBar(
            searchQuery = searchQuery,
            onSearchChange = {
                searchQuery = it
                viewModel.searchUser(it)
            }
        )

        if (searchQuery.isNotBlank()) {
            SearchResultsSection(
                searchResult = searchResult,
                sendFriendRequestState = sendFriendRequestState,
                onSendFriendRequest = { user ->
                    viewModel.sendFriendRequest(user.userEmail, user.profileUUID, user.oneSignalUserId)
                }
            )
        } else {
            PendingRequestsSection(
                pendingRequests = pendingRequests,
                onAccept = { registerUUID -> viewModel.acceptFriendRequest(registerUUID) },
                onReject = { registerUUID -> viewModel.rejectFriendRequest(registerUUID) }
            )
        }
    }
}

@Composable
fun SearchContactBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text("Tìm bạn bè bằng email hoặc số điện thoại") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Tìm kiếm",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
    )
}

@Composable
fun SearchResultsSection(
    searchResult: Response<User?>,
    sendFriendRequestState: Response<Boolean>,
    onSendFriendRequest: (User) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Kết quả tìm kiếm",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        when (searchResult) {
            is Response.Loading -> FullScreenMessage { CircularProgressIndicator() }
            is Response.Success -> {
                val user = searchResult.data
                if (user != null) {
                    SearchResultCard(
                        user = user,
                        sendFriendRequestState = sendFriendRequestState,
                        onAddClick = { onSendFriendRequest(user) }
                    )
                } else {
                    FullScreenMessage {
                        Text(
                            text = "Không tìm thấy người dùng",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            is Response.Error -> FullScreenMessage {
                Text(
                    text = "Lỗi: ${searchResult.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun SearchResultCard(
    user: User,
    sendFriendRequestState: Response<Boolean>,
    onAddClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    label = user.userName.ifBlank { user.userEmail },
                    imageUrl = user.userProfilePictureUrl,
                    size = 56
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.userName.ifBlank { user.userEmail },
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = user.userEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (user.userPhoneNumber.isNotBlank()) {
                        Text(
                            text = user.userPhoneNumber,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = onAddClick,
                enabled = sendFriendRequestState !is Response.Loading,
                shape = RoundedCornerShape(8.dp)
            ) {
                if (sendFriendRequestState is Response.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Thêm bạn", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Thêm")
                }
            }
        }
    }

    when (sendFriendRequestState) {
        is Response.Success -> if (sendFriendRequestState.data) {
            Text(
                text = "Đã gửi lời mời kết bạn",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        is Response.Error -> Text(
            text = sendFriendRequestState.message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
        else -> Unit
    }
}

@Composable
fun PendingRequestsSection(
    pendingRequests: Response<List<FriendListRegister>>,
    onAccept: (String) -> Unit,
    onReject: (String) -> Unit
) {
    when (pendingRequests) {
        is Response.Loading -> FullScreenMessage { CircularProgressIndicator() }
        is Response.Success -> {
            val requests = pendingRequests.data
            if (requests.isEmpty()) {
                FullScreenMessage {
                    Text(
                        text = "Không có yêu cầu kết bạn đang chờ",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    item {
                        Text(
                            text = "Yêu cầu kết bạn (${requests.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                    items(requests) { request ->
                        PendingRequestCard(
                            request = request,
                            onAccept = { onAccept(request.registerUUID) },
                            onReject = { onReject(request.registerUUID) }
                        )
                    }
                }
            }
        }
        is Response.Error -> FullScreenMessage {
            Text(
                text = "Lỗi: ${pendingRequests.message}",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun PendingRequestCard(
    request: FriendListRegister,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(label = request.requesterEmail, imageUrl = "", size = 48)

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = request.requesterEmail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onAccept,
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Chấp nhận", tint = MaterialTheme.colorScheme.primary)
                }

                IconButton(
                    onClick = onReject,
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Từ chối", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun UserAvatar(
    label: String,
    imageUrl: String,
    size: Int
) {
    Surface(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape),
        color = MaterialTheme.colorScheme.primary
    ) {
        if (imageUrl.isNotBlank()) {
            AsyncImage(model = imageUrl, contentDescription = "Avatar", modifier = Modifier.fillMaxSize())
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = label.firstOrNull()?.uppercase() ?: "?",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (size >= 56) 24.sp else 20.sp
                )
            }
        }
    }
}

@Composable
private fun FullScreenMessage(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        content()
    }
}
