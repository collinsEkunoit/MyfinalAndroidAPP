package com.collins.myfinalproject.data.repository

import android.util.Log
import com.collins.myfinalproject.data.model.Cart
import com.collins.myfinalproject.data.remote.supabase
import com.collins.myfinalproject.data.util.Resource
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CartRepository {

    suspend fun addToCart(cart: Cart): Resource<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            supabase.from("carts").insert(cart)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.e("CartRepo", "Add Error: ${e.message}")
            Resource.Error(e.message ?: "Failed to add to cart")
        }
    }

    suspend fun getCartItems(userId: String): Resource<List<Cart>> = withContext(Dispatchers.IO) {
        return@withContext try {
            val items = supabase.from("carts").select {
                filter {
                    eq("user_id", userId)
                }
            }.decodeList<Cart>()
            Resource.Success(items)
        } catch (e: Exception) {
            Log.e("CartRepo", "Fetch Error: ${e.message}")
            Resource.Error(e.message ?: "Failed to fetch cart")
        }
    }

    suspend fun removeFromCart(cartId: String): Resource<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            supabase.from("carts").delete {
                filter {
                    eq("cart_id", cartId)
                }
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to remove item")
        }
    }
}
