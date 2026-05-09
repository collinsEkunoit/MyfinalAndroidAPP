package com.collins.myfinalproject.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Listing(
    @SerialName("listing_id") val listingId: String = "",
    @SerialName("seller_id") val sellerId: String = "",
    @SerialName("seller_name") val sellerName: String = "",
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val category: String = "",
    @SerialName("image_urls") val imageUrls: List<String> = emptyList(),
    val university: String? = null,
    val status: String = "Available",
    @SerialName("pickup_location") val pickupLocation: String = "",
    val negotiable: Boolean = true,
    @SerialName("listing_type") val listingType: String = "SELL",
    val condition: String = "Used"
)
