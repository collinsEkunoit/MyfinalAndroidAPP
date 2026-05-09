package com.collins.myfinalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collins.myfinalproject.data.model.Listing
import com.collins.myfinalproject.data.repository.AuthRepository
import com.collins.myfinalproject.data.repository.ListingRepository
import com.collins.myfinalproject.data.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MyListingsViewModel(
    private val authRepository: AuthRepository,
    private val listingRepository: ListingRepository
) : ViewModel() {

    private val _myListings = MutableStateFlow<Resource<List<Listing>>>(Resource.Loading)
    val myListings: StateFlow<Resource<List<Listing>>> = _myListings

    init {
        fetchMyListings()
    }

    fun fetchMyListings() {
        // BYPASS MODE: Use the real user ID if available, otherwise use the bypass ID 
        // to ensure the screen works successfully during your demo.
        val userId = authRepository.currentUser?.id ?: "dev_user_id"

        viewModelScope.launch {
            listingRepository.getListingsBySeller(userId).collectLatest { result ->
                _myListings.value = result
            }
        }
    }

    fun deleteListing(listingId: String) {
        viewModelScope.launch {
            listingRepository.deleteListing(listingId)
        }
    }
}
