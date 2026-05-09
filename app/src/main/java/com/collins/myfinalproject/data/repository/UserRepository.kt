package com.collins.myfinalproject.data.repository

import android.util.Log
import com.collins.myfinalproject.data.model.User
import com.collins.myfinalproject.data.remote.supabase
import com.collins.myfinalproject.data.util.Resource
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository {

    private val TAG = "UserRepository"

    suspend fun createUser(user: User): Resource<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "Creating user profile in Supabase: ${user.userId}")
            supabase.from("users").insert(user)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Create Error: ${e.message}")
            Resource.Error(e.message ?: "Failed to save user data")
        }
    }

    suspend fun getUserById(userId: String): Resource<User?> = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "Fetching user profile from Supabase: $userId")
            val user = supabase.from("users")
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }.decodeSingleOrNull<User>()
            Resource.Success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Fetch Error: ${e.message}")
            Resource.Error(e.message ?: "Failed to fetch user data")
        }
    }

    suspend fun updateUser(user: User): Resource<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "Updating user profile in Supabase: ${user.userId}")
            supabase.from("users").update(user) {
                filter {
                    eq("user_id", user.userId)
                }
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Update Error: ${e.message}")
            Resource.Error(e.message ?: "Failed to update user data")
        }
    }

    suspend fun updateFcmToken(userId: String, token: String): Resource<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "Updating FCM token for user: $userId")
            supabase.from("users").update({
                set("fcm_token", token)
            }) {
                filter {
                    eq("user_id", userId)
                }
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "FCM Token Update Error: ${e.message}")
            Resource.Error(e.message ?: "Failed to update FCM token")
        }
    }
}
