package com.collins.myfinalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collins.myfinalproject.data.model.Cart
import com.collins.myfinalproject.data.model.Listing
import com.collins.myfinalproject.data.repository.*
import com.collins.myfinalproject.data.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ItemDetailsViewModel(
    private val authRepository: AuthRepository,
    private val listingRepository: ListingRepository,
    private val chatRepository: ChatRepository,
    private val paymentRepository: PaymentRepository,
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _listing = MutableStateFlow<Listing?>(null)
    val listing: StateFlow<Listing?> = _listing

    private val _chatCreationState = MutableStateFlow<Resource<String>?>(null)
    val chatCreationState: StateFlow<Resource<String>?> = _chatCreationState

    private val _isPaid = MutableStateFlow(false)
    val isPaid: StateFlow<Boolean> = _isPaid

    private val _liveStock = MutableStateFlow(0)
    val liveStock: StateFlow<Int> = _liveStock

    private val _addToCartState = MutableStateFlow<Resource<Unit>?>(null)
    val addToCartState: StateFlow<Resource<Unit>?> = _addToCartState

    fun fetchListing(listingId: String) {
        viewModelScope.launch {
            val result = listingRepository.getListingById(listingId)
            if (result is Resource.Success) {
                _listing.value = result.data
            }
        }
    }

    fun checkPaymentStatus(listingId: String) {
        val currentUser = authRepository.currentUser ?: return
        viewModelScope.launch {
            _isPaid.value = paymentRepository.isItemPaid(listingId, currentUser.id)
        }
    }

    fun observeLiveStock(productId: String) {
        viewModelScope.launch {
            productRepository.observeStock(productId).collect { stock ->
                _liveStock.value = stock
            }
        }
    }

    fun addToCart(listing: Listing, quantity: Int = 1) {
        val userId = authRepository.currentUser?.id ?: return
        val cartItem = Cart(
            userId = userId,
            productId = listing.listingId,
            name = listing.title,
            price = listing.price,
            imageUrl = listing.imageUrls.firstOrNull() ?: "",
            sellerId = listing.sellerId,
            quantity = quantity
        )
        viewModelScope.launch {
            _addToCartState.value = Resource.Loading
            val result = cartRepository.addToCart(cartItem)
            _addToCartState.value = result
        }
    }

    fun setPaidStatus(paid: Boolean) {
        _isPaid.value = paid
    }

    fun markAsSold(listingId: String) {
        viewModelScope.launch {
            listingRepository.markAsSold(listingId)
        }
    }

    fun deleteListing(listingId: String) {
        viewModelScope.launch {
            listingRepository.deleteListing(listingId)
        }
    }

    fun getOrCreateChat(listing: Listing) {
        val currentUser = authRepository.currentUser
        if (currentUser == null) {
            _chatCreationState.value = Resource.Error("Please login to chat")
            return
        }
        viewModelScope.launch {
            _chatCreationState.value = Resource.Loading
            val result = chatRepository.getOrCreateChat(
                buyerId = currentUser.id,
                sellerId = listing.sellerId,
                listingId = listing.listingId,
                listingTitle = listing.title
            )
            _chatCreationState.value = result
        }
    }

    fun resetStates() {
        _chatCreationState.value = null
        _addToCartState.value = null
    }
}
