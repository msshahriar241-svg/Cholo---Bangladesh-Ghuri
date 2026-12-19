package com.example.cholo___bangladesh_ghuri.core.network

import okhttp3.Dns
import java.net.Inet6Address
import java.net.InetAddress

object Ipv4First : Dns {
    override fun lookup(hostname: String): List<InetAddress> =
        Dns.SYSTEM.lookup(hostname).sortedBy { it is Inet6Address }
}