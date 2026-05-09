package com.collins.myfinalproject.service

import com.collins.myfinalproject.data.remote.supabase
import io.github.jan.supabase.auth.auth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.collins.myfinalproject.data.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MarketplaceFCMService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val currentUser = supabase.auth.currentSessionOrNull()?.user
        if (currentUser != null) {
            val userRepository = UserRepository()
            CoroutineScope(Dispatchers.IO).launch {
                userRepository.updateFcmToken(currentUser.id, token)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
    }
}
