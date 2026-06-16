package com.example.minichat.presentation.profilescreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.example.minichat.domain.model.User
import com.example.minichat.domain.usecases.profile.CreateOrUpdateProfileToFirebase
import com.example.minichat.domain.usecases.profile.LoadProfileFromFirebase
import com.example.minichat.domain.usecases.profile.SetUserStatusToFirebase
import com.example.minichat.domain.usecases.profile.SignOut
import com.example.minichat.domain.usecases.profile.UploadPictureToFirebase
import com.example.minichat.utils.Response
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val loadProfileFromFirebase: LoadProfileFromFirebase,
    private val uploadPictureToFirebase: UploadPictureToFirebase,
    private val createOrUpdateProfileToFirebase: CreateOrUpdateProfileToFirebase,
    private val setUserStatusToFirebase: SetUserStatusToFirebase,
    private val signOut: SignOut
) : ViewModel() {
    // State flow để lưu thông tin hồ sơ người dùng
    private val _userProfile = MutableStateFlow<Response<User>>(Response.Loading)
    val userProfile: StateFlow<Response<User>> = _userProfile

    // State flow để theo dõi việc tải hình ảnh
    private val _uploadImageState = MutableStateFlow<Response<String>>(Response.Success(""))
    val uploadImageState: StateFlow<Response<String>> = _uploadImageState

    // State flow để theo dõi việc cập nhật hồ sơ
    private val _updateProfileState = MutableStateFlow<Response<Boolean>>(Response.Success(false))
    val updateProfileState: StateFlow<Response<Boolean>> = _updateProfileState

    // State flow để theo dõi việc đăng xuất
    private val _signOutState = MutableStateFlow<Response<Boolean>>(Response.Success(false))
    val signOutState: StateFlow<Response<Boolean>> = _signOutState

    init {
        loadUserProfile()
    }

    /**
     * Tải thông tin hồ sơ người dùng hiện tại từ Firestore
     */
    fun loadUserProfile() {
        viewModelScope.launch {
            loadProfileFromFirebase().collect { response ->
                _userProfile.value = response
            }
        }
    }

    /**
     * Tải hình ảnh đại diện lên Firebase Storage
     * @param imageUri URI của hình ảnh muốn tải lên
     */
    fun uploadProfileImage(imageUri: Uri) {
        viewModelScope.launch {
            uploadPictureToFirebase(imageUri).collect { response ->
                _uploadImageState.value = response
                // Nếu tải lên thành công, cập nhật URL hình ảnh trong hồ sơ
                if (response is Response.Success) {
                    val currentProfile = (_userProfile.value as? Response.Success)?.data
                    if (currentProfile != null) {
                        currentProfile.userProfilePictureUrl = response.data
                        updateUserProfile(currentProfile)
                    }
                }
            }
        }
    }

    /**
     * Cập nhật thông tin hồ sơ người dùng
     * @param user Dữ liệu người dùng cần cập nhật
     */
    fun updateUserProfile(user: User) {
        viewModelScope.launch {
            createOrUpdateProfileToFirebase(user).collect { response ->
                _updateProfileState.value = response
                if (response is Response.Success && response.data) {
                    loadUserProfile()
                }
            }
        }
    }

    /**
     * Cập nhật tiểu sử người dùng
     * @param newBio Tiểu sử mới
     */
    fun updateBio(newBio: String) {
        val currentProfile = (_userProfile.value as? Response.Success)?.data
        if (currentProfile != null) {
            currentProfile.userBio = newBio
            updateUserProfile(currentProfile)
        }
    }

    /**
     * Đăng xuất tài khoản
     */
    fun logOut() {
        viewModelScope.launch {
            signOut().collect { response ->
                _signOutState.value = response
            }
        }
    }

    /**
     * Reset các trạng thái
     */
    fun resetStates() {
        _uploadImageState.value = Response.Success("")
        _updateProfileState.value = Response.Success(false)
        _signOutState.value = Response.Success(false)
    }
}
