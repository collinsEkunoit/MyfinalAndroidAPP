package com.collins.myfinalproject.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collins.myfinalproject.data.model.Listing
import com.collins.myfinalproject.data.repository.AuthRepository
import com.collins.myfinalproject.data.repository.ListingRepository
import com.collins.myfinalproject.data.repository.ProductRepository
import com.collins.myfinalproject.data.repository.StorageRepository
import com.collins.myfinalproject.data.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PostViewModel(
    private val authRepository: AuthRepository,
    private val productRepository: ProductRepository,
    private val storageRepository: StorageRepository,
    private val listingRepository: ListingRepository
) : ViewModel() {

    private val _postState = MutableStateFlow<Resource<String>?>(null)
    val postState: StateFlow<Resource<String>?> = _postState

    fun postListing(
        title: String,
        description: String,
        price: Double,
        category: String,
        pickupLocation: String,
        imageUris: List<Uri>
    ) {
        val currentUser = authRepository.currentUser
        val userId = currentUser?.id ?: "dev_user_id"
        // In Supabase, name might be in user_metadata
        val userName = "User" 

        viewModelScope.launch {
            _postState.value = Resource.Loading
            
            // 1. Upload images
            val uploadResult = storageRepository.uploadListingImages(imageUris)
            if (uploadResult is Resource.Error) {
                _postState.value = Resource.Error(uploadResult.message)
                return@launch
            }
            
            val urls = (uploadResult as Resource.Success).data
            
            // 2. Create listing
            val listing = Listing(
                title = title,
                description = description,
                price = price,
                category = category,
                pickupLocation = pickupLocation,
                imageUrls = urls,
                sellerId = userId,
                sellerName = userName,
                status = "Available"
            )
            
            val result = listingRepository.createListing(listing)
            _postState.value = result
        }
    }

    fun resetState() {
        _postState.value = null
    }
}
