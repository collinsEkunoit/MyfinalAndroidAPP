package com.collins.myfinalproject.data.repository

import android.util.Log
import com.collins.myfinalproject.data.remote.supabase
import com.collins.myfinalproject.data.util.Resource
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository {

    private val TAG = "AuthRepository"

    val currentUser: UserInfo?
        get() = supabase.auth.currentSessionOrNull()?.user

    suspend fun login(email: String, password: String): Resource<UserInfo> = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "Attempting Supabase login for $email")
            supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val user = supabase.auth.currentUserOrNull()
            if (user != null) {
                Resource.Success(user)
            } else {
                Resource.Error("Login failed: User session not found")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Supabase Login Error: ${e.message}")
            Resource.Error(e.message ?: "An unknown network error occurred")
        }
    }

    suspend fun register(email: String, password: String): Resource<UserInfo> = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "Attempting Supabase registration for $email")
            supabase.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            val user = supabase.auth.currentUserOrNull()
            if (user != null) {
                Resource.Success(user)
            } else {
                Resource.Error("Registration successful, but user session not found. Please login.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Supabase Registration Error: ${e.message}")
            Resource.Error(e.message ?: "Failed to connect to server")
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        try {
            supabase.auth.signOut()
        } catch (e: Exception) {
            Log.e(TAG, "Logout Error: ${e.message}")
        }
    }

    suspend fun resetPassword(email: String): Resource<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            supabase.auth.resetPasswordForEmail(email)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unknown error occurred")
        }
    }
}
