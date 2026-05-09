package com.collins.myfinalproject.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    @SerialName("product_id") val productId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val description: String = "",
    val category: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    val stock: Int = 0,
    @SerialName("seller_id") val sellerId: String = ""
)
