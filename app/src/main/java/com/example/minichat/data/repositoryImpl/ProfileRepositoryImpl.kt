package com.example.minichat.data.repositoryImpl

import android.net.Uri
import com.example.minichat.core.Constants.ERROR_MESSAGE
import com.example.minichat.domain.model.User
import com.example.minichat.domain.model.UserStatus
import com.example.minichat.domain.repository.ProfileRepository
import com.example.minichat.utils.Response
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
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
class ProfileRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase,
    private val storage: FirebaseStorage
) : ProfileRepository {
    override suspend fun signOut(): Flow<Response<Boolean>> = callbackFlow {
        try {
            trySend(Response.Loading)
            auth.signOut()
            trySend(Response.Success(true))
        } catch (e: Exception) {
            trySend(Response.Error(e.message ?: ERROR_MESSAGE))
        }
        awaitClose { channel.close() }
    }

    override suspend fun uploadPictureToFirebase(url: Uri): Flow<Response<String>> = flow {
        try {
            emit(Response.Loading)
            val uuidImage = UUID.randomUUID()
            val imageName = "images/$uuidImage.jpg"
            val storageRef = storage.reference.child(imageName)

            storageRef.putFile(url).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()

            emit(Response.Success(downloadUrl))
        } catch (e: Exception) {
            emit(Response.Error(e.message ?: ERROR_MESSAGE))
        }
    }

    override suspend fun createOrUpdateProfileToFirebase(user: User): Flow<Response<Boolean>> =
        flow {
            try {
                emit(Response.Loading)
                val userUUID = auth.currentUser?.uid.toString()
                val userEmail = auth.currentUser?.email.toString()
                val oneSignalUserId = "" // Dọn sạch OneSignal, để chuỗi rỗng

                val databaseReference =
                    database.getReference("Profiles").child(userUUID).child("profile")

                val childUpdates = mutableMapOf<String, Any>()

                childUpdates["/profileUUID/"] = userUUID
                childUpdates["/userEmail/"] = userEmail
                childUpdates["/oneSignalUserId/"] = oneSignalUserId

                if (user.userName != "") childUpdates["/userName/"] = user.userName
                if (user.userProfilePictureUrl != "") childUpdates["/userProfilePictureUrl/"] =
                    user.userProfilePictureUrl
                if (user.userSurName != "") childUpdates["/userSurName/"] = user.userSurName
                if (user.userBio != "") childUpdates["/userBio/"] = user.userBio
                if (user.userPhoneNumber != "") childUpdates["/userPhoneNumber/"] =
                    user.userPhoneNumber
                childUpdates["/status/"] = UserStatus.ONLINE.toString()

                databaseReference.updateChildren(childUpdates).await()
                emit(Response.Success(true))
            } catch (e: Exception) {
                emit(Response.Error(e.message ?: ERROR_MESSAGE))
            }
        }

    override suspend fun loadProfileFromFirebase(): Flow<Response<User>> = callbackFlow {
        val userUUID = auth.currentUser?.uid ?: return@callbackFlow

        trySend(Response.Loading)

        val databaseReference = database.getReference("Profiles").child(userUUID).child("profile")
        var hasData = false

        val postListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                hasData = true
                val user = snapshot.getValue(User::class.java) ?: User()
                trySend(Response.Success(user))
            }
            override fun onCancelled(error: DatabaseError) {
                trySend(Response.Error(error.message))
            }
        }

        try {
            val snapshot = withTimeoutOrNull(5000.milliseconds) { // Sửa lỗi Legacy Long sang Duration
                databaseReference.get().await()
            }
            if (snapshot != null) {
                hasData = true
                val user = snapshot.getValue(User::class.java) ?: User()
                trySend(Response.Success(user))
            } else if (!hasData) {
                trySend(Response.Success(User()))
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

    override suspend fun setUserStatusToFirebase(userStatus: UserStatus): Flow<Response<Boolean>> =
        flow {
            try {
                emit(Response.Loading)
                if (auth.currentUser != null) {
                    val userUUID = auth.currentUser?.uid.toString()

                    val databaseReference =
                        database.getReference("Profiles").child(userUUID).child("profile")
                            .child("status")
                    databaseReference.setValue(userStatus.toString()).await()
                    emit(Response.Success(true))
                } else {
                    emit(Response.Success(false))
                }
            } catch (e: Exception) {
                emit(Response.Error(e.message ?: ERROR_MESSAGE))
            }
        }
}