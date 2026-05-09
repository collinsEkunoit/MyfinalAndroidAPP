package com.collins.myfinalproject.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Chat(
    @SerialName("chat_id") val chatId: String = "",
    @SerialName("buyer_id") val buyerId: String = "",
    @SerialName("seller_id") val sellerId: String = "",
    @SerialName("listing_id") val listingId: String = "",
    @SerialName("listing_title") val listingTitle: String = "",
    @SerialName("last_message") val lastMessage: String = "",
    @SerialName("last_message_timestamp") val lastMessageTimestamp: Long = System.currentTimeMillis()
)
