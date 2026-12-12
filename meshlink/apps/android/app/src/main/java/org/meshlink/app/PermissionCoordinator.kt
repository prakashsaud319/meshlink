package org.meshlink.app

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability

internal enum class AccessState { GRANTED, NOT_REQUESTED, DENIED, PERMANENTLY_DENIED }

internal object PermissionCoordinator {
    fun required(sdk: Int): List<String> = buildList {
        if (sdk <= 32) {
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (sdk >= 29) add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (sdk >= 31) {
            add(Manifest.permission.BLUETOOTH_SCAN)
            add(Manifest.permission.BLUETOOTH_CONNECT)
            add(Manifest.permission.BLUETOOTH_ADVERTISE)
        }
        if (sdk >= 33) add(Manifest.permission.NEARBY_WIFI_DEVICES)
    }

    fun missing(context: Context) = required(Build.VERSION.SDK_INT).filter { context.checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }

    fun state(activity: Activity): AccessState {
        val missing = missing(activity)
        if (missing.isEmpty()) return AccessState.GRANTED
        val requested = activity.getSharedPreferences("permission_requests", Context.MODE_PRIVATE)
        if (missing.any { !requested.getBoolean(it, false) }) return AccessState.NOT_REQUESTED
        return if (missing.any { !activity.shouldShowRequestPermissionRationale(it) }) AccessState.PERMANENTLY_DENIED else AccessState.DENIED
    }

    fun markRequested(context: Context, permissions: List<String>) {
        val editor = context.getSharedPreferences("permission_requests", Context.MODE_PRIVATE).edit()
        permissions.forEach { editor.putBoolean(it, true) }; editor.apply()
    }

    /** Call only after permission grant. Does not toggle a radio or collect coordinates. */
    fun unavailableReason(context: Context): Int? {
        if (missing(context).isNotEmpty()) return R.string.denied
        if (GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) != ConnectionResult.SUCCESS) return R.string.play_error
        val bluetooth = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return R.string.hardware_unavailable
        try { if (!bluetooth.isEnabled) return R.string.bluetooth_off } catch (_: SecurityException) { return R.string.denied }
        val wifi = context.applicationContext.getSystemService(WifiManager::class.java)
        if (wifi == null || !wifi.isWifiEnabled) return R.string.wifi_off
        if (Build.VERSION.SDK_INT <= 32) {
            val enabled = Settings.Secure.getInt(context.contentResolver, Settings.Secure.LOCATION_MODE, Settings.Secure.LOCATION_MODE_OFF) != Settings.Secure.LOCATION_MODE_OFF
            if (!enabled) return R.string.location_service_off
        }
        return null
    }
}
