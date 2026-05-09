package com.collins.myfinalproject.data.repository

import android.util.Log
import com.collins.myfinalproject.data.model.CartItem
import com.collins.myfinalproject.data.model.Transaction
import com.collins.myfinalproject.data.remote.supabase
import com.collins.myfinalproject.data.util.Resource
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class PaymentRepository {

    suspend fun initiateMpesaPayment(
        phoneNumber: String,
        amount: Double,
        items: List<CartItem>,
        buyerId: String
    ): Resource<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val pickupCode = (1000..9999).random().toString()
            val transaction = Transaction(
                items = items,
                buyerId = buyerId,
                totalAmount = amount,
                phoneNumber = phoneNumber,
                status = "COMPLETED", 
                pickupCode = pickupCode
            )
            
            val result = supabase.from("transactions").insert(transaction) {
                select()
            }.decodeSingle<Transaction>()
            Resource.Success(result.transactionId)
        } catch (e: Exception) {
            Resource.Error("Payment failed: ${e.message}")
        }
    }

    fun getStudentOrders(userId: String): Flow<Resource<List<Transaction>>> = flow {
        emit(Resource.Loading)
        try {
            val transactions = supabase.from("transactions").select {
                filter {
                    eq("buyer_id", userId)
                }
                order("transaction_id", order = Order.DESCENDING)
            }.decodeList<Transaction>()
            emit(Resource.Success(transactions))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch orders"))
        }
    }

    fun getMerchantSales(sellerId: String): Flow<Resource<List<Transaction>>> = flow {
        emit(Resource.Loading)
        try {
            val allTransactions = supabase.from("transactions").select().decodeList<Transaction>()
            val merchantSales = allTransactions.filter { transaction ->
                transaction.items.any { it.sellerId == sellerId }
            }
            emit(Resource.Success(merchantSales))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch sales"))
        }
    }

    suspend fun isItemPaid(listingId: String, userId: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val result = supabase.from("transactions").select {
                filter {
                    eq("buyer_id", userId)
                    eq("status", "COMPLETED")
                }
            }.decodeList<Transaction>()
            
            result.any { transaction ->
                transaction.items.any { it.productId == listingId }
            }
        } catch (e: Exception) {
            false
        }
    }
}
