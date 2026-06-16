package com.example.minichat.di

import com.example.minichat.data.repositoryImpl.AuthRepositoryImpl
import com.example.minichat.data.repositoryImpl.ChatRepositoryImpl
import com.example.minichat.data.repositoryImpl.ProfileRepositoryImpl
import com.example.minichat.data.repositoryImpl.UserListRepositoryImpl
import com.example.minichat.domain.repository.AuthRepository
import com.example.minichat.domain.repository.ChatRepository
import com.example.minichat.domain.repository.ProfileRepository
import com.example.minichat.domain.repository.UserListRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    fun provideFirebaseAuthInstance() = FirebaseAuth.getInstance()

    @Provides
    fun provideFirebaseStorageInstance() = FirebaseStorage.getInstance()

    @Provides
    fun provideFirebaseDatabaseInstance() = FirebaseDatabase.getInstance()

   // @Provides
  //  fun providesDataStore(application: Application) = application.dataStore

    @Provides
    fun provideAuthRepository(
        auth: FirebaseAuth,
    ): AuthRepository = AuthRepositoryImpl(auth)

    @Provides
    fun provideChatRepository(
        auth: FirebaseAuth,
        database: FirebaseDatabase
    ): ChatRepository = ChatRepositoryImpl(auth, database)

    @Provides
    fun provideProfileRepository(
        auth: FirebaseAuth,
        database: FirebaseDatabase,
        storage: FirebaseStorage
    ): ProfileRepository = ProfileRepositoryImpl(auth, database, storage)

    @Provides
    fun provideUserListRepository(
        auth: FirebaseAuth,
        database: FirebaseDatabase
    ): UserListRepository = UserListRepositoryImpl(auth, database)
}