package com.collins.myfinalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collins.myfinalproject.data.model.CartItem
import com.collins.myfinalproject.data.model.Order
import com.collins.myfinalproject.data.repository.*
import com.collins.myfinalproject.data.util.Resource
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PaymentViewModel(
    private val authRepository: AuthRepository,
    private val paymentRepository: PaymentRepository,
    private val orderRepository: OrderRepository,
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _paymentState = MutableStateFlow<Resource<String>?>(null)
    val paymentState: StateFlow<Resource<String>?> = _paymentState

    /**
     * Complete Jumia-style checkout flow:
     * 1. STK Push -> 2. Create Order -> 3. Reduce Stock -> 4. Clear Cart
     */
    fun checkout(phoneNumber: String, amount: Double, items: List<CartItem>) {
        val userId = authRepository.currentUser?.id ?: return

        viewModelScope.launch {
            _paymentState.value = Resource.Loading
            
            // 1. Initiate M-Pesa Payment
            val paymentResult = paymentRepository.initiateMpesaPayment(phoneNumber, amount, items, userId)
            
            if (paymentResult is Resource.Success) {
                // 2. Create the Order
                val newOrder = Order(
                    userId = userId,
                    items = items,
                    totalPrice = amount,
                    status = "Paid"
                )
                val orderResult = orderRepository.placeOrder(newOrder)
                
                if (orderResult is Resource.Success) {
                    // 3. Reduce stock for each item
                    items.forEach { item ->
                        productRepository.updateStock(item.productId, 0)
                    }
                    
                    // 4. Clear the user's cart
                    items.forEach { cartRepository.removeFromCart(it.cartId) }
                    
                    _paymentState.value = Resource.Success("Order placed successfully!")
                } else {
                    _paymentState.value = Resource.Error("Payment succeeded but order failed.")
                }
            } else {
                _paymentState.value = paymentResult
            }
        }
    }

    fun resetPaymentState() {
        _paymentState.value = null
    }
}
