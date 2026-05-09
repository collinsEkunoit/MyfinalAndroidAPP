package com.collins.myfinalproject.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a single item in the cart or an order.
 * Stores price and title at the time of addition to handle price changes.
 */
@Serializable
data class CartItem(
    @SerialName("cart_id") val cartId: String = "",
    @SerialName("product_id") val productId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    @SerialName("image_url") val imageUrl: String = "",
    val quantity: Int = 1,
    @SerialName("seller_id") val sellerId: String = ""
)
