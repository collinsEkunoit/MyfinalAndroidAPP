package com.collins.myfinalproject.data.repository

import com.collins.myfinalproject.data.model.Chat
import com.collins.myfinalproject.data.model.Message
import com.collins.myfinalproject.data.remote.supabase
import com.collins.myfinalproject.data.util.Resource
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class ChatRepository {

    suspend fun getOrCreateChat(
        buyerId: String,
        sellerId: String,
        listingId: String,
        listingTitle: String
    ): Resource<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val existingChat = supabase.from("chats").select {
                filter {
                    eq("buyer_id", buyerId)
                    eq("seller_id", sellerId)
                    eq("listing_id", listingId)
                }
            }.decodeSingleOrNull<Chat>()

            if (existingChat != null) {
                Resource.Success(existingChat.chatId)
            } else {
                val chat = Chat(
                    buyerId = buyerId,
                    sellerId = sellerId,
                    listingId = listingId,
                    listingTitle = listingTitle
                )
                val newChat = supabase.from("chats").insert(chat) {
                    select()
                }.decodeSingle<Chat>()
                Resource.Success(newChat.chatId)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get or create chat")
        }
    }

    fun getAllUserChats(userId: String): Flow<Resource<List<Chat>>> = flow {
        emit(Resource.Loading)
        try {
            val userChats = supabase.from("chats").select {
                filter {
                    or {
                        eq("buyer_id", userId)
                        eq("seller_id", userId)
                    }
                }
                order("chat_id", order = Order.DESCENDING)
            }.decodeList<Chat>()
            emit(Resource.Success(userChats))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error"))
        }
    }

    fun getMessages(chatId: String): Flow<Resource<List<Message>>> = flow {
        emit(Resource.Loading)
        try {
            val messages = supabase.from("messages").select {
                filter {
                    eq("chat_id", chatId)
                }
                order("message_id", order = io.github.jan.supabase.postgrest.query.Order.ASCENDING)
            }.decodeList<Message>()
            emit(Resource.Success(messages))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error"))
        }
    }

    suspend fun sendMessage(chatId: String, message: Message): Resource<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            val finalMessage = message.copy(chatId = chatId)
            supabase.from("messages").insert(finalMessage)
            
            supabase.from("chats").update({
                set("last_message", message.text)
            }) {
                filter {
                    eq("chat_id", chatId)
                }
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to send message")
        }
    }
}
