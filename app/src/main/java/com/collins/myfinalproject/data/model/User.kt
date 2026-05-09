package com.collins.myfinalproject.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * User model for the UniMarket application.
 * Stores core student data for authentication, profile management, and deliveries.
 */
@Serializable
data class User(
    @SerialName("user_id") val userId: String = "",
    val name: String = "",
    @SerialName("full_name") val fullName: String = "",
    val email: String = "",
    val address: String = "", // Used for Hostel/Room delivery info
    @SerialName("photo_url") val photoUrl: String = "",
    @SerialName("profile_image_url") val profileImageUrl: String = "",
    val university: String = "",
    @SerialName("is_verified") val isVerified: Boolean = false,
    @SerialName("fcm_token") val fcmToken: String = ""
)