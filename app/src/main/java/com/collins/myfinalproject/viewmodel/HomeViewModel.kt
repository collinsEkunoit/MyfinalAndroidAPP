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

class HomeViewModel(
    private val authRepository: AuthRepository,
    private val listingRepository: ListingRepository
) : ViewModel() {

    val currentUser = authRepository.currentUser

    private val _listings = MutableStateFlow<Resource<List<Listing>>>(Resource.Loading)
    val listings: StateFlow<Resource<List<Listing>>> = _listings

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory

    init {
        fetchListings()
    }

    fun fetchListings() {
        viewModelScope.launch {
            listingRepository.getAllListings().collectLatest { result ->
                if (result is Resource.Success && _selectedCategory.value != "All") {
                    val filtered = result.data.filter { it.category == _selectedCategory.value }
                    _listings.value = Resource.Success(filtered)
                } else {
                    _listings.value = result
                }
            }
        }
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
        fetchListings()
    }
}
