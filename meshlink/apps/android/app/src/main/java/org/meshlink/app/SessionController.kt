package org.meshlink.app

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.meshlink.protocol.Delivery
import org.meshlink.protocol.Frame
import java.util.UUID
import java.util.concurrent.Executors

internal enum class PeerPhase { DISCOVERED, REQUESTING, AWAITING_APPROVAL, APPROVED, NEGOTIATING, CONNECTED, DISCONNECTED }
internal data class Peer(val endpoint: String, val alias: String, val phase: PeerPhase)
internal data class Approval(val endpoint: String, val alias: String, val code: String)
internal data class MessageItem(val id: String, val peer: String, val body: String, val state: String, val incoming: Boolean, val created: Long)
internal enum class EventKind { SESSION_STARTED, SESSION_STOPPED, PEER_FOUND, APPROVAL_REQUESTED, PEER_CONNECTED, PEER_DISCONNECTED, FRAME_REJECTED, DESTINATION_SAVED, RECEIPT_RECEIVED, NETWORK_ERROR, STORAGE_ERROR }
internal data class DiagnosticEvent(val kind: EventKind, val at: Long)
internal data class SessionSnapshot(
    val status: Int = R.string.stopped,
    val running: Boolean = false,
    val starting: Boolean = false,
    val peers: List<Peer> = emptyList(),
    val approvals: List<Approval> = emptyList(),
    val contacts: Map<String, String> = emptyMap(),
    val messages: List<MessageItem> = emptyList(),
    val pending: Int = 0,
    val transfers: Int = 0,
    val rejectedFrames: Int = 0,
    val lastExchange: Long? = null,
    val queuedSequence: Long = 0,
    val diagnostics: List<DiagnosticEvent> = emptyList(),
    val storageError: Boolean = false
)

/** Owns the actual transport lifecycle. Database work is serialized; UI observes immutable Flow state. */
internal class SessionController(
    private val store: Store,
    preferences: SharedPreferences,
    factory: Transport.Factory,
    private val now: () -> Long = System::currentTimeMillis
) : Transport.Events {
    constructor(context: Context) : this(
        Store.open(context), context.getSharedPreferences("local", Context.MODE_PRIVATE),
        Transport.Factory { NearbyTransport(context, it) }
    )

    val profile = LocalProfileStore(preferences)
    private val main = Handler(Looper.getMainLooper())
    private val timers = Handler(Looper.getMainLooper())
    private val disk = Executors.newSingleThreadExecutor()
    private val transport = factory.create(this)
    private val mutable = MutableStateFlow(SessionSnapshot(contacts = profile.contacts()))
    val state: StateFlow<SessionSnapshot> = mutable.asStateFlow()
    private val peers = linkedMapOf<String, Peer>()
    private val approvals = linkedMapOf<String, Approval>()
    private val connected = mutableSetOf<String>()
    private val sessions = linkedMapOf<String, UUID>()
    private val endpointEpoch = mutableMapOf<String, Int>()
    private var nextEndpointEpoch = 0
    private var epoch = 0
    private var alias = ""
    @Volatile private var closed = false

    init {
        database {
            store.messages().pending().forEach { message ->
                message.state = Delivery.recover(Delivery.State.valueOf(message.state), message.expires, now()).name
                store.messages().update(message)
            }
            refresh()
        }
    }

    private fun publish(change: (SessionSnapshot) -> SessionSnapshot = { it }) {
        if (!closed) mutable.value = change(mutable.value).copy(peers = peers.values.toList(), approvals = approvals.values.toList(), contacts = profile.contacts())
    }
    private fun event(kind: EventKind) = publish { it.copy(diagnostics = (it.diagnostics + DiagnosticEvent(kind, now())).takeLast(30)) }
    private fun database(action: () -> Unit) {
        if (closed) return
        disk.execute {
            try { action() } catch (_: Exception) {
                main.post { if (!closed) { stop(); publish { it.copy(storageError = true, status = R.string.storage_error) }; event(EventKind.STORAGE_ERROR) } }
            }
        }
    }
    private fun refresh() {
        val items = store.messages().recent().map { MessageItem(it.id, it.peer, it.body, it.state, it.incoming, it.created) }
        val pending = store.messages().pending().size
        main.post { publish { it.copy(messages = items, pending = pending) } }
    }

    fun start() {
        if (closed || state.value.storageError || state.value.running || state.value.starting) return
        val current = ++epoch
        alias = "ML-${UUID.randomUUID().toString().take(8)}"
        publish { it.copy(status = R.string.starting, starting = true, transfers = 0) }
        transport.start(alias)
        timers.postDelayed({ if (current == epoch && state.value.starting) { stop(); problem() } }, 30_000)
    }
    fun stop() {
        epoch++; timers.removeCallbacksAndMessages(null)
        transport.stop(); sessions.clear(); connected.clear(); approvals.clear(); peers.clear(); endpointEpoch.clear()
        if (state.value.running || state.value.starting) event(EventKind.SESSION_STOPPED)
        publish { it.copy(running = false, starting = false, status = R.string.stopped) }
    }
    override fun started() {
        if (closed || !state.value.starting) return
        val current = epoch
        publish { it.copy(running = true, starting = false, status = R.string.active) }; event(EventKind.SESSION_STARTED)
        timers.post(tick)
        timers.postDelayed({ if (epoch == current) stop() }, 15 * 60_000L)
    }
    override fun found(endpoint: String, alias: String) {
        if (!state.value.running && !state.value.starting) return
        if (peers[endpoint]?.phase !in setOf(PeerPhase.CONNECTED, PeerPhase.NEGOTIATING, PeerPhase.APPROVED, PeerPhase.AWAITING_APPROVAL, PeerPhase.REQUESTING)) {
            peers[endpoint] = Peer(endpoint, alias.take(64), PeerPhase.DISCOVERED); event(EventKind.PEER_FOUND)
        }
        publish()
    }
    override fun lost(endpoint: String) {
        if (endpoint !in connected && endpoint !in approvals) peers.remove(endpoint)
        publish()
    }
    fun request(endpoint: String) {
        if (!state.value.running || peers[endpoint]?.phase !in setOf(PeerPhase.DISCOVERED, PeerPhase.DISCONNECTED)) return
        peers[endpoint] = peers.getValue(endpoint).copy(phase = PeerPhase.REQUESTING); publish()
        transport.request(endpoint, alias)
        val generation = endpointEpoch.getOrPut(endpoint) { ++nextEndpointEpoch }
        timers.postDelayed({ if (endpointEpoch[endpoint] == generation && endpoint !in connected) disconnect(endpoint) }, 30_000)
    }
    override fun approval(endpoint: String, alias: String, code: String) {
        if (!state.value.running || code.isBlank() || approvals.size >= 8) { transport.approve(endpoint, false); return }
        peers[endpoint] = Peer(endpoint, alias.take(64), PeerPhase.AWAITING_APPROVAL)
        approvals[endpoint] = Approval(endpoint, alias.take(64), code)
        val generation = endpointEpoch.getOrPut(endpoint) { ++nextEndpointEpoch }
        event(EventKind.APPROVAL_REQUESTED); publish()
        timers.postDelayed({ if (endpointEpoch[endpoint] == generation && endpoint !in connected) disconnect(endpoint) }, 30_000)
    }
    fun approve(endpoint: String, accept: Boolean) {
        if (!state.value.running || approvals.remove(endpoint) == null) return
        peers[endpoint]?.let { peers[endpoint] = it.copy(phase = if (accept) PeerPhase.APPROVED else PeerPhase.DISCONNECTED) }
        publish(); transport.approve(endpoint, accept)
    }
    override fun connected(endpoint: String) {
        if (!state.value.running) { transport.disconnect(endpoint); return }
        connected.add(endpoint)
        peers[endpoint]?.let { peers[endpoint] = it.copy(phase = PeerPhase.NEGOTIATING) }
        val generation = endpointEpoch.getOrPut(endpoint) { ++nextEndpointEpoch }
        val hello = Frame(Frame.Kind.HELLO, UUID.randomUUID(), profile.identity, ZERO, now() + 60_000, "").encode()
        transport.send(endpoint, hello) { disconnect(endpoint) }
        timers.postDelayed({ if (endpointEpoch[endpoint] == generation && endpoint in connected && endpoint !in sessions) transport.send(endpoint, hello) { disconnect(endpoint) } }, 2_000)
        timers.postDelayed({ if (endpointEpoch[endpoint] == generation && endpoint !in sessions) disconnect(endpoint) }, 15_000)
        publish()
    }
    fun disconnect(endpoint: String) { transport.disconnect(endpoint); disconnected(endpoint) }
    override fun disconnected(endpoint: String) {
        val existed = connected.remove(endpoint) || sessions.containsKey(endpoint) || approvals.containsKey(endpoint)
        sessions.remove(endpoint); approvals.remove(endpoint); endpointEpoch.remove(endpoint)
        peers[endpoint]?.let { peers[endpoint] = it.copy(phase = PeerPhase.DISCONNECTED) }
        if (existed) event(EventKind.PEER_DISCONNECTED)
        publish()
    }
    override fun problem() {
        stop()
        publish { it.copy(status = R.string.network_error, starting = false) }; event(EventKind.NETWORK_ERROR)
    }
    override fun transferred() { publish { it.copy(transfers = it.transfers + 1, lastExchange = now()) } }
    private fun rejectFrame() { publish { it.copy(rejectedFrames = it.rejectedFrames + 1, status = R.string.invalid_frame) }; event(EventKind.FRAME_REJECTED) }
    override fun bytes(endpoint: String, bytes: ByteArray) {
        if (closed || endpoint !in connected) return
        val frame = try { Frame.decode(bytes) } catch (_: Exception) { rejectFrame(); return }
        if (frame.expiresAt <= now() || frame.expiresAt > now() + 25 * 60 * 60_000L) { rejectFrame(); return }
        if (frame.kind == Frame.Kind.HELLO) {
            val existing = sessions[endpoint]
            if (frame.sender == profile.identity || frame.recipient != ZERO || (existing != null && existing != frame.sender) || (existing == null && frame.sender in sessions.values)) {
                rejectFrame(); disconnect(endpoint); return
            }
            sessions[endpoint] = frame.sender
            peers[endpoint]?.let { peers[endpoint] = it.copy(phase = PeerPhase.CONNECTED) }
            profile.saveContact(frame.sender, peers[endpoint]?.alias.orEmpty())
            publish(); event(EventKind.PEER_CONNECTED); flush(); return
        }
        if (sessions[endpoint] != frame.sender || frame.recipient != profile.identity) { rejectFrame(); return }
        if (frame.kind == Frame.Kind.TEXT && frame.body.isBlank()) { rejectFrame(); return }
        val acceptedEpoch = epoch
        database {
            val existing = store.messages().find(frame.id.toString())
            if (frame.kind == Frame.Kind.TEXT) {
                if (existing != null && (!existing.incoming || existing.peer != frame.sender.toString() || existing.body != frame.body || existing.expires != frame.expiresAt)) {
                    main.post { rejectFrame() }; return@database
                }
                if (existing == null) {
                    if (store.messages().count() >= MAX_MESSAGES) return@database
                    val message = Store.Message().apply {
                        id = frame.id.toString(); peer = frame.sender.toString(); body = frame.body; incoming = true
                        state = "DESTINATION_DELIVERED"; created = now(); expires = frame.expiresAt
                    }
                    store.messages().insert(message)
                }
                val receipt = Frame(Frame.Kind.RECEIPT, frame.id, profile.identity, frame.sender, frame.expiresAt, "").encode()
                main.post {
                    if (!closed && epoch == acceptedEpoch && sessions[endpoint] == frame.sender) {
                        // Room commit completed before this destination receipt is sent.
                        transport.send(endpoint, receipt) { problem() }
                        publish { it.copy(lastExchange = now()) }; event(EventKind.DESTINATION_SAVED)
                    }
                }
            } else if (existing != null && !existing.incoming) {
                if (existing.expires != frame.expiresAt || existing.peer != frame.sender.toString()) { main.post { rejectFrame() }; return@database }
                existing.state = Delivery.receipt(Delivery.State.valueOf(existing.state), existing.peer == frame.sender.toString(), existing.expires, now()).name
                store.messages().update(existing)
                main.post { publish { it.copy(lastExchange = now()) }; event(EventKind.RECEIPT_RECEIVED) }
            }
            refresh()
        }
    }

    fun queue(recipient: String, body: String) {
        if (closed || state.value.storageError || body.isBlank()) return
        val frame = try { Frame(Frame.Kind.TEXT, UUID.randomUUID(), profile.identity, UUID.fromString(recipient), now() + 24 * 60 * 60_000L, body) }
        catch (_: Exception) { publish { it.copy(status = R.string.invalid_text) }; return }
        database {
            if (store.messages().count() >= MAX_MESSAGES) { main.post { publish { it.copy(status = R.string.storage_limit) } }; return@database }
            store.messages().insert(Store.Message().apply {
                id = frame.id.toString(); peer = recipient; this.body = body; created = now(); expires = frame.expiresAt
            })
            main.post {
                if (profile.draft() == body) profile.draft("")
                publish { it.copy(queuedSequence = it.queuedSequence + 1) }
                flush()
            }
            refresh()
        }
    }
    private val tick = object : Runnable {
        override fun run() { if (!closed && state.value.running) { flush(); timers.postDelayed(this, 5_000) } }
    }
    private fun flush() {
        if (closed) return
        val currentPeers = sessions.toMap()
        val acceptedEpoch = epoch
        database {
            var attempts = 0
            for (message in store.messages().pending()) {
                val state = Delivery.recover(Delivery.State.valueOf(message.state), message.expires, now())
                if (state == Delivery.State.EXPIRED) { message.state = state.name; store.messages().update(message); continue }
                if (message.retryAt > now()) continue
                val endpoint = currentPeers.entries.firstOrNull { it.value.toString() == message.peer }?.key ?: continue
                if (attempts++ >= 16) break
                message.state = "TRANSFERRING"
                message.retryAt = now() + Delivery.retryDelay(message.attempts++, Math.random())
                store.messages().update(message)
                val frame = Frame(Frame.Kind.TEXT, UUID.fromString(message.id), profile.identity, UUID.fromString(message.peer), message.expires, message.body)
                main.post {
                    if (!closed && epoch == acceptedEpoch && sessions[endpoint]?.toString() == message.peer) transport.send(endpoint, frame.encode()) { failed(message.id) }
                    else failed(message.id)
                }
            }
            refresh()
        }
    }
    private fun failed(id: String) = database {
        store.messages().find(id)?.let {
            if (!Delivery.terminal(Delivery.State.valueOf(it.state))) { it.state = "RETRY_SCHEDULED"; store.messages().update(it); refresh() }
        }
    }
    fun close() {
        if (closed) return
        stop(); closed = true
        disk.execute { store.close() }; disk.shutdown()
    }
    companion object { private val ZERO = UUID(0, 0); private const val MAX_MESSAGES = 10_000 }
}
