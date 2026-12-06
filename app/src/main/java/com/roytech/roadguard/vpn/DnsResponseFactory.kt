package com.roytech.roadguard.vpn

import java.nio.ByteBuffer

/**
 * Creates DNS responses locally when a domain is blocked.
 * This is much faster than sending it upstream and prevents the ad from loading.
 */
object DnsResponseFactory {

    /**
     * Creates a DNS response with RCODE 3 (Name Error / NXDOMAIN).
     * This tells the app "This domain does not exist".
     */
    fun createNxDomainResponse(query: DnsPacket): ByteArray {
        return createResponse(query, 3) // RCODE 3 = NXDOMAIN
    }

    /**
     * Creates a DNS response pointing to 0.0.0.0 (NULL IP).
     * Sometimes better than NXDOMAIN because some apps ignore NXDOMAIN.
     */
    fun createBlockResponse(query: DnsPacket): ByteArray {
        val queryData = query.rawData
        
        // We need to figure out where the Question section ends.
        // We can parse the query packet to find the length of the domain name.
        var offset = 12 // Start after header
        while (offset < queryData.size) {
            val len = queryData[offset].toInt() and 0xFF
            offset++
            if (len == 0) {
                offset += 4 // Skip QTYPE (2) and QCLASS (2)
                break
            }
            offset += len
        }

        // We will append an Answer section
        // Total length = Query Length + Answer (16 bytes for IPv4 pointer)
        val response = ByteArray(offset + 16)
        System.arraycopy(queryData, 0, response, 0, offset)

        val buffer = ByteBuffer.wrap(response)

        // Header
        buffer.putShort(query.transactionId) // ID
        buffer.putShort(0x8180.toShort())    // Flags: Response, RD=1, RA=1, RCODE=0
        buffer.putShort(1)                   // QDCOUNT
        buffer.putShort(1)                   // ANCOUNT (1 Answer)
        buffer.putShort(0)                   // NSCOUNT
        buffer.putShort(0)                   // ARCOUNT

        // The question is already copied over from the queryData by the arraycopy above
        buffer.position(offset)

        // Answer Section
        buffer.put(0xC0.toByte())            // Name Pointer (points to question name)
        buffer.put(12.toByte())              // Pointer offset
        buffer.putShort(1)                   // TYPE: A
        buffer.putShort(1)                   // CLASS: IN
        buffer.putInt(60)                    // TTL: 60 seconds
        buffer.putShort(4)                   // RDLENGTH: 4 bytes (IPv4)
        buffer.put(byteArrayOf(0, 0, 0, 0))  // RDATA: 0.0.0.0

        return response
    }

    private fun createResponse(query: DnsPacket, rcode: Int): ByteArray {
        val queryData = query.rawData
        val response = ByteArray(queryData.size)
        System.arraycopy(queryData, 0, response, 0, queryData.size)

        val buffer = ByteBuffer.wrap(response)
        
        // ID is same
        buffer.putShort(0, query.transactionId)
        
        // Set Flags: QR=1 (Response), Opcode=0, AA=0, TC=0, RD=1, RA=1, RCODE
        val flags = 0x8180 or (rcode and 0xF)
        buffer.putShort(2, flags.toShort())
        
        // ANCOUNT = 0 (No answers)
        buffer.putShort(6, 0)
        
        // NSCOUNT = 0
        buffer.putShort(8, 0)
        
        // ARCOUNT = 0
        buffer.putShort(10, 0)

        return response
    }
}