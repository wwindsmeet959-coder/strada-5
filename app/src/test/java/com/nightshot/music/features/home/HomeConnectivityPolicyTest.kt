package com.nightshot.music.features.home

import com.nightshot.music.features.home.data.repository.shouldConfirmHomeOffline
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeConnectivityPolicyTest {
    @Test fun staleOfflineObserverCannotHideLiveInternetRoute() {
        assertFalse(shouldConfirmHomeOffline(observedOnline = false, currentRouteOnline = true))
    }

    @Test fun unavailableCapabilitiesAreNotAnOfflineVerdict() {
        assertFalse(shouldConfirmHomeOffline(observedOnline = false, currentRouteOnline = null))
    }

    @Test fun oneMissingSnapshotDoesNotOverrideOnlineObserver() {
        assertFalse(shouldConfirmHomeOffline(observedOnline = true, currentRouteOnline = false))
    }

    @Test fun canDeclareOfflineWhenBothSignalsAgree() {
        assertTrue(shouldConfirmHomeOffline(observedOnline = false, currentRouteOnline = false))
    }
}
