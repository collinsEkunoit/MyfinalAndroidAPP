package com.collins.myfinalproject.data.remote.mpesa

import android.util.Base64

object MpesaConfig {
    const val BASE_URL = "https://sandbox.safaricom.co.ke/"
    const val CONSUMER_KEY = "YOUR_CONSUMER_KEY"
    const val CONSUMER_SECRET = "YOUR_CONSUMER_SECRET"
    const val BUSINESS_SHORT_CODE = "174379"
    const val PASSKEY = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919"
    const val CALLBACK_URL = "https://your-callback-url.com/mpesa/callback"

    fun getAuthHeader(): String {
        val keys = "$CONSUMER_KEY:$CONSUMER_SECRET"
        return "Basic " + Base64.encodeToString(keys.toByteArray(), Base64.NO_WRAP)
    }
}
