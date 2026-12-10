package com.roytech.roadguard.vpn

import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.util.concurrent.TimeUnit

object DohForwarder {
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    private const val DOH_URL = "https://cloudflare-dns.com/dns-query"
    private val mediaType = MediaType.parse("application/dns-message")

    fun forward(query: ByteArray): ByteArray? {
        try {
            val requestBody = RequestBody.create(mediaType, query)
            val request = Request.Builder()
                .url(DOH_URL)
                .post(requestBody)
                .header("Accept", "application/dns-message")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    return response.body()?.bytes()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}