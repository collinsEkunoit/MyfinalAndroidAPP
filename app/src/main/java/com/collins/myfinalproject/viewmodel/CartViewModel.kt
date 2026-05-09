package com.collins.myfinalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collins.myfinalproject.data.model.Cart
import com.collins.myfinalproject.data.model.CartItem
import com.collins.myfinalproject.data.model.Listing
import com.collins.myfinalproject.data.repository.AuthRepository
import com.collins.myfinalproject.data.repository.CartRepository
import com.collins.myfinalproject.data.repository.ProductRepository
import com.collins.myfinalproject.data.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CartViewModel(
    private val authRepository: AuthRepository,
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _cartItems = MutableStateFlow<Resource<List<CartItem>>>(Resource.Loading)
    val cartItems: StateFlow<Resource<List<CartItem>>> = _cartItems

    private val _totalPrice = MutableStateFlow(0.0)
    val totalPrice: StateFlow<Double> = _totalPrice

    init {
        loadCart()
    }

    fun loadCart() {
        val userId = authRepository.currentUser?.id ?: return
        viewModelScope.launch {
            _cartItems.value = Resource.Loading
            val cartResult = cartRepository.getCartItems(userId)

            if (cartResult is Resource.Success) {
                val fullItems = mutableListOf<CartItem>()
                var total = 0.0

                cartResult.data.forEach { cartEntry ->
                    val item = CartItem(
                        cartId = cartEntry.cartId,
                        productId = cartEntry.productId,
                        name = cartEntry.name,
                        price = cartEntry.price,
                        imageUrl = cartEntry.imageUrl,
                        quantity = cartEntry.quantity,
                        sellerId = cartEntry.sellerId
                    )
                    fullItems.add(item)
                    total += (cartEntry.price * cartEntry.quantity)
                }
                _cartItems.value = Resource.Success(fullItems)
                _totalPrice.value = total
            } else {
                _cartItems.value = Resource.Error("Failed to load cart")
            }
        }
    }

    fun addToCart(listing: Listing) {
        val userId = authRepository.currentUser?.id ?: return
        viewModelScope.launch {
            val cart = Cart(
                userId = userId,
                productId = listing.listingId,
                name = listing.title,
                price = listing.price,
                imageUrl = listing.imageUrls.firstOrNull() ?: "",
                sellerId = listing.sellerId,
                quantity = 1
            )
            cartRepository.addToCart(cart)
            loadCart()
        }
    }

    fun removeFromCart(cartId: String) {
        viewModelScope.launch {
            cartRepository.removeFromCart(cartId)
            loadCart()
        }
    }
}