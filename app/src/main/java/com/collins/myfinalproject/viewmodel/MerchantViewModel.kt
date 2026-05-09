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

class MerchantViewModel(
    val authRepository: AuthRepository,
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _sales = MutableStateFlow<Resource<List<Transaction>>>(Resource.Loading)
    val sales: StateFlow<Resource<List<Transaction>>> = _sales

    init {
        fetchSales()
    }

    private fun fetchSales() {
        val currentUser = authRepository.currentUser
        if (currentUser == null) {
            _sales.value = Resource.Error("Please login to view sales")
            return
        }

        viewModelScope.launch {
            paymentRepository.getMerchantSales(currentUser.id).collectLatest { result ->
                _sales.value = result
            }
        }
    }
}
