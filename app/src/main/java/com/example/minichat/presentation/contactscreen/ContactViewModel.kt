package com.example.minichat.presentation.contactscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minichat.core.Constants.NO_CHATROOM_IN_FIREBASE_DATABASE
import com.example.minichat.domain.model.FriendListRegister
import com.example.minichat.domain.model.User
import com.example.minichat.domain.usecases.userlist.AcceptPendingFriendRequestToFirebase
import com.example.minichat.domain.usecases.userlist.CheckChatRoomExistedFromFirebase
import com.example.minichat.domain.usecases.userlist.CheckFriendListRegisterIsExistedFromFirebase
import com.example.minichat.domain.usecases.userlist.CreateChatRoomToFirebase
import com.example.minichat.domain.usecases.userlist.CreateFriendListRegisterToFirebase
import com.example.minichat.domain.usecases.userlist.LoadPendingFriendRequestListFromFirebase
import com.example.minichat.domain.usecases.userlist.RejectPendingFriendRequestToFirebase
import com.example.minichat.domain.usecases.userlist.SearchUserFromFirebase
import com.example.minichat.utils.Response
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val searchUserFromFirebase: SearchUserFromFirebase,
    private val loadPendingFriendRequestListFromFirebase: LoadPendingFriendRequestListFromFirebase,
    private val checkFriendListRegisterIsExistedFromFirebase: CheckFriendListRegisterIsExistedFromFirebase,
    private val checkChatRoomExistedFromFirebase: CheckChatRoomExistedFromFirebase,
    private val createChatRoomToFirebase: CreateChatRoomToFirebase,
    private val createFriendListRegisterToFirebase: CreateFriendListRegisterToFirebase,
    private val acceptPendingFriendRequestToFirebase: AcceptPendingFriendRequestToFirebase,
    private val rejectPendingFriendRequestToFirebase: RejectPendingFriendRequestToFirebase
) : ViewModel() {
    private val _searchResult = MutableStateFlow<Response<User?>>(Response.Success(null))
    val searchResult: StateFlow<Response<User?>> = _searchResult

    private val _pendingRequests = MutableStateFlow<Response<List<FriendListRegister>>>(Response.Loading)
    val pendingRequests: StateFlow<Response<List<FriendListRegister>>> = _pendingRequests

    private val _sendFriendRequestState = MutableStateFlow<Response<Boolean>>(Response.Success(false))
    val sendFriendRequestState: StateFlow<Response<Boolean>> = _sendFriendRequestState

    private val _acceptFriendRequestState = MutableStateFlow<Response<Boolean>>(Response.Success(false))
    val acceptFriendRequestState: StateFlow<Response<Boolean>> = _acceptFriendRequestState

    private val _rejectFriendRequestState = MutableStateFlow<Response<Boolean>>(Response.Success(false))
    val rejectFriendRequestState: StateFlow<Response<Boolean>> = _rejectFriendRequestState

    init {
        loadPendingRequests()
    }

    fun searchUser(query: String) {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isEmpty()) {
            _searchResult.value = Response.Success(null)
            return
        }

        viewModelScope.launch {
            searchUserFromFirebase(normalizedQuery).collect { response ->
                _searchResult.value = response
            }
        }
    }

    fun loadPendingRequests() {
        viewModelScope.launch {
            loadPendingFriendRequestListFromFirebase().collect { response ->
                _pendingRequests.value = response
            }
        }
    }

    fun sendFriendRequest(
        acceptorEmail: String,
        acceptorUUID: String,
        acceptorOneSignalUserId: String
    ) {
        viewModelScope.launch {
            _sendFriendRequestState.value = Response.Loading

            checkFriendListRegisterIsExistedFromFirebase(acceptorEmail, acceptorUUID)
                .collect { checkResponse ->
                    when (checkResponse) {
                        is Response.Success -> {
                            _sendFriendRequestState.value =
                                Response.Error("Da gui yeu cau ket ban hoac da la ban be")
                        }
                        is Response.Error -> {
                            val chatRoomUUID = getOrCreateChatRoom(acceptorUUID)
                            if (chatRoomUUID.isBlank()) return@collect

                            createFriendListRegisterToFirebase(
                                chatRoomUUID = chatRoomUUID,
                                acceptorEmail = acceptorEmail,
                                acceptorUUID = acceptorUUID,
                                acceptorOneSignalUserId = acceptorOneSignalUserId
                            ).collect { friendResponse ->
                                _sendFriendRequestState.value = friendResponse
                            }
                        }
                        else -> Unit
                    }
                }
        }
    }

    private suspend fun getOrCreateChatRoom(acceptorUUID: String): String {
        var chatRoomUUID = ""
        checkChatRoomExistedFromFirebase(acceptorUUID).collect { response ->
            when (response) {
                is Response.Success -> {
                    chatRoomUUID = if (response.data == NO_CHATROOM_IN_FIREBASE_DATABASE) {
                        createChatRoom(acceptorUUID)
                    } else {
                        response.data
                    }
                }
                is Response.Error -> chatRoomUUID = createChatRoom(acceptorUUID)
                else -> Unit
            }
        }
        return chatRoomUUID
    }

    private suspend fun createChatRoom(acceptorUUID: String): String {
        var chatRoomUUID = ""
        createChatRoomToFirebase(acceptorUUID).collect { response ->
            when (response) {
                is Response.Success -> chatRoomUUID = response.data
                is Response.Error -> _sendFriendRequestState.value = response
                else -> Unit
            }
        }
        return chatRoomUUID
    }

    fun acceptFriendRequest(registerUUID: String) {
        viewModelScope.launch {
            acceptPendingFriendRequestToFirebase(registerUUID)
                .collect { response ->
                    _acceptFriendRequestState.value = response
                    if (response is Response.Success && response.data) {
                        loadPendingRequests()
                    }
                }
        }
    }

    fun rejectFriendRequest(registerUUID: String) {
        viewModelScope.launch {
            rejectPendingFriendRequestToFirebase(registerUUID)
                .collect { response ->
                    _rejectFriendRequestState.value = response
                    if (response is Response.Success && response.data) {
                        loadPendingRequests()
                    }
                }
        }
    }

    fun resetStates() {
        _searchResult.value = Response.Success(null)
        _sendFriendRequestState.value = Response.Success(false)
        _acceptFriendRequestState.value = Response.Success(false)
        _rejectFriendRequestState.value = Response.Success(false)
    }
}
