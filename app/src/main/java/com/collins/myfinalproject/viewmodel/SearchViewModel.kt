package com.collins.myfinalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collins.myfinalproject.data.model.Listing
import com.collins.myfinalproject.data.repository.ListingRepository
import com.collins.myfinalproject.data.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SearchViewModel(private val listingRepository: ListingRepository) : ViewModel() {

    private val _searchResults = MutableStateFlow<Resource<List<Listing>>?>(null)
    val searchResults: StateFlow<Resource<List<Listing>>?> = _searchResults

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.length >= 2) {
            search(query)
        } else if (query.isEmpty() && _selectedCategory.value != "All") {
            filterByCategory(_selectedCategory.value)
        } else {
            _searchResults.value = null
        }
    }

    fun onCategoryChange(category: String) {
        _selectedCategory.value = category
        filterByCategory(category)
    }

    private fun search(query: String) {
        viewModelScope.launch {
            listingRepository.searchListings(query).collectLatest { result ->
                _searchResults.value = result
            }
        }
    }

    private fun filterByCategory(category: String) {
        viewModelScope.launch {
            listingRepository.getListingsByCategory(category).collectLatest { result ->
                _searchResults.value = result
            }
        }
    }
}
