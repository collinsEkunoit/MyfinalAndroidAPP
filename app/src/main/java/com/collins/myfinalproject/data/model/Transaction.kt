package com.collins.myfinalproject.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Transaction(
    @SerialName("transaction_id") val transactionId: String = "",
    @SerialName("checkout_request_id") val checkoutRequestId: String = "",
    val items: List<CartItem> = emptyList(),
    @SerialName("buyer_id") val buyerId: String = "",
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("phone_number") val phoneNumber: String = "",
    val status: String = "PENDING",
    @SerialName("pickup_code") val pickupCode: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
