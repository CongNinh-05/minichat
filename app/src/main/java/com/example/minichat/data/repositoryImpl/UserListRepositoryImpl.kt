package com.example.minichat.data.repositoryImpl

import com.example.minichat.core.Constants.ERROR_MESSAGE
import com.example.minichat.core.Constants.NO_CHATROOM_IN_FIREBASE_DATABASE
import com.example.minichat.domain.model.ChatMessage
import com.example.minichat.domain.model.FriendListRegister
import com.example.minichat.domain.model.FriendListRow
import com.example.minichat.domain.model.FriendStatus
import com.example.minichat.domain.model.User
import com.example.minichat.domain.repository.UserListRepository
import com.example.minichat.utils.Response
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.gson.Gson
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class UserListRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase,
) : UserListRepository {

    override suspend fun loadAcceptedFriendRequestListFromFirebase(): Flow<Response<List<FriendListRow>>> =
        callbackFlow {
            val myUUID = auth.currentUser?.uid ?: return@callbackFlow

            trySend(Response.Loading)

            val databaseReference = database.getReference("Friend_List")
            var hasData = false

            val eventListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    hasData = true
                    try {
                        val friendList = mutableListOf<FriendListRow>()

                        for (child in snapshot.children) {
                            val friendReg = child.getValue(FriendListRegister::class.java) ?: continue

                            if (
                                friendReg.status == FriendStatus.ACCEPTED.toString() &&
                                (friendReg.requesterUUID == myUUID || friendReg.acceptorUUID == myUUID)
                            ) {
                                val isRequester = friendReg.requesterUUID == myUUID
                                val opponentUUID = if (isRequester) friendReg.acceptorUUID else friendReg.requesterUUID

                                friendList.add(
                                    FriendListRow(
                                        chatRoomUUID = friendReg.chatRoomUUID,
                                        userEmail = if (isRequester) friendReg.acceptorEmail else friendReg.requesterEmail,
                                        userUUID = opponentUUID,
                                        oneSignalUserId = if (isRequester) friendReg.acceptorOneSignalUserId else friendReg.requesterOneSignalUserId,
                                        registerUUID = friendReg.registerUUID,
                                        userPictureUrl = "",
                                        lastMessage = friendReg.lastMessage
                                    )
                                )
                            }
                        }
                        sendFriendRowsWithProfiles(friendList) { response ->
                            trySend(response)
                        }
                    } catch (e: Exception) {
                        trySend(Response.Error(e.message ?: ERROR_MESSAGE))
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(Response.Error(error.message))
                }
            }

            try {
                // Sửa lỗi Legacy Long sang Duration (5000.milliseconds)
                val snapshot = withTimeoutOrNull(5000.milliseconds) {
                    databaseReference.get().await()
                }
                if (snapshot != null) {
                    hasData = true
                    val friendList = mutableListOf<FriendListRow>()
                    for (child in snapshot.children) {
                        val friendReg = child.getValue(FriendListRegister::class.java) ?: continue
                        if (
                            friendReg.status == FriendStatus.ACCEPTED.toString() &&
                            (friendReg.requesterUUID == myUUID || friendReg.acceptorUUID == myUUID)
                        ) {
                            val isRequester = friendReg.requesterUUID == myUUID
                            val opponentUUID = if (isRequester) friendReg.acceptorUUID else friendReg.requesterUUID
                            friendList.add(
                                FriendListRow(
                                    chatRoomUUID = friendReg.chatRoomUUID,
                                    userEmail = if (isRequester) friendReg.acceptorEmail else friendReg.requesterEmail,
                                    userUUID = opponentUUID,
                                    oneSignalUserId = if (isRequester) friendReg.acceptorOneSignalUserId else friendReg.requesterOneSignalUserId,
                                    registerUUID = friendReg.registerUUID,
                                    userPictureUrl = "",
                                    lastMessage = friendReg.lastMessage
                                )
                            )
                        }
                    }
                    sendFriendRowsWithProfiles(friendList) { response ->
                        trySend(response)
                    }
                } else if (!hasData) {
                    trySend(Response.Success(emptyList()))
                }
            } catch (e: Exception) {
                if (!hasData) {
                    trySend(Response.Error(e.message ?: ERROR_MESSAGE))
                }
            }

            databaseReference.addValueEventListener(eventListener)
            awaitClose { databaseReference.removeEventListener(eventListener) }
        }

    private fun sendFriendRowsWithProfiles(
        friendList: List<FriendListRow>,
        sendResponse: (Response<List<FriendListRow>>) -> Unit
    ) {
        if (friendList.isEmpty()) {
            sendResponse(Response.Success(emptyList()))
            return
        }

        database.getReference("Profiles").get()
            .addOnSuccessListener { snapshot ->
                val enrichedRows = friendList.map { row ->
                    val profile = snapshot.child(row.userUUID).child("profile").getValue(User::class.java)
                    row.copy(
                        userEmail = profile?.userEmail?.ifBlank { row.userEmail } ?: row.userEmail,
                        userPictureUrl = profile?.userProfilePictureUrl.orEmpty()
                    )
                }
                sendResponse(Response.Success(enrichedRows))
            }
            .addOnFailureListener {
                sendResponse(Response.Success(friendList))
            }
    }

    override suspend fun loadPendingFriendRequestListFromFirebase(): Flow<Response<List<FriendListRegister>>> =
        callbackFlow {
            val myUUID = auth.currentUser?.uid

            trySend(Response.Loading)

            val databaseReference = database.getReference("Friend_List")
            var hasData = false

            val postListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    hasData = true
                    try {
                        var resultList = listOf<FriendListRegister>()
                        for (child in snapshot.children) {
                            val friendReg = child.getValue(FriendListRegister::class.java)
                            if (friendReg?.status == FriendStatus.PENDING.toString() && friendReg.acceptorUUID == myUUID) {
                                resultList = resultList + friendReg
                            }
                        }
                        trySend(Response.Success(resultList))
                    } catch (e: Exception) {
                        trySend(Response.Error(e.message ?: ERROR_MESSAGE))
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(Response.Error(error.message))
                }
            }

            try {
                // Sửa lỗi Legacy Long sang Duration (5000.milliseconds)
                val snapshot = withTimeoutOrNull(5000.milliseconds) {
                    databaseReference.get().await()
                }
                if (snapshot != null) {
                    hasData = true
                    var resultList = listOf<FriendListRegister>()
                    for (child in snapshot.children) {
                        val friendReg = child.getValue(FriendListRegister::class.java)
                        if (friendReg?.status == FriendStatus.PENDING.toString() && friendReg.acceptorUUID == myUUID) {
                            resultList = resultList + friendReg
                        }
                    }
                    trySend(Response.Success(resultList))
                } else if (!hasData) {
                    trySend(Response.Success(emptyList()))
                }
            } catch (e: Exception) {
                if (!hasData) {
                    trySend(Response.Error(e.message ?: ERROR_MESSAGE))
                }
            }

            databaseReference.addValueEventListener(postListener)
            awaitClose {
                databaseReference.removeEventListener(postListener)
            }
        }

    override suspend fun searchUserFromFirebase(userEmail: String): Flow<Response<User?>> =
        callbackFlow {
            try {
                trySend(Response.Loading)
                val query = userEmail.trim()
                val currentUserUUID = auth.currentUser?.uid
                val databaseReference = database.getReference("Profiles")

                databaseReference.get().addOnSuccessListener { snapshot ->
                    try {
                        var foundUser: User? = null
                        for (child in snapshot.children) {
                            val user = child.child("profile").getValue(User::class.java)
                            val matchesEmail = user?.userEmail?.equals(query, ignoreCase = true) == true
                            val matchesPhone = user?.userPhoneNumber?.contains(query) == true
                            if (user != null && user.profileUUID != currentUserUUID && (matchesEmail || matchesPhone)) {
                                foundUser = user
                                break
                            }
                        }
                        trySend(Response.Success(foundUser))
                    } catch (e: Exception) {
                        trySend(Response.Error(e.message ?: ERROR_MESSAGE))
                    }
                }.addOnFailureListener { error ->
                    trySend(Response.Error(error.message ?: ERROR_MESSAGE))
                }

                awaitClose { }

            } catch (e: Exception) {
                trySend(Response.Error(e.message ?: ERROR_MESSAGE))
            }
        }

    override suspend fun checkChatRoomExistedFromFirebase(acceptorUUID: String): Flow<Response<String>> =
        callbackFlow {
            try {
                trySend(Response.Loading)

                val requesterUUID = auth.currentUser?.uid ?: return@callbackFlow

                val hashMapReqAcc = hashMapOf<String, String>()
                hashMapReqAcc[requesterUUID] = acceptorUUID

                val hashMapAccReq = hashMapOf<String, String>()
                hashMapAccReq[acceptorUUID] = requesterUUID

                val gson = Gson()
                val jsonReqAcc = gson.toJson(hashMapReqAcc)
                val jsonAccReq = gson.toJson(hashMapAccReq)

                val databaseReference = database.getReference("Chat_Rooms")

                databaseReference.get().addOnSuccessListener { snapshot ->
                    try {
                        var keyList = listOf<String>()
                        for (child in snapshot.children) {
                            keyList = keyList + (child.key ?: "")
                        }

                        val chatRoomUUID = when {
                            keyList.contains(jsonReqAcc) -> {
                                val hashMap = hashMapOf<String, Any>()
                                hashMap[requesterUUID] = acceptorUUID
                                gson.toJson(hashMap)
                            }
                            keyList.contains(jsonAccReq) -> {
                                val hashMap = hashMapOf<String, Any>()
                                hashMap[acceptorUUID] = requesterUUID
                                gson.toJson(hashMap)
                            }
                            else -> NO_CHATROOM_IN_FIREBASE_DATABASE
                        }

                        trySend(Response.Success(chatRoomUUID))
                    } catch (e: Exception) {
                        trySend(Response.Error(e.message ?: ERROR_MESSAGE))
                    }
                }.addOnFailureListener { error ->
                    trySend(Response.Error(error.message ?: ERROR_MESSAGE))
                }

                awaitClose { }

            } catch (e: Exception) {
                trySend(Response.Error(e.message ?: ERROR_MESSAGE))
            }
        }

    override suspend fun createChatRoomToFirebase(acceptorUUID: String): Flow<Response<String>> =
        flow {
            try {
                emit(Response.Loading)

                val requesterUUID = auth.currentUser?.uid ?: throw Exception("User not authenticated")

                val hashMapOfRequesterUUIDAndAcceptorUUID = hashMapOf<String, String>()
                hashMapOfRequesterUUIDAndAcceptorUUID[requesterUUID] = acceptorUUID

                val databaseReference = database.getReference("Chat_Rooms")

                val gson = Gson()
                val requesterUUIDAndAcceptorUUID = gson.toJson(hashMapOfRequesterUUIDAndAcceptorUUID)

                databaseReference
                    .child(requesterUUIDAndAcceptorUUID)
                    .setValue(true)
                    .await()

                emit(Response.Success(requesterUUIDAndAcceptorUUID))

            } catch (e: Exception) {
                emit(Response.Error(e.message ?: ERROR_MESSAGE))
            }
        }

    override suspend fun checkFriendListRegisterIsExistedFromFirebase(
        acceptorEmail: String,
        acceptorUUID: String
    ): Flow<Response<FriendListRegister>> = callbackFlow {
        try {
            trySend(Response.Loading)
            val requesterUUID = auth.currentUser?.uid
            val databaseReference = database.getReference("Friend_List")

            databaseReference.get().addOnSuccessListener { snapshot ->
                try {
                    var result = FriendListRegister()
                    for (child in snapshot.children) {
                        val friendReg = child.getValue(FriendListRegister::class.java) ?: continue
                        if (friendReg.requesterUUID == requesterUUID && friendReg.acceptorUUID == acceptorUUID) {
                            result = friendReg
                        } else if (friendReg.requesterUUID == acceptorUUID && friendReg.acceptorUUID == requesterUUID) {
                            result = friendReg
                        }
                    }
                    if (result.registerUUID.isNotBlank()) {
                        trySend(Response.Success(result))
                    } else {
                        trySend(Response.Error("Friend request does not exist"))
                    }
                } catch (e: Exception) {
                    trySend(Response.Error(e.message ?: ERROR_MESSAGE))
                }
            }

            awaitClose { }

        } catch (e: Exception) {
            trySend(Response.Error(e.message ?: ERROR_MESSAGE))
        }
    }

    override suspend fun createFriendListRegisterToFirebase(
        chatRoomUUID: String,
        acceptorEmail: String,
        acceptorUUID: String,
        acceptorOneSignalUserId: String
    ): Flow<Response<Boolean>> = flow {
        try {
            emit(Response.Loading)

            val registerUUID = UUID.randomUUID().toString()

            val requesterEmail = auth.currentUser?.email ?: ""
            val requesterUUID = auth.currentUser?.uid ?: ""
            val requesterOneSignalUserId = "" // Thay thế OneSignal bằng chuỗi rỗng

            val databaseReference = database.getReference("Friend_List")

            val friendListRegister = FriendListRegister(
                chatRoomUUID = chatRoomUUID,
                registerUUID = registerUUID,
                requesterEmail = requesterEmail,
                requesterUUID = requesterUUID,
                requesterOneSignalUserId = requesterOneSignalUserId, // Xóa bớt dấu !! thừa thãi
                acceptorEmail = acceptorEmail,
                acceptorUUID = acceptorUUID,
                acceptorOneSignalUserId = acceptorOneSignalUserId,
                status = FriendStatus.PENDING.toString(),
                lastMessage = ChatMessage()
            )

            databaseReference
                .child(registerUUID)
                .setValue(friendListRegister)
                .await()

            emit(Response.Success(true))

        } catch (e: Exception) {
            emit(Response.Error(e.message ?: ERROR_MESSAGE))
        }
    }

    override suspend fun acceptPendingFriendRequestToFirebase(registerUUID: String): Flow<Response<Boolean>> =
        callbackFlow {
            try {
                trySend(Response.Loading)

                val databaseReference = database.getReference("Friend_List").child(registerUUID)

                val childUpdates = mutableMapOf<String, Any>()
                childUpdates["/status/"] = FriendStatus.ACCEPTED.toString()

                databaseReference.updateChildren(childUpdates).addOnSuccessListener {
                    trySend(Response.Success(true))
                }.addOnFailureListener {
                    trySend(Response.Success(false))
                }

            } catch (e: Exception) {
                trySend(Response.Error(e.message ?: ERROR_MESSAGE))
            }

            awaitClose { }
        }

    override suspend fun rejectPendingFriendRequestToFirebase(registerUUID: String): Flow<Response<Boolean>> =
        flow {
            try {
                emit(Response.Loading)
                database.getReference("Friend_List").child(registerUUID).setValue(null).await()
                emit(Response.Success(true))

            } catch (e: Exception) {
                emit(Response.Error(e.message ?: ERROR_MESSAGE))
            }
        }

    override suspend fun openBlockedFriendToFirebase(registerUUID: String): Flow<Response<Boolean>> =
        callbackFlow {
            try {
                trySend(Response.Loading)

                val myUUID = auth.currentUser?.uid
                val databaseReference = database.getReference("Friend_List").child(registerUUID)

                databaseReference.get().addOnSuccessListener { snapshot ->
                    try {
                        val result = snapshot.value as? Map<*, *> ?: return@addOnSuccessListener

                        if (result["blockedby"] == myUUID) {
                            val childUpdates = mutableMapOf<String, Any?>()
                            childUpdates["/status/"] = FriendStatus.ACCEPTED.toString()
                            childUpdates["/blockedby/"] = null

                            databaseReference.updateChildren(childUpdates)
                            trySend(Response.Success(true))
                        } else {
                            trySend(Response.Success(false))
                        }
                    } catch (e: Exception) {
                        trySend(Response.Error(e.message ?: ERROR_MESSAGE))
                    }
                }
            } catch (e: Exception) {
                trySend(Response.Error(e.message ?: ERROR_MESSAGE))
            }

            awaitClose { }
        }
}