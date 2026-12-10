package com.roytech.roadguard.vpn

import java.nio.ByteBuffer

object DnsResponseFactory {
    fun createBlockResponse(query: DnsPacket): ByteArray {
        val queryData = query.rawData
        var offset = 12
        while (offset < queryData.size) {
            val len = queryData[offset].toInt() and 0xFF
            offset++
            if (len == 0) {
                offset += 4
                break
            }
            offset += len
        }
        val response = ByteArray(offset + 16)
        System.arraycopy(queryData, 0, response, 0, offset)

        val buffer = ByteBuffer.wrap(response)
        buffer.putShort(query.transactionId)
        buffer.putShort(0x8180.toShort())
        buffer.putShort(1)
        buffer.putShort(1)
        buffer.putShort(0)
        buffer.putShort(0)

        buffer.position(offset)
        buffer.put(0xC0.toByte())
        buffer.put(12.toByte())
        buffer.putShort(1)
        buffer.putShort(1)
        buffer.putInt(60)
        buffer.putShort(4)
        buffer.put(byteArrayOf(0, 0, 0, 0))

        return response
    }
}