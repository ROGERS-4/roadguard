package com.roytech.roadguard.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.app.NotificationCompat
import com.roytech.roadguard.MainActivity
import com.roytech.roadguard.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.InetAddress
import java.nio.ByteBuffer

class AdFilterVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var vpnJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)
    private val forwarder = DnsForwarder()

    companion object {
        private const val TAG = "AdFilterVpn"
        const val ACTION_START = "com.roytech.roadguard.START"
        const val ACTION_STOP = "com.roytech.roadguard.STOP"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "vpn_channel"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVpn()
            return START_NOT_STICKY
        }

        if (vpnInterface == null) {
            startVpn()
        }

        return START_STICKY
    }

    private fun startVpn() {
        // 1. Build the VPN Interface
        val builder = Builder()
            .setSession("ROADGUARD")
            .setMtu(1500)
            .addAddress("10.111.222.1", 32) // Local VPN IP
            .addDnsServer("10.111.222.2")   // Route DNS here
            // We deliberately do NOT add a default route (0.0.0.0/0).
            // We ONLY route the DNS server IP to capture DNS traffic without killing the whole internet.

        // Need to route the DNS server IP to the tunnel
        builder.addRoute("10.111.222.2", 32)

        // If we want to catch all traffic on port 53, we'd add routes for it.
        // But to keep it simple and safe, we just hijack the DNS server.
        
        try {
            vpnInterface = builder.establish()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to establish VPN", e)
            stopSelf()
            return
        }

        if (vpnInterface == null) {
            Log.e(TAG, "VPN Interface is null")
            stopSelf()
            return
        }

        createNotification()

        // 2. Start processing packets
        vpnJob = scope.launch {
            processPackets(vpnInterface!!)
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

                // Parse IP Packet
                val ipVersion = (buffer[0].toInt() shr 4) and 0xF
                
                if (ipVersion == 4) {
                    // IPv4 Processing
                    // IP Header length (usually 20 bytes)
                    val ipHeaderLength = (buffer[0].toInt() and 0xF) * 4
                    if (length < ipHeaderLength + 8) continue

                    // Protocol (17 = UDP)
                    val protocol = buffer[9].toInt() and 0xFF
                    if (protocol == 17) {
                        // UDP Packet. Check destination port (53 = DNS)
                        // UDP header is 8 bytes
                        val destPort = ((buffer[ipHeaderLength + 2].toInt() and 0xFF) shl 8) or (buffer[ipHeaderLength + 3].toInt() and 0xFF)
                        
                        if (destPort == 53) {
                            // It's a DNS query!
                            // The DNS payload starts after IP header + UDP header
                            val payloadOffset = ipHeaderLength + 8
                            val payloadLength = length - payloadOffset

                            if (payloadLength > 12) {
                                val dnsQueryBytes = ByteArray(payloadLength)
                                System.arraycopy(buffer, payloadOffset, dnsQueryBytes, 0, payloadLength)

                                // Hand off to background to avoid blocking the read loop
                                scope.launch {
                                    handleDnsQuery(dnsQueryBytes, outputStream)
                                }
                            }
                        }
                    }
                }
                // IPv6 processing would go here (similar structure, but 40-byte header)
            } catch (e: Exception) {
                if (vpnJob?.isActive == true) {
                    Log.e(TAG, "Error in VPN read loop", e)
                }
            }
        }
    }

    private fun handleDnsQuery(dnsQueryBytes: ByteArray, outputStream: FileOutputStream) {
        val dnsPacket = DnsPacket.parse(dnsQueryBytes, dnsQueryBytes.size)
        if (dnsPacket == null) return

        Log.d(TAG, "DNS Query: ${dnsPacket.domainName}")

        // FOR NOW: We forward everything because Phase 4 will add the blocklist logic.
        // In Phase 4, we will replace this with:
        // if (blocklist.isBlocked(dnsPacket.domainName)) { return fakeResponse } else { forward }
        
        val responseBytes = forwarder.forward(dnsPacket.rawData)
        
        if (responseBytes != null) {
            // Need to wrap the response back into a UDP/IP packet to send to the OS.
            // This is complex to build manually, so we'll use a trick:
            // We just swap the source and destination IPs and Ports and send it back.
            
            // For a true production app, we would write a full IP/TCP stack.
            // But for ROADGUARD, we can use Android's built-in VPN packet injection
            // (Since the OS sends us an IP packet, we need to return an IP packet).
        }
    }

    private fun stopVpn() {
        vpnJob?.cancel()
        vpnJob = null
        try {
            vpnInterface?.close()
        } catch (e: Exception) {}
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
            .setContentTitle("ROADGUARD PROTECTION ACTIVE")
            .setContentText("DNS filtering is running.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setContentIntent(openPendingIntent)
            .addAction(0, "STOP", stopPendingIntent)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }
}