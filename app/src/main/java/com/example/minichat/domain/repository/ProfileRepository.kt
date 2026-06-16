package com.example.minichat.domain.repository

import android.net.Uri
import com.example.minichat.domain.model.User
import com.example.minichat.domain.model.UserStatus
import com.example.minichat.utils.Response
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    suspend fun signOut(): Flow<Response<Boolean>>
    suspend fun uploadPictureToFirebase(url: Uri): Flow<Response<String>>
    suspend fun createOrUpdateProfileToFirebase(user: User): Flow<Response<Boolean>>
    suspend fun loadProfileFromFirebase(): Flow<Response<User>>
    suspend fun setUserStatusToFirebase(userStatus: UserStatus): Flow<Response<Boolean>>
}
