package com.moham.taxi.utils

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {

    private class FakeStorage(
        var snapshot: UpdateCacheSnapshot = UpdateCacheSnapshot(0L, false, 0L)
    ) : UpdateCheckStorage {
        override fun read(): UpdateCacheSnapshot = snapshot
        override fun save(lastCheckMs: Long, updateAvailable: Boolean, versionCode: Long) {
            snapshot = UpdateCacheSnapshot(lastCheckMs, updateAvailable, versionCode)
        }
    }

    @Test
    fun firstCheckWithNetworkPersistsAvailableAndEmitsTrue() = runBlocking {
        val storage = FakeStorage()
        var fetchCalls = 0
        val checker = AppUpdateChecker(
            storage = storage,
            isNetworkAvailable = { true },
            currentVersionCode = { 88L },
            fetchUpdateAvailability = {
                fetchCalls++
                UpdateFetchResult.AVAILABLE
            },
            clock = { 1_000_000L }
        )

        checker.checkNow()

        assertEquals(1, fetchCalls)
        assertTrue(checker.isUpdateAvailable.value)
        assertEquals(UpdateCacheSnapshot(1_000_000L, true, 88L), storage.snapshot)
    }

    @Test
    fun secondCheckWithin24HoursUsesCacheWithoutFetching() = runBlocking {
        val storage = FakeStorage(
            UpdateCacheSnapshot(
                lastCheckMs = 1_000_000L,
                updateAvailable = true,
                versionCode = 88L
            )
        )
        var fetchCalls = 0
        val checker = AppUpdateChecker(
            storage = storage,
            isNetworkAvailable = { true },
            currentVersionCode = { 88L },
            fetchUpdateAvailability = {
                fetchCalls++
                UpdateFetchResult.UP_TO_DATE
            },
            clock = { 1_000_000L + AppUpdateChecker.CHECK_INTERVAL_MS - 1L }
        )

        checker.checkNow()

        assertEquals(0, fetchCalls)
        assertTrue(checker.isUpdateAvailable.value)
    }

    @Test
    fun checkAfter24HoursRefetchesAndUpdatesCache() = runBlocking {
        val storage = FakeStorage(
            UpdateCacheSnapshot(
                lastCheckMs = 1_000_000L,
                updateAvailable = true,
                versionCode = 88L
            )
        )
        var fetchCalls = 0
        val now = 1_000_000L + AppUpdateChecker.CHECK_INTERVAL_MS
        val checker = AppUpdateChecker(
            storage = storage,
            isNetworkAvailable = { true },
            currentVersionCode = { 88L },
            fetchUpdateAvailability = {
                fetchCalls++
                UpdateFetchResult.UP_TO_DATE
            },
            clock = { now }
        )

        checker.checkNow()

        assertEquals(1, fetchCalls)
        assertFalse(checker.isUpdateAvailable.value)
        assertEquals(UpdateCacheSnapshot(now, false, 88L), storage.snapshot)
    }

    @Test
    fun versionUpgradeInvalidatesCacheAndTriggersFreshCheck() = runBlocking {
        val storage = FakeStorage(
            UpdateCacheSnapshot(
                lastCheckMs = 1_000_000L,
                updateAvailable = true,
                versionCode = 88L
            )
        )
        var fetchCalls = 0
        val checker = AppUpdateChecker(
            storage = storage,
            isNetworkAvailable = { true },
            currentVersionCode = { 89L },
            fetchUpdateAvailability = {
                fetchCalls++
                UpdateFetchResult.UP_TO_DATE
            },
            clock = { 1_000_500L }
        )

        checker.checkNow()

        assertEquals(1, fetchCalls)
        assertFalse(checker.isUpdateAvailable.value)
        assertEquals(UpdateCacheSnapshot(1_000_500L, false, 89L), storage.snapshot)
    }

    @Test
    fun permanentUnavailableCachesFalseFor24Hours() = runBlocking {
        val storage = FakeStorage()
        var fetchCalls = 0
        val checker = AppUpdateChecker(
            storage = storage,
            isNetworkAvailable = { true },
            currentVersionCode = { 88L },
            fetchUpdateAvailability = {
                fetchCalls++
                UpdateFetchResult.PERMANENT_UNAVAILABLE
            },
            clock = { 5_000_000L }
        )

        checker.checkNow()
        checker.checkNow()

        assertEquals(1, fetchCalls)
        assertFalse(checker.isUpdateAvailable.value)
        assertEquals(UpdateCacheSnapshot(5_000_000L, false, 88L), storage.snapshot)
    }

    @Test
    fun transientErrorOrOfflineDoesNotStampLastCheckMs() = runBlocking {
        val transientStorage = FakeStorage()
        val transientChecker = AppUpdateChecker(
            storage = transientStorage,
            isNetworkAvailable = { true },
            currentVersionCode = { 88L },
            fetchUpdateAvailability = { UpdateFetchResult.TRANSIENT_ERROR },
            clock = { 2_000_000L }
        )
        transientChecker.checkNow()
        assertEquals(0L, transientStorage.snapshot.lastCheckMs)
        assertFalse(transientChecker.isUpdateAvailable.value)

        val offlineStorage = FakeStorage()
        var offlineFetchCalls = 0
        val offlineChecker = AppUpdateChecker(
            storage = offlineStorage,
            isNetworkAvailable = { false },
            currentVersionCode = { 88L },
            fetchUpdateAvailability = {
                offlineFetchCalls++
                UpdateFetchResult.AVAILABLE
            },
            clock = { 2_000_000L }
        )
        offlineChecker.checkNow()
        assertEquals(0, offlineFetchCalls)
        assertEquals(0L, offlineStorage.snapshot.lastCheckMs)
    }

    @Test
    fun dismissForSessionHidesNoticeWithoutOverwritingCache() = runBlocking {
        val storage = FakeStorage(
            UpdateCacheSnapshot(
                lastCheckMs = 1_000_000L,
                updateAvailable = true,
                versionCode = 88L
            )
        )
        val checker = AppUpdateChecker(
            storage = storage,
            isNetworkAvailable = { true },
            currentVersionCode = { 88L },
            fetchUpdateAvailability = { UpdateFetchResult.AVAILABLE },
            clock = { 1_001_000L }
        )

        checker.dismissForSession()
        checker.checkNow()

        assertFalse(checker.isUpdateAvailable.value)
        assertEquals(UpdateCacheSnapshot(1_000_000L, true, 88L), storage.snapshot)
    }
}
