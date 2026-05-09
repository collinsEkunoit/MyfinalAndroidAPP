package com.collins.myfinalproject.data.remote.mpesa

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

interface MpesaApi {
    @GET("oauth/v1/generate?grant_type=client_credentials")
    suspend fun getAccessToken(
        @Header("Authorization") auth: String
    ): Response<MpesaAuthResponse>

    @Headers("Content-Type: application/json")
    @POST("mpesa/stkpush/v1/processrequest")
    suspend fun initiateSTKPush(
        @Header("Authorization") auth: String,
        @Body request: STKPushRequest
    ): Response<STKPushResponse>
}
