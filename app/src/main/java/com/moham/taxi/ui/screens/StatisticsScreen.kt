package com.moham.taxi.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.moham.taxi.GestionTaxiApplication
import com.moham.taxi.R
import androidx.compose.ui.text.font.FontFamily
import com.moham.taxi.ui.components.AutoSizeText
import com.moham.taxi.ui.components.formatCurrency
import com.moham.taxi.ui.theme.*
import com.moham.taxi.ui.viewmodel.ExpenseViewModel
import com.moham.taxi.ui.viewmodel.TaxiRideViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import com.moham.taxi.ui.navigation.AppScreens
import com.moham.taxi.ui.screens.BottomNavBar
import androidx.compose.ui.draw.clip

private data class PeriodRawStats(
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val fuelExpenses: Double = 0.0,
    val paymentMethodBreakdown: Map<String, Double> = emptyMap(),
    val appPlatformBreakdown: Map<String, Double> = emptyMap(),
    val totalPlatformBreakdown: Map<String, Double> = emptyMap(),
    val netPlatformBreakdown: Map<String, Double> = emptyMap(),
    val meterIncome: Double = 0.0,
    val fixedIncome: Double = 0.0,
    val meterCancelled: Double = 0.0,
    val tips: Double = 0.0,
    val tipsByMethod: Map<String, Double> = emptyMap(),
    val trendIncome: List<Pair<Date, Double>> = emptyList(),
    val trendExpenses: List<Pair<Date, Double>> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(navController: NavHostController) {
    // Configurar el manejo del botón Atrás para volver a Home
    BackHandler {
        navController.navigate(AppScreens.Home.route) {
            popUpTo(AppScreens.Home.route) {
                inclusive = false
            }
            launchSingleTop = true
            // Las animaciones se manejan en AppNavigation.kt
        }
    }
    
    // Obtener el contexto y la aplicación
    val context = LocalContext.current
    val application = context.applicationContext as GestionTaxiApplication
    
    // Scope para operaciones de coroutine
    val scope = rememberCoroutineScope()
    
    // ViewModels
    val taxiRideViewModel: TaxiRideViewModel = viewModel(
        factory = TaxiRideViewModel.TaxiRideViewModelFactory(
            repository = application.taxiRideRepository
        )
    )
    
    val expenseViewModel: ExpenseViewModel = viewModel(
        factory = ExpenseViewModel.ExpenseViewModelFactory(
            repository = application.expenseRepository
        )
    )
    
    // Estado unificado e inmutable por pestaña (carga bajo demanda solo para el periodo visible)
    val selectedDate by application.selectedDateState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showDatePicker by remember { mutableStateOf(false) }

    var loadedDateMillis by remember { mutableStateOf(selectedDate.time) }
    var periodStatsByTab by remember { mutableStateOf<Map<Int, PeriodRawStats>>(emptyMap()) }

    LaunchedEffect(selectedDate, selectedTab) {
        val currentDateMillis = selectedDate.time
        val currentCache = if (loadedDateMillis != currentDateMillis) {
            loadedDateMillis = currentDateMillis
            periodStatsByTab = emptyMap()
            emptyMap()
        } else {
            periodStatsByTab
        }

        if (currentCache.containsKey(selectedTab)) return@LaunchedEffect

        val tabToLoad = selectedTab
        val loaded = withContext(Dispatchers.IO) {
            when (tabToLoad) {
                0 -> {
                    val income = taxiRideViewModel.getIncomeForDate(selectedDate)
                    val expenses = expenseViewModel.getExpensesTotalForDate(selectedDate)
                    val fuel = expenseViewModel.getFuelExpensesForDate(selectedDate)
                    val paymentBreakdown = taxiRideViewModel.getIncomeByPaymentMethodForDate(selectedDate)
                    val appPlatform = taxiRideViewModel.getAppIncomeByPlatformForDate(selectedDate)
                    val totalPlatform = taxiRideViewModel.getIncomeByPlatformForDate(selectedDate)
                    val netPlatform = taxiRideViewModel.getNetIncomeByPlatformForDate(selectedDate)
                    val tips = taxiRideViewModel.getTipsForDate(selectedDate)
                    val tipsByMethod = taxiRideViewModel.getTipsByMethodForDate(selectedDate)
                    val totals = taxiRideViewModel.getServiceTypeTotalsForDate(selectedDate)

                    val incData = ArrayList<Pair<Date, Double>>(7)
                    val expData = ArrayList<Pair<Date, Double>>(7)
                    val cal = Calendar.getInstance().apply { time = selectedDate; add(Calendar.DAY_OF_MONTH, -6) }
                    repeat(7) {
                        val d = cal.time
                        incData.add(d to taxiRideViewModel.getIncomeForDate(d))
                        expData.add(d to expenseViewModel.getExpensesTotalForDate(d))
                        cal.add(Calendar.DAY_OF_MONTH, 1)
                    }

                    PeriodRawStats(
                        income = income,
                        expenses = expenses,
                        fuelExpenses = fuel,
                        paymentMethodBreakdown = paymentBreakdown,
                        appPlatformBreakdown = appPlatform,
                        totalPlatformBreakdown = totalPlatform,
                        netPlatformBreakdown = netPlatform,
                        meterIncome = totals.meterTotal,
                        fixedIncome = totals.fixedTotal,
                        meterCancelled = totals.meterCancelledTotal,
                        tips = tips,
                        tipsByMethod = tipsByMethod,
                        trendIncome = incData,
                        trendExpenses = expData
                    )
                }
                1 -> {
                    val income = taxiRideViewModel.getWeekIncomeForDate(selectedDate)
                    val expenses = expenseViewModel.getWeekExpensesForDate(selectedDate)
                    val fuel = expenseViewModel.getWeekFuelExpensesForDate(selectedDate)
                    val paymentBreakdown = taxiRideViewModel.getWeekIncomeByPaymentMethodForDate(selectedDate)
                    val appPlatform = taxiRideViewModel.getWeekAppIncomeByPlatformForDate(selectedDate)
                    val totalPlatform = taxiRideViewModel.getWeekIncomeByPlatformForDate(selectedDate)
                    val netPlatform = taxiRideViewModel.getWeekNetIncomeByPlatformForDate(selectedDate)
                    val tips = taxiRideViewModel.getWeekTipsForDate(selectedDate)
                    val tipsByMethod = taxiRideViewModel.getWeekTipsByMethodForDate(selectedDate)
                    val totals = taxiRideViewModel.getWeekServiceTypeTotalsForDate(selectedDate)

                    val incData = ArrayList<Pair<Date, Double>>(7)
                    val expData = ArrayList<Pair<Date, Double>>(7)
                    val cal = Calendar.getInstance().apply { time = selectedDate; add(Calendar.WEEK_OF_YEAR, -6) }
                    repeat(7) {
                        val d = cal.time
                        incData.add(d to taxiRideViewModel.getWeekIncomeForDate(d))
                        expData.add(d to expenseViewModel.getWeekExpensesForDate(d))
                        cal.add(Calendar.WEEK_OF_YEAR, 1)
                    }

                    PeriodRawStats(
                        income = income,
                        expenses = expenses,
                        fuelExpenses = fuel,
                        paymentMethodBreakdown = paymentBreakdown,
                        appPlatformBreakdown = appPlatform,
                        totalPlatformBreakdown = totalPlatform,
                        netPlatformBreakdown = netPlatform,
                        meterIncome = totals.meterTotal,
                        fixedIncome = totals.fixedTotal,
                        meterCancelled = totals.meterCancelledTotal,
                        tips = tips,
                        tipsByMethod = tipsByMethod,
                        trendIncome = incData,
                        trendExpenses = expData
                    )
                }
                2 -> {
                    val income = taxiRideViewModel.getMonthIncomeForDate(selectedDate)
                    val expenses = expenseViewModel.getMonthExpensesForDate(selectedDate)
                    val fuel = expenseViewModel.getMonthFuelExpensesForDate(selectedDate)
                    val paymentBreakdown = taxiRideViewModel.getMonthIncomeByPaymentMethodForDate(selectedDate)
                    val appPlatform = taxiRideViewModel.getMonthAppIncomeByPlatformForDate(selectedDate)
                    val totalPlatform = taxiRideViewModel.getMonthIncomeByPlatformForDate(selectedDate)
                    val netPlatform = taxiRideViewModel.getMonthNetIncomeByPlatformForDate(selectedDate)
                    val tips = taxiRideViewModel.getMonthTipsForDate(selectedDate)
                    val tipsByMethod = taxiRideViewModel.getMonthTipsByMethodForDate(selectedDate)
                    val totals = taxiRideViewModel.getMonthServiceTypeTotalsForDate(selectedDate)

                    val incData = ArrayList<Pair<Date, Double>>(7)
                    val expData = ArrayList<Pair<Date, Double>>(7)
                    val cal = Calendar.getInstance().apply { time = selectedDate; add(Calendar.MONTH, -6) }
                    repeat(7) {
                        val d = cal.time
                        incData.add(d to taxiRideViewModel.getMonthIncomeForDate(d))
                        expData.add(d to expenseViewModel.getMonthExpensesForDate(d))
                        cal.add(Calendar.MONTH, 1)
                    }

                    PeriodRawStats(
                        income = income,
                        expenses = expenses,
                        fuelExpenses = fuel,
                        paymentMethodBreakdown = paymentBreakdown,
                        appPlatformBreakdown = appPlatform,
                        totalPlatformBreakdown = totalPlatform,
                        netPlatformBreakdown = netPlatform,
                        meterIncome = totals.meterTotal,
                        fixedIncome = totals.fixedTotal,
                        meterCancelled = totals.meterCancelledTotal,
                        tips = tips,
                        tipsByMethod = tipsByMethod,
                        trendIncome = incData,
                        trendExpenses = expData
                    )
                }
                else -> {
                    val income = taxiRideViewModel.getYearIncomeForDate(selectedDate)
                    val expenses = expenseViewModel.getYearExpensesForDate(selectedDate)
                    val fuel = expenseViewModel.getYearFuelExpensesForDate(selectedDate)
                    val paymentBreakdown = taxiRideViewModel.getYearIncomeByPaymentMethodForDate(selectedDate)
                    val appPlatform = taxiRideViewModel.getYearAppIncomeByPlatformForDate(selectedDate)
                    val totalPlatform = taxiRideViewModel.getYearIncomeByPlatformForDate(selectedDate)
                    val netPlatform = taxiRideViewModel.getYearNetIncomeByPlatformForDate(selectedDate)
                    val tips = taxiRideViewModel.getYearTipsForDate(selectedDate)
                    val tipsByMethod = taxiRideViewModel.getYearTipsByMethodForDate(selectedDate)
                    val totals = taxiRideViewModel.getYearServiceTypeTotalsForDate(selectedDate)

                    val incData = ArrayList<Pair<Date, Double>>(7)
                    val expData = ArrayList<Pair<Date, Double>>(7)
                    val cal = Calendar.getInstance().apply { time = selectedDate; add(Calendar.YEAR, -6) }
                    repeat(7) {
                        val d = cal.time
                        incData.add(d to taxiRideViewModel.getYearIncomeForDate(d))
                        expData.add(d to expenseViewModel.getYearExpensesForDate(d))
                        cal.add(Calendar.YEAR, 1)
                    }

                    PeriodRawStats(
                        income = income,
                        expenses = expenses,
                        fuelExpenses = fuel,
                        paymentMethodBreakdown = paymentBreakdown,
                        appPlatformBreakdown = appPlatform,
                        totalPlatformBreakdown = totalPlatform,
                        netPlatformBreakdown = netPlatform,
                        meterIncome = totals.meterTotal,
                        fixedIncome = totals.fixedTotal,
                        meterCancelled = totals.meterCancelledTotal,
                        tips = tips,
                        tipsByMethod = tipsByMethod,
                        trendIncome = incData,
                        trendExpenses = expData
                    )
                }
            }
        }
        if (loadedDateMillis == currentDateMillis) {
            periodStatsByTab = periodStatsByTab + (tabToLoad to loaded)
        }
    }
    
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val formattedDate = remember(selectedDate) { dateFormat.format(selectedDate) }
    val dayFormat = remember { SimpleDateFormat("dd", Locale.getDefault()) }
    val weekFormat = remember { SimpleDateFormat("dd/MM", Locale.getDefault()) }
    val monthFormat = remember { SimpleDateFormat("MMM", Locale.getDefault()) }
    val yearFormat = remember { SimpleDateFormat("yyyy", Locale.getDefault()) }

    val firstDayOfWeekFlow = remember(application) { application.getFirstDayOfWeek() }
    val firstDayOfWeek by firstDayOfWeekFlow.collectAsStateWithLifecycle(initialValue = Calendar.MONDAY)

    val weekRangeText = remember(selectedDate, firstDayOfWeek) {
        val (startOfWeek, endOfWeek) = com.moham.taxi.utils.DateUtils.getWeekRange(selectedDate, firstDayOfWeek)
        "${dateFormat.format(startOfWeek)} - ${dateFormat.format(endOfWeek)}"
    }

    val monthRangeText = remember(selectedDate) {
        val calMonth = Calendar.getInstance().apply { time = selectedDate }
        calMonth.set(Calendar.DAY_OF_MONTH, 1)
        val startOfMonth = calMonth.time
        calMonth.set(Calendar.DAY_OF_MONTH, calMonth.getActualMaximum(Calendar.DAY_OF_MONTH))
        val endOfMonth = calMonth.time
        "${dateFormat.format(startOfMonth)} - ${dateFormat.format(endOfMonth)}"
    }

    val yearRangeText = remember(selectedDate) {
        val (startOfYear, endOfYear) = com.moham.taxi.utils.DateUtils.getYearRange(selectedDate)
        "${dateFormat.format(startOfYear)} - ${dateFormat.format(endOfYear)}"
    }

    val activeStats = periodStatsByTab[selectedTab] ?: PeriodRawStats()
    val activeTrendFormat = when (selectedTab) {
        0 -> dayFormat
        1 -> weekFormat
        2 -> monthFormat
        else -> yearFormat
    }
    val activeTrend = remember(activeStats.trendIncome, activeStats.trendExpenses, activeTrendFormat) {
        buildTrendPoints(activeStats.trendIncome, activeStats.trendExpenses, activeTrendFormat)
    }
    val activePaymentMethods = buildPaymentMethods(
        activeStats.paymentMethodBreakdown,
        activeStats.appPlatformBreakdown
    )
    val activePlatforms = remember(activeStats.totalPlatformBreakdown, activeStats.netPlatformBreakdown) {
        buildPlatformItems(activeStats.totalPlatformBreakdown, activeStats.netPlatformBreakdown)
    }
    val activeGross = remember(activeStats.totalPlatformBreakdown) {
        activeStats.totalPlatformBreakdown.values.sum()
    }
    val activeCommission = (activeGross - activeStats.income).coerceAtLeast(0.0)

    val periodTitle = when (selectedTab) {
        0 -> stringResource(R.string.chart_title_day)
        1 -> stringResource(R.string.chart_title_week)
        2 -> stringResource(R.string.chart_title_month)
        else -> stringResource(R.string.chart_title_year)
    }
    val periodRange = when (selectedTab) {
        0 -> formattedDate
        1 -> weekRangeText
        2 -> monthRangeText
        else -> yearRangeText
    }
    val trendTitle = when (selectedTab) {
        0 -> stringResource(R.string.trend_daily)
        1 -> stringResource(R.string.trend_weekly)
        2 -> stringResource(R.string.trend_monthly)
        else -> stringResource(R.string.trend_yearly)
    }

    val periodData = StatsPeriodData(
        period = periodTitle,
        range = periodRange,
        gross = activeGross,
        commissions = activeCommission,
        net = activeStats.income,
        expenses = activeStats.expenses,
        fuel = activeStats.fuelExpenses,
        otherExpenses = activeStats.expenses - activeStats.fuelExpenses,
        paymentMethods = activePaymentMethods,
        platforms = activePlatforms,
        meterTotal = activeStats.meterIncome,
        meterCancelledTotal = activeStats.meterCancelled,
        fixedTotal = activeStats.fixedIncome,
        tipsTotal = activeStats.tips,
        tipsByMethod = activeStats.tipsByMethod,
        trend = activeTrend,
        trendTitle = trendTitle
    )

    val isToday = remember(selectedDate) {
        val today = Calendar.getInstance()
        val selectedCal = Calendar.getInstance().apply { time = selectedDate }
        today.get(Calendar.YEAR) == selectedCal.get(Calendar.YEAR) &&
        today.get(Calendar.DAY_OF_MONTH) == selectedCal.get(Calendar.DAY_OF_MONTH) &&
        today.get(Calendar.MONTH) == selectedCal.get(Calendar.MONTH)
    }
    
    val dayOfWeekFormat = remember { SimpleDateFormat("EEEE", Locale.getDefault()) }
    val dayOfWeek = remember(selectedDate) { 
        dayOfWeekFormat.format(selectedDate).replaceFirstChar { 
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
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

    if (showDatePicker) {
        key(selectedDate.time) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = com.moham.taxi.utils.DateUtils.dateToUtcStartOfDayMillis(selectedDate),
                initialDisplayedMonthMillis = com.moham.taxi.utils.DateUtils.dateToUtcStartOfDayMillis(selectedDate)
            )
            
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val newDate = com.moham.taxi.utils.DateUtils.utcStartOfDayMillisToLocalDate(millis)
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
                        containerColor = CalendarBackground,
                        titleContentColor = CalendarText,
                        headlineContentColor = CalendarText,
                        weekdayContentColor = CalendarText,
                        subheadContentColor = CalendarText,
                        yearContentColor = CalendarText,
                        currentYearContentColor = MaterialTheme.colorScheme.primary,
                        selectedYearContainerColor = LocalTaxiColors.current.brandButton,
                        selectedYearContentColor = Color.White,
                        selectedDayContainerColor = LocalTaxiColors.current.brandButton,
                        selectedDayContentColor = Color.White,
                        todayContentColor = MaterialTheme.colorScheme.primary,
                        todayDateBorderColor = MaterialTheme.colorScheme.primary,
                        dayContentColor = CalendarText,
                        dividerColor = CalendarText.copy(alpha = 0.2f)
                    )
                )
            }
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                selectedItem = 2,
                onItemSelected = { index ->
                    when (index) {
                        0 -> navController.navigate(AppScreens.Home.route) {
                            popUpTo(AppScreens.Home.route) { inclusive = false }
                            launchSingleTop = true
                        }
                        1 -> navController.navigate(AppScreens.TaxiRideList.createRouteWithDate(selectedDate.time))
                        2 -> {}
                        3 -> navController.navigate(AppScreens.Other.route)
                    }
                }
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(DarkBackground)
                .padding(paddingValues)
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DateSelector(
                dateText = headerDateText,
                onClick = { showDatePicker = true }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFF2C2F33),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(4.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        stringResource(R.string.tab_day),
                        stringResource(R.string.tab_week),
                        stringResource(R.string.tab_month),
                        stringResource(R.string.tab_year)
                    ).forEachIndexed { index, title ->
                        val selected = selectedTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) Color(0xFF3B9C5C) else Color.Transparent)
                                .clickable { selectedTab = index }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (selected) Color(0xFFF5F5F5) else Color(0xFF9AA0A6),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            StatsHeroCard(
                net = periodData.net,
                gross = periodData.gross,
                commissions = periodData.commissions,
                expenses = periodData.expenses,
                period = periodData.period,
                dates = periodData.range
            )
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            StatsPaymentMethods(methods = periodData.paymentMethods)
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            StatsPlatformBreakdown(
                platforms = periodData.platforms,
                meterTotal = periodData.meterTotal,
                fixedTotal = periodData.fixedTotal,
                meterCancelledTotal = periodData.meterCancelledTotal
            )
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            StatsExpenseDetails(
                fuel = periodData.fuel,
                otherExpenses = periodData.otherExpenses
            )
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            StatsTrendChart(points = periodData.trend, title = periodData.trendTitle)
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            StatsTipsDetails(total = periodData.tipsTotal, byMethod = periodData.tipsByMethod)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun NewStatisticsCard(
    title: String,
    subtitle: String,
    income: Double,
    expenses: Double,
    net: Double,
    fuelExpenses: Double,
    otherExpenses: Double,
    paymentMethods: Map<String, Double> = emptyMap(),
    appPlatformBreakdown: Map<String, Double> = emptyMap(),
    totalPlatformBreakdown: Map<String, Double> = emptyMap(),
    serviceTypeMeterTotal: Double = 0.0,
    serviceTypeMeterCancelled: Double = 0.0,
    serviceTypeFixedTotal: Double = 0.0,
    chartData: List<Pair<Date, Double>>? = null,
    chartExpensesData: List<Pair<Date, Double>>? = null,
    chartLabels: List<String> = emptyList(),
    chartTitle: String? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NewStatsCardBackground),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        border = BorderStroke(1.dp, NewStatsBorder)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                color = NewStatsTextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NewStatsTextSecondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
            )

            // Main Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Income
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.income),
                        style = MaterialTheme.typography.bodySmall,
                        color = NewStatsTextSecondary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    AutoSizeText(
                        text = formatCurrency(income),
                        modifier = Modifier.fillMaxWidth(),
                        maxFontSize = 16.sp,
                        minFontSize = 10.sp,
                        style = MaterialTheme.typography.titleMedium,
                        color = NewStatsIncome,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                // Divider
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(NewStatsBorder))

                // Expenses
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.expenses),
                        style = MaterialTheme.typography.bodySmall,
                        color = NewStatsTextSecondary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    AutoSizeText(
                        text = formatCurrency(expenses),
                        modifier = Modifier.fillMaxWidth(),
                        maxFontSize = 16.sp,
                        minFontSize = 10.sp,
                        style = MaterialTheme.typography.titleMedium,
                        color = NewStatsExpense,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                // Divider
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(NewStatsBorder))

                // Net
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.net),
                        style = MaterialTheme.typography.bodySmall,
                        color = NewStatsTextSecondary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    AutoSizeText(
                        text = formatCurrency(net),
                        modifier = Modifier.fillMaxWidth(),
                        maxFontSize = 16.sp,
                        minFontSize = 10.sp,
                        style = MaterialTheme.typography.titleMedium,
                        color = NewStatsIncome,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            // Expense Breakdown
            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = NewStatsBorder)
            Spacer(modifier = Modifier.height(16.dp))

            // Fuel
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(36.dp).background(NewStatsFuelBg, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.LocalGasStation, contentDescription = null, tint = NewStatsFuelIcon, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        stringResource(R.string.fuel_expenses),
                        color = NewStatsTextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                AutoSizeText(
                    text = formatCurrency(fuelExpenses),
                    maxFontSize = 14.sp,
                    minFontSize = 10.sp,
                    color = NewStatsTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }

            // Others
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(36.dp).background(NewStatsOtherBg, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Receipt, contentDescription = null, tint = NewStatsOtherIcon, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        stringResource(R.string.other_expenses),
                        color = NewStatsTextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                AutoSizeText(
                    text = formatCurrency(otherExpenses),
                    maxFontSize = 14.sp,
                    minFontSize = 10.sp,
                    color = NewStatsTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }

            // Payment Methods
            if (paymentMethods.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = NewStatsBorder)
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    stringResource(R.string.breakdown_payment_methods),
                    style = MaterialTheme.typography.titleMedium,
                    color = NewStatsTextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                paymentMethods.entries.sortedByDescending { it.value }.forEach { (method, amount) ->
                    val methodLower = method.lowercase(Locale.getDefault())
                    val (bg, iconColor, icon) = when {
                        methodLower.contains("efectivo") -> Triple(NewStatsCashBg, NewStatsCashIcon, Icons.Default.Money) // Banknote equivalent
                        methodLower.contains("tarjeta") -> Triple(NewStatsCardBg, NewStatsCardIcon, Icons.Default.CreditCard)
                        else -> Triple(NewStatsAppBg, NewStatsAppIcon, Icons.Default.Smartphone) // Frenow/App
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(36.dp).background(bg, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(method, color = NewStatsTextSecondary, style = MaterialTheme.typography.bodyMedium)
                        }
                        AutoSizeText(
                            text = formatCurrency(amount),
                            maxFontSize = 14.sp,
                            minFontSize = 10.sp,
                            color = iconColor,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End
                        )
                    }
                    if (method.equals("Via App", ignoreCase = true) && appPlatformBreakdown.isNotEmpty()) {
                        Column(modifier = Modifier.padding(start = 32.dp, top = 4.dp, bottom = 4.dp)) {
                            appPlatformBreakdown.entries.sortedByDescending { it.value }.forEach { (platform, platformAmount) ->
                                PlatformRow(platform, platformAmount, isNested = true)
                            }
                        }
                    }
                }
            }

            if (totalPlatformBreakdown.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = NewStatsBorder)
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    stringResource(R.string.breakdown_platform),
                    style = MaterialTheme.typography.titleMedium,
                    color = NewStatsTextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                totalPlatformBreakdown.entries.sortedByDescending { it.value }.forEach { (platform, amount) ->
                    PlatformRow(platform, amount, isNested = false)
                }
            }
            
            // Chart Section
            if (chartData != null && chartData.isNotEmpty() && chartTitle != null) {
                 Spacer(modifier = Modifier.height(16.dp)) 
                 // Chart implementation similar to design
                 Card(
                    colors = CardDefaults.cardColors(containerColor = NewStatsCardBackground), // Same bg
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(top=8.dp),
                    border = BorderStroke(1.dp, NewStatsBorder)
                 ) {
                     Column(modifier = Modifier.padding(16.dp)) {
                         Text(chartTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NewStatsTextPrimary)
                         Spacer(modifier = Modifier.height(16.dp))
                         
                         // Legend
                         Row(modifier = Modifier.padding(bottom = 16.dp)) {
                             Row(verticalAlignment = Alignment.CenterVertically) {
                                 Box(Modifier.size(8.dp).background(NewStatsIncome, CircleShape))
                                 Spacer(Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.income),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NewStatsTextSecondary
                                )
                             }
                             Spacer(Modifier.width(16.dp))
                             Row(verticalAlignment = Alignment.CenterVertically) {
                                 Box(Modifier.size(8.dp).background(NewStatsExpense, CircleShape))
                                 Spacer(Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.expenses),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NewStatsTextSecondary
                                )
                             }
                         }

                         Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                             Canvas(modifier = Modifier.fillMaxSize()) {
                                 val w = size.width
                                 val h = size.height
                                 
                                 if (chartData.isNotEmpty()) {
                                     // Calculate Max
                                     val maxVal = (chartData + (chartExpensesData ?: emptyList())).maxOfOrNull { it.second } ?: 1.0
                                      
                                     // Draw Grid
                                     val lines = 5
                                     for (i in 0..lines) {
                                         val y = h * (i.toFloat() / lines)
                                         drawLine(
                                             color = NewStatsBorder,
                                             start = Offset(0f, y),
                                             end = Offset(w, y),
                                             strokeWidth = 1f
                                         )
                                     }
                                     
                                     // Function to draw line
                                     fun drawTrend(data: List<Pair<Date, Double>>, color: Color) {
                                         if (data.isEmpty()) return
                                         val stepX = w / (data.size - 1).coerceAtLeast(1)
                                         
                                         val points = data.mapIndexed { index, pair ->
                                             val x = index * stepX
                                             val y = h - ((pair.second / maxVal) * h).toFloat()
                                             Offset(x, y)
                                         }
                                         
                                         // Draw lines
                                         for (i in 0 until points.size - 1) {
                                             drawLine(
                                                 color = color,
                                                 start = points[i],
                                                 end = points[i+1],
                                                 strokeWidth = 5f,
                                                 cap = androidx.compose.ui.graphics.StrokeCap.Round
                                             )
                                         }
                                         // Draw points
                                         points.forEach { 
                                             drawCircle(color = color, center = it, radius = 6f)
                                         }
                                     }
                                     
                                     if (!chartExpensesData.isNullOrEmpty()) {
                                         drawTrend(chartExpensesData, NewStatsExpense)
                                     }
                                     drawTrend(chartData, NewStatsIncome)
                                 }
                             }
                             
                            // X Labels
                            Row(
                               modifier = Modifier.fillMaxSize().align(Alignment.BottomCenter),
                               horizontalArrangement = Arrangement.SpaceBetween,
                               verticalAlignment = Alignment.Bottom
                            ) {
                                // Simple logic to show labels
                                chartLabels.forEach { label ->
                                    Text(label, style = MaterialTheme.typography.bodySmall, color = NewStatsTextSecondary, fontSize = 10.sp)
                                }
                            }
                         }
                     }
                 }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.total_taximeter),
                        color = NewStatsTextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    AutoSizeText(
                        text = formatCurrency(serviceTypeMeterTotal),
                        maxFontSize = 14.sp,
                        minFontSize = 10.sp,
                        color = NewStatsTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                    )
                }
                if (serviceTypeMeterCancelled > 0.0) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 2.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.meter_uncollected_cancelled),
                            color = Color(0xFFE57373),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.sp
                        )
                        AutoSizeText(
                            text = formatCurrency(serviceTypeMeterCancelled),
                            maxFontSize = 12.sp,
                            minFontSize = 9.sp,
                            color = Color(0xFFE57373),
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.total_fixed_price),
                        color = NewStatsTextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    AutoSizeText(
                        text = formatCurrency(serviceTypeFixedTotal),
                        maxFontSize = 14.sp,
                        minFontSize = 10.sp,
                        color = NewStatsTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
fun PlatformRow(platform: String, amount: Double, isNested: Boolean) {
    val directLabel = stringResource(R.string.platform_direct)
    val displayPlatform = if (
        platform.equals(directLabel, ignoreCase = true) ||
        platform.equals("Directo", ignoreCase = true) ||
        platform.equals("Direct", ignoreCase = true)
    ) {
        directLabel
    } else {
        platform
    }

    val (bg, iconColor, icon) = when (displayPlatform) {
        "FreeNow" -> Triple(Color(0xFFFF6B00).copy(alpha = 0.1f), Color(0xFFFF6B00), Icons.Filled.Smartphone)
        "Cabify" -> Triple(Color(0xFF6B00FF).copy(alpha = 0.1f), Color(0xFF6B00FF), Icons.Filled.DirectionsCar)
        "Uber" -> Triple(Color(0xFF000000).copy(alpha = 0.1f), Color(0xFF000000), Icons.Filled.DirectionsCar)
        directLabel -> Triple(Color(0xFF059669).copy(alpha = 0.1f), Color(0xFF059669), Icons.Filled.LocationOn)
        else -> Triple(Color(0xFF8B5CF6).copy(alpha = 0.1f), Color(0xFF8B5CF6), Icons.Filled.Apps)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (isNested) 4.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isNested) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(24.dp)
                        .background(iconColor.copy(alpha = 0.3f))
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Box(
                modifier = Modifier.size(36.dp).background(bg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))
            Text(displayPlatform, color = NewStatsTextSecondary, style = MaterialTheme.typography.bodyMedium)
        }

        AutoSizeText(
            text = formatCurrency(amount),
            maxFontSize = 14.sp,
            minFontSize = 10.sp,
            color = if (isNested) iconColor else NewStatsTextPrimary,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}
