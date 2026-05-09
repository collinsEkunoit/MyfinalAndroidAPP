package com.collins.myfinalproject.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Cart(
    @SerialName("cart_id") val cartId: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("product_id") val productId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("seller_id") val sellerId: String = "",
    val quantity: Int = 1
)
