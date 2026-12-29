package com.moham.taxi

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.SystemClock
import androidx.core.os.LocaleListCompat
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.Calendar
import java.util.Locale
import com.moham.taxi.data.AppDatabase
import com.google.firebase.auth.FirebaseAuth
import com.moham.taxi.data.online.GoogleDriveAuthManager
import com.moham.taxi.data.online.OnlineBackupRepository
import com.moham.taxi.data.online.OnlineBackupWorker
import com.moham.taxi.data.online.FirebaseSyncRepository
import com.moham.taxi.data.online.FirebaseSyncWorker
import com.moham.taxi.data.repository.ExpenseRepository
import com.moham.taxi.data.repository.PaymentMethodRepository
import com.moham.taxi.data.repository.ServicePlatformRepository
import com.moham.taxi.data.repository.TaxiRideRepository
import com.moham.taxi.data.service.ExportService
import com.moham.taxi.data.service.BackupService
import com.moham.taxi.data.model.SavedQuote
import com.moham.taxi.data.model.QuoteData
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.channels.awaitClose
import android.net.Network
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.launch
import java.util.Date
import java.util.concurrent.TimeUnit
import com.moham.taxi.utils.DateUtils

// Extension property para DataStore
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "taxi_settings")

class GestionTaxiApplication : Application() {
    
    // Scope único optimizado para todas las operaciones
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    override fun onCreate() {
        super.onCreate()
        // Reset any app-level locale override to align with device system language
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
        // Limpiar automáticamente posibles carreras o gastos duplicados en la base de datos local (solo una vez)
        applicationScope.launch {
            try {
                val preferences = dataStore.data.first()
                if (preferences[DUPLICATES_CLEANUP_V1_KEY] != true) {
                    taxiRideDao.deduplicateRides()
                    expenseDao.deduplicateExpenses()
                    dataStore.edit { it[DUPLICATES_CLEANUP_V1_KEY] = true }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        // Escucha en tiempo real para desconexión automática si el gestor expulsa al conductor
        FirebaseAuth.getInstance().addAuthStateListener { auth ->
            if (auth.currentUser != null) {
                firebaseSyncRepository.startDriverProfileListener()
            } else {
                firebaseSyncRepository.stopDriverProfileListener()
            }
        }

        // Comprobar si el conductor está conectado a una flota antes de agendar workers de Firebase
        applicationScope.launch {
            try {
                if (firebaseSyncRepository.isFleetConnected()) {
                    firebaseSyncRepository.checkDriverExpulsionOrUnlink()
                    if (firebaseSyncRepository.isFleetConnected()) {
                        scheduleFirebaseSyncDebounced()
                        schedulePeriodicFirebaseSync()
                    } else {
                        cancelFirebaseSyncWork()
                    }
                } else {
                    cancelFirebaseSyncWork()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Inicializar fecha seleccionada respetando la jornada anterior si la inactividad es menor a 4 horas
        initializeSelectedDate()

        // Rotar el mensaje del banner de flotas/consola web una vez por cada apertura de la app
        advanceFleetBannerIndex()

        // Monitorear cuando la app pasa a primer o segundo plano para controlar las 4 horas de inactividad
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                checkAndResetDateIfInactive()
            }

            override fun onActivityPaused(activity: Activity) {
                updateLastActivity()
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {
                if (activity is MainActivity) {
                    val wasInBackground = startedMainActivities == 0
                    startedMainActivities++
                    if (wasInBackground && lastBackgroundElapsedMs > 0L) {
                        val elapsedInBackground = SystemClock.elapsedRealtime() - lastBackgroundElapsedMs
                        if (elapsedInBackground > 3_000L) {
                            advanceFleetBannerIndex()
                        }
                        lastBackgroundElapsedMs = 0L
                    }
                }
            }
            override fun onActivityStopped(activity: Activity) {
                if (activity is MainActivity) {
                    startedMainActivities = (startedMainActivities - 1).coerceAtLeast(0)
                    if (startedMainActivities == 0 && !activity.isChangingConfigurations) {
                        lastBackgroundElapsedMs = SystemClock.elapsedRealtime()
                    }
                }
            }
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    // Índice rotativo (0..3) para el banner inteligente de la tarjeta de flotas/panel web en Home
    private val _fleetBannerIndex = MutableStateFlow(0)
    val fleetBannerIndex: StateFlow<Int> = _fleetBannerIndex.asStateFlow()
    private var startedMainActivities = 0
    private var lastBackgroundElapsedMs = 0L

    private fun advanceFleetBannerIndex() {
        try {
            val prefs = getSharedPreferences("fleet_banner_prefs", Context.MODE_PRIVATE)
            val previous = prefs.getInt("banner_index", -1)
            val next = (previous + 1).mod(4)
            prefs.edit().putInt("banner_index", next).apply()
            _fleetBannerIndex.value = next
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    // Fecha seleccionada unificada en memoria (Single Source of Truth para toda la app)
    private val _selectedDateState = MutableStateFlow<Date>(DateUtils.getStartOfDay(Date()))
    val selectedDateState: StateFlow<Date> = _selectedDateState.asStateFlow()

    // Sistema de caché para preferencias frecuentemente usadas
    private var cachedSummaryIncomeType: Int? = null
    var cachedBillingData: BillingData? = null
    var currentQuote: com.moham.taxi.data.model.QuoteData? = null
    var currentOrigin: String? = null
    var currentDestination: String? = null
    
    // Base de datos y DAOs
    private val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    private val taxiRideDao by lazy { database.taxiRideDao() }
    private val expenseDao by lazy { database.expenseDao() }
    private val paymentMethodDao by lazy { database.paymentMethodDao() }
    private val servicePlatformDao by lazy { database.servicePlatformDao() }
    
    // Repositorios
    val taxiRideRepository by lazy { TaxiRideRepository(taxiRideDao, database, this) }
    val expenseRepository by lazy { ExpenseRepository(expenseDao, database, this) }
    val paymentMethodRepository by lazy { PaymentMethodRepository(paymentMethodDao, database) }
    val servicePlatformRepository by lazy { ServicePlatformRepository(servicePlatformDao) }
    val tariffRepository by lazy { com.moham.taxi.data.repository.TariffRepository(database.tariffDao()) }
    val surchargeRepository by lazy { com.moham.taxi.data.repository.SurchargeRepository(database.surchargeDao()) }
    
    // Servicio de exportación
    val exportService by lazy { ExportService(this, taxiRideRepository, expenseRepository) }
    
    // Servicio de backup
    val backupService by lazy { BackupService(this, taxiRideRepository, expenseRepository, paymentMethodRepository, database) }

    val googleDriveAuthManager by lazy { GoogleDriveAuthManager(this) }
    val onlineBackupRepository by lazy {
        OnlineBackupRepository(this, googleDriveAuthManager, taxiRideRepository, expenseRepository, database)
    }
    val firebaseSyncRepository by lazy {
        FirebaseSyncRepository(this, database)
    }

    private val appUpdateChecker by lazy {
        com.moham.taxi.utils.AppUpdateChecker(
            context = this,
            isNetworkAvailable = ::isNetworkAvailable
        )
    }

    val isUpdateAvailable: StateFlow<Boolean>
        get() = appUpdateChecker.isUpdateAvailable

    fun scheduleAppUpdateCheck() {
        appUpdateChecker.scheduleCheck(applicationScope)
    }

    fun dismissUpdateNotice() {
        appUpdateChecker.dismissForSession()
    }
    
    // Claves para almacenar preferencias
    companion object {
        val SELECTED_DATE_KEY = longPreferencesKey("selected_date")
        val LAST_ACTIVITY_TIMESTAMP_KEY = longPreferencesKey("last_activity_timestamp")
        const val INACTIVITY_THRESHOLD_MS = 4 * 60 * 60 * 1000L // 4 horas de inactividad
        val DAILY_TARGET_KEY = stringPreferencesKey("daily_target")
        val SUMMARY_INCOME_TYPE_KEY = intPreferencesKey("summary_income_type")
        val BILLING_NAME_KEY = stringPreferencesKey("billing_name")
        val BILLING_NIF_KEY = stringPreferencesKey("billing_nif")
        val BILLING_LICENSE_KEY = stringPreferencesKey("billing_license")
        val BILLING_STREET_KEY = stringPreferencesKey("billing_street")
        val BILLING_CITY_KEY = stringPreferencesKey("billing_city")
        val BILLING_POSTAL_CODE_KEY = stringPreferencesKey("billing_postal_code")
        val ONLINE_BACKUP_ENABLED_KEY = booleanPreferencesKey("online_backup_enabled")
        val ONLINE_BACKUP_LAST_SYNC_KEY = longPreferencesKey("online_backup_last_sync")
        val PENDING_BACKUP_KEY = booleanPreferencesKey("pending_backup")
        val LAST_INVOICE_NUMBER_KEY = intPreferencesKey("last_invoice_number")
        val APP_THEME_KEY = stringPreferencesKey("app_theme")
        val DAILY_CHALLENGE_ENABLED_KEY = booleanPreferencesKey("daily_challenge_enabled")
        val IS_FIRST_RUN_KEY = booleanPreferencesKey("is_first_run")
        val HAS_COMPLETED_ONBOARDING_KEY = booleanPreferencesKey("has_completed_onboarding")
        val LAST_SEEN_VERSION_CODE_KEY = longPreferencesKey("last_seen_version_code")
        val STORED_FIRST_INSTALL_TIME_KEY = longPreferencesKey("stored_first_install_time")
        val PRIVACY_POLICY_ACCEPTED_KEY = booleanPreferencesKey("privacy_policy_accepted")
        val OLD_VERSION_ENABLED_KEY = booleanPreferencesKey("old_version_enabled")
        val MODERN_THEME_ENABLED_KEY = booleanPreferencesKey("modern_theme_enabled")
        val BOTTOM_BUTTONS_ENABLED_KEY = booleanPreferencesKey("bottom_buttons_enabled")
        val MADRID_CALCULATIONS_COUNT_KEY = intPreferencesKey("madrid_calculations_count")
        val LATEST_BUDGETS_KEY = stringPreferencesKey("latest_budgets")
        val FLEET_CONNECTED_KEY = booleanPreferencesKey("fleet_connected")
        val FLEET_CODE_KEY = stringPreferencesKey("fleet_code")
        val FLEET_NAME_KEY = stringPreferencesKey("fleet_name")
        val FLEET_ID_KEY = stringPreferencesKey("fleet_id")
        val DUPLICATES_CLEANUP_V1_KEY = booleanPreferencesKey("duplicates_cleanup_v1")
        val LAST_SYNCED_FLEET_ID_KEY = stringPreferencesKey("last_synced_fleet_id")
        val FLEET_UNLINKED_NOTICE_KEY = booleanPreferencesKey("fleet_unlinked_notice")
        val SPLASH_DOT_IS_RED_KEY = booleanPreferencesKey("splash_dot_is_red")
    }
    
    private val alwaysTrueFlow: Flow<Boolean> = flowOf(true)
    private val firstDayOfWeekFlow: Flow<Int> = flowOf(2)

    private val dailyChallengeEnabledFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[DAILY_CHALLENGE_ENABLED_KEY] ?: false }.distinctUntilChanged()
    }
    private val fleetConnectedFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[FLEET_CONNECTED_KEY] ?: false }.distinctUntilChanged()
    }
    private val fleetNameFlow: Flow<String?> by lazy {
        dataStore.data.map { it[FLEET_NAME_KEY] }.distinctUntilChanged()
    }
    private val fleetCodeFlow: Flow<String?> by lazy {
        dataStore.data.map { it[FLEET_CODE_KEY] }.distinctUntilChanged()
    }
    private val fleetIdFlow: Flow<String?> by lazy {
        dataStore.data.map { it[FLEET_ID_KEY] }.distinctUntilChanged()
    }
    private val fleetUnlinkedNoticePendingFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[FLEET_UNLINKED_NOTICE_KEY] ?: false }.distinctUntilChanged()
    }
    private val lastSyncedFleetIdFlow: Flow<String?> by lazy {
        dataStore.data.map { it[LAST_SYNCED_FLEET_ID_KEY] }.distinctUntilChanged()
    }
    private val oldVersionEnabledFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[OLD_VERSION_ENABLED_KEY] ?: false }.distinctUntilChanged()
    }
    private val modernThemeEnabledFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[MODERN_THEME_ENABLED_KEY] ?: true }.distinctUntilChanged()
    }
    private val bottomButtonsEnabledFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[BOTTOM_BUTTONS_ENABLED_KEY] ?: false }.distinctUntilChanged()
    }
    private val firstRunFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[IS_FIRST_RUN_KEY] ?: true }.distinctUntilChanged()
    }
    private val hasCompletedOnboardingFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[HAS_COMPLETED_ONBOARDING_KEY] ?: false }.distinctUntilChanged()
    }
    private val privacyPolicyAcceptedFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[PRIVACY_POLICY_ACCEPTED_KEY] ?: false }.distinctUntilChanged()
    }
    private val appThemeFlow: Flow<String> by lazy {
        dataStore.data.map { preferences ->
            val theme = preferences[APP_THEME_KEY] ?: "blue" // "blue" or "green"
            if (theme == "black_white") "blue" else theme
        }.distinctUntilChanged()
    }
    private val summaryIncomeTypeFlow: Flow<Int> by lazy {
        dataStore.data.map { preferences ->
            cachedSummaryIncomeType ?: preferences[SUMMARY_INCOME_TYPE_KEY]?.also {
                cachedSummaryIncomeType = it
            } ?: 0
        }.distinctUntilChanged()
    }
    private val billingDataFlow: Flow<BillingData> by lazy {
        dataStore.data.map { preferences ->
            cachedBillingData ?: BillingData(
                name = preferences[BILLING_NAME_KEY] ?: "",
                nif = preferences[BILLING_NIF_KEY] ?: "",
                license = preferences[BILLING_LICENSE_KEY] ?: "",
                street = preferences[BILLING_STREET_KEY] ?: "",
                city = preferences[BILLING_CITY_KEY] ?: "",
                postalCode = preferences[BILLING_POSTAL_CODE_KEY] ?: ""
            ).also {
                cachedBillingData = it
            }
        }.distinctUntilChanged()
    }
    private val lastInvoiceNumberFlow: Flow<Int> by lazy {
        dataStore.data.map { it[LAST_INVOICE_NUMBER_KEY] ?: 0 }.distinctUntilChanged()
    }
    private val onlineBackupEnabledFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[ONLINE_BACKUP_ENABLED_KEY] ?: false }.distinctUntilChanged()
    }
    private val lastOnlineBackupSyncFlow: Flow<Long> by lazy {
        dataStore.data.map { it[ONLINE_BACKUP_LAST_SYNC_KEY] ?: 0L }.distinctUntilChanged()
    }
    private val pendingBackupFlow: Flow<Boolean> by lazy {
        dataStore.data.map { it[PENDING_BACKUP_KEY] ?: false }.distinctUntilChanged()
    }
    private val currentCityFlow: Flow<String> by lazy {
        dataStore.data.map { it[stringPreferencesKey("current_city")] ?: "Madrid" }.distinctUntilChanged()
    }
    private val madridCalculationsCountFlow: Flow<Int> by lazy {
        dataStore.data.map { it[MADRID_CALCULATIONS_COUNT_KEY] ?: 0 }.distinctUntilChanged()
    }
    private val pendingSyncCountFlow: Flow<Int> by lazy {
        kotlinx.coroutines.flow.combine(
            taxiRideDao.getUnsyncedRidesCountFlow(),
            expenseDao.getUnsyncedExpensesCountFlow(),
            database.pendingDeletionDao().getPendingDeletionsCountFlow()
        ) { unsyncedRides, unsyncedExpenses, pendingDeletes ->
            unsyncedRides + unsyncedExpenses + pendingDeletes
        }.distinctUntilChanged()
    }
    private val latestBudgetsFlow: Flow<String> by lazy {
        dataStore.data.map { it[LATEST_BUDGETS_KEY] ?: "[]" }.distinctUntilChanged()
    }

    val homeUiConfigFlow: StateFlow<HomeUiConfig> by lazy {
        dataStore.data.map { prefs ->
            HomeUiConfig(
                privacyPolicyAccepted = prefs[PRIVACY_POLICY_ACCEPTED_KEY] ?: false,
                isFleetConnected = prefs[FLEET_CONNECTED_KEY] ?: false,
                isFleetUnlinkedNoticePending = prefs[FLEET_UNLINKED_NOTICE_KEY] ?: false,
                isDriveEnabled = prefs[ONLINE_BACKUP_ENABLED_KEY] ?: false,
                dailyChallengeEnabled = prefs[DAILY_CHALLENGE_ENABLED_KEY] ?: false,
                oldVersionEnabled = prefs[OLD_VERSION_ENABLED_KEY] ?: false,
                modernThemeEnabled = prefs[MODERN_THEME_ENABLED_KEY] ?: true,
                bottomButtonsEnabled = prefs[BOTTOM_BUTTONS_ENABLED_KEY] ?: false
            )
        }
            .distinctUntilChanged()
            .stateIn(applicationScope, SharingStarted.WhileSubscribed(5_000L), HomeUiConfig())
    }

    val isNetworkAvailableFlow: StateFlow<Boolean> by lazy {
        callbackFlow {
            trySend(isNetworkAvailable())
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    trySend(isNetworkAvailable())
                }
                override fun onLost(network: Network) {
                    trySend(isNetworkAvailable())
                }
                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) {
                    trySend(isNetworkAvailable())
                }
            }
            try {
                cm.registerDefaultNetworkCallback(callback)
            } catch (_: Exception) {
                // Fallback silencioso si no se puede registrar el callback
            }
            awaitClose {
                try {
                    cm.unregisterNetworkCallback(callback)
                } catch (_: Exception) {
                }
            }
        }
            .distinctUntilChanged()
            .flowOn(Dispatchers.IO)
            .stateIn(applicationScope, SharingStarted.WhileSubscribed(5_000L), true)
    }

    // Método para guardar si el reto diario está habilitado
    suspend fun saveDailyChallengeEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[DAILY_CHALLENGE_ENABLED_KEY] = enabled
        }
    }

    // Método para obtener si el reto diario está habilitado
    fun isDailyChallengeEnabled(): Flow<Boolean> = dailyChallengeEnabledFlow

    fun isRideOriginDestinationEnabled(): Flow<Boolean> = alwaysTrueFlow

    fun isTipsEnabled(): Flow<Boolean> = alwaysTrueFlow

    suspend fun saveFleetConnection(connected: Boolean, name: String?, code: String?) {
        dataStore.edit { preferences ->
            preferences[FLEET_CONNECTED_KEY] = connected
            if (name != null) {
                preferences[FLEET_NAME_KEY] = name
            } else {
                preferences.remove(FLEET_NAME_KEY)
            }
            if (code != null) {
                preferences[FLEET_CODE_KEY] = code
            } else {
                preferences.remove(FLEET_CODE_KEY)
            }
        }
    }

    fun isFleetConnected(): Flow<Boolean> = fleetConnectedFlow

    fun getFleetName(): Flow<String?> = fleetNameFlow

    fun getFleetCode(): Flow<String?> = fleetCodeFlow

    suspend fun saveFleetId(id: String?) {
        dataStore.edit { preferences ->
            if (id != null) {
                preferences[FLEET_ID_KEY] = id
            } else {
                preferences.remove(FLEET_ID_KEY)
            }
        }
    }

    fun getFleetId(): Flow<String?> = fleetIdFlow

    suspend fun saveLastSyncedFleetId(id: String?) {
        dataStore.edit { preferences ->
            if (id != null) {
                preferences[LAST_SYNCED_FLEET_ID_KEY] = id
            } else {
                preferences.remove(LAST_SYNCED_FLEET_ID_KEY)
            }
        }
    }

    suspend fun saveFleetUnlinkedNotice(pending: Boolean) {
        dataStore.edit { preferences ->
            preferences[FLEET_UNLINKED_NOTICE_KEY] = pending
        }
    }

    fun isFleetUnlinkedNoticePending(): Flow<Boolean> = fleetUnlinkedNoticePendingFlow

    fun getLastSyncedFleetId(): Flow<String?> = lastSyncedFleetIdFlow

    fun isTicketPhotosEnabled(): Flow<Boolean> = alwaysTrueFlow

    suspend fun saveOldVersionEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[OLD_VERSION_ENABLED_KEY] = enabled
        }
    }

    fun isOldVersionEnabled(): Flow<Boolean> = oldVersionEnabledFlow

    suspend fun saveModernThemeEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[MODERN_THEME_ENABLED_KEY] = enabled
        }
    }

    fun isModernThemeEnabled(): Flow<Boolean> = modernThemeEnabledFlow

    suspend fun saveBottomButtonsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[BOTTOM_BUTTONS_ENABLED_KEY] = enabled
        }
    }

    fun isBottomButtonsEnabled(): Flow<Boolean> = bottomButtonsEnabledFlow

    fun isFirstRun(): Flow<Boolean> = firstRunFlow

    suspend fun setFirstRunCompleted() {
        dataStore.edit { preferences ->
            preferences[IS_FIRST_RUN_KEY] = false
        }
    }

    fun hasCompletedOnboarding(): Flow<Boolean> = hasCompletedOnboardingFlow

    suspend fun getHasCompletedOnboardingOrNull(): Boolean? {
        val prefs = dataStore.data.first()
        return if (prefs.contains(HAS_COMPLETED_ONBOARDING_KEY)) prefs[HAS_COMPLETED_ONBOARDING_KEY] else null
    }

    suspend fun setHasCompletedOnboarding(completed: Boolean) {
        dataStore.edit { preferences ->
            preferences[HAS_COMPLETED_ONBOARDING_KEY] = completed
            if (completed) {
                preferences[PRIVACY_POLICY_ACCEPTED_KEY] = true
            }
        }
    }

    fun isPrivacyPolicyAccepted(): Flow<Boolean> = privacyPolicyAcceptedFlow

    suspend fun savePrivacyPolicyAccepted(accepted: Boolean) {
        dataStore.edit { preferences ->
            preferences[PRIVACY_POLICY_ACCEPTED_KEY] = accepted
        }
    }

    suspend fun getLastSeenVersionCodeOrNull(): Long? {
        val prefs = dataStore.data.first()
        return if (prefs.contains(LAST_SEEN_VERSION_CODE_KEY)) prefs[LAST_SEEN_VERSION_CODE_KEY] else null
    }

    suspend fun setLastSeenVersionCode(versionCode: Long) {
        dataStore.edit { preferences ->
            preferences[LAST_SEEN_VERSION_CODE_KEY] = versionCode
        }
    }

    suspend fun getStoredFirstInstallTimeOrNull(): Long? {
        val prefs = dataStore.data.first()
        return if (prefs.contains(STORED_FIRST_INSTALL_TIME_KEY)) prefs[STORED_FIRST_INSTALL_TIME_KEY] else null
    }

    suspend fun setStoredFirstInstallTime(value: Long) {
        dataStore.edit { preferences ->
            preferences[STORED_FIRST_INSTALL_TIME_KEY] = value
        }
    }

    suspend fun setIsFirstRun(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_FIRST_RUN_KEY] = value
        }
    }
    
    // Método para guardar el tema de la aplicación
    suspend fun saveAppTheme(theme: String) {
        dataStore.edit { preferences ->
            preferences[APP_THEME_KEY] = theme
        }
    }

    // Método para obtener el tema de la aplicación
    fun getAppTheme(): Flow<String> = appThemeFlow
    
    // Alterna el color del punto final de "by Taxi Management." en cada apertura del splash
    suspend fun consumeSplashDotIsRed(): Boolean {
        var useRed = false
        dataStore.edit { preferences ->
            useRed = preferences[SPLASH_DOT_IS_RED_KEY] ?: false
            preferences[SPLASH_DOT_IS_RED_KEY] = !useRed
        }
        return useRed
    }

    val dateReadyDeferred = CompletableDeferred<Unit>()

    suspend fun awaitDateReady() {
        dateReadyDeferred.await()
    }

    private fun initializeSelectedDate() {
        applicationScope.launch {
            try {
                val preferences = dataStore.data.first()
                val now = System.currentTimeMillis()
                val lastActivity = preferences[LAST_ACTIVITY_TIMESTAMP_KEY] ?: 0L
                val savedDateTimestamp = preferences[SELECTED_DATE_KEY]
                val today = DateUtils.getStartOfDay(Date())

                if (savedDateTimestamp != null && lastActivity > 0L) {
                    val diff = now - lastActivity
                    if (diff in 0 until INACTIVITY_THRESHOLD_MS) {
                        // Menos de 4 horas de inactividad: respetar la jornada anterior (turno de noche)
                        val savedDate = DateUtils.getStartOfDay(Date(savedDateTimestamp))
                        _selectedDateState.value = savedDate
                    } else {
                        // Pasaron 4 horas o más sin usar ni registrar nada: volver al día real actual
                        _selectedDateState.value = today
                        dataStore.edit { prefs ->
                            prefs[SELECTED_DATE_KEY] = today.time
                        }
                    }
                } else if (savedDateTimestamp != null && lastActivity == 0L) {
                    val savedDate = DateUtils.getStartOfDay(Date(savedDateTimestamp))
                    val calSaved = Calendar.getInstance().apply { time = savedDate }
                    val calToday = Calendar.getInstance().apply { time = today }
                    val isSameDay = calSaved.get(Calendar.YEAR) == calToday.get(Calendar.YEAR) &&
                                    calSaved.get(Calendar.DAY_OF_YEAR) == calToday.get(Calendar.DAY_OF_YEAR)
                    if (isSameDay) {
                        _selectedDateState.value = savedDate
                    } else {
                        _selectedDateState.value = today
                        dataStore.edit { prefs ->
                            prefs[SELECTED_DATE_KEY] = today.time
                        }
                    }
                } else {
                    _selectedDateState.value = today
                    dataStore.edit { prefs ->
                        prefs[SELECTED_DATE_KEY] = today.time
                    }
                }

                dataStore.edit { prefs ->
                    prefs[LAST_ACTIVITY_TIMESTAMP_KEY] = now
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                dateReadyDeferred.complete(Unit)
            }
        }
    }

    fun checkAndResetDateIfInactive() {
        applicationScope.launch {
            try {
                dateReadyDeferred.await()
                val preferences = dataStore.data.first()
                val now = System.currentTimeMillis()
                val lastActivity = preferences[LAST_ACTIVITY_TIMESTAMP_KEY] ?: 0L
                val today = DateUtils.getStartOfDay(Date())

                if (lastActivity > 0L) {
                    val diff = now - lastActivity
                    if (diff >= INACTIVITY_THRESHOLD_MS) {
                        // Han pasado 4 horas o más sin actividad -> llevar al día real actual
                        if (_selectedDateState.value.time != today.time) {
                            _selectedDateState.value = today
                            dataStore.edit { prefs ->
                                prefs[SELECTED_DATE_KEY] = today.time
                            }
                        }
                    }
                }

                dataStore.edit { prefs ->
                    prefs[LAST_ACTIVITY_TIMESTAMP_KEY] = now
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateLastActivity() {
        val now = System.currentTimeMillis()
        applicationScope.launch {
            try {
                dataStore.edit { prefs ->
                    prefs[LAST_ACTIVITY_TIMESTAMP_KEY] = now
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Método para actualizar inmediatamente la fecha seleccionada en memoria y persistir en DataStore
    fun updateSelectedDate(date: Date) {
        val normalized = DateUtils.getStartOfDay(date)
        _selectedDateState.value = normalized
        val now = System.currentTimeMillis()
        applicationScope.launch {
            try {
                dataStore.edit { preferences ->
                    preferences[SELECTED_DATE_KEY] = normalized.time
                    preferences[LAST_ACTIVITY_TIMESTAMP_KEY] = now
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Método suspendible para guardar la fecha seleccionada
    suspend fun saveSelectedDate(date: Date) {
        val normalized = DateUtils.getStartOfDay(date)
        _selectedDateState.value = normalized
        val now = System.currentTimeMillis()
        dataStore.edit { preferences ->
            preferences[SELECTED_DATE_KEY] = normalized.time
            preferences[LAST_ACTIVITY_TIMESTAMP_KEY] = now
        }
    }
    
    // Método para obtener la fecha seleccionada unificada (reactiva e instantánea)
    fun getSelectedDate(): Flow<Date> {
        return selectedDateState
    }
    
    // Método para obtener el primer día de la semana (siempre lunes por defecto)
    fun getFirstDayOfWeek(): Flow<Int> = firstDayOfWeekFlow
    
    // Método para guardar el tipo de ingreso con caché
    suspend fun saveSummaryIncomeType(type: Int) {
        dataStore.edit { preferences ->
            preferences[SUMMARY_INCOME_TYPE_KEY] = type
        }
        cachedSummaryIncomeType = type
    }
    
    // Método para obtener el tipo de ingreso con caché
    fun getSummaryIncomeType(): Flow<Int> = summaryIncomeTypeFlow
    
    // Método para guardar datos de facturación con caché
    suspend fun saveBillingData(
        name: String,
        nif: String,
        license: String,
        street: String,
        city: String,
        postalCode: String
    ) {
        dataStore.edit { preferences ->
            preferences[BILLING_NAME_KEY] = name
            preferences[BILLING_NIF_KEY] = nif
            preferences[BILLING_LICENSE_KEY] = license
            preferences[BILLING_STREET_KEY] = street
            preferences[BILLING_CITY_KEY] = city
            preferences[BILLING_POSTAL_CODE_KEY] = postalCode
        }
        cachedBillingData = BillingData(name, nif, license, street, city, postalCode)
    }

    // Método para obtener datos de facturación con caché
    fun getBillingData(): Flow<BillingData> = billingDataFlow

    suspend fun saveLastInvoiceNumber(number: Int) {
        dataStore.edit { preferences ->
            preferences[LAST_INVOICE_NUMBER_KEY] = number
        }
    }

    fun getLastInvoiceNumber(): Flow<Int> = lastInvoiceNumberFlow
    
    // Método para guardar el idioma seleccionado
    suspend fun saveLanguage(languageCode: String) {
        val normalized = languageCode
            .lowercase(Locale.getDefault())
            .trim()
            .substringBefore("-")
            .substringBefore("_")
        val localeList = when (normalized) {
            "", "system" -> LocaleListCompat.getEmptyLocaleList()
            else -> LocaleListCompat.forLanguageTags(normalized)
        }
        AppCompatDelegate.setApplicationLocales(localeList)
    }
    
    // Método para obtener el idioma seleccionado
    fun getLanguage(): Flow<String> {
        val locales = AppCompatDelegate.getApplicationLocales()
        val language = if (locales.isEmpty) {
            detectDeviceLanguage()
        } else {
            locales[0]?.language ?: detectDeviceLanguage()
        }
        return flowOf(language)
    }

    suspend fun saveOnlineBackupEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[ONLINE_BACKUP_ENABLED_KEY] = enabled
        }
    }

    fun isOnlineBackupEnabled(): Flow<Boolean> = onlineBackupEnabledFlow

    suspend fun saveLastOnlineBackupSync(timestamp: Long) {
        dataStore.edit { preferences ->
            preferences[ONLINE_BACKUP_LAST_SYNC_KEY] = timestamp
        }
    }

    fun getLastOnlineBackupSync(): Flow<Long> = lastOnlineBackupSyncFlow
    
    suspend fun savePendingBackup(pending: Boolean) {
        dataStore.edit { preferences ->
            preferences[PENDING_BACKUP_KEY] = pending
        }
    }
    
    fun isPendingBackup(): Flow<Boolean> = pendingBackupFlow

    fun getCurrentCity(): Flow<String> = currentCityFlow

    suspend fun saveCurrentCity(city: String) {
        dataStore.edit { preferences ->
            preferences[stringPreferencesKey("current_city")] = city
        }
    }

    fun getMadridCalculationsCount(): Flow<Int> = madridCalculationsCountFlow

    suspend fun incrementMadridCalculationsCount() {
        dataStore.edit { preferences ->
            val current = preferences[MADRID_CALCULATIONS_COUNT_KEY] ?: 0
            preferences[MADRID_CALCULATIONS_COUNT_KEY] = current + 1
        }
    }

    fun scheduleOnlineBackupDebounced() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<OnlineBackupWorker>()
            .setInitialDelay(3, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            "online_backup_debounced",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
    
    fun scheduleOnlineBackupImmediate() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<OnlineBackupWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            "online_backup_immediate",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun scheduleFirebaseSyncDebounced() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<FirebaseSyncWorker>()
            .setInitialDelay(10, TimeUnit.SECONDS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            "firebase_sync_debounced",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun schedulePeriodicFirebaseSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<FirebaseSyncWorker>(30, java.util.concurrent.TimeUnit.MINUTES)
            .setConstraints(constraints)
            .setInputData(workDataOf(FirebaseSyncWorker.KEY_IS_PERIODIC to true))
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "firebase_sync_periodic",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelFirebaseSyncWork() {
        val wm = WorkManager.getInstance(this)
        wm.cancelUniqueWork("firebase_sync_periodic")
        wm.cancelUniqueWork("firebase_sync_debounced")
        wm.cancelUniqueWork("firebase_sync_immediate")
    }

    fun triggerImmediateFirebaseSync() {
        applicationScope.launch {
            if (firebaseSyncRepository.isFleetConnected()) {
                if (!isNetworkAvailable()) {
                    scheduleFirebaseSyncDebounced()
                    return@launch
                }
                val synced = firebaseSyncRepository.syncRidesAndExpenses(syncPlatforms = false)
                if (!synced) {
                    scheduleFirebaseSyncDebounced()
                }
            }
        }
    }

    fun isNetworkAvailable(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val hasTransport = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        return hasInternet && hasTransport
    }

    fun getPendingSyncCount(): Flow<Int> = pendingSyncCountFlow
    
    private fun detectDeviceLanguage(): String {
        val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            resources.configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            resources.configuration.locale
        }
        return when (locale.language.lowercase(Locale.getDefault())) {
            "es" -> "es"
            "fr" -> "fr"
            else -> "en"
        }
    }

    fun getLatestBudgets(): Flow<String> = latestBudgetsFlow

    suspend fun saveLatestBudgets(budgetsJson: String) {
        dataStore.edit { preferences ->
            preferences[LATEST_BUDGETS_KEY] = budgetsJson
        }
    }

    suspend fun addQuoteToLatest(
        origin: String,
        destination: String,
        dateTime: String,
        quoteData: QuoteData
    ) {
        try {
            val currentJson = getLatestBudgets().first()
            val list = mutableListOf<SavedQuote>()
            val arr = org.json.JSONArray(currentJson)
            for (i in 0 until arr.length()) {
                list.add(SavedQuote.fromJson(arr.getString(i)))
            }
            
            val newQuote = SavedQuote(origin, destination, dateTime, quoteData)
            val isDuplicate = list.any { 
                it.origin == origin && 
                it.destination == destination && 
                it.dateTime == dateTime && 
                it.quoteData.totalAmount == quoteData.totalAmount 
            }
            if (isDuplicate) return
            
            list.add(0, newQuote)
            val limitedList = list.take(3)
            
            val newArr = org.json.JSONArray()
            limitedList.forEach { 
                newArr.put(it.toJson()) 
            }
            
            saveLatestBudgets(newArr.toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

@Immutable
data class HomeUiConfig(
    val privacyPolicyAccepted: Boolean = true,
    val isFleetConnected: Boolean = false,
    val isFleetUnlinkedNoticePending: Boolean = false,
    val isDriveEnabled: Boolean = false,
    val dailyChallengeEnabled: Boolean = false,
    val oldVersionEnabled: Boolean = false,
    val modernThemeEnabled: Boolean = true,
    val bottomButtonsEnabled: Boolean = false
)

data class BillingData(
    val name: String,
    val nif: String,
    val license: String,
    val street: String,
    val city: String,
    val postalCode: String
)
