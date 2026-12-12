package org.meshlink.app

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*

/** Real SDK transport. PermissionCoordinator checks before entry; revocation is caught here. */
@SuppressLint("MissingPermission")
internal class NearbyTransport(context: Context, private val events: Transport.Events) : Transport {
    private val client = Nearby.getConnectionsClient(context)
    private val pending = mutableSetOf<String>()
    private val approved = mutableSetOf<String>()
    private val active = mutableSetOf<String>()
    private val outbound = mutableMapOf<Long, () -> Unit>()
    private var running = false
    private var generation = 0

    private fun guarded(action: () -> Unit) {
        try { action() } catch (_: SecurityException) { stop(); events.problem() }
    }

    private fun payloadCallback(epoch: Int) = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (epoch != generation || !running || endpointId !in active) return
            if (payload.type == Payload.Type.BYTES) payload.asBytes()?.let { events.bytes(endpointId, it) }
        }
        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
            if (epoch != generation) return
            when (update.status) {
                PayloadTransferUpdate.Status.SUCCESS -> if (outbound.remove(update.payloadId) != null) events.transferred()
                PayloadTransferUpdate.Status.FAILURE, PayloadTransferUpdate.Status.CANCELED -> outbound.remove(update.payloadId)?.invoke()
            }
        }
    }

    private fun lifecycle(epoch: Int) = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) = guarded {
            if (epoch != generation || !running || endpointId in active) {
                client.rejectConnection(endpointId); return@guarded
            }
            pending.add(endpointId)
            val code = info.authenticationDigits
            if (code.isNullOrBlank()) { pending.remove(endpointId); client.rejectConnection(endpointId); events.problem(); return@guarded }
            events.approval(endpointId, info.endpointName.take(64), code)
        }
        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (epoch != generation) return
            pending.remove(endpointId)
            if (running && endpointId in approved && result.status.isSuccess) {
                active.add(endpointId); events.connected(endpointId)
            } else {
                approved.remove(endpointId)
                guarded { client.disconnectFromEndpoint(endpointId) }
                events.disconnected(endpointId)
            }
        }
        override fun onDisconnected(endpointId: String) {
            if (epoch != generation) return
            pending.remove(endpointId); approved.remove(endpointId); active.remove(endpointId)
            events.disconnected(endpointId)
        }
    }

    override fun start(alias: String) = guarded {
        stop(); running = true
        val epoch = generation
        client.startAdvertising(alias, SERVICE, lifecycle(epoch), AdvertisingOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build())
            .addOnSuccessListener {
                if (!running || epoch != generation) return@addOnSuccessListener
                guarded {
                    client.startDiscovery(SERVICE, object : EndpointDiscoveryCallback() {
                        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
                            if (running && epoch == generation) events.found(endpointId, info.endpointName.take(64))
                        }
                        override fun onEndpointLost(endpointId: String) {
                            if (running && epoch == generation) events.lost(endpointId)
                        }
                    }, DiscoveryOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build())
                        .addOnSuccessListener { if (running && epoch == generation) events.started() }
                        .addOnFailureListener { if (epoch == generation) { stop(); events.problem() } }
                }
            }.addOnFailureListener { if (epoch == generation) { stop(); events.problem() } }
    }

    override fun stop() {
        running = false; generation++
        try { client.stopAdvertising(); client.stopDiscovery(); client.stopAllEndpoints() } catch (_: SecurityException) { /* Revoked by the OS. */ }
        pending.clear(); approved.clear(); active.clear(); outbound.clear()
    }

    override fun request(endpoint: String, alias: String) = guarded {
        if (!running || endpoint in active || !pending.add(endpoint)) return@guarded
        val epoch = generation
        client.requestConnection(alias, endpoint, lifecycle(epoch)).addOnFailureListener {
            if (epoch == generation) { pending.remove(endpoint); events.disconnected(endpoint); events.problem() }
        }
    }

    override fun approve(endpoint: String, accept: Boolean) = guarded {
        if (!running || endpoint !in pending) return@guarded
        if (accept) {
            approved.add(endpoint)
            val epoch = generation
            client.acceptConnection(endpoint, payloadCallback(epoch)).addOnFailureListener {
                if (epoch == generation) { disconnect(endpoint); events.problem() }
            }
        } else { pending.remove(endpoint); client.rejectConnection(endpoint) }
    }

    override fun send(endpoint: String, bytes: ByteArray, failed: () -> Unit) {
        if (!running || endpoint !in active || outbound.size >= 128) { failed(); return }
        try {
            val payload = Payload.fromBytes(bytes)
            outbound[payload.id] = failed
            client.sendPayload(endpoint, payload).addOnFailureListener { outbound.remove(payload.id)?.invoke() }
        } catch (_: SecurityException) { failed(); stop(); events.problem() }
    }

    override fun disconnect(endpoint: String) {
        pending.remove(endpoint); approved.remove(endpoint); active.remove(endpoint)
        guarded { client.disconnectFromEndpoint(endpoint) }
        events.disconnected(endpoint)
    }

    companion object { private const val SERVICE = "org.meshlink.experimental.direct.v1" }
}
