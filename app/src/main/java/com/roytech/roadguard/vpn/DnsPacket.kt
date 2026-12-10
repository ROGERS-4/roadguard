package com.roytech.roadguard.vpn

import java.nio.ByteBuffer

data class DnsPacket(
    val transactionId: Short,
    val domainName: String,
    val rawData: ByteArray
) {
    companion object {
        fun parse(buffer: ByteArray, length: Int): DnsPacket? {
            if (length < 12) return null
            val byteBuffer = ByteBuffer.wrap(buffer, 0, length)
            val id = byteBuffer.short
            val flags = byteBuffer.short.toInt()
            val isResponse = (flags and 0x8000) != 0
            val opcode = (flags and 0x7800) shr 11
            val qdCount = byteBuffer.short.toInt()

            if (isResponse || opcode != 0 || qdCount < 1) return null

            val sb = StringBuilder()
            var domainName = ""
            try {
                byteBuffer.short; byteBuffer.short; byteBuffer.short
                while (byteBuffer.hasRemaining()) {
                    val len = byteBuffer.get().toInt() and 0xFF
                    if (len == 0) break
                    if (len > 63) return null
                    if (byteBuffer.remaining() < len) return null
                    val label = ByteArray(len)
                    byteBuffer.get(label)
                    if (sb.isNotEmpty()) sb.append('.')
                    sb.append(String(label, Charsets.US_ASCII))
                }
                if (byteBuffer.remaining() < 4) return null
                domainName = sb.toString().lowercase()
            } catch (e: Exception) {
                return null
            }
            val rawCopy = ByteArray(length)
            System.arraycopy(buffer, 0, rawCopy, 0, length)
            return DnsPacket(id, domainName, rawCopy)
        }
    }
}