package com.moham.taxi.utils

import android.content.Context
import androidx.core.content.pm.PackageInfoCompat
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallException
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.atomic.AtomicBoolean

internal enum class UpdateFetchResult {
    AVAILABLE,
    UP_TO_DATE,
    PERMANENT_UNAVAILABLE,
    TRANSIENT_ERROR
}

internal data class UpdateCacheSnapshot(
    val lastCheckMs: Long,
    val updateAvailable: Boolean,
    val versionCode: Long
)

internal interface UpdateCheckStorage {
    fun read(): UpdateCacheSnapshot
    fun save(lastCheckMs: Long, updateAvailable: Boolean, versionCode: Long)
}

private class SharedPreferencesUpdateCheckStorage(
    appContext: Context
) : UpdateCheckStorage {
    private val prefs by lazy {
        appContext.getSharedPreferences(AppUpdateChecker.PREFS_NAME, Context.MODE_PRIVATE)
    }

    override fun read(): UpdateCacheSnapshot = UpdateCacheSnapshot(
        lastCheckMs = prefs.getLong(AppUpdateChecker.KEY_LAST_CHECK_MS, 0L),
        updateAvailable = prefs.getBoolean(AppUpdateChecker.KEY_CACHED_UPDATE_AVAILABLE, false),
        versionCode = prefs.getLong(AppUpdateChecker.KEY_CACHED_FOR_VERSION_CODE, 0L)
    )

    override fun save(lastCheckMs: Long, updateAvailable: Boolean, versionCode: Long) {
        prefs.edit()
            .putLong(AppUpdateChecker.KEY_LAST_CHECK_MS, lastCheckMs)
            .putBoolean(AppUpdateChecker.KEY_CACHED_UPDATE_AVAILABLE, updateAvailable)
            .putLong(AppUpdateChecker.KEY_CACHED_FOR_VERSION_CODE, versionCode)
            .apply()
    }
}

/**
 * Checks Google Play for app updates using a single lazily-created AppUpdateManager
 * scoped to the Application lifecycle, throttled to at most once every 24 hours.
 */
class AppUpdateChecker internal constructor(
    private val storage: UpdateCheckStorage,
    private val isNetworkAvailable: () -> Boolean,
    private val currentVersionCode: () -> Long,
    private val fetchUpdateAvailability: suspend () -> UpdateFetchResult,
    private val clock: () -> Long = System::currentTimeMillis
) {
    constructor(
        context: Context,
        isNetworkAvailable: () -> Boolean
    ) : this(
        storage = SharedPreferencesUpdateCheckStorage(context.applicationContext),
        isNetworkAvailable = isNetworkAvailable,
        currentVersionCode = {
            val appContext = context.applicationContext
            val packageInfo = appContext.packageManager.getPackageInfo(appContext.packageName, 0)
            PackageInfoCompat.getLongVersionCode(packageInfo)
        },
        fetchUpdateAvailability = PlayStoreUpdateFetcher(context.applicationContext)::fetch
    )

    private val _isUpdateAvailable = MutableStateFlow(false)
    val isUpdateAvailable: StateFlow<Boolean> = _isUpdateAvailable.asStateFlow()

    private val dismissedInSession = AtomicBoolean(false)
    private val hasScheduledInProcess = AtomicBoolean(false)

    fun scheduleCheck(
        scope: CoroutineScope,
        initialDelayMs: Long = DEFAULT_INITIAL_DELAY_MS
    ) {
        if (!hasScheduledInProcess.compareAndSet(false, true)) return
        scope.launch(Dispatchers.IO) {
            if (initialDelayMs > 0L) {
                delay(initialDelayMs)
            }
            checkNow()
        }
    }

    fun dismissForSession() {
        dismissedInSession.set(true)
        _isUpdateAvailable.value = false
    }

    internal suspend fun checkNow() {
        val snapshot = storage.read()
        val currentVersion = currentVersionCode()
        val now = clock()
        val isCacheForCurrentVersion = snapshot.versionCode == currentVersion && snapshot.lastCheckMs > 0L

        if (isCacheForCurrentVersion) {
            if (!dismissedInSession.get()) {
                _isUpdateAvailable.value = snapshot.updateAvailable
            }
            val elapsed = now - snapshot.lastCheckMs
            if (elapsed in 0L until CHECK_INTERVAL_MS) {
                return
            }
        } else if (snapshot.versionCode != 0L && snapshot.versionCode != currentVersion) {
            storage.save(0L, false, currentVersion)
            _isUpdateAvailable.value = false
        }

        if (!isNetworkAvailable()) {
            return
        }

        when (fetchUpdateAvailability()) {
            UpdateFetchResult.AVAILABLE -> {
                storage.save(now, true, currentVersion)
                if (!dismissedInSession.get()) {
                    _isUpdateAvailable.value = true
                }
            }
            UpdateFetchResult.UP_TO_DATE,
            UpdateFetchResult.PERMANENT_UNAVAILABLE -> {
                storage.save(now, false, currentVersion)
                _isUpdateAvailable.value = false
            }
            UpdateFetchResult.TRANSIENT_ERROR -> {
                // Keep previous state and retry on the next session.
            }
        }
    }

    private class PlayStoreUpdateFetcher(
        private val appContext: Context
    ) {
        private val appUpdateManager by lazy {
            AppUpdateManagerFactory.create(appContext)
        }

        suspend fun fetch(): UpdateFetchResult = try {
            val info = appUpdateManager.appUpdateInfo.await()
            if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                UpdateFetchResult.AVAILABLE
            } else {
                UpdateFetchResult.UP_TO_DATE
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: InstallException) {
            when (e.errorCode) {
                InstallErrorCode.ERROR_APP_NOT_OWNED,
                InstallErrorCode.ERROR_PLAY_STORE_NOT_FOUND,
                InstallErrorCode.ERROR_API_NOT_AVAILABLE -> UpdateFetchResult.PERMANENT_UNAVAILABLE
                else -> UpdateFetchResult.TRANSIENT_ERROR
            }
        } catch (_: Exception) {
            UpdateFetchResult.TRANSIENT_ERROR
        }
    }

    companion object {
        const val PREFS_NAME = "app_update_prefs"
        const val KEY_LAST_CHECK_MS = "last_check_ms"
        const val KEY_CACHED_UPDATE_AVAILABLE = "cached_update_available"
        const val KEY_CACHED_FOR_VERSION_CODE = "cached_for_version_code"
        const val CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L
        const val DEFAULT_INITIAL_DELAY_MS = 2_000L
    }
}
