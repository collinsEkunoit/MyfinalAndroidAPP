package com.collins.myfinalproject.data.repository

import android.util.Log
import com.collins.myfinalproject.data.model.Product
import com.collins.myfinalproject.data.remote.supabase
import com.collins.myfinalproject.data.util.Resource
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

class ProductRepository {

    suspend fun addProduct(product: Product): Resource<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val result = supabase.from("products").insert(product) {
                select()
            }.decodeSingle<Product>()
            Resource.Success(result.productId)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to add product")
        }
    }

    suspend fun getAllProducts(): Resource<List<Product>> = withContext(Dispatchers.IO) {
        return@withContext try {
            val products = supabase.from("products").select().decodeList<Product>()
            Resource.Success(products)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch products")
        }
    }

    fun observeStock(productId: String): Flow<Int> = flow {
        while(true) {
            try {
                val product = supabase.from("products").select {
                    filter {
                        eq("productId", productId)
                    }
                }.decodeSingleOrNull<Product>()
                emit(product?.stock ?: 0)
            } catch (e: Exception) {
                Log.e("ProductRepo", "Stock Error: ${e.message}")
            }
            delay(5000)
        }
    }

    suspend fun updateStock(productId: String, newStock: Int): Resource<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            supabase.from("products").update({
                set("stock", newStock)
            }) {
                filter {
                    eq("productId", productId)
                }
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update stock")
        }
    }
}
