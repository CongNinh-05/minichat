package com.example.minichat.domain.usecases.chat

data class ChatUseCases(
    val insertMessageToFirebase : InsertMessageToFirebase,
    val loadMessagesFromFirebase : LoadMessagesFromFirebase,
    val loadOpponentProfileFromFirebase : LoadOpponentProfileFromFirebase,
    val blockFriendToFirebase : BlockFriendToFirebase
)
