package org.meshlink.app

import android.Manifest
import org.junit.Assert.*
import org.junit.Test

class FoundationTest {
    @Test fun android26RequestsCoarseLocationOnly() {
        assertEquals(listOf(Manifest.permission.ACCESS_COARSE_LOCATION), PermissionCoordinator.required(26))
    }
    @Test fun android29NeedsBothLocationPermissions() {
        assertEquals(setOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION), PermissionCoordinator.required(29).toSet())
    }
    @Test fun android31AddsBluetoothRuntimePermissions() {
        val result = PermissionCoordinator.required(31)
        assertTrue(result.containsAll(listOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)))
        assertTrue(result.contains(Manifest.permission.ACCESS_FINE_LOCATION))
        assertFalse(result.contains(Manifest.permission.NEARBY_WIFI_DEVICES))
    }
    @Test fun android33RemovesLocationAndRequestsNearbyWifi() {
        val result = PermissionCoordinator.required(33)
        assertEquals(4, result.size)
        assertTrue(result.contains(Manifest.permission.NEARBY_WIFI_DEVICES))
        assertFalse(result.contains(Manifest.permission.ACCESS_FINE_LOCATION))
        assertFalse(result.contains(Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    @Test fun target35PermissionSetIsStableOnNewerDevices() {
        assertEquals(PermissionCoordinator.required(33), PermissionCoordinator.required(35))
    }
    @Test fun acceptsEnglishNepaliAndUnicodeNames() {
        assertTrue(LocalProfileStore.validName("Prakash")); assertTrue(LocalProfileStore.validName("प्रकाश साउद")); assertTrue(LocalProfileStore.validName("🧑🏽"))
    }
    @Test fun rejectsBlankControlAndMalformedNames() {
        for (name in listOf("", " ", "a", "\u200b\u200b", "one\ntwo", "\ud800x", " hello ")) assertFalse(name, LocalProfileStore.validName(name))
    }
    @Test fun enforcesCodePointLengthBoundary() {
        assertTrue(LocalProfileStore.validName("😀".repeat(40))); assertFalse(LocalProfileStore.validName("😀".repeat(41)))
    }
}
