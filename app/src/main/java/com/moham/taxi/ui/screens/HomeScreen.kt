package com.moham.taxi.ui.screens

import androidx.activity.compose.BackHandler
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import androidx.compose.runtime.Immutable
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
import androidx.compose.animation.Crossfade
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
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Info
import android.widget.Toast
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.snapshotFlow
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
import androidx.compose.ui.platform.LocalDensity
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
import com.moham.taxi.ui.components.formatCurrency
import com.moham.taxi.ui.navigation.AppScreens
import com.moham.taxi.ui.theme.*
import com.moham.taxi.ui.theme.tabular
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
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
    
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var selectedNavItem by remember { mutableStateOf(0) }

    val uiConfig by application.homeUiConfigFlow.collectAsStateWithLifecycle()
    val privacyPolicyAccepted = uiConfig.privacyPolicyAccepted
    val isFleetConnected = uiConfig.isFleetConnected
    val fleetBannerIndex by application.fleetBannerIndex.collectAsStateWithLifecycle()
    val isFleetUnlinkedNoticePending = uiConfig.isFleetUnlinkedNoticePending
    val isDriveEnabled = uiConfig.isDriveEnabled
    var isDriveSignedIn by remember { mutableStateOf(false) }
    val isCloudActive = isFleetConnected || (isDriveEnabled && isDriveSignedIn)
    val firstDayOfWeek by application.getFirstDayOfWeek().collectAsStateWithLifecycle(initialValue = Calendar.MONDAY)
    val isUpdateAvailable by application.isUpdateAvailable.collectAsStateWithLifecycle()

    LaunchedEffect(application) {
        application.scheduleAppUpdateCheck()
    }

    LaunchedEffect(isDriveEnabled) {
        isDriveSignedIn = withContext(Dispatchers.IO) {
            application.googleDriveAuthManager.isSignedIn()
        }
    }

    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                selectedNavItem = 0
                scope.launch(Dispatchers.IO) {
                    val signedIn = application.googleDriveAuthManager.isSignedIn()
                    withContext(Dispatchers.Main) {
                        isDriveSignedIn = signedIn
                    }
                    val enabled = application.isOnlineBackupEnabled().first()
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

    val isPreloadActive = remember { preloadData != null && !preloadData.isConsumed && preloadData.isLoadedSuccessfully }
    val initialSummary = remember {
        if (isPreloadActive && preloadData != null) {
            preloadData.isConsumed = true
            HomeFinancialSummary(
                dateIncome = preloadData.dateIncome,
                dateExpenses = preloadData.dateExpenses,
                weekIncome = preloadData.weekIncome,
                weekExpenses = preloadData.weekExpenses,
                monthIncome = preloadData.monthIncome,
                monthExpenses = preloadData.monthExpenses
            )
        } else {
            preloadData?.isConsumed = true
            HomeFinancialSummary()
        }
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
    
    val dailyChallengeEnabled = uiConfig.dailyChallengeEnabled
    val oldVersionEnabled = uiConfig.oldVersionEnabled
    val modernThemeEnabled = uiConfig.modernThemeEnabled
    val bottomButtonsEnabled = uiConfig.bottomButtonsEnabled
    val isCompactModernBottomLayout = modernThemeEnabled && bottomButtonsEnabled && !oldVersionEnabled
    
    // ViewModels
    val taxiRideViewModel: TaxiRideViewModel = viewModel(
        factory = TaxiRideViewModel.TaxiRideViewModelFactory(
            repository = application.taxiRideRepository
        )
    )
    
    val targetAmount by taxiRideViewModel.dailyTarget.collectAsStateWithLifecycle(initialValue = null)
    
    val expenseViewModel: ExpenseViewModel = viewModel(
        factory = ExpenseViewModel.ExpenseViewModelFactory(
            repository = application.expenseRepository
        )
    )
    
    val fuelLabel = remember { application.getString(R.string.expense_type_fuel) }
    val maintenanceLabel = remember { application.getString(R.string.expense_type_maintenance) }
    val otherLabel = remember { application.getString(R.string.expense_type_other) }

    val financialSummary by remember(taxiRideViewModel, expenseViewModel, selectedDate, firstDayOfWeek) {
        val dayRange = DateUtils.getDayRange(selectedDate)
        val weekRange = DateUtils.getWeekRange(selectedDate, firstDayOfWeek)
        val monthRange = DateUtils.getMonthRange(selectedDate)

        val incomeTriple = kotlinx.coroutines.flow.combine(
            taxiRideViewModel.observeIncomeByDateRange(dayRange.first, dayRange.second),
            taxiRideViewModel.observeIncomeByDateRange(weekRange.first, weekRange.second),
            taxiRideViewModel.observeIncomeByDateRange(monthRange.first, monthRange.second)
        ) { dayInc, weekInc, monthInc -> Triple(dayInc, weekInc, monthInc) }

        val expenseTriple = kotlinx.coroutines.flow.combine(
            expenseViewModel.observeExpensesByDateRange(dayRange.first, dayRange.second),
            expenseViewModel.observeExpensesByDateRange(weekRange.first, weekRange.second),
            expenseViewModel.observeExpensesByDateRange(monthRange.first, monthRange.second)
        ) { dayExp, weekExp, monthExp -> Triple(dayExp, weekExp, monthExp) }

        kotlinx.coroutines.flow.combine(incomeTriple, expenseTriple) { inc, exp ->
            HomeFinancialSummary(
                dateIncome = inc.first,
                dateExpenses = exp.first,
                weekIncome = inc.second,
                weekExpenses = exp.second,
                monthIncome = inc.third,
                monthExpenses = exp.third
            )
        }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }.collectAsStateWithLifecycle(initialValue = initialSummary)

    val dateIncome = financialSummary.dateIncome
    val dateExpenses = financialSummary.dateExpenses
    val weekIncome = financialSummary.weekIncome
    val weekExpenses = financialSummary.weekExpenses
    val monthIncome = financialSummary.monthIncome
    val monthExpenses = financialSummary.monthExpenses
    val summaryVersion = financialSummary.hashCode()

    val recentActivity by remember(taxiRideViewModel, expenseViewModel, selectedDate) {
        kotlinx.coroutines.flow.combine(
            taxiRideViewModel.getRidesForDate(selectedDate),
            expenseViewModel.getSelectedDateExpenses(selectedDate)
        ) { dayRides, dayExpenses ->
            val locale = Locale.getDefault()
            val timeFormat = SimpleDateFormat("HH:mm", locale)
            val fullDateFormat = SimpleDateFormat("dd/MM/yyyy", locale)
            val todayCal = Calendar.getInstance()
            val todayYear = todayCal.get(Calendar.YEAR)
            val todayDay = todayCal.get(Calendar.DAY_OF_YEAR)
            val itemCal = Calendar.getInstance()

            val todayLabel = context.getString(R.string.today_label)
            val directPlatformLabel = context.getString(R.string.platform_direct)

            fun formatDisplayDate(d: Date): String {
                itemCal.time = d
                return if (itemCal.get(Calendar.YEAR) == todayYear && itemCal.get(Calendar.DAY_OF_YEAR) == todayDay) {
                    "$todayLabel, ${timeFormat.format(d)}"
                } else {
                    fullDateFormat.format(d)
                }
            }

            val activities = ArrayList<ActivityItem>(dayRides.size + dayExpenses.size)
            
            dayRides.forEach { ride ->
                val hasRoute = ride.origin.isNotBlank() || ride.destination.isNotBlank()
                val title = if (hasRoute) {
                    if (ride.origin.isNotBlank() && ride.destination.isNotBlank()) {
                        "${ride.origin} → ${ride.destination}"
                    } else {
                        ride.origin.ifBlank { ride.destination }
                    }
                } else {
                    val rawPlatform = ride.servicePlatform
                    if (rawPlatform.isNullOrBlank() || rawPlatform.equals("Directo", ignoreCase = true)) {
                        directPlatformLabel
                    } else {
                        rawPlatform
                    }
                }
                activities.add(
                    ActivityItem(
                        id = ride.id,
                        isIncome = true,
                        title = title,
                        description = "",
                        amount = ride.netPrice ?: ride.price,
                        dateMillis = ride.realDate.time,
                        displayDate = formatDisplayDate(ride.realDate)
                    )
                )
            }
            dayExpenses.forEach { expense ->
                val title = when (expense.type) {
                    com.moham.taxi.data.model.ExpenseType.FUEL -> fuelLabel
                    com.moham.taxi.data.model.ExpenseType.MAINTENANCE -> maintenanceLabel
                    com.moham.taxi.data.model.ExpenseType.OTHER -> if (!expense.description.isNullOrBlank()) {
                        expense.description
                    } else {
                        otherLabel
                    }
                }
                val description = when (expense.type) {
                    com.moham.taxi.data.model.ExpenseType.FUEL -> expense.description ?: ""
                    com.moham.taxi.data.model.ExpenseType.MAINTENANCE -> expense.description ?: ""
                    com.moham.taxi.data.model.ExpenseType.OTHER -> if (!expense.description.isNullOrBlank()) {
                        otherLabel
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
                        dateMillis = expense.realDate.time,
                        displayDate = formatDisplayDate(expense.realDate)
                    )
                )
            }
            activities.sortedWith(compareByDescending<ActivityItem> { it.dateMillis }.thenByDescending { it.id }).take(5)
        }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    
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
    
    // Limpiar flag legacy de refresh_data si alguna pantalla lo establece (Room Flows ya actualizan reactivamente)
    LaunchedEffect(Unit) {
        val navBackStackEntry = navController.currentBackStackEntry ?: return@LaunchedEffect
        navBackStackEntry.savedStateHandle.getStateFlow("refresh_data", false).collect { shouldRefresh ->
            if (shouldRefresh) {
                navBackStackEntry.savedStateHandle.set("refresh_data", false)
            }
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
                        currentYearContentColor = MaterialTheme.colorScheme.primary,
                        selectedYearContainerColor = LocalTaxiColors.current.brandButton,
                        selectedYearContentColor = Color.White,
                        selectedDayContainerColor = LocalTaxiColors.current.brandButton,
                        selectedDayContentColor = Color.White,
                        todayContentColor = MaterialTheme.colorScheme.primary,
                        todayDateBorderColor = MaterialTheme.colorScheme.primary,
                        dayContentColor = CalendarText, // Texto blanco
                        dividerColor = CalendarText.copy(alpha = 0.2f) // Texto blanco con transparencia
                    )
                )
            }
        }
    }

    val seasonalPrefs = remember(context) {
        context.getSharedPreferences("seasonal_messages", android.content.Context.MODE_PRIVATE)
    }
    var showNewYear2027Dialog by remember {
        val now = System.currentTimeMillis()
        val start = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 31, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = Calendar.getInstance().apply {
            set(2027, Calendar.JANUARY, 10, 23, 59, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
        val alreadySeen = seasonalPrefs.getBoolean("seen_new_year_2027", false)
        mutableStateOf(!alreadySeen && now in start..end)
    }

    if (showNewYear2027Dialog) {
        val dismissNewYear2027 = {
            seasonalPrefs.edit().putBoolean("seen_new_year_2027", true).apply()
            showNewYear2027Dialog = false
        }
        AlertDialog(
            onDismissRequest = dismissNewYear2027,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Celebration,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.new_year_2027_title),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.new_year_2027_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = dismissNewYear2027,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LocalTaxiColors.current.brandButton,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.new_year_2027_button),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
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
        val scrollState = rememberScrollState()
        val density = LocalDensity.current
        var isBottomDockCompact by remember { mutableStateOf(false) }

        LaunchedEffect(scrollState, bottomButtonsEnabled) {
            if (!bottomButtonsEnabled) {
                isBottomDockCompact = false
                return@LaunchedEffect
            }
            val collapseThresholdPx = with(density) { 56.dp.toPx() }
            val expandThresholdPx = with(density) { 8.dp.toPx() }
            snapshotFlow { scrollState.value }.collect { scrollY ->
                if (!isBottomDockCompact && scrollY > collapseThresholdPx) {
                    isBottomDockCompact = true
                } else if (isBottomDockCompact && scrollY <= expandThresholdPx) {
                    isBottomDockCompact = false
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(if (isCompactModernBottomLayout) 8.dp else 16.dp)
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
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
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
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    if (!isToday && !oldVersionEnabled) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { showDateWarningNotification = !showDateWarningNotification },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = stringResource(R.string.date_different_warning),
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    // Cloud Sync Status Icon: solo se muestra si la sincronización en la nube (Flota o Google Drive) está activa
                    if (isCloudActive) {
                        val hasNetwork by application.isNetworkAvailableFlow.collectAsStateWithLifecycle()
                        val pendingSyncCount by application.getPendingSyncCount().collectAsStateWithLifecycle(initialValue = 0)
                        val isFullySynced = hasNetwork && pendingSyncCount == 0
                        val badgeBg = if (isFullySynced) Color(0xFF10B981) else Color(0xFFF59E0B)
                        val badgeIcon = if (isFullySynced) Icons.Filled.Check else Icons.Filled.Warning

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val currentNetwork = hasNetwork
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
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    Icon(
                                        imageVector = Icons.Filled.Cloud,
                                        contentDescription = "Cloud Status",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 3.dp, y = 3.dp)
                                            .size(10.dp)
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
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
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
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.settings_title),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Banner de aviso de fecha diferente debajo de la fecha (estilo tarjeta oscura)
            AnimatedVisibility(
                visible = showDateWarningNotification,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1A1E26))
                        .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                        .clickable { showDateWarningNotification = false }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B).copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.date_different_warning),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE5E7EB),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = null,
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Banner discreto de nueva actualización disponible (clicable a Play Store y cerrable en la sesión)
            AnimatedVisibility(
                visible = isUpdateAvailable,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1A1E26))
                        .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                        .clickable {
                            val marketIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("market://details?id=${context.packageName}")
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            try {
                                context.startActivity(marketIntent)
                            } catch (_: ActivityNotFoundException) {
                                try {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                } catch (_: Exception) {
                                    // No browser available
                                }
                            } catch (_: Exception) {
                                // Ignore unexpected intent errors
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B).copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.splash_update_available),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE5E7EB),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable { application.dismissUpdateNotice() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = Color(0xFF9CA3AF),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Quick Actions (en posición original cuando "Botones abajo (Beta)" está desactivado)
            if (!bottomButtonsEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Ingreso Button
                    QuickActionButton(
                        text = stringResource(R.string.quick_action_add_income),
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        backgroundColor = LocalTaxiColors.current.brandButton,
                        onClick = { navigateWithDate(AppScreens.TaxiRideForm) },
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Gasto Button
                    QuickActionButton(
                        text = stringResource(R.string.quick_action_add_expense),
                        icon = Icons.AutoMirrored.Filled.TrendingDown,
                        backgroundColor = AccentRed, // Using defined red for destructive
                        onClick = { navigateWithDate(AppScreens.ExpenseForm) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (oldVersionEnabled) {
                DateSelectorCard(
                    selectedDate = selectedDate,
                    dayOfWeek = dayOfWeek,
                    formattedDate = formattedDate,
                    isToday = isToday,
                    onDateSelected = {
                        application.updateSelectedDate(it)
                    },
                    onChangeDateClick = { showDatePicker = true },
                    taxiRideViewModel = taxiRideViewModel,
                    application = application,
                    normalizeDate = ::normalizeDate,
                    refreshKey = summaryVersion,
                    modernThemeEnabled = modernThemeEnabled,
                    firstDayOfWeek = firstDayOfWeek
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
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CenterFocusStrong, // Make sure Target is imported or use similar
                                        contentDescription = stringResource(R.string.daily_challenge),
                                        tint = MaterialTheme.colorScheme.primary,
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
                                    containerColor = LocalTaxiColors.current.brandButton,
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
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$progressPercent%",
                                style = MaterialTheme.typography.bodyMedium.tabular,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
    
                        Spacer(modifier = Modifier.height(6.dp))
    
                        LinearProgressIndicator(
                            progress = progressValue,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(5.dp)),
                            color = MaterialTheme.colorScheme.primary,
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
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.bodySmall.tabular,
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
                    showIcon = oldVersionEnabled,
                    compactHeroLayout = isCompactModernBottomLayout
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
                showIcon = oldVersionEnabled,
                compactSpacing = isCompactModernBottomLayout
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
                showIcon = oldVersionEnabled,
                compactSpacing = isCompactModernBottomLayout
            )
            
            if (isCompactModernBottomLayout) {
                val secondaryBannerTopSpacer = when (recentActivity.size) {
                    0 -> 140.dp
                    1 -> 80.dp
                    else -> 16.dp
                }
                Spacer(modifier = Modifier.height(secondaryBannerTopSpacer))
            }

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
            
            Spacer(modifier = Modifier.height(if (bottomButtonsEnabled) 156.dp else 24.dp))
        }

        if (bottomButtonsEnabled) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = paddingValues.calculateBottomPadding())
            ) {
                // Degradado sutil para que las cards entren suavemente detrás de los botones
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, DarkBackground)
                            )
                        )
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    thickness = 1.dp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                        .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CollapsibleQuickActionButton(
                        text = stringResource(R.string.quick_action_add_income),
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        backgroundColor = LocalTaxiColors.current.brandButton,
                        isCompact = isBottomDockCompact,
                        onClick = { navigateWithDate(AppScreens.TaxiRideForm) },
                        modifier = Modifier.weight(1f)
                    )
                    CollapsibleQuickActionButton(
                        text = stringResource(R.string.quick_action_add_expense),
                        icon = Icons.AutoMirrored.Filled.TrendingDown,
                        backgroundColor = AccentRed,
                        isCompact = isBottomDockCompact,
                        onClick = { navigateWithDate(AppScreens.ExpenseForm) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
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
                        refreshKey = summaryVersion,
                        modernThemeEnabled = modernThemeEnabled,
                        firstDayOfWeek = firstDayOfWeek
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
                        tint = MaterialTheme.colorScheme.primary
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
                        containerColor = LocalTaxiColors.current.brandButton,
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
                        color = MaterialTheme.colorScheme.primary,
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
                        tint = MaterialTheme.colorScheme.primary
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
                        containerColor = LocalTaxiColors.current.brandButton,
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
    showIcon: Boolean = true,
    compactSpacing: Boolean = false
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = if (compactSpacing) {
                Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
            } else {
                Modifier.padding(16.dp)
            }
        ) {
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.32f)
                )
                Text(
                    text = stringResource(R.string.expenses),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            style = MaterialTheme.typography.bodyMedium.tabular,
                            textAlign = TextAlign.End
                        )
                        AutoSizeText(
                            text = item.expenses,
                            modifier = Modifier.weight(0.32f),
                            maxFontSize = 14.sp,
                            minFontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium.tabular,
                            textAlign = TextAlign.End
                        )
                    }
                    if (index < items.size - 1) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 1.dp)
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
        modifier = modifier.heightIn(min = 104.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(0.dp) // Reset padding
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Spacer(modifier = Modifier.weight(1f, fill = true))
            Text(
                text = text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 19.sp,
                color = Color.White,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CollapsibleQuickActionButton(
    text: String,
    icon: ImageVector,
    backgroundColor: Color,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val animatedHeight by animateDpAsState(
        targetValue = if (isCompact) 56.dp else 104.dp,
        animationSpec = tween(durationMillis = 220),
        label = "quick_action_height"
    )
    val animatedCorner by animateDpAsState(
        targetValue = if (isCompact) 16.dp else 20.dp,
        animationSpec = tween(durationMillis = 220),
        label = "quick_action_corner"
    )

    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier.height(animatedHeight),
        shape = RoundedCornerShape(animatedCorner),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Crossfade(
            targetState = isCompact,
            animationSpec = tween(durationMillis = 180),
            label = "quick_action_layout"
        ) { compact ->
            if (compact) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    AutoSizeText(
                        text = text,
                        modifier = Modifier.weight(1f),
                        maxFontSize = 15.sp,
                        minFontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Spacer(modifier = Modifier.weight(1f, fill = true))
                    AutoSizeText(
                        text = text,
                        modifier = Modifier.fillMaxWidth(),
                        maxFontSize = 16.sp,
                        minFontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 2,
                        softWrap = true
                    )
                }
            }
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
            .background(if (isSelected) LocalTaxiColors.current.brandButton else Color.White.copy(alpha = 0.05f))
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
    
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            thickness = 1.dp
        )
        NavigationBar(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surface,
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
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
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
    refreshKey: Int = 0,
    modernThemeEnabled: Boolean = true,
    firstDayOfWeek: Int = Calendar.MONDAY
) {
    val scope = rememberCoroutineScope()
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

                val weekDays = remember(selectedWeekStartCalendar, selectedDate) {
                    val selectedCal = Calendar.getInstance().apply { time = selectedDate }
                    val selectedDayOfMonth = selectedCal.get(Calendar.DAY_OF_MONTH)
                    val selectedMonth = selectedCal.get(Calendar.MONTH)
                    val cal = Calendar.getInstance()
                    List(7) { dayOffset ->
                        cal.time = selectedWeekStartCalendar.time
                        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
                        val dayDate = cal.time
                        val isSelected = cal.get(Calendar.DAY_OF_MONTH) == selectedDayOfMonth &&
                            cal.get(Calendar.MONTH) == selectedMonth
                        Triple(
                            normalizeDate(dayDate),
                            dayFormat.format(dayDate) to dayKeyFormat.format(dayDate),
                            isSelected
                        )
                    }
                }

                weekDays.forEach { (normalizedDayDate, formattedPair, isSelected) ->
                    val (day, dayKey) = formattedPair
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
                            onDateSelected(normalizedDayDate)
                            application.updateSelectedDate(normalizedDayDate)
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
    showIcon: Boolean = true,
    compactHeroLayout: Boolean = false
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth(),
        border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = if (compactHeroLayout) {
                Modifier.padding(start = 4.dp, end = 4.dp, top = 0.dp, bottom = 6.dp)
            } else {
                Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
            }
        ) {
            // Micro-etiqueta discreta para aclarar que el importe principal son los ingresos
            Text(
                text = stringResource(R.string.income),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.3.sp,
                modifier = if (compactHeroLayout) Modifier else Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Main Income Display (Large)
            AutoSizeText(
                text = income,
                maxFontSize = 36.sp,
                minFontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge.tabular,
                modifier = if (compactHeroLayout) Modifier else Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(if (compactHeroLayout) 8.dp else 12.dp))

            // Secondary Expense Display (Smaller)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = if (compactHeroLayout) 9.dp else 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.expenses),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                
                AutoSizeText(
                    text = expenses,
                    maxFontSize = 16.sp,
                    minFontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium.tabular
                )
            }
        }
    }
}

@Immutable
data class HomeFinancialSummary(
    val dateIncome: Double = 0.0,
    val dateExpenses: Double = 0.0,
    val weekIncome: Double = 0.0,
    val weekExpenses: Double = 0.0,
    val monthIncome: Double = 0.0,
    val monthExpenses: Double = 0.0
)

@Immutable
data class ActivityItem(
    val id: Long,
    val isIncome: Boolean,
    val title: String,
    val description: String,
    val amount: Double,
    val dateMillis: Long,
    val displayDate: String
)

@Composable
fun RecentActivityCard(
    activities: List<ActivityItem>,
    onActivityClick: (ActivityItem) -> Unit,
    modifier: Modifier = Modifier,
    modernThemeEnabled: Boolean = false,
    showIcon: Boolean = true,
    compactSpacing: Boolean = false
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (modernThemeEnabled) Color.Transparent else DarkCard),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth(),
        border = if (modernThemeEnabled) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = if (compactSpacing) {
                Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
            } else {
                Modifier.padding(18.dp)
            }
        ) {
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
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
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
                if (compactSpacing) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.025f))
                            .padding(vertical = 28.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.06f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.no_data_available),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_data_available),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    activities.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(12.dp)
                                )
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
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.description,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.displayDate,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            // Amount
                            val amountTextColor = if (item.isIncome) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            val prefix = if (item.isIncome) "+" else "-"
                            Text(
                                text = "$prefix${formatCurrency(item.amount)}",
                                style = MaterialTheme.typography.bodyLarge.tabular,
                                fontWeight = FontWeight.Bold,
                                color = amountTextColor,
                                maxLines = 1,
                                softWrap = false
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
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onDonateClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LocalTaxiColors.current.brandButton,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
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
    val appIconBitmap by androidx.compose.runtime.produceState<androidx.compose.ui.graphics.ImageBitmap?>(
        initialValue = null,
        key1 = context
    ) {
        value = withContext(Dispatchers.Default) {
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
            val iconBmp = appIconBitmap
            if (iconBmp != null) {
                Image(
                    bitmap = iconBmp,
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
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Group,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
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
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
