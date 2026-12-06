package com.roytech.roadguard.vpn

import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException

/**
 * Handles forwarding non-blocked DNS queries to an upstream resolver (e.g., 1.1.1.1).
 */
class DnsForwarder(
    private val upstreamAddress: String = "1.1.1.1",
    private val timeoutMs: Int = 5000
) {
    private val serverIp: InetAddress = InetAddress.getByName(upstreamAddress)

    /**
     * Sends the raw query to the upstream DNS server and waits for the response.
     * Returns null if the upstream fails or times out.
     */
    fun forward(query: ByteArray): ByteArray? {
        var socket: DatagramSocket? = null
        try {
            socket = DatagramSocket()
            socket.soTimeout = timeoutMs

            val requestPacket = DatagramPacket(query, query.size, serverIp, 53)
            socket.send(requestPacket)

            val buffer = ByteArray(4096)
            val responsePacket = DatagramPacket(buffer, buffer.size)
            
            socket.receive(responsePacket)
            
            return responsePacket.data.copyOf(responsePacket.length)
            
        } catch (e: SocketTimeoutException) {
            return null
        } catch (e: IOException) {
            return null
        } finally {
            socket?.close()
        }
    }
}