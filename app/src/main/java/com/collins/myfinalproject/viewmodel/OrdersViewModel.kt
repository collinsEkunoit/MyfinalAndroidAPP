package com.collins.myfinalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collins.myfinalproject.data.model.Transaction
import com.collins.myfinalproject.data.repository.AuthRepository
import com.collins.myfinalproject.data.repository.PaymentRepository
import com.collins.myfinalproject.data.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OrdersViewModel(
    private val authRepository: AuthRepository,
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _orders = MutableStateFlow<Resource<List<Transaction>>>(Resource.Loading)
    val orders: StateFlow<Resource<List<Transaction>>> = _orders

    init {
        fetchOrders()
    }

    private fun fetchOrders() {
        val currentUser = authRepository.currentUser
        if (currentUser == null) {
            _orders.value = Resource.Error("Please login to view orders")
            return
        }

        viewModelScope.launch {
            paymentRepository.getStudentOrders(currentUser.id).collectLatest { result ->
                _orders.value = result
            }
        }
    }
}
