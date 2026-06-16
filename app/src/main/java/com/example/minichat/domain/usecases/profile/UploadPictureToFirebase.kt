package com.example.minichat.domain.usecases.profile

import android.net.Uri
import com.example.minichat.domain.repository.ProfileRepository
import javax.inject.Inject

class UploadPictureToFirebase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(url: Uri) = profileRepository.uploadPictureToFirebase(url)
}