package org.meshlink.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.widget.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect
import java.util.Date
import java.util.Locale
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng

/** Native, localized UI. Only real transport callbacks populate nearby devices. */
class MainActivity : Activity() {
    private var controller: SessionController? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var collection: Job? = null
    private lateinit var content: LinearLayout
    private lateinit var status: TextView
    private var history: LinearLayout? = null
    private var composer: EditText? = null
    private var route = "home"
    private var recipient = ""
    private var lastSnapshot: SessionSnapshot? = null
    private var authDialog: AlertDialog? = null
    private var displayedApproval: Approval? = null
    private var pendingStart = false
    private var visible = false
    private var mapView: MapView? = null
    private val navy = Color.rgb(16, 36, 58)
    private val secondary = Color.rgb(82, 97, 116)
    private val glassStroke = Color.rgb(192, 211, 229)

    private fun glass(radius: Int = 20, fill: Int = Color.argb(236, 255, 255, 255)) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(radius).toFloat()
        setColor(fill)
        setStroke(dp(1), glassStroke)
    }

    private fun panel() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(12), dp(16), dp(12))
        background = glass()
        elevation = dp(3).toFloat()
    }

    override fun attachBaseContext(base: Context) {
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(base.getSharedPreferences("local", MODE_PRIVATE).getString("language", "en")))
        super.attachBaseContext(base.createConfigurationContext(config))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        route = savedInstanceState?.getString("route") ?: "home"
        recipient = savedInstanceState?.getString("recipient").orEmpty()
        try { controller = SessionController(applicationContext); draw() }
        catch (_: Exception) {
            val recovery = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(20), dp(20), dp(20)) }
            recovery.addView(label(R.string.storage_error, 18))
            recovery.addView(button(R.string.retry_action) { recreate() }); setContentView(recovery)
        }
    }
    private fun dp(value: Int) = (resources.displayMetrics.density * value).toInt()
    private fun text(value: String, size: Int = 16, color: Int = navy) = TextView(this).apply {
        this.text = value; textSize = size.toFloat(); setTextColor(color)
        setPadding(0, dp(8), 0, dp(8)); setTextIsSelectable(true)
    }
    private fun label(id: Int, size: Int = 16) = text(getString(id), size)
    private fun button(id: Int, action: () -> Unit) = Button(this).apply {
        setText(id); isAllCaps = false; textSize = 16f; minHeight = dp(56)
        setTextColor(Color.WHITE)
        backgroundTintList = ColorStateList.valueOf(Color.rgb(0, 91, 68))
        setOnClickListener { action() }
    }
    private fun input(id: Int) = EditText(this).apply { setHint(id); textSize = 16f; minHeight = dp(56); setTextColor(navy) }
    private fun note(id: Int) { AlertDialog.Builder(this).setMessage(id).setPositiveButton(android.R.string.ok, null).show() }

    private fun draw() {
        val current = controller ?: return
        mapView?.onPause(); mapView?.onStop(); mapView?.onDestroy(); mapView = null
        history = null; composer = null
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(229, 243, 240), Color.rgb(245, 247, 250), Color.rgb(223, 235, 249)))
            setPadding(dp(20), dp(12), dp(20), dp(8))
            setOnApplyWindowInsetsListener { view, insets ->
                view.setPadding(dp(20), dp(12) + insets.systemWindowInsetTop, dp(20), dp(8) + insets.systemWindowInsetBottom); insets
            }
        }
        root.addView(label(R.string.app_name, 28).apply { setTypeface(null, Typeface.BOLD) })
        root.addView(text(getString(R.string.experimental), 12, Color.rgb(130, 60, 0)))
        status = label(current.state.value.status, 14).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
        root.addView(status)
        val scroll = ScrollView(this)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(8), 0, dp(8)) }
        scroll.addView(content)
        if (current.profile.name.isBlank()) profile() else {
            when (route) {
                "nearby" -> nearby(current.state.value)
                "chats" -> chats(current.state.value)
                "map" -> mapScreen()
                "more" -> diagnostics(current.state.value)
                else -> home(current.state.value)
            }
            val navigation = LinearLayout(this).apply { background = glass(20); setPadding(dp(4), dp(4), dp(4), dp(4)) }
            val navScroll = HorizontalScrollView(this).apply { addView(navigation) }
            root.addView(navScroll)
            listOf(R.string.home to "home", R.string.chats to "chats", R.string.nearby to "nearby", R.string.map to "map", R.string.more to "more").forEach { (id, name) ->
                navigation.addView(button(id) { route = name; draw() }.apply {
                    isSelected = route == name
                    minHeight = dp(48)
                    backgroundTintList = ColorStateList.valueOf(if (isSelected) Color.rgb(0, 91, 68) else Color.rgb(72, 94, 110))
                })
            }
        }
        setContentView(root); root.requestApplyInsets()
    }
    private fun mapScreen() {
        content.addView(label(R.string.map_title, 26))
        content.addView(label(R.string.map_data_missing, 14))
        val view = MapView(this)
        mapView = view
        content.addView(view, LinearLayout.LayoutParams(-1, dp(360)))
        view.onCreate(null)
        view.getMapAsync { map ->
            map.setStyle(Style.Builder().fromJson("""{"version":8,"name":"MeshLink empty offline canvas","sources":{},"layers":[{"id":"background","type":"background","paint":{"background-color":"#e5efec"}}]}"""))
            map.cameraPosition = CameraPosition.Builder().target(LatLng(28.917, 80.333)).zoom(11.0).build()
        }
        if (visible) { view.onStart(); view.onResume() }
        content.addView(label(R.string.map_attribution, 14))
    }
    private fun language() {
        content.addView(button(R.string.language) {
            val prefs = getSharedPreferences("local", MODE_PRIVATE)
            val language = if (prefs.getString("language", "en") == "en") "ne" else "en"
            prefs.edit().putString("language", language).commit(); recreate()
        })
    }
    private fun profile() {
        val current = controller ?: return
        content.addView(label(R.string.profile, 26)); content.addView(label(R.string.profile_note))
        val name = input(R.string.name)
        content.addView(name)
        content.addView(button(R.string.create) {
            if (current.profile.saveName(name.text.toString())) { route = "nearby"; draw() }
            else name.error = getString(R.string.invalid_name)
        })
        language(); content.addView(label(R.string.limitations, 14))
    }
    private fun home(snapshot: SessionSnapshot) {
        content.addView(label(R.string.welcome, 26))
        content.addView(panel().apply {
            addView(text(getString(R.string.saved_profile, controller?.profile?.name.orEmpty()), color = secondary))
            addView(text(getString(R.string.connected_count, snapshot.peers.count { it.phase == PeerPhase.CONNECTED })))
            addView(text(getString(R.string.pending_count, snapshot.pending)))
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
        content.addView(button(if (snapshot.running || snapshot.starting) R.string.stop else R.string.start) { toggleSession() })
        content.addView(button(R.string.chats) { route = "chats"; draw() })
        content.addView(button(R.string.nearby) { route = "nearby"; draw() })
        content.addView(button(R.string.safe) { note(R.string.future) })
        content.addView(button(R.string.assistance) { note(R.string.future) })
        content.addView(label(R.string.limitations, 14))
    }
    private fun nearby(snapshot: SessionSnapshot) {
        content.addView(label(R.string.permission_note, 14))
        content.addView(button(if (snapshot.running || snapshot.starting) R.string.stop else R.string.start) { toggleSession() })
        content.addView(button(R.string.android_settings) { startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) })
        content.addView(text(getString(R.string.connected_count, snapshot.peers.count { it.phase == PeerPhase.CONNECTED })))
        content.addView(label(R.string.devices, 20))
        if (snapshot.peers.isEmpty()) content.addView(label(R.string.no_devices))
        snapshot.peers.forEach { peer ->
            val peerPanel = panel()
            content.addView(peerPanel, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
            peerPanel.addView(text(peer.alias, 17))
            peerPanel.addView(label(phaseLabel(peer.phase), 14))
            if (peer.phase in setOf(PeerPhase.DISCOVERED, PeerPhase.DISCONNECTED)) {
                peerPanel.addView(button(R.string.connect) { controller?.request(peer.endpoint) })
            } else if (peer.phase in setOf(PeerPhase.CONNECTED, PeerPhase.NEGOTIATING, PeerPhase.APPROVED)) {
                peerPanel.addView(button(R.string.disconnect) { controller?.disconnect(peer.endpoint) })
            }
        }
    }
    private fun phaseLabel(phase: PeerPhase) = when (phase) {
        PeerPhase.DISCOVERED -> R.string.peer_discovered
        PeerPhase.REQUESTING -> R.string.peer_requesting
        PeerPhase.AWAITING_APPROVAL -> R.string.peer_approval
        PeerPhase.APPROVED -> R.string.peer_approved
        PeerPhase.NEGOTIATING -> R.string.peer_negotiating
        PeerPhase.CONNECTED -> R.string.peer_connected
        PeerPhase.DISCONNECTED -> R.string.peer_disconnected
    }
    private fun chats(snapshot: SessionSnapshot) {
        val current = controller ?: return
        content.addView(label(R.string.compose, 20))
        if (snapshot.contacts.isEmpty()) content.addView(label(R.string.no_contacts)) else {
            val ids = snapshot.contacts.keys.toList()
            val chosen = ids.indexOf(recipient).coerceAtLeast(0)
            recipient = ids[chosen]
            val picker = Spinner(this).apply {
                minimumHeight = dp(48); contentDescription = getString(R.string.recipient)
                adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, ids.map { "${snapshot.contacts[it]} · ${it.take(8)}" })
                setSelection(chosen)
                onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { recipient = ids[position] }
                    override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                }
            }
            content.addView(picker)
            composer = input(R.string.message_hint).apply {
                inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                setText(current.profile.draft())
                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { current.profile.draft(s.toString()) }
                    override fun afterTextChanged(s: Editable?) = Unit
                })
                content.addView(this)
            }
            content.addView(button(R.string.send) { current.queue(recipient, composer?.text.toString()) })
        }
        content.addView(label(R.string.history, 20))
        history = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; content.addView(this) }
        renderHistory(snapshot)
    }
    private fun renderHistory(snapshot: SessionSnapshot) {
        val list = history ?: return
        list.removeAllViews()
        if (snapshot.messages.isEmpty()) list.addView(label(R.string.no_messages))
        snapshot.messages.forEach { message ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(8), dp(16), dp(8))
                background = glass(16, if (message.incoming) Color.argb(240, 255, 255, 255) else Color.argb(240, 218, 239, 232))
                elevation = dp(2).toFloat()
            }
            list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
            card.addView(text(snapshot.contacts[message.peer].orEmpty(), 14, secondary))
            card.addView(text(message.body))
            val state = if (message.incoming) R.string.incoming else when (message.state) {
                "DESTINATION_DELIVERED" -> R.string.delivered
                "TRANSFERRING" -> R.string.transferring
                "RETRY_SCHEDULED" -> R.string.retry
                "EXPIRED" -> R.string.expired
                "CANCELLED" -> R.string.cancelled
                else -> R.string.queued
            }
            card.addView(text(getString(state), 14, secondary)); card.addView(text(time(message.created), 12, secondary))
        }
    }
    private fun time(timestamp: Long) = android.text.format.DateFormat.getDateFormat(this).format(Date(timestamp)) + " " + android.text.format.DateFormat.getTimeFormat(this).format(Date(timestamp))
    private fun diagnostics(snapshot: SessionSnapshot) {
        content.addView(label(R.string.diagnostics, 24))
        content.addView(text(getString(R.string.pending_count, snapshot.pending)))
        content.addView(text(getString(R.string.transfer_count, snapshot.transfers)))
        content.addView(text(getString(R.string.rejected_count, snapshot.rejectedFrames)))
        content.addView(text(getString(R.string.last_exchange, snapshot.lastExchange?.let(::time) ?: getString(R.string.not_recorded))))
        content.addView(label(R.string.settings_note))
        content.addView(label(R.string.diagnostic_events, 20))
        snapshot.diagnostics.asReversed().forEach { content.addView(text(getString(eventLabel(it.kind), time(it.at)), 14, secondary)) }
        language(); content.addView(label(R.string.language_review, 14))
    }
    private fun eventLabel(kind: EventKind) = when (kind) {
        EventKind.SESSION_STARTED -> R.string.event_started
        EventKind.SESSION_STOPPED -> R.string.event_stopped
        EventKind.PEER_FOUND -> R.string.event_found
        EventKind.APPROVAL_REQUESTED -> R.string.event_approval
        EventKind.PEER_CONNECTED -> R.string.event_connected
        EventKind.PEER_DISCONNECTED -> R.string.event_disconnected
        EventKind.FRAME_REJECTED -> R.string.event_rejected
        EventKind.DESTINATION_SAVED -> R.string.event_saved
        EventKind.RECEIPT_RECEIVED -> R.string.event_receipt
        EventKind.NETWORK_ERROR -> R.string.event_network_error
        EventKind.STORAGE_ERROR -> R.string.event_storage_error
    }
    private fun toggleSession() {
        val current = controller ?: return
        if (current.state.value.running || current.state.value.starting) { current.stop(); return }
        if (PermissionCoordinator.state(this) == AccessState.PERMANENTLY_DENIED) {
            AlertDialog.Builder(this).setMessage(R.string.denied).setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.app_settings) { _, _ -> startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) }.show()
            return
        }
        AlertDialog.Builder(this).setTitle(R.string.permissions).setMessage(R.string.permission_note).setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.continue_action) { _, _ ->
                val missing = PermissionCoordinator.missing(this)
                if (missing.isEmpty()) startSession() else { PermissionCoordinator.markRequested(this, missing); requestPermissions(missing.toTypedArray(), 10) }
            }.show()
    }
    private fun startSession() {
        val reason = PermissionCoordinator.unavailableReason(this)
        if (reason != null) note(reason) else controller?.start()
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != 10) return
        if (PermissionCoordinator.missing(this).isNotEmpty()) { note(R.string.denied); return }
        if (visible) startSession() else pendingStart = true
    }
    private fun render(snapshot: SessionSnapshot) {
        if (!visible) return
        status.setText(snapshot.status)
        val previous = lastSnapshot
        if (controller?.profile?.name?.isNotBlank() == true) {
            when (route) {
                "chats" -> if (previous?.contacts?.keys != snapshot.contacts.keys) draw() else {
                    renderHistory(snapshot)
                    if (previous?.queuedSequence != snapshot.queuedSequence && controller?.profile?.draft().isNullOrEmpty()) composer?.setText("")
                }
                "home", "nearby", "more" -> draw()
            }
        }
        lastSnapshot = snapshot
        val approval = snapshot.approvals.firstOrNull()
        if (approval != displayedApproval) {
            authDialog?.dismiss(); displayedApproval = approval
            if (approval != null) authDialog = AlertDialog.Builder(this).setTitle(R.string.compare)
                .setMessage(getString(R.string.compare_note, approval.alias, approval.code)).setCancelable(false)
                .setPositiveButton(R.string.approve) { _, _ -> controller?.approve(approval.endpoint, true) }
                .setNegativeButton(R.string.reject) { _, _ -> controller?.approve(approval.endpoint, false) }.show()
        }
    }
    override fun onResume() {
        super.onResume(); visible = true
        mapView?.onStart(); mapView?.onResume()
        controller?.let { current -> collection = scope.launch { current.state.collect(::render) } }
        if (pendingStart) { pendingStart = false; startSession() }
    }
    override fun onPause() {
        visible = false; collection?.cancel(); controller?.stop(); authDialog?.dismiss(); displayedApproval = null
        mapView?.onPause(); mapView?.onStop()
        super.onPause()
    }
    override fun onSaveInstanceState(outState: Bundle) { outState.putString("route", route); outState.putString("recipient", recipient); super.onSaveInstanceState(outState) }
    @Deprecated("Native back navigation compatibility")
    override fun onBackPressed() { if (route != "home") { route = "home"; draw() } else super.onBackPressed() }
    override fun onDestroy() { mapView?.onDestroy(); controller?.close(); scope.cancel(); super.onDestroy() }
}
