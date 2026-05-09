package com.collins.myfinalproject.data.repository

import android.util.Log
import com.collins.myfinalproject.data.model.Order
import com.collins.myfinalproject.data.remote.supabase
import com.collins.myfinalproject.data.util.Resource
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

class OrderRepository {

    suspend fun placeOrder(order: Order): Resource<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val result = supabase.from("orders").insert(order) {
                select()
            }.decodeSingle<Order>()
            Resource.Success(result.orderId)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to place order")
        }
    }

    fun trackOrderStatus(orderId: String): Flow<String> = flow {
        while(true) {
            try {
                val order = supabase.from("orders").select {
                    filter {
                        eq("order_id", orderId)
                    }
                }.decodeSingleOrNull<Order>()
                emit(order?.status ?: "Pending")
            } catch (e: Exception) {
                Log.e("OrderRepo", "Status Tracking Error: ${e.message}")
            }
            delay(5000)
        }
    }
}
