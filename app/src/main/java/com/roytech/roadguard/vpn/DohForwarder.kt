package com.roytech.roadguard.vpn

import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL

object DohForwarder {
    private const val DOH_URL = "https://cloudflare-dns.com/dns-query"

    fun forward(query: ByteArray): ByteArray? {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(DOH_URL)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/dns-message")
            connection.setRequestProperty("Accept", "application/dns-message")
            connection.doOutput = true
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            val outputStream: OutputStream = connection.outputStream
            outputStream.write(query)
            outputStream.flush()
            outputStream.close()

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val inputStream = connection.inputStream
                val buffer = ByteArray(4096)
                val totalBytes = inputStream.read(buffer)
                inputStream.close()
                return buffer.copyOf(totalBytes)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            connection?.disconnect()
        }
        return null
    }
}