package org.meshlink.app

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.meshlink.protocol.Frame
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

/** Deterministic fake transport ONLY in androidTest. Never linked into the application APK. */
@RunWith(AndroidJUnit4::class)
class SessionControllerTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val databaseName = "session-test-${UUID.randomUUID()}.db"
    private val preferencesName = "session-test-${UUID.randomUUID()}"
    private lateinit var store: Store
    private lateinit var controller: SessionController
    private lateinit var fake: FakeTransport
    private val peer = UUID.randomUUID()
    private var clock = 1_000_000L
    private fun main(action: () -> Unit) = instrumentation.runOnMainSync(action)
    private fun waitUntil(condition: () -> Boolean) {
        val deadline = System.nanoTime() + 5_000_000_000L
        while (!condition()) { if (System.nanoTime() >= deadline) fail("Timed out waiting for an actual controller/database event"); instrumentation.waitForIdleSync(); Thread.sleep(10) }
    }
    @Before fun setup() {
        store = Room.databaseBuilder(context, Store::class.java, databaseName).allowMainThreadQueries().build()
        main {
            controller = SessionController(store, context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE), Transport.Factory { events -> FakeTransport(events, store).also { fake = it } }, { clock })
        }
        instrumentation.waitForIdleSync()
        waitUntil { store.isOpen }
    }
    @After fun cleanup() {
        main { controller.close() }; waitUntil { !store.isOpen }
        context.deleteDatabase(databaseName); context.deleteSharedPreferences(preferencesName)
    }
    private fun connect() {
        main {
            controller.start(); fake.events.found("test-endpoint", "Fictional test peer")
            controller.request("test-endpoint")
            fake.events.approval("test-endpoint", "Fictional test peer", "1234")
            controller.approve("test-endpoint", true)
            fake.events.bytes("test-endpoint", Frame(Frame.Kind.HELLO, UUID.randomUUID(), peer, UUID(0, 0), clock + 60_000, "").encode())
        }
    }
    @Test fun connectionRequiresExplicitApproval() {
        main {
            controller.start(); fake.events.found("test-endpoint", "Fictional test peer")
            controller.request("test-endpoint"); fake.events.approval("test-endpoint", "Fictional test peer", "1234")
        }
        assertTrue(fake.sent.isEmpty()); assertEquals(1, controller.state.value.approvals.size)
        main { controller.approve("test-endpoint", false) }
        assertTrue(fake.sent.isEmpty()); assertFalse(fake.accepted)
    }
    @Test fun localProfileAndDraftReopenWithoutCloudRegistration() {
        main {
            assertTrue(controller.profile.saveName("Fictional profile नमस्ते"))
            controller.profile.draft("fictional offline draft")
        }
        val reopened = LocalProfileStore(context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE))
        assertEquals(controller.profile.identity, reopened.identity)
        assertEquals("Fictional profile नमस्ते", reopened.name)
        assertEquals("fictional offline draft", reopened.draft())
        assertTrue(reopened.contacts().isEmpty())
    }
    @Test fun receivedMessageIsDurableBeforeDestinationReceipt() {
        connect()
        val frame = Frame(Frame.Kind.TEXT, UUID.randomUUID(), peer, controller.profile.identity, clock + 60_000, "नमस्ते · fictional test")
        main { fake.events.bytes("test-endpoint", frame.encode()) }
        waitUntil { fake.sent.any { it.kind == Frame.Kind.RECEIPT } }
        assertTrue(fake.persistedBeforeReceipt)
        assertEquals(frame.body, store.messages().find(frame.id.toString()).body)
        waitUntil { controller.state.value.messages.any { it.id == frame.id.toString() && it.incoming } }
    }
    @Test fun duplicateIncomingPayloadDoesNotDuplicateHistory() {
        connect()
        val frame = Frame(Frame.Kind.TEXT, UUID.randomUUID(), peer, controller.profile.identity, clock + 60_000, "fictional duplicate test")
        main { fake.events.bytes("test-endpoint", frame.encode()); fake.events.bytes("test-endpoint", frame.encode()) }
        waitUntil { fake.sent.count { it.kind == Frame.Kind.RECEIPT } == 2 }
        assertEquals(1, store.messages().count())
    }
    @Test fun conflictingDuplicateDoesNotReceiveAnotherReceipt() {
        connect()
        val id = UUID.randomUUID()
        main { fake.events.bytes("test-endpoint", Frame(Frame.Kind.TEXT, id, peer, controller.profile.identity, clock + 60_000, "first fictional body").encode()) }
        waitUntil { fake.sent.count { it.kind == Frame.Kind.RECEIPT } == 1 }
        main { fake.events.bytes("test-endpoint", Frame(Frame.Kind.TEXT, id, peer, controller.profile.identity, clock + 60_000, "conflicting fictional body").encode()) }
        waitUntil { controller.state.value.rejectedFrames == 1 }
        assertEquals(1, fake.sent.count { it.kind == Frame.Kind.RECEIPT })
        assertEquals("first fictional body", store.messages().find(id.toString()).body)
    }
    @Test fun transportCompletionDoesNotMarkDestinationDelivery() {
        connect(); main { controller.queue(peer.toString(), "fictional outbound test") }
        waitUntil { fake.sent.any { it.kind == Frame.Kind.TEXT } }
        main { fake.events.transferred() }
        val text = fake.sent.first { it.kind == Frame.Kind.TEXT }
        assertEquals("TRANSFERRING", store.messages().find(text.id.toString()).state)
        main { fake.events.bytes("test-endpoint", Frame(Frame.Kind.RECEIPT, text.id, peer, controller.profile.identity, text.expiresAt, "").encode()) }
        waitUntil { store.messages().find(text.id.toString()).state == "DESTINATION_DELIVERED" }
    }
    @Test fun wrongPeerOrExpiryCannotConfirmDelivery() {
        connect(); main { controller.queue(peer.toString(), "fictional receipt test") }
        waitUntil { fake.sent.any { it.kind == Frame.Kind.TEXT } }
        val text = fake.sent.first { it.kind == Frame.Kind.TEXT }
        main {
            fake.events.bytes("test-endpoint", Frame(Frame.Kind.RECEIPT, text.id, UUID.randomUUID(), controller.profile.identity, text.expiresAt, "").encode())
            fake.events.bytes("test-endpoint", Frame(Frame.Kind.RECEIPT, text.id, peer, controller.profile.identity, text.expiresAt - 1, "").encode())
        }
        waitUntil { controller.state.value.rejectedFrames == 2 }
        assertEquals("TRANSFERRING", store.messages().find(text.id.toString()).state)
    }
    @Test fun stoppingSessionClearsPeersAndQueuesWithoutSending() {
        connect(); main { controller.stop() }
        val sent = fake.sent.size
        main { controller.queue(peer.toString(), "fictional offline queue") }
        waitUntil { controller.state.value.pending == 1 }
        assertFalse(controller.state.value.running); assertTrue(controller.state.value.peers.isEmpty())
        assertEquals(sent, fake.sent.size); assertEquals("QUEUED", store.messages().pending().single().state)
    }
    @Test fun expiredIncomingMessageIsRejectedWithoutPersistence() {
        connect()
        main { fake.events.bytes("test-endpoint", Frame(Frame.Kind.TEXT, UUID.randomUUID(), peer, controller.profile.identity, clock - 1, "expired fictional test").encode()) }
        assertEquals(1, controller.state.value.rejectedFrames); assertEquals(0, store.messages().count())
        assertTrue(fake.sent.none { it.kind == Frame.Kind.RECEIPT })
    }
    @Test fun networkFailureClearsSessionsAndAllowsManualRestart() {
        connect(); main { fake.events.problem() }
        assertFalse(controller.state.value.running)
        assertTrue(controller.state.value.peers.isEmpty())
        assertEquals(R.string.network_error, controller.state.value.status)
        main { controller.start() }
        assertTrue(controller.state.value.running)
    }
    private class FakeTransport(val events: Transport.Events, private val database: Store) : Transport {
        val sent = CopyOnWriteArrayList<Frame>()
        var accepted = false
        var persistedBeforeReceipt = false
        override fun start(alias: String) { events.started() }
        override fun stop() = Unit
        override fun request(endpoint: String, alias: String) = Unit
        override fun approve(endpoint: String, accept: Boolean) { accepted = accept; if (accept) events.connected(endpoint) }
        override fun send(endpoint: String, bytes: ByteArray, failed: () -> Unit) {
            val frame = Frame.decode(bytes)
            if (frame.kind == Frame.Kind.RECEIPT) persistedBeforeReceipt = database.messages().find(frame.id.toString()) != null
            sent.add(frame)
        }
        override fun disconnect(endpoint: String) { events.disconnected(endpoint) }
    }
}
