package com.example.minichat.domain.usecases.profile

data class ProfileUseCases(
    val signOut : SignOut,
    val uploadPictureToFirebase : UploadPictureToFirebase,
    val createOrUpdateProfileToFirebase : CreateOrUpdateProfileToFirebase,
    val loadProfileFromFirebase : LoadProfileFromFirebase,
    val setUserStatusToFirebase : SetUserStatusToFirebase
)

