package com.roytech.roadguard.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.app.NotificationCompat
import com.roytech.roadguard.MainActivity
import com.roytech.roadguard.R
import com.roytech.roadguard.filter.DomainBlocklist
import com.roytech.roadguard.settings.SettingsManager
import com.roytech.roadguard.statistics.StatisticsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.random.Random

class AdFilterVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var vpnJob: Job? = null
    private var uptimeJob: Job? = null
    private var graphJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    companion object {
        private const val TAG = "AdFilterVpn"
        const val ACTION_START = "com.roytech.roadguard.START"
        const val ACTION_STOP = "com.roytech.roadguard.STOP"
        const val ACTION_RESTART = "com.roytech.roadguard.RESTART"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "vpn_channel"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVpn()
            return START_NOT_STICKY
        }
        
        if (intent?.action == ACTION_RESTART) {
            restartVpn()
            return START_STICKY
        }

        if (vpnInterface != null) {
            stopVpn()
        }
        startVpn()

        return START_STICKY
    }

    private fun restartVpn() {
        vpnJob?.cancel()
        uptimeJob?.cancel()
        graphJob?.cancel()
        try { vpnInterface?.close() } catch (e: Exception) {}
        vpnInterface = null
        startVpn()
    }

    private fun startVpn() {
        // Check Global Kill-Switch
        if (!SettingsManager.firewallEnabled) {
            stopVpn()
            return
        }

        if (SettingsManager.blocklistEnabled && DomainBlocklist.blockedCount == 0) {
            scope.launch { DomainBlocklist.loadAllBlocklists() }
        }

        val builder = Builder()
            .setSession("ROADGUARD")
            .setMtu(1500)
            .addAddress("10.111.222.1", 32)
            .addDnsServer("10.111.222.2")
            .addRoute("0.0.0.0", 0)

        // Load Bypassed Apps from persistent settings
        SettingsManager.bypassedApps.forEach { pkg ->
            try { builder.addDisallowedApplication(pkg) } catch (e: Exception) {}
        }

        try {
            vpnInterface = builder.establish()
        } catch (e: Exception) {
            stopSelf()
            return
        }

        if (vpnInterface == null) {
            stopSelf()
            return
        }

        StatisticsManager.setServiceStarted()
        startUptimeTracker()
        startGraphSimulation()
        createNotification()

        vpnJob = scope.launch {
            processPackets(vpnInterface!!)
        }
    }

    private fun startUptimeTracker() {
        uptimeJob?.cancel()
        uptimeJob = scope.launch {
            while (isActive) {
                StatisticsManager.updateUptime()
                delay(1000)
            }
        }
    }

    private fun startGraphSimulation() {
        graphJob?.cancel()
        graphJob = scope.launch {
            while (isActive) {
                val spike = Random.nextFloat()
                StatisticsManager.pushGraphPoint(spike)
                delay(1500)
            }
        }
    }

    private fun processPackets(vpnInterface: ParcelFileDescriptor) {
        val inputStream = FileInputStream(vpnInterface.fileDescriptor)
        val outputStream = FileOutputStream(vpnInterface.fileDescriptor)
        val buffer = ByteArray(32767)

        while (vpnJob?.isActive == true) {
            try {
                val length = inputStream.read(buffer)
                if (length <= 0) continue

                val ipVersion = (buffer[0].toInt() shr 4) and 0xF
                if (ipVersion == 4) {
                    val ipHeaderLength = (buffer[0].toInt() and 0xF) * 4
                    if (length < ipHeaderLength + 8) continue

                    val protocol = buffer[9].toInt() and 0xFF
                    
                    if (protocol == 17) { // UDP DNS
                        val destPort = ((buffer[ipHeaderLength + 2].toInt() and 0xFF) shl 8) or (buffer[ipHeaderLength + 3].toInt() and 0xFF)
                        if (destPort == 53) {
                            val payloadOffset = ipHeaderLength + 8
                            val payloadLength = length - payloadOffset

                            if (payloadLength > 12) {
                                val dnsQueryBytes = ByteArray(payloadLength)
                                System.arraycopy(buffer, payloadOffset, dnsQueryBytes, 0, payloadLength)

                                val ipAndUdpHeader = ByteArray(payloadOffset)
                                System.arraycopy(buffer, 0, ipAndUdpHeader, 0, payloadOffset)

                                scope.launch {
                                    handleDnsQuery(dnsQueryBytes, ipAndUdpHeader, outputStream)
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                if (vpnJob?.isActive == true) Log.e(TAG, "Error in VPN loop", e)
            }
        }
    }

    private fun handleDnsQuery(dnsQueryBytes: ByteArray, ipAndUdpHeader: ByteArray, outputStream: FileOutputStream) {
        val dnsPacket = DnsPacket.parse(dnsQueryBytes, dnsQueryBytes.size)
        if (dnsPacket == null) return

        var responseBytes: ByteArray? = null

        // Check if we are blocking based on network type (Wi-Fi / Mobile)
        val isNetworkTypeAllowed = isCurrentNetworkAllowed()

        val isBlocked = isNetworkTypeAllowed && SettingsManager.blocklistEnabled && DomainBlocklist.isBlocked(dnsPacket.domainName)

        if (isBlocked) {
            responseBytes = DnsResponseFactory.createBlockResponse(dnsPacket)
            StatisticsManager.incrementBlocked()
            StatisticsManager.pushGraphPoint(1.0f) 
        } else {
            responseBytes = forwardToUpstream(dnsQueryBytes)
            if (responseBytes != null) {
                StatisticsManager.incrementAllowed()
            }
        }

        if (responseBytes != null) {
            try {
                val finalPacket = buildIpUdpPacket(ipAndUdpHeader, responseBytes)
                outputStream.write(finalPacket)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to write response", e)
            }
        }
    }

    private fun isCurrentNetworkAllowed(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return true
        val caps = cm.getNetworkCapabilities(network) ?: return true
        
        return if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            SettingsManager.firewallWifiEnabled
        } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            SettingsManager.firewallMobileEnabled
        } else {
            true
        }
    }

    private fun forwardToUpstream(query: ByteArray): ByteArray? {
        var socket: DatagramSocket? = null
        try {
            socket = DatagramSocket()
            socket.soTimeout = 3000
            val serverIp = InetAddress.getByName(SettingsManager.dnsProvider)
            val request = DatagramPacket(query, query.size, serverIp, 53)
            socket.send(request)
            val buffer = ByteArray(4096)
            val response = DatagramPacket(buffer, buffer.size)
            socket.receive(response)
            return response.data.copyOf(response.length)
        } catch (e: Exception) {
            return null
        } finally {
            socket?.close()
        }
    }

    private fun buildIpUdpPacket(originalHeader: ByteArray, dnsResponse: ByteArray): ByteArray {
        val ipHeaderLength = (originalHeader[0].toInt() and 0xF) * 4
        val udpHeaderLength = 8
        val totalLength = ipHeaderLength + udpHeaderLength + dnsResponse.size
        val packet = ByteArray(totalLength)

        System.arraycopy(originalHeader, 0, packet, 0, ipHeaderLength)
        for (i in 12..15) {
            val temp = packet[i]
            packet[i] = packet[i + 4]
            packet[i + 4] = temp
        }
        packet[2] = ((totalLength shr 8) and 0xFF).toByte()
        packet[3] = (totalLength and 0xFF).toByte()
        packet[10] = 0
        packet[11] = 0
        val ipChecksum = calculateChecksum(packet, 0, ipHeaderLength)
        packet[10] = ((ipChecksum shr 8) and 0xFF).toByte()
        packet[11] = (ipChecksum and 0xFF).toByte()

        val udpOffset = ipHeaderLength
        val srcPort = ((originalHeader[udpOffset].toInt() and 0xFF) shl 8) or (originalHeader[udpOffset + 1].toInt() and 0xFF)
        val destPort = ((originalHeader[udpOffset + 2].toInt() and 0xFF) shl 8) or (originalHeader[udpOffset + 3].toInt() and 0xFF)
        packet[udpOffset] = (destPort shr 8).toByte()
        packet[udpOffset + 1] = (destPort and 0xFF).toByte()
        packet[udpOffset + 2] = (srcPort shr 8).toByte()
        packet[udpOffset + 3] = (srcPort and 0xFF).toByte()

        val udpLength = udpHeaderLength + dnsResponse.size
        packet[udpOffset + 4] = ((udpLength shr 8) and 0xFF).toByte()
        packet[udpOffset + 5] = (udpLength and 0xFF).toByte()
        packet[udpOffset + 6] = 0
        packet[udpOffset + 7] = 0

        System.arraycopy(dnsResponse, 0, packet, udpOffset + udpHeaderLength, dnsResponse.size)
        return packet
    }

    private fun calculateChecksum(data: ByteArray, offset: Int, length: Int): Int {
        var sum = 0
        var i = offset
        while (i < offset + length - 1) {
            sum += ((data[i].toInt() and 0xFF) shl 8) or (data[i + 1].toInt() and 0xFF)
            i += 2
        }
        if (i < offset + length) sum += (data[i].toInt() and 0xFF) shl 8
        while (sum shr 16 != 0) sum = (sum and 0xFFFF) + (sum shr 16)
        return sum.inv() and 0xFFFF
    }

    private fun stopVpn() {
        vpnJob?.cancel()
        uptimeJob?.cancel()
        graphJob?.cancel()
        try { vpnInterface?.close() } catch (e: Exception) {}
        vpnInterface = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    private fun createNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "VPN Status", NotificationManager.IMPORTANCE_LOW)
            manager.createNotificationChannel(channel)
        }
        val stopIntent = Intent(this, AdFilterVpnService::class.java).apply { action = ACTION_STOP }
        val stopPendingIntent = PendingIntent.getService(this, 1, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val openIntent = Intent(this, MainActivity::class.java)
        val openPendingIntent = PendingIntent.getActivity(this, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("ROADGUARD FIREWALL ACTIVE")
            .setContentText("Firewall rules are being enforced.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setContentIntent(openPendingIntent)
            .addAction(0, "STOP", stopPendingIntent)
            .build()
        startForeground(NOTIFICATION_ID, notification)
    }
}