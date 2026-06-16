package com.example.minichat.data.repositoryImpl

import com.example.minichat.core.Constants.ERROR_MESSAGE
import com.example.minichat.domain.model.ChatMessage
import com.example.minichat.domain.model.FriendStatus
import com.example.minichat.domain.model.MessageStatus
import com.example.minichat.domain.repository.ChatRepository
import com.example.minichat.utils.Response
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase
) : ChatRepository {
    override suspend fun insertMessageToFirebase(
        chatRoomUUID: String,
        messageContent: String,
        registerUUID: String,
        oneSignalUserId: String
    ): Flow<Response<Boolean>> = flow {
        try {
            emit(Response.Loading)
            val userUUID = auth.currentUser?.uid ?: throw Exception("User not logged in")
            val messageUUID = UUID.randomUUID().toString()

            val message = ChatMessage(
                profileUUID = userUUID,
                message = messageContent,
                date = System.currentTimeMillis(),
                status = MessageStatus.RECEIVED.toString()
            )

            val databaseRefForLastMessage =
                database.reference.child("Friend_List").child(registerUUID)
                    .child("lastMessage")
            databaseRefForLastMessage.setValue(message).await()

            val databaseRefForChatMessage =
                database.reference.child("Chat_Rooms").child(chatRoomUUID)
                    .child(messageUUID)
            databaseRefForChatMessage.setValue(message).await()

            emit(Response.Success(true))
        } catch (e: Exception) {
            emit(Response.Error(e.message ?: ERROR_MESSAGE))
        }
    }

    override suspend fun loadMessagesFromFirebase(
        chatRoomUUID: String,
        opponentUUID: String,
        registerUUID: String
    ): Flow<Response<List<ChatMessage>>> = callbackFlow {
        try {
            this@callbackFlow.trySendBlocking(Response.Loading)
            val userUUID = auth.currentUser?.uid

            val databaseRefForMessageStatus =
                database.getReference("Friend_List").child(registerUUID)
                    .child("lastMessage")
            val lastMessageProfileUUID =
                databaseRefForMessageStatus.child("profileUUID").get().await().value as? String

            if (!lastMessageProfileUUID.isNullOrBlank() && lastMessageProfileUUID != userUUID) {
                databaseRefForMessageStatus.child("status").setValue(MessageStatus.READ.toString())
            }
            val databaseRefForLoadMessages =
                database.getReference("Chat_Rooms").child(chatRoomUUID)

            val postListener =
                databaseRefForLoadMessages.addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val messageList = arrayListOf<ChatMessage>()
                        var unReadMessageKeys = listOf<String>()

                        val job2 = launch {
                            snapshot.children.forEach {
                                if (it.value?.javaClass != Boolean::class.java) {
                                    val chatMessage = it.getValue(ChatMessage::class.java)
                                    if (chatMessage != null) {
                                        messageList.add(chatMessage)

                                        if (chatMessage.profileUUID != userUUID && chatMessage.status == MessageStatus.RECEIVED.toString()) {
                                            unReadMessageKeys =
                                                unReadMessageKeys + it.key.toString()
                                        }
                                    }
                                }
                            }
                            messageList.sortBy { it.date }
                            this@callbackFlow.trySendBlocking(Response.Success(messageList))
                        }
                        job2.invokeOnCompletion {
                            for (i in unReadMessageKeys) {
                                databaseRefForLoadMessages.child(i).updateChildren(
                                    mapOf(
                                        Pair(
                                            "/status/",
                                            MessageStatus.READ.toString()
                                        )
                                    )
                                )
                            }
                        }
                        messageList.clear()
                    }

                    override fun onCancelled(error: DatabaseError) {
                        this@callbackFlow.trySendBlocking(Response.Error(error.message))
                    }
                })
            awaitClose {
                databaseRefForLoadMessages.removeEventListener(postListener)
                channel.close()
                cancel()
            }
        } catch (e: Exception) {
            this@callbackFlow.trySendBlocking(Response.Error(e.message ?: ERROR_MESSAGE))
        }
    }

    override suspend fun loadOpponentProfileFromFirebase(opponentUUID: String): Flow<Response<com.example.minichat.domain.model.User>> =
        callbackFlow {
            try {
                this@callbackFlow.trySendBlocking(Response.Loading)

                val databaseReference =
                    database.getReference("Profiles").child(opponentUUID).child("profile")

                databaseReference.addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val user = snapshot.getValue(com.example.minichat.domain.model.User::class.java)
                        if (user != null) {
                            this@callbackFlow.trySendBlocking(Response.Success(user))
                        } else {
                            this@callbackFlow.trySendBlocking(Response.Error("Profile not found"))
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        this@callbackFlow.trySendBlocking(Response.Error(error.message))
                    }
                })
            } catch (e: Exception) {
                this@callbackFlow.trySendBlocking(Response.Error(e.message ?: ERROR_MESSAGE))
            }

            awaitClose {
                channel.close()
                cancel()
            }
        }

    override suspend fun blockFriendToFirebase(registerUUID: String): Flow<Response<Boolean>> =
        callbackFlow {
            try {
                this@callbackFlow.trySendBlocking(Response.Loading)

                val myUUID = auth.currentUser?.uid

                val databaseReference =
                    database.getReference("Friend_List").child(registerUUID)

                val childUpdates = mutableMapOf<String, Any>()
                childUpdates["/status/"] = FriendStatus.BLOCKED.toString()
                childUpdates["/blockedby/"] = myUUID.toString()

                databaseReference.updateChildren(childUpdates).await()

                this@callbackFlow.trySendBlocking(Response.Success(true))

            } catch (e: Exception) {
                this@callbackFlow.trySendBlocking(Response.Error(e.message ?: ERROR_MESSAGE))
            }

            awaitClose {
                channel.close()
                cancel()
            }
        }
}