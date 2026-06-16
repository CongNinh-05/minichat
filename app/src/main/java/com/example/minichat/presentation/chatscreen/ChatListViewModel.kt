package com.example.minichat.presentation.chatscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minichat.domain.model.FriendListRow
import com.example.minichat.domain.usecases.userlist.LoadAcceptedFriendRequestListFromFirebase
import com.example.minichat.utils.Response
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val loadAcceptedFriendRequestListFromFirebase: LoadAcceptedFriendRequestListFromFirebase
) : ViewModel() {
    // State flow để lưu danh sách bạn bè đã kết bạn
    private val _friendList = MutableStateFlow<Response<List<FriendListRow>>>(Response.Loading)
    val friendList: StateFlow<Response<List<FriendListRow>>> = _friendList

    init {
        loadFriendList()
    }

    /**
     * Tải danh sách bạn bè đã chấp nhận lời mời kết bạn
     * Hiển thị tất cả các bạn bè có sẵn để chat
     */
    fun loadFriendList() {
        viewModelScope.launch {
            loadAcceptedFriendRequestListFromFirebase().collect { response ->
                _friendList.value = response
            }
        }
    }

    /**
     * Làm mới danh sách bạn bè
     */
    fun refreshFriendList() {
        loadFriendList()
    }
}
