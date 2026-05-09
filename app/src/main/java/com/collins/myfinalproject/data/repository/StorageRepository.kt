package com.collins.myfinalproject.data.repository

import android.content.Context
import android.net.Uri
import com.collins.myfinalproject.data.remote.supabase
import com.collins.myfinalproject.data.util.Resource
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*

class StorageRepository(private val context: Context) {

    suspend fun uploadListingImages(uris: List<Uri>): Resource<List<String>> = withContext(Dispatchers.IO) {
        return@withContext try {
            val downloadUrls = mutableListOf<String>()
            val bucket = supabase.storage.from("listing_images")
            
            for (uri in uris) {
                val fileName = "${UUID.randomUUID()}.jpg"
                val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: throw Exception("Cannot read URI")
                
                bucket.upload(fileName, bytes)
                val url = bucket.publicUrl(fileName)
                downloadUrls.add(url)
            }
            Resource.Success(downloadUrls)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to upload images to Supabase")
        }
    }

    suspend fun uploadProfilePhoto(uri: Uri, userId: String): Resource<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val bucket = supabase.storage.from("profile_photos")
            val fileName = "$userId.jpg"
            val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: throw Exception("Cannot read URI")
            
            bucket.upload(fileName, bytes) {
                upsert = true
            }
            val url = bucket.publicUrl(fileName)
            Resource.Success(url)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to upload profile photo to Supabase")
        }
    }
}
