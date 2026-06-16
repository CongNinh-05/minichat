package com.example.minichat

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MiniChatApp : Application() {
    override fun onCreate() {
        super.onCreate()

    }
}