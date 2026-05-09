package com.collins.myfinalproject.data.repository

import android.util.Log
import com.collins.myfinalproject.data.model.Listing
import com.collins.myfinalproject.data.remote.supabase
import com.collins.myfinalproject.data.util.Resource
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class ListingRepository {

    suspend fun createListing(listing: Listing): Resource<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val result = supabase.from("listings").insert(listing) {
                select()
            }.decodeSingle<Listing>()
            Resource.Success(result.listingId)
        } catch (e: Exception) {
            Log.e("ListingRepo", "Create Error: ${e.message}")
            Resource.Error(e.message ?: "Failed to create listing")
        }
    }

    fun getAllListings(): Flow<Resource<List<Listing>>> = flow {
        emit(Resource.Loading)
        try {
            val listings = supabase.from("listings").select().decodeList<Listing>()
            emit(Resource.Success(listings))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch listings"))
        }
    }

    suspend fun getListingsBySeller(sellerId: String): Flow<Resource<List<Listing>>> = flow {
        emit(Resource.Loading)
        try {
            val listings = supabase.from("listings").select {
                filter {
                    eq("seller_id", sellerId)
                }
            }.decodeList<Listing>()
            emit(Resource.Success(listings))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch seller listings"))
        }
    }

    fun searchListings(query: String): Flow<Resource<List<Listing>>> = flow {
        emit(Resource.Loading)
        try {
            val listings = supabase.from("listings").select {
                filter {
                    ilike("title", "%$query%")
                }
            }.decodeList<Listing>()
            emit(Resource.Success(listings))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Search failed"))
        }
    }

    fun getListingsByCategory(category: String): Flow<Resource<List<Listing>>> = flow {
        emit(Resource.Loading)
        try {
            val listings = supabase.from("listings").select {
                filter {
                    eq("category", category)
                }
            }.decodeList<Listing>()
            emit(Resource.Success(listings))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch category listings"))
        }
    }

    suspend fun deleteListing(listingId: String): Resource<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            supabase.from("listings").delete {
                filter {
                    eq("listing_id", listingId)
                }
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete listing")
        }
    }

    suspend fun markAsSold(listingId: String): Resource<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            supabase.from("listings").update({
                set("status", "Sold")
            }) {
                filter {
                    eq("listing_id", listingId)
                }
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update status")
        }
    }

    suspend fun getListingById(listingId: String): Resource<Listing> = withContext(Dispatchers.IO) {
        return@withContext try {
            val listing = supabase.from("listings").select {
                filter {
                    eq("listing_id", listingId)
                }
            }.decodeSingle<Listing>()
            Resource.Success(listing)
        } catch (e: Exception) {
            Log.e("ListingRepo", "Fetch Error: ${e.message}")
            Resource.Error(e.message ?: "Failed to fetch listing")
        }
    }
}