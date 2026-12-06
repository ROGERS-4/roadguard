package com.roytech.roadguard.vpn

import java.nio.ByteBuffer

/**
 * Represents a parsed DNS query.
 * Extracts the transaction ID, the requested domain name, and the raw original packet.
 */
data class DnsPacket(
    val transactionId: Short,
    val domainName: String,
    val rawData: ByteArray
) {
    companion object {
        /**
         * Parses a raw UDP DNS query.
         * Returns null if the packet is malformed, too short, or not a standard query.
         */
        fun parse(buffer: ByteArray, length: Int): DnsPacket? {
            if (length < 12) return null // Header is 12 bytes minimum

            val byteBuffer = ByteBuffer.wrap(buffer, 0, length)
            val id = byteBuffer.short

            // Read flags: QR (1 bit), Opcode (4 bits), AA (1 bit), TC (1 bit), RD (1 bit), RA (1 bit), Z (3 bits), RCODE (4 bits)
            val flags = byteBuffer.short.toInt()
            val isResponse = (flags and 0x8000) != 0
            val opcode = (flags and 0x7800) shr 11
            val qdCount = byteBuffer.short.toInt()

            // We only process standard queries (opcode 0, not a response) with at least 1 question
            if (isResponse || opcode != 0 || qdCount < 1) return null

            val sb = StringBuilder()
            var domainName = ""

            try {
                // Skip AN, NS, AR counts
                byteBuffer.short // AN
                byteBuffer.short // NS
                byteBuffer.short // AR

                // Parse the QNAME
                while (byteBuffer.hasRemaining()) {
                    val len = byteBuffer.get().toInt() and 0xFF
                    if (len == 0) break // End of domain name
                    if (len > 63) return null // Malformed length
                    if (byteBuffer.remaining() < len) return null

                    val label = ByteArray(len)
                    byteBuffer.get(label)
                    if (sb.isNotEmpty()) sb.append('.')
                    sb.append(String(label, Charsets.US_ASCII))
                }

                // QTYPE (2 bytes) and QCLASS (2 bytes) must exist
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