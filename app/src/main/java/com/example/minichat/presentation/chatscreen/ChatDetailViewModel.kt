package com.example.minichat.presentation.chatscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minichat.domain.model.ChatMessage
import com.example.minichat.domain.model.User
import com.example.minichat.domain.usecases.chat.BlockFriendToFirebase
import com.example.minichat.domain.usecases.chat.InsertMessageToFirebase
import com.example.minichat.domain.usecases.chat.LoadMessagesFromFirebase
import com.example.minichat.domain.usecases.chat.LoadOpponentProfileFromFirebase
import com.example.minichat.utils.Response
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatDetailViewModel @Inject constructor(
    private val loadMessagesFromFirebase: LoadMessagesFromFirebase,
    private val loadOpponentProfileFromFirebase: LoadOpponentProfileFromFirebase,
    private val insertMessageToFirebase: InsertMessageToFirebase,
    private val blockFriendToFirebase: BlockFriendToFirebase,
    private val auth: FirebaseAuth
) : ViewModel() {
    val currentUserUUID: String
        get() = auth.currentUser?.uid.orEmpty()

    // State flow để lưu danh sách tin nhắn
    private val _messages = MutableStateFlow<Response<List<ChatMessage>>>(Response.Loading)
    val messages: StateFlow<Response<List<ChatMessage>>> = _messages

    // State flow để lưu thông tin hồ sơ của người bạn
    private val _opponentProfile = MutableStateFlow<Response<User>>(Response.Loading)
    val opponentProfile: StateFlow<Response<User>> = _opponentProfile

    // State flow để theo dõi việc gửi tin nhắn
    private val _sendMessageState = MutableStateFlow<Response<Boolean>>(Response.Success(false))
    val sendMessageState: StateFlow<Response<Boolean>> = _sendMessageState

    // State flow để theo dõi việc chặn bạn
    private val _blockFriendState = MutableStateFlow<Response<Boolean>>(Response.Success(false))
    val blockFriendState: StateFlow<Response<Boolean>> = _blockFriendState

    /**
     * Tải danh sách tin nhắn từ phòng chat với bạn cụ thể
     * @param chatRoomUUID ID của phòng chat
     * @param opponentUUID ID của người bạn
     * @param registerUUID ID của người dùng hiện tại
     */
    fun loadMessages(chatRoomUUID: String, opponentUUID: String, registerUUID: String) {
        viewModelScope.launch {
            loadMessagesFromFirebase(chatRoomUUID, opponentUUID, registerUUID)
                .collect { response ->
                    _messages.value = response
                }
        }
    }

    /**
     * Tải thông tin hồ sơ của người bạn
     * @param opponentUUID ID của người bạn
     */
    fun loadOpponentProfile(opponentUUID: String) {
        viewModelScope.launch {
            loadOpponentProfileFromFirebase(opponentUUID)
                .collect { response ->
                    _opponentProfile.value = response
                }
        }
    }

    /**
     * Gửi tin nhắn đến phòng chat
     * @param chatRoomUUID ID của phòng chat
     * @param messageContent Nội dung tin nhắn
     * @param registerUUID ID của người dùng hiện tại
     * @param oneSignalUserId ID OneSignal cho push notification
     */
    fun sendMessage(
        chatRoomUUID: String,
        messageContent: String,
        registerUUID: String,
        oneSignalUserId: String
    ) {
        if (messageContent.isEmpty()) return
        viewModelScope.launch {
            insertMessageToFirebase(
                chatRoomUUID, messageContent, registerUUID, oneSignalUserId
            ).collect { response ->
                _sendMessageState.value = response
            }
        }
    }

    /**
     * Chặn người bạn (hủy kết bạn)
     * @param registerUUID ID của người bạn cần chặn
     */
    fun blockFriend(registerUUID: String) {
        viewModelScope.launch {
            blockFriendToFirebase(registerUUID)
                .collect { response ->
                    _blockFriendState.value = response
                }
        }
    }

    /**
     * Reset trạng thái gửi tin nhắn
     */
    fun resetSendMessageState() {
        _sendMessageState.value = Response.Success(false)
    }

    /**
     * Reset trạng thái chặn bạn
     */
    fun resetBlockFriendState() {
        _blockFriendState.value = Response.Success(false)
    }
}
