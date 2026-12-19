package com.moham.taxi.ui.screens

import androidx.activity.compose.BackHandler
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import androidx.compose.ui.window.DialogProperties
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Edit

import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import android.widget.Toast
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.moham.taxi.GestionTaxiApplication
import com.moham.taxi.R
import com.moham.taxi.data.model.Expense
import com.moham.taxi.ui.components.AutoSizeText
import com.moham.taxi.ui.components.FinancialDetail
import com.moham.taxi.ui.components.formatCurrency
import com.moham.taxi.ui.navigation.AppScreens
import com.moham.taxi.ui.theme.*
import com.moham.taxi.data.service.GasStation
import com.moham.taxi.data.service.GasStationService
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.Campaign
import com.moham.taxi.ui.theme.IncomeWidgetBackground
import com.moham.taxi.ui.theme.ExpenseWidgetBackground
import com.moham.taxi.ui.theme.IncomeIconColor
import com.moham.taxi.ui.theme.ExpenseIconColor
import com.moham.taxi.ui.viewmodel.ExpenseViewModel
import com.moham.taxi.ui.viewmodel.TaxiRideViewModel
import com.moham.taxi.utils.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import com.moham.taxi.ui.screens.SplashScreenPreloadData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, preloadData: SplashScreenPreloadData?) {
    // Obtener el contexto y la aplicación
    val context = LocalContext.current
    val application = context.applicationContext as GestionTaxiApplication
    
    // Scope para operaciones de coroutine
    val scope = rememberCoroutineScope()
    
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    var refreshKey by rememberSaveable(key = "home_refresh_key") { mutableStateOf(0) }
    var selectedNavItem by remember { mutableStateOf(0) }

    val privacyPolicyAccepted by application.isPrivacyPolicyAccepted().collectAsState(initial = true)
    val isFleetConnected by application.isFleetConnected().collectAsState(initial = false)
    val fleetBannerIndex by application.fleetBannerIndex.collectAsState()
    val isFleetUnlinkedNoticePending by application.isFleetUnlinkedNoticePending().collectAsState(initial = false)
    val isDriveEnabled by application.isOnlineBackupEnabled().collectAsState(initial = false)
    val isDriveSignedIn = remember(application, refreshKey) { application.googleDriveAuthManager.isSignedIn() }
    val isCloudActive = isFleetConnected || (isDriveEnabled && isDriveSignedIn)
    val pendingSyncCount by application.getPendingSyncCount().collectAsState(initial = 0)

    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                selectedNavItem = 0
                if (preloadData == null || preloadData.isConsumed) {
                    refreshKey++
                }
                scope.launch {
                    val enabled = application.isOnlineBackupEnabled().first()
                    val signedIn = application.googleDriveAuthManager.isSignedIn()
                    val pending = application.isPendingBackup().first()
                    if (enabled && signedIn && pending) {
                        application.scheduleOnlineBackupImmediate()
                    }
                    if (application.firebaseSyncRepository.isFleetConnected()) {
                        application.firebaseSyncRepository.checkDriverExpulsionOrUnlink()
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    // Fecha seleccionada unificada desde Application StateFlow (Single Source of Truth)
    val selectedDate by application.selectedDateState.collectAsStateWithLifecycle()

    val isPreloadActive = preloadData != null && !preloadData.isConsumed

    // Estados para los datos financieros con rememberSaveable para preservar valores entre navegaciones
    var dateIncome by rememberSaveable(key = "home_date_income") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.dateIncome else 0.0) 
    }
    var weekIncome by rememberSaveable(key = "home_week_income") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.weekIncome else 0.0) 
    }
    var monthIncome by rememberSaveable(key = "home_month_income") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.monthIncome else 0.0) 
    }
    var dateExpenses by rememberSaveable(key = "home_date_expenses") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.dateExpenses else 0.0) 
    }
    var weekExpenses by rememberSaveable(key = "home_week_expenses") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.weekExpenses else 0.0) 
    }
    var monthExpenses by rememberSaveable(key = "home_month_expenses") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.monthExpenses else 0.0) 
    }
    var dateNet by rememberSaveable(key = "home_date_net") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.dateNet else 0.0) 
    }
    var weekNet by rememberSaveable(key = "home_week_net") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.weekNet else 0.0) 
    }
    var monthNet by rememberSaveable(key = "home_month_net") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.monthNet else 0.0) 
    }
    var rideCount by rememberSaveable(key = "home_ride_count") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.rideCount else 0) 
    }
    var weekRideCount by rememberSaveable(key = "home_week_ride_count") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.weekRideCount else 0) 
    }
    var monthRideCount by rememberSaveable(key = "home_month_ride_count") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.monthRideCount else 0) 
    }
    var expenseCount by rememberSaveable(key = "home_expense_count") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.expenseCount else 0) 
    }
    var weekExpenseCount by rememberSaveable(key = "home_week_expense_count") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.weekExpenseCount else 0) 
    }
    var monthExpenseCount by rememberSaveable(key = "home_month_expense_count") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.monthExpenseCount else 0) 
    }
    var fuelExpenses by rememberSaveable(key = "home_fuel_expenses") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.fuelExpenses else 0.0) 
    }
    var weekFuelExpenses by rememberSaveable(key = "home_week_fuel_expenses") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.weekFuelExpenses else 0.0) 
    }
    var monthFuelExpenses by rememberSaveable(key = "home_month_fuel_expenses") { 
        mutableStateOf(if (isPreloadActive) preloadData!!.monthFuelExpenses else 0.0) 
    }
    var paymentMethodBreakdown by remember { 
        mutableStateOf(if (isPreloadActive) preloadData!!.paymentMethodBreakdown else emptyMap()) 
    }
    
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val dayOfWeekFormat = remember { SimpleDateFormat("EEEE", Locale.getDefault()) }
    val formattedDate = remember(selectedDate) { dateFormat.format(selectedDate) }
    val dayOfWeek = remember(selectedDate) { 
        dayOfWeekFormat.format(selectedDate).replaceFirstChar { 
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
        } 
    }
    
    // Estado para controlar el diálogo de selección de fecha
    var showDatePicker by remember { mutableStateOf(false) }
    var showCalendarOverlay by remember { mutableStateOf(false) }

    var showTargetDialog by remember { mutableStateOf(false) }
    var targetInput by rememberSaveable(key = "daily_target_input") { mutableStateOf("") }
    var targetInputError by remember { mutableStateOf(false) }
    
    val dailyChallengeEnabled by application.isDailyChallengeEnabled().collectAsState(initial = false)
    val oldVersionEnabled by application.isOldVersionEnabled().collectAsState(initial = false)
    val modernThemeEnabled by application.isModernThemeEnabled().collectAsState(initial = false)

    // Alerts - Cheapest Gas Station and Rotating Billboard State
    val currentCity by application.getCurrentCity().collectAsState(initial = "Madrid")
    val selectedFuelType by application.getSelectedFuelType().collectAsState(initial = "gasolina 95")
    
    var cheapestStation by remember { mutableStateOf<GasStation?>(null) }
    var isAlertsLoading by remember { mutableStateOf(false) }
    var alertsError by remember { mutableStateOf(false) }
    var currentSlideIndex by remember { mutableStateOf(0) }

    LaunchedEffect(currentCity, selectedFuelType) {
        val provinceId = GasStationService.getProvinceIdByCity(currentCity) ?: "28"
        isAlertsLoading = true
        alertsError = false
        try {
            val stations = GasStationService.getCheapestStationsByProvince(
                context = context,
                provinceId = provinceId,
                fuelType = selectedFuelType,
                forceRefresh = false
            )
            cheapestStation = stations.firstOrNull()
        } catch (e: Exception) {
            e.printStackTrace()
            alertsError = true
            cheapestStation = null
        } finally {
            isAlertsLoading = false
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(8000)
            currentSlideIndex = (currentSlideIndex + 1) % 2
        }
    }
    
    // ViewModels
    val taxiRideViewModel: TaxiRideViewModel = viewModel(
        factory = TaxiRideViewModel.TaxiRideViewModelFactory(
            repository = application.taxiRideRepository
        )
    )
    
    val targetAmount by taxiRideViewModel.dailyTarget.collectAsState(initial = null)
    
    val expenseViewModel: ExpenseViewModel = viewModel(
        factory = ExpenseViewModel.ExpenseViewModelFactory(
            repository = application.expenseRepository
        )
    )
    
    val recentActivity by remember(taxiRideViewModel, expenseViewModel, selectedDate) {
        kotlinx.coroutines.flow.combine(
            taxiRideViewModel.getRidesForDate(selectedDate),
            expenseViewModel.getSelectedDateExpenses(selectedDate)
        ) { dayRides, dayExpenses ->
            val activities = mutableListOf<ActivityItem>()
            
            dayRides.forEach { ride ->
                val hasRoute = ride.origin.isNotBlank() || ride.destination.isNotBlank()
                val (title, description) = if (hasRoute) {
                    val routeStr = if (ride.origin.isNotBlank() && ride.destination.isNotBlank()) {
                        "${ride.origin} → ${ride.destination}"
                    } else {
                        ride.origin.ifBlank { ride.destination }
                    }
                    Pair(routeStr, "")
                } else {
                    val platformStr = ride.servicePlatform ?: "Directo"
                    Pair(platformStr, "")
                }
                activities.add(
                    ActivityItem(
                        id = ride.id,
                        isIncome = true,
                        title = title,
                        description = description,
                        amount = ride.netPrice ?: ride.price,
                        date = ride.realDate
                    )
                )
            }
            dayExpenses.forEach { expense ->
                val title = when (expense.type) {
                    com.moham.taxi.data.model.ExpenseType.FUEL -> application.getString(R.string.expense_type_fuel)
                    com.moham.taxi.data.model.ExpenseType.MAINTENANCE -> application.getString(R.string.expense_type_maintenance)
                    com.moham.taxi.data.model.ExpenseType.OTHER -> if (!expense.description.isNullOrBlank()) {
                        expense.description
                    } else {
                        application.getString(R.string.expense_type_other)
                    }
                }
                val description = when (expense.type) {
                    com.moham.taxi.data.model.ExpenseType.FUEL -> expense.description ?: ""
                    com.moham.taxi.data.model.ExpenseType.MAINTENANCE -> expense.description ?: ""
                    com.moham.taxi.data.model.ExpenseType.OTHER -> if (!expense.description.isNullOrBlank()) {
                        application.getString(R.string.expense_type_other)
                    } else {
                        ""
                    }
                }
                activities.add(
                    ActivityItem(
                        id = expense.id,
                        isIncome = false,
                        title = title,
                        description = description,
                        amount = expense.amount,
                        date = expense.realDate
                    )
                )
            }
            activities.sortedWith(compareByDescending<ActivityItem> { it.date }.thenByDescending { it.id }).take(5)
        }
    }.collectAsState(initial = emptyList())
    
    // Función para normalizar una fecha (quitar la parte de hora)
    fun normalizeDate(date: Date): Date {
        val calendar = Calendar.getInstance().apply { 
            time = date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.time
    }

    // Verificar si es la fecha de hoy
    val isToday = remember(selectedDate) {
        val today = normalizeDate(Date())
        val selected = normalizeDate(selectedDate)
        today == selected
    }
    
    var showDateWarningNotification by remember { mutableStateOf(false) }

    LaunchedEffect(selectedDate) {
        if (!isToday && !oldVersionEnabled) {
            showDateWarningNotification = true
            kotlinx.coroutines.delay(4000)
            showDateWarningNotification = false
        } else {
            showDateWarningNotification = false
        }
    }
    
    // Verificar si es la fecha de ayer
    val isYesterday = remember(selectedDate) {
        val yesterday = Calendar.getInstance().apply { 
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val selectedCal = Calendar.getInstance().apply { time = selectedDate }
        yesterday.get(Calendar.YEAR) == selectedCal.get(Calendar.YEAR) &&
        yesterday.get(Calendar.MONTH) == selectedCal.get(Calendar.MONTH) &&
        yesterday.get(Calendar.DAY_OF_MONTH) == selectedCal.get(Calendar.DAY_OF_MONTH)
    }
    
    val headerDateText = remember(selectedDate, isToday, dayOfWeek) {
        val locale = Locale.getDefault()
        val pattern = when (locale.language) {
            "es" -> "d MMMM"
            "fr" -> "d MMMM"
            "de" -> "d. MMMM"
            else -> "MMMM d"
        }
        val detailFormatter = SimpleDateFormat(pattern, locale)
        val formattedDetail = detailFormatter.format(selectedDate)
        
        val prefix = if (isToday) {
            when (locale.language) {
                "es" -> "Hoy"
                "fr" -> "Aujourd'hui"
                "de" -> "Heute"
                else -> "Today"
            }
        } else {
            dayOfWeek
        }
        "$prefix, $formattedDetail"
    }
    
    // Función para cambiar de día manualmente
    fun changeDay(daysToAdd: Int) {
        val calendar = Calendar.getInstance()
        calendar.time = selectedDate
        calendar.add(Calendar.DAY_OF_YEAR, daysToAdd)
        val newDate = com.moham.taxi.utils.DateUtils.getStartOfDay(calendar.time)
        refreshKey++
        application.updateSelectedDate(newDate)
    }
    
    // Efecto para detectar cuando se regresa a la pantalla y forzar actualización
    LaunchedEffect(Unit) {
        val navBackStackEntry = navController.currentBackStackEntry ?: return@LaunchedEffect
        navBackStackEntry.savedStateHandle.getStateFlow("refresh_data", false).collect { shouldRefresh ->
            if (shouldRefresh) {
                refreshKey++
                navBackStackEntry.savedStateHandle.set("refresh_data", false)
            }
        }
    }

    // Recargar datos cuando cambie la fecha seleccionada o cambie refreshKey
    LaunchedEffect(selectedDate, refreshKey) {
        val normalizedSelectedDate = normalizeDate(selectedDate)

        // Evitar doble carga ÚNICAMENTE en el arranque en frío si SplashScreen ya precargó con éxito los datos para esta misma fecha
        if (preloadData != null && !preloadData.isConsumed && preloadData.isLoadedSuccessfully && refreshKey == 0) {
            val calSelected = Calendar.getInstance().apply { time = selectedDate }
            val calPreload = Calendar.getInstance().apply { time = preloadData.selectedDate }
            val isSameDay = calSelected.get(Calendar.YEAR) == calPreload.get(Calendar.YEAR) &&
                           calSelected.get(Calendar.DAY_OF_YEAR) == calPreload.get(Calendar.DAY_OF_YEAR)

            if (isSameDay) {
                preloadData.isConsumed = true
                println("DEBUG HOME: Datos ya precargados por SplashScreen para la fecha actual, omitiendo consulta duplicada.")
                return@LaunchedEffect
            }
        }
        preloadData?.isConsumed = true

        println("DEBUG HOME: Cargando datos para fecha: ${dateFormat.format(normalizedSelectedDate)}")
        println("DEBUG HOME: Fecha normalizada timestamp: ${normalizedSelectedDate.time}")
        println("DEBUG HOME: refreshKey: $refreshKey")
        
        try {
            withContext(Dispatchers.IO) {
                dateIncome = taxiRideViewModel.getIncomeForDate(normalizedSelectedDate)
                dateExpenses = expenseViewModel.getExpensesTotalForDate(normalizedSelectedDate)
                println("DEBUG HOME: Gastos encontrados para la fecha: $dateExpenses")
                dateNet = dateIncome - dateExpenses
                rideCount = taxiRideViewModel.getRideCountForDate(normalizedSelectedDate)
                expenseCount = expenseViewModel.getExpenseCountForDate(normalizedSelectedDate)
                fuelExpenses = expenseViewModel.getFuelExpensesForDate(normalizedSelectedDate)
                paymentMethodBreakdown = taxiRideViewModel.getIncomeByPaymentMethodForDate(normalizedSelectedDate)
                weekIncome = taxiRideViewModel.getWeekIncomeForDate(normalizedSelectedDate)
                weekExpenses = expenseViewModel.getWeekExpensesForDate(normalizedSelectedDate)
                weekNet = weekIncome - weekExpenses
                weekRideCount = taxiRideViewModel.getWeekRideCountForDate(normalizedSelectedDate)
                weekExpenseCount = expenseViewModel.getWeekExpenseCountForDate(normalizedSelectedDate)
                weekFuelExpenses = expenseViewModel.getCurrentWeekFuelExpenses()
                monthIncome = taxiRideViewModel.getMonthIncomeForDate(normalizedSelectedDate)
                monthExpenses = expenseViewModel.getMonthExpensesForDate(normalizedSelectedDate)
                monthNet = monthIncome - monthExpenses
                monthRideCount = taxiRideViewModel.getMonthRideCountForDate(normalizedSelectedDate)
                monthExpenseCount = expenseViewModel.getMonthExpenseCountForDate(normalizedSelectedDate)
                monthFuelExpenses = expenseViewModel.getMonthFuelExpenses()
            }
        } catch (e: Exception) {
            println("ERROR en la carga de datos financieros: ${e.message}")
            e.printStackTrace()
        }
    }
    
    // Función para navegar a formularios con la fecha seleccionada
    fun navigateWithDate(screen: AppScreens) {
        // Usar la fecha normalizada para mantener consistencia con las consultas
        val normalizedDate = normalizeDate(selectedDate)
        val timestamp = normalizedDate.time
        val route = when (screen) {
            AppScreens.TaxiRideForm -> screen.createRouteWithDateAndId(timestamp)
            AppScreens.ExpenseForm -> screen.createRouteWithDateAndId(timestamp)
            else -> screen.createRouteWithDate(timestamp)
        }
        
        navController.navigate(route) {
            // Evitar múltiples copias de la misma pantalla en la pila
            launchSingleTop = true
            // Restaurar el estado si la pantalla ya existe en la pila
            restoreState = true
            // Limpiar la pila de navegación hasta la pantalla principal
            popUpTo(AppScreens.Home.route) {
                saveState = true
                inclusive = false
            }
            // Las animaciones se manejan en AppNavigation.kt
        }
    }
    
    // Diálogo de selección de fecha
    if (showDatePicker) {
        key(selectedDate.time) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = DateUtils.dateToUtcStartOfDayMillis(selectedDate),
                initialDisplayedMonthMillis = DateUtils.dateToUtcStartOfDayMillis(selectedDate)
            )
            
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val newDate = DateUtils.utcStartOfDayMillisToLocalDate(millis)
                                application.updateSelectedDate(newDate)
                                refreshKey++
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text(stringResource(R.string.confirm))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            ) {
                DatePicker(
                    state = datePickerState,
                    colors = DatePickerDefaults.colors(
                        containerColor = CalendarBackground, // Fondo azul gris oscuro
                        titleContentColor = CalendarText, // Texto blanco
                        headlineContentColor = CalendarText, // Texto blanco
                        weekdayContentColor = CalendarText, // Texto blanco
                        subheadContentColor = CalendarText, // Texto blanco
                        yearContentColor = CalendarText, // Texto blanco
                        currentYearContentColor = CalendarAccent, // Azul acero
                        selectedYearContainerColor = CalendarAccent, // Azul acero
                        selectedYearContentColor = CalendarText, // Texto blanco
                        selectedDayContainerColor = CalendarAccent, // Azul acero
                        selectedDayContentColor = CalendarText, // Texto blanco
                        todayContentColor = CalendarAccent, // Azul acero
                        todayDateBorderColor = CalendarAccent, // Azul acero
                        dayContentColor = CalendarText, // Texto blanco
                        dividerColor = CalendarText.copy(alpha = 0.2f) // Texto blanco con transparencia
                    )
                )
            }
        }
    }

    if (showTargetDialog) {
        AlertDialog(
            onDismissRequest = {
                showTargetDialog = false
                targetInputError = false
            },
            title = { Text(stringResource(R.string.define_challenge)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = {
                            targetInput = it
                            targetInputError = false
                        },
                        label = { Text(stringResource(R.string.daily_goal)) },
                        isError = targetInputError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (targetInputError) {
                        Text(
                            text = stringResource(R.string.enter_valid_amount),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = targetInput.replace(',', '.').toDoubleOrNull()
                        if (parsed != null && parsed > 0.0) {
                            taxiRideViewModel.setDailyTarget(parsed)
                            showTargetDialog = false
                            targetInputError = false
                        } else {
                            targetInputError = true
                        }
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showTargetDialog = false
                        targetInputError = false
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
    
    Scaffold(
        containerColor = DarkBackground,
        bottomBar = {
            BottomNavBar(
                selectedItem = selectedNavItem,
                onItemSelected = { index ->
                    selectedNavItem = index
                    when (index) {
                        0 -> {} // Ya estamos en Home
                        1 -> navigateWithDate(AppScreens.TaxiRideList)
                        2 -> navController.navigate(AppScreens.Statistics.route)
                        3 -> {
                            // Navegar a la pantalla de Otras opciones
                            navController.navigate(AppScreens.Other.route) {
                                popUpTo(AppScreens.Home.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                            }
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (oldVersionEnabled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrimaryBlue.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsCar,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.app_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                    }
                } else {
                    DateSelector(
                        dateText = headerDateText,
                        onClick = { showCalendarOverlay = true },
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isToday && !oldVersionEnabled) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF59E0B).copy(alpha = 0.15f))
                                .clickable { showDateWarningNotification = !showDateWarningNotification },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = stringResource(R.string.date_different_warning),
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Cloud Sync Status Icon: solo se muestra si la sincronización en la nube (Flota o Google Drive) está activa
                    if (isCloudActive) {
                        val hasNetwork = application.isNetworkAvailable()
                        val isFullySynced = hasNetwork && pendingSyncCount == 0
                        val badgeBg = if (isFullySynced) Color(0xFF10B981) else Color(0xFFF59E0B)
                        val badgeIcon = if (isFullySynced) Icons.Filled.Check else Icons.Filled.Warning

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable {
                                    val currentNetwork = application.isNetworkAvailable()
                                    val message = if (!currentNetwork) {
                                        "Sin conexión a internet. Los datos se sincronizarán al conectarse."
                                    } else if (pendingSyncCount > 0) {
                                        "Sincronizando datos pendientes en la nube ($pendingSyncCount pendiente${if (pendingSyncCount > 1) "s" else ""})..."
                                    } else {
                                        if (isFleetConnected && (isDriveEnabled && isDriveSignedIn)) "Sincronizado en la Flota y Google Drive"
                                        else if (isFleetConnected) "Sincronizado correctamente con la Flota"
                                        else "Sincronizado correctamente en Google Drive"
                                    }
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Icon(
                                    imageVector = Icons.Filled.Cloud,
                                    contentDescription = "Cloud Status",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .offset(x = 3.dp, y = 3.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(badgeBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = badgeIcon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(6.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable { 
                                navController.navigate(AppScreens.Settings.route) {
                                    popUpTo(AppScreens.Home.route) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings_title),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Banner de advertencia de fecha diferente debajo de la fecha (no tapándola)
            AnimatedVisibility(
                visible = showDateWarningNotification,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF59E0B).copy(alpha = 0.12f))
                        .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { showDateWarningNotification = false }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.date_different_warning),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B).copy(alpha = 0.7f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Ingreso Button
                QuickActionButton(
                    text = stringResource(R.string.quick_action_add_income),
                    icon = Icons.Filled.AttachMoney,
                    backgroundColor = PrimaryBlue,
                    onClick = { navigateWithDate(AppScreens.TaxiRideForm) },
                    modifier = Modifier.weight(1f)
                )
                
                // Gasto Button
                QuickActionButton(
                    text = stringResource(R.string.quick_action_add_expense),
                    icon = Icons.Filled.TrendingDown,
                    backgroundColor = AccentRed, // Using defined red for destructive
                    onClick = { navigateWithDate(AppScreens.ExpenseForm) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (oldVersionEnabled) {
                DateSelectorCard(
                    selectedDate = selectedDate,
                    dayOfWeek = dayOfWeek,
                    formattedDate = formattedDate,
                    isToday = isToday,
                    onDateSelected = {
                        application.updateSelectedDate(it)
                        refreshKey++
                    },
                    onChangeDateClick = { showDatePicker = true },
                    taxiRideViewModel = taxiRideViewModel,
                    application = application,
                    normalizeDate = ::normalizeDate,
                    refreshKey = refreshKey
                )
            }

            // Daily Challenge
            if (dailyChallengeEnabled) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                 Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(PrimaryBlue.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CenterFocusStrong, // Make sure Target is imported or use similar
                                        contentDescription = stringResource(R.string.daily_challenge),
                                        tint = PrimaryBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    stringResource(R.string.daily_challenge),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                            
                            Button(
                                onClick = {
                                    targetInput = targetAmount?.toString() ?: ""
                                    showTargetDialog = true
                                },
                                 colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryBlue,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(stringResource(R.string.define_challenge), fontSize = 11.sp)
                            }
                        }
    
                        val target = targetAmount ?: 0.0
                        val progressValue = if (target > 0) (dateIncome / target).coerceIn(0.0, 1.0).toFloat() else 0f
                        val progressPercent = (progressValue * 100).toInt()
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.progress),
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "$progressPercent%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
    
                        Spacer(modifier = Modifier.height(6.dp))
    
                        LinearProgressIndicator(
                            progress = progressValue,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(5.dp)),
                            color = PrimaryBlue,
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        val diff = target - dateIncome
                        if (target > 0) {
                             Text(
                                text = if (diff > 0) stringResource(R.string.goal_remaining, formatCurrency(diff)) else stringResource(R.string.goal_exceeded, formatCurrency(-diff)),
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
    
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                stringResource(R.string.income) to formatCurrency(dateIncome),
                                stringResource(R.string.goal) to formatCurrency(target),
                                stringResource(R.string.status) to if (target > 0) {
                                    if (diff > 0) stringResource(R.string.on_track) else stringResource(R.string.achieved)
                                } else {
                                    stringResource(R.string.no_goal)
                                }
                            ).forEach { (label, value) ->
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        text = value,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!oldVersionEnabled) {
                TodaySummaryCard(
                    income = formatCurrency(dateIncome),
                    expenses = formatCurrency(dateExpenses),
                    modernThemeEnabled = modernThemeEnabled,
                    showIcon = oldVersionEnabled
                )
            }

            ResumenCard(
                items = buildList {
                    if (oldVersionEnabled) {
                        add(
                            ResumenRow(
                                label = stringResource(R.string.tab_day),
                                icon = Icons.Filled.CalendarToday,
                                income = formatCurrency(dateIncome),
                                expenses = formatCurrency(dateExpenses)
                            )
                        )
                    }
                    add(
                        ResumenRow(
                            label = stringResource(R.string.tab_week),
                            icon = Icons.Filled.BarChart,
                            income = formatCurrency(weekIncome),
                            expenses = formatCurrency(weekExpenses)
                        )
                    )
                    add(
                        ResumenRow(
                            label = stringResource(R.string.tab_month),
                            icon = Icons.Filled.CalendarMonth,
                            income = formatCurrency(monthIncome),
                            expenses = formatCurrency(monthExpenses)
                        )
                    )
                },
                modernThemeEnabled = modernThemeEnabled,
                showIcon = oldVersionEnabled
            )
            
            RecentActivityCard(
                activities = recentActivity,
                onActivityClick = { item ->
                    val route = if (item.isIncome) {
                        AppScreens.TaxiRideDetail.createRouteWithId(item.id)
                    } else {
                        AppScreens.ExpenseDetail.createRouteWithId(item.id)
                    }
                    navController.navigate(route)
                },
                modernThemeEnabled = modernThemeEnabled,
                showIcon = oldVersionEnabled
            )
            
            if (!isFleetConnected) {
                ConnectFleetCard(
                    bannerIndex = fleetBannerIndex,
                    onConnectClick = { initialTab ->
                        navController.navigate(AppScreens.FleetConnection.createRoute(initialTab))
                    },
                    modernThemeEnabled = modernThemeEnabled
                )
            }
            
            DonationBannerCard(
                onDonateClick = {
                    navController.navigate(AppScreens.Donations.route)
                },
                modernThemeEnabled = modernThemeEnabled
            )
            
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (showCalendarOverlay && !oldVersionEnabled) {
            // Capa de fondo oscurecida (dimmed background)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        showCalendarOverlay = false
                    }
            )

            // Contenedor del calendario
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Espaciador para alinear el calendario justo encima de "Añadir ingreso o gasto"
                    Spacer(modifier = Modifier.height(68.dp))

                    DateSelectorCard(
                        selectedDate = selectedDate,
                        dayOfWeek = dayOfWeek,
                        formattedDate = formattedDate,
                        isToday = isToday,
                        onDateSelected = {
                            application.updateSelectedDate(it)
                            refreshKey++
                        },
                        onChangeDateClick = {
                            showDatePicker = true
                            showCalendarOverlay = false
                        },
                        taxiRideViewModel = taxiRideViewModel,
                        application = application,
                        normalizeDate = ::normalizeDate,
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            // Prevenir que los clics dentro de la tarjeta cierren el overlay
                        },
                        forceCardBackground = true,
                        refreshKey = refreshKey
                    )
                }
            }
        }
    }
}

    if (!privacyPolicyAccepted) {
        AlertDialog(
            onDismissRequest = { /* No-op: No descartar al pulsar fuera */ },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            ),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = PrimaryBlue
                    )
                    Text(
                        text = stringResource(R.string.privacy_dialog_title),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },
            text = {
                Text(
                    text = stringResource(R.string.privacy_dialog_msg),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            application.savePrivacyPolicyAccepted(true)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_accept),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://taximanagementconsole.com/politica-privacidad"))
                        context.startActivity(intent)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.view_privacy_policy),
                        color = PrimaryBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            containerColor = DarkCard,
            shape = RoundedCornerShape(20.dp)
        )
    }

    if (isFleetUnlinkedNoticePending) {
        AlertDialog(
            onDismissRequest = {
                scope.launch { application.saveFleetUnlinkedNotice(false) }
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = PrimaryBlue
                    )
                    Text(
                        text = stringResource(R.string.fleet_unlinked_notice_title),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },
            text = {
                Text(
                    text = stringResource(R.string.fleet_unlinked_notice_desc),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch { application.saveFleetUnlinkedNotice(false) }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.fleet_unlinked_notice_button),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            containerColor = DarkCard,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

data class ResumenRow(
    val label: String,
    val icon: ImageVector,
    val income: String,
    val expenses: String
)

@Composable
fun ResumenCard(
    items: List<ResumenRow>,
    modernThemeEnabled: Boolean = false,
    showIcon: Boolean = true
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showIcon) {
                    Icon(
                        imageVector = Icons.Filled.Balance,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = stringResource(R.string.home_summary_title),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(0.36f))
                Text(
                    text = stringResource(R.string.income),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.5f),
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.32f)
                )
                Text(
                    text = stringResource(R.string.expenses),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.5f),
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.32f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(0.36f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = item.label,
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                        AutoSizeText(
                            text = item.income,
                            modifier = Modifier.weight(0.32f),
                            maxFontSize = 14.sp,
                            minFontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            textAlign = TextAlign.End
                        )
                        AutoSizeText(
                            text = item.expenses,
                            modifier = Modifier.weight(0.32f),
                            maxFontSize = 14.sp,
                            minFontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.6f),
                            textAlign = TextAlign.End
                        )
                    }
                    if (index < items.size - 1) {
                        Divider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(
    text: String,
    icon: ImageVector,
    backgroundColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier.heightIn(min = 128.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp, pressedElevation = 2.dp),
        contentPadding = PaddingValues(0.dp) // Reset padding
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Spacer(modifier = Modifier.weight(1f, fill = true))
            Text(
                text = text,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                lineHeight = 18.sp,
                color = Color.White,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DayItem(
    dayNumber: String,
    amount: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .width(66.dp)
            .height(96.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) PrimaryBlue else Color.White.copy(alpha = 0.05f))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = dayNumber,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.White else Color.White
        )
        AutoSizeText(
            text = amount,
            modifier = Modifier.fillMaxWidth(),
            maxFontSize = 13.sp,
            minFontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SummaryCard(
    title: String,
    icon: ImageVector,
    iconColor: Color,
    items: List<Triple<String, String, String>>,
    modernThemeEnabled: Boolean = false
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(item.third, fontSize = 20.sp) // Emoji or Icon
                            Text(
                                item.first,
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                        AutoSizeText(
                            text = item.second,
                            maxFontSize = 14.sp,
                            minFontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            textAlign = TextAlign.End
                        )
                    }
                    if (index < items.size - 1) {
                        Divider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(
    selectedItem: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val items = listOf(
        Triple(stringResource(R.string.nav_home), Icons.Filled.Home, 0),
        Triple(stringResource(R.string.nav_edit), Icons.Filled.Edit, 1),
        Triple(stringResource(R.string.nav_stats), Icons.Filled.BarChart, 2),
        Triple(stringResource(R.string.nav_other), Icons.Filled.MoreHoriz, 3)
    )
    
    NavigationBar(
        modifier = modifier.fillMaxWidth(),
        containerColor = Color(0xFF1E2124),
        tonalElevation = 0.dp
    ) {
        items.forEachIndexed { index, (text, icon, _) ->
            val isSelected = selectedItem == index
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onItemSelected(index)
                },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = text,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = text,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF3B9C5C),
                    selectedTextColor = Color(0xFF3B9C5C),
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = Color(0xFF9AA0A6),
                    unselectedTextColor = Color(0xFF9AA0A6)
                )
            )
        }
    }
}


@Composable
fun DateSelectorCard(
    selectedDate: Date,
    dayOfWeek: String,
    formattedDate: String,
    isToday: Boolean,
    onDateSelected: (Date) -> Unit,
    onChangeDateClick: () -> Unit,
    taxiRideViewModel: TaxiRideViewModel,
    application: GestionTaxiApplication,
    normalizeDate: (Date) -> Date,
    modifier: Modifier = Modifier,
    forceCardBackground: Boolean = false,
    refreshKey: Int = 0
) {
    val scope = rememberCoroutineScope()
    val modernThemeEnabled by application.isModernThemeEnabled().collectAsState(initial = false)
    val useTransparent = modernThemeEnabled && !forceCardBackground
    Card(
        colors = CardDefaults.cardColors(containerColor = if (useTransparent) Color.Transparent else DarkCard),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth(),
        border = if (useTransparent) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Day/Date
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = dayOfWeek,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = formattedDate,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }

                TextButton(
                    onClick = onChangeDateClick,
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Transparent)
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = stringResource(R.string.calendar),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_change_date),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (!isToday) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color(0xFFF59E0B).copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B))
                    )
                    Text(
                        text = stringResource(R.string.date_different_warning),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFF59E0B)
                    )
                }
            }

            // Horizontal Days List
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                 // Cargar el primer día de la semana configurado
                var firstDayOfWeek by remember { mutableStateOf(2) } // Por defecto, lunes (2)
                
                // Cargar la configuración del primer día de la semana
                LaunchedEffect(Unit) {
                    application.getFirstDayOfWeek().collect { newFirstDay ->
                        firstDayOfWeek = newFirstDay
                    }
                }
                
                val selectedWeekRange = remember(selectedDate, firstDayOfWeek) {
                    com.moham.taxi.utils.DateUtils.getWeekRange(selectedDate, firstDayOfWeek)
                }
                
                val selectedWeekStartCalendar = remember(selectedWeekRange) {
                    Calendar.getInstance().apply {
                        time = selectedWeekRange.first
                    }
                }

                val rangeStart = selectedWeekRange.first
                val rangeEnd = remember(selectedWeekStartCalendar) {
                    Calendar.getInstance().apply {
                        time = selectedWeekStartCalendar.time
                        add(Calendar.DAY_OF_YEAR, 6)
                        set(Calendar.HOUR_OF_DAY, 23)
                        set(Calendar.MINUTE, 59)
                        set(Calendar.SECOND, 59)
                        set(Calendar.MILLISECOND, 999)
                    }.time
                }

                var weekIncomesByDay by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }
                val dayKeyFormat = remember { SimpleDateFormat("yyyyMMdd", Locale.getDefault()) }

                // Una sola consulta agrupada para toda la semana
                LaunchedEffect(rangeStart, rangeEnd, refreshKey) {
                    weekIncomesByDay = taxiRideViewModel.getDailyIncomesForDateRange(rangeStart, rangeEnd)
                }

                val dayFormat = remember { SimpleDateFormat("dd", Locale.getDefault()) }
                val symbol = remember { com.moham.taxi.utils.CurrencyUtils.getCurrencySymbol() }
                val isEu = remember { com.moham.taxi.utils.CurrencyUtils.isEuCountry() }

                for (dayOffset in 0..6) {
                    val calendar = Calendar.getInstance()
                    calendar.time = selectedWeekStartCalendar.time
                    calendar.add(Calendar.DAY_OF_YEAR, dayOffset)
                    
                    val isSelected = calendar.get(Calendar.DAY_OF_MONTH) == Calendar.getInstance().apply { 
                        time = selectedDate 
                    }.get(Calendar.DAY_OF_MONTH) &&
                    calendar.get(Calendar.MONTH) == Calendar.getInstance().apply { 
                        time = selectedDate 
                    }.get(Calendar.MONTH)
                    
                    val day = dayFormat.format(calendar.time)
                    val dayKey = dayKeyFormat.format(calendar.time)
                    val dayIncome = weekIncomesByDay[dayKey] ?: 0.0

                    val formattedAmount = if (isEu) {
                        "${dayIncome.toInt()} $symbol"
                    } else {
                        "$symbol${dayIncome.toInt()}"
                    }

                    DayItem(
                        dayNumber = day,
                        amount = if (dayIncome > 0) formattedAmount else "",
                        isSelected = isSelected,
                        onClick = {
                            val newDate = normalizeDate(calendar.time)
                            onDateSelected(newDate)
                            application.updateSelectedDate(newDate)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TodaySummaryCard(
    income: String,
    expenses: String,
    modifier: Modifier = Modifier,
    modernThemeEnabled: Boolean = false,
    showIcon: Boolean = true
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth(),
        border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header: Balance del día
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showIcon) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PrimaryBlue.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Balance,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = stringResource(R.string.balance_of_the_day),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.2.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Income Display (Large)
            AutoSizeText(
                text = income,
                maxFontSize = 36.sp,
                minFontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Secondary Expense Display (Smaller)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.015f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.expenses),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                
                AutoSizeText(
                    text = expenses,
                    maxFontSize = 16.sp,
                    minFontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

data class ActivityItem(
    val id: Long,
    val isIncome: Boolean,
    val title: String,
    val description: String,
    val amount: Double,
    val date: Date
)

@Composable
fun RecentActivityCard(
    activities: List<ActivityItem>,
    onActivityClick: (ActivityItem) -> Unit,
    modifier: Modifier = Modifier,
    modernThemeEnabled: Boolean = false,
    showIcon: Boolean = true
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth(),
        border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showIcon) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PrimaryBlue.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Text(
                    text = stringResource(R.string.recent_activity),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.3.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (activities.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_data_available),
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 14.sp
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    activities.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .clickable { onActivityClick(item) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Info
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                if (item.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.description,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.6f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                val displayDate = remember(item.date) {
                                    val todayCalendar = Calendar.getInstance()
                                    val itemCalendar = Calendar.getInstance().apply { time = item.date }
                                    val isToday = todayCalendar.get(Calendar.YEAR) == itemCalendar.get(Calendar.YEAR) &&
                                             todayCalendar.get(Calendar.DAY_OF_YEAR) == itemCalendar.get(Calendar.DAY_OF_YEAR)
                                    if (isToday) {
                                        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                                        "Hoy, ${timeFormat.format(item.date)}"
                                    } else {
                                        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                        dateFormat.format(item.date)
                                    }
                                }
                                Text(
                                    text = displayDate,
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.4f)
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            // Amount
                            val amountTextColor = if (item.isIncome) Color.White else Color.White.copy(alpha = 0.6f)
                            val prefix = if (item.isIncome) "+" else "-"
                            Text(
                                text = "$prefix${formatCurrency(item.amount)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = amountTextColor,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DonationBannerCard(
    onDonateClick: () -> Unit,
    modifier: Modifier = Modifier,
    modernThemeEnabled: Boolean = false
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth(),
        border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = stringResource(R.string.donation_banner_message),
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.7f),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onDonateClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(40.dp)
            ) {
                Text(
                    text = stringResource(R.string.donation_banner_button),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun ConnectFleetCard(
    bannerIndex: Int,
    onConnectClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    modernThemeEnabled: Boolean = false
) {
    val context = LocalContext.current
    val appIconBitmap = remember(context) {
        try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(context.packageName, 0)
            val drawable = pm.getApplicationIcon(appInfo)
            val bmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bmp.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    val normalizedIndex = bannerIndex.mod(4)
    val titleRes: Int
    val descRes: Int
    val targetTab: String
    when (normalizedIndex) {
        0 -> {
            titleRes = R.string.fleet_banner_fleet_title
            descRes = R.string.fleet_banner_fleet_desc
            targetTab = "web"
        }
        1 -> {
            titleRes = R.string.fleet_banner_driver_title
            descRes = R.string.fleet_banner_driver_desc
            targetTab = "driver"
        }
        2 -> {
            titleRes = R.string.fleet_banner_single_title
            descRes = R.string.fleet_banner_single_desc
            targetTab = "web"
        }
        else -> {
            titleRes = R.string.fleet_banner_pc_title
            descRes = R.string.fleet_banner_pc_desc
            targetTab = "web"
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onConnectClick(targetTab) },
        border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (appIconBitmap != null) {
                Image(
                    bitmap = appIconBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrimaryBlue.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Group,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(titleRes),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(descRes),
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.72f),
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun AlertsBillboardCard(
    cheapestStation: GasStation?,
    isLoading: Boolean,
    hasError: Boolean,
    selectedFuelType: String,
    currentSlideIndex: Int,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier,
    modernThemeEnabled: Boolean = false,
    showIcon: Boolean = true
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showIcon) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF59E0B).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Text(
                        text = stringResource(R.string.title_alerts),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.3.sp
                    )
                }

                // Dot Indicators for the carousel
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (0..1).forEach { index ->
                        val isSelected = currentSlideIndex == index
                        val dotColor = if (isSelected) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.2f)
                        val dotSize = if (isSelected) 8.dp else 6.dp
                        Box(
                            modifier = Modifier
                                .size(dotSize)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Body depending on active slide
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                contentAlignment = Alignment.Center
            ) {
                when (currentSlideIndex) {
                    0 -> {
                        // Fuel Station Slide
                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
                            }
                        } else if (hasError) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.error_loading_fuel_prices),
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 13.sp
                                )
                            }
                        } else if (cheapestStation == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.no_stations_found),
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 13.sp
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.03f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF59E0B).copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalGasStation,
                                        contentDescription = null,
                                        tint = Color(0xFFF59E0B),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cheapestStation.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = cheapestStation.address,
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.6f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = cheapestStation.city,
                                        fontSize = 9.sp,
                                        color = Color.White.copy(alpha = 0.4f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                val price = cheapestStation.prices[selectedFuelType] ?: 0.0
                                val formattedPrice = String.format(Locale.getDefault(), "%.3f", price)
                                val fuelLabel = when (selectedFuelType) {
                                    "gasolina 95" -> stringResource(R.string.fuel_gasolina95)
                                    "gasolina 98" -> stringResource(R.string.fuel_gasolina98)
                                    "diesel" -> stringResource(R.string.fuel_diesel)
                                    "glp" -> stringResource(R.string.fuel_glp)
                                    "gnc" -> stringResource(R.string.fuel_gnc)
                                    else -> selectedFuelType
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "$formattedPrice €",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFFF59E0B)
                                    )
                                    Text(
                                        text = fuelLabel,
                                        fontSize = 9.sp,
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = stringResource(R.string.cheapest_station_badge),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF59E0B),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFF59E0B).copy(alpha = 0.1f))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        // Firebase / Custom Messages Slide
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFEF4444).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.urgent_title),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFEF4444),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.firebase_messages_preview_desc),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


