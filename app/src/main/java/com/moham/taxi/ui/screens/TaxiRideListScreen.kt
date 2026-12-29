package com.moham.taxi.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.moham.taxi.GestionTaxiApplication
import com.moham.taxi.R
import com.moham.taxi.data.model.Expense
import com.moham.taxi.data.model.ExpenseType
import com.moham.taxi.data.model.TaxiRide
import com.moham.taxi.ui.components.TicketPhotoThumbnail
import com.moham.taxi.ui.components.TicketPhotoDialog
import com.moham.taxi.ui.components.formatCurrency
import com.moham.taxi.ui.navigation.AppScreens
import com.moham.taxi.ui.theme.AccentRed
import com.moham.taxi.ui.theme.LocalTaxiColors
import com.moham.taxi.ui.theme.tabular
import com.moham.taxi.ui.theme.CalendarBackground
import com.moham.taxi.ui.theme.CalendarText
import com.moham.taxi.ui.viewmodel.ExpenseViewModel
import com.moham.taxi.ui.viewmodel.TaxiRideViewModel
import com.moham.taxi.utils.DateUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxiRideListScreen(navController: NavHostController, selectedDate: Long = -1L) {
    BackHandler {
        navController.navigate(AppScreens.Home.route) {
            popUpTo(AppScreens.Home.route) { inclusive = false }
            launchSingleTop = true
        }
    }
    val context = LocalContext.current
    val application = context.applicationContext as GestionTaxiApplication
    
    val taxiRideViewModel: TaxiRideViewModel = viewModel(
        factory = TaxiRideViewModel.TaxiRideViewModelFactory(application.taxiRideRepository)
    )
    val expenseViewModel: ExpenseViewModel = viewModel(
        factory = ExpenseViewModel.ExpenseViewModelFactory(application.expenseRepository)
    )
    
    var selectedTabIndex by remember { mutableStateOf(0) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var rideToDelete by remember { mutableStateOf<TaxiRide?>(null) }
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }
    
    // Fecha seleccionada unificada desde Application StateFlow (Single Source of Truth)
    val currentUnifiedDate by application.selectedDateState.collectAsStateWithLifecycle()
    
    // Si se pasa un timestamp explícito mayor a 0 diferente de la fecha actual, se sincroniza
    LaunchedEffect(selectedDate) {
        if (selectedDate > 0) {
            val dateFromArg = DateUtils.getStartOfDay(Date(selectedDate))
            if (dateFromArg.time != currentUnifiedDate.time) {
                application.updateSelectedDate(dateFromArg)
            }
        }
    }
    
    val useDate = currentUnifiedDate
    val isToday = remember(useDate) {
        val today = Calendar.getInstance()
        val selectedCal = Calendar.getInstance().apply { time = useDate }
        today.get(Calendar.YEAR) == selectedCal.get(Calendar.YEAR) &&
        today.get(Calendar.DAY_OF_MONTH) == selectedCal.get(Calendar.DAY_OF_MONTH) &&
        today.get(Calendar.MONTH) == selectedCal.get(Calendar.MONTH)
    }
    
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val dayOfWeekFormat = remember { SimpleDateFormat("EEEE", Locale.getDefault()) }
    val formattedDate = remember(useDate) { dateFormat.format(useDate) }
    val dayOfWeek = remember(useDate) { 
        dayOfWeekFormat.format(useDate).replaceFirstChar { 
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
        } 
    }
    
    val headerDateText = remember(useDate, isToday, dayOfWeek) {
        val locale = Locale.getDefault()
        val pattern = when (locale.language) {
            "es" -> "d MMMM"
            "fr" -> "d MMMM"
            "de" -> "d. MMMM"
            else -> "MMMM d"
        }
        val detailFormatter = SimpleDateFormat(pattern, locale)
        val formattedDetail = detailFormatter.format(useDate)
        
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
    
    val ridesToShow by remember(useDate) {
        taxiRideViewModel.getSelectedDateRides(useDate)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val expensesToShow by remember(useDate) {
        expenseViewModel.getSelectedDateExpenses(useDate)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    
    val firstDayOfWeek by application.getFirstDayOfWeek().collectAsStateWithLifecycle(initialValue = Calendar.MONDAY)

    val sortedRides = remember(ridesToShow) {
        ridesToShow.sortedByDescending { ride ->
            DateUtils.resolveEffectiveTimestamp(ride.date, ride.rideTime, ride.realDate)
        }
    }

    val sortedExpenses = remember(expensesToShow) {
        expensesToShow.sortedByDescending { expense ->
            DateUtils.resolveEffectiveTimestamp(expense.date, null, expense.realDate)
        }
    }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDatePicker by remember { mutableStateOf(false) }
    
    if (showDatePicker) {
        key(useDate.time) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = DateUtils.dateToUtcStartOfDayMillis(useDate),
                initialDisplayedMonthMillis = DateUtils.dateToUtcStartOfDayMillis(useDate)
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
        containerColor = Color(0xFF121212),
        bottomBar = {
            BottomBar(
                selectedItem = 1,
                onItemSelected = { index ->
                    when (index) {
                        0 -> navController.navigate(AppScreens.Home.route) {
                            popUpTo(AppScreens.Home.route) { inclusive = false }
                            launchSingleTop = true
                        }
                        1 -> {}
                        2 -> navController.navigate(AppScreens.Statistics.route)
                        3 -> navController.navigate(AppScreens.Other.route)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Clickable Date Selector in Header
            DateSelector(
                dateText = headerDateText,
                onClick = { showDatePicker = true },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Segmented Tabs (Rides / Expenses)
            SegmentedTabs(
                selectedTabIndex = selectedTabIndex,
                onTabSelected = { selectedTabIndex = it },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Content List
            Box(modifier = Modifier.fillMaxSize()) {
                if (selectedTabIndex == 0) {
                    if (ridesToShow.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.no_rides_registered),
                                color = Color(0xFF9AA0A6)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            itemsIndexed(sortedRides, key = { _, ride -> ride.id }) { index, ride ->
                                RideListItem(
                                    ride = ride,
                                    jornadaDate = useDate,
                                    firstDayOfWeek = firstDayOfWeek,
                                    onEdit = {
                                        val timestamp = ride.date.time
                                        val route = AppScreens.TaxiRideForm.createRouteWithDateAndId(timestamp, ride.id)
                                        navController.navigate(route)
                                    },
                                    onItemClick = {
                                        val route = AppScreens.TaxiRideDetail.createRouteWithId(ride.id)
                                        navController.navigate(route)
                                    },
                                    onDelete = {
                                        rideToDelete = ride
                                        showDeleteConfirmDialog = true
                                    }
                                )
                                if (index < sortedRides.lastIndex) {
                                    HorizontalDivider(
                                        color = Color.White.copy(alpha = 0.08f),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    if (expensesToShow.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.no_expenses_registered),
                                color = Color(0xFF9AA0A6)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            itemsIndexed(sortedExpenses, key = { _, expense -> expense.id }) { index, expense ->
                                ExpenseListItem(
                                    expense = expense,
                                    jornadaDate = useDate,
                                    firstDayOfWeek = firstDayOfWeek,
                                    onEdit = {
                                        val timestamp = expense.date.time
                                        val route = AppScreens.ExpenseForm.createRouteWithDateAndId(timestamp, expense.id)
                                        navController.navigate(route)
                                    },
                                    onItemClick = {
                                        val route = AppScreens.ExpenseDetail.createRouteWithId(expense.id)
                                        navController.navigate(route)
                                    },
                                    onDelete = {
                                        expenseToDelete = expense
                                        showDeleteConfirmDialog = true
                                    }
                                )
                                if (index < sortedExpenses.lastIndex) {
                                    HorizontalDivider(
                                        color = Color.White.copy(alpha = 0.08f),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    if (showDeleteConfirmDialog) {
        if (rideToDelete != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmDialog = false; rideToDelete = null },
                containerColor = Color(0xFF2C2F33),
                title = { Text(stringResource(R.string.delete_ride_title), color = Color(0xFFF5F5F5)) },
                text = { Text(stringResource(R.string.delete_ride_confirm), color = Color(0xFFF5F5F5).copy(alpha = 0.8f)) },
                confirmButton = {
                    TextButton(onClick = {
                         val item = rideToDelete
                         showDeleteConfirmDialog = false
                         rideToDelete = null
                         scope.launch {
                             item?.let { taxiRideViewModel.delete(it) }
                             snackbarHostState.showSnackbar(context.getString(R.string.ride_deleted_success))
                         }
                    }) { Text(stringResource(R.string.delete), color = AccentRed) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmDialog = false; rideToDelete = null }) {
                        Text(stringResource(R.string.cancel), color = Color(0xFFF5F5F5))
                    }
                }
            )
        }
        if (expenseToDelete != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmDialog = false; expenseToDelete = null },
                containerColor = Color(0xFF2C2F33),
                title = { Text(stringResource(R.string.delete_expense_title), color = Color(0xFFF5F5F5)) },
                text = { Text(stringResource(R.string.delete_expense_confirm), color = Color(0xFFF5F5F5).copy(alpha = 0.8f)) },
                confirmButton = {
                    TextButton(onClick = {
                         val item = expenseToDelete
                         showDeleteConfirmDialog = false
                         expenseToDelete = null
                         scope.launch {
                             item?.let { expenseViewModel.delete(it) }
                             snackbarHostState.showSnackbar(context.getString(R.string.expense_deleted_success))
                         }
                    }) { Text(stringResource(R.string.delete), color = AccentRed) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmDialog = false; expenseToDelete = null }) {
                        Text(stringResource(R.string.cancel), color = Color(0xFFF5F5F5))
                    }
                }
            )
        }
    }
}

@Composable
fun DateSelector(
    dateText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 18.sp
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = dateText,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = stringResource(R.string.action_change_date),
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SegmentedTabs(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val brandButton = LocalTaxiColors.current.brandButton
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(50)
            )
            .padding(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            val tabs = listOf(
                stringResource(R.string.rides_title),
                stringResource(R.string.expenses)
            )
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTabIndex == index
                val activeColor = if (index == 0) brandButton else AccentRed
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) activeColor else Color.Transparent)
                        .clickable { onTabSelected(index) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RideListItem(
    ride: TaxiRide,
    jornadaDate: Date = Date(),
    firstDayOfWeek: Int = Calendar.MONDAY,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onItemClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    var showPhotoDialog by remember { mutableStateOf(false) }

    if (showPhotoDialog && ride.ticketPhotoPath != null) {
        TicketPhotoDialog(
            photoPath = ride.ticketPhotoPath,
            onDismiss = { showPhotoDialog = false }
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
            .padding(vertical = 12.dp)
    ) {
        // Fila superior: Hora a la izquierda, importe en verde vivo `#4CD07D`, 24sp bold a la derecha + MoreVert
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val timeText = DateUtils.formatServiceTimeWithDay(
                realDate = ride.realDate,
                jornadaDate = jornadaDate,
                timeStr = ride.rideTime,
                firstDayOfWeek = firstDayOfWeek
            )
            val isOutOfDay = ride.realDate.time > 0L && DateUtils.isDifferentDay(ride.realDate, jornadaDate)
            Text(
                text = timeText,
                fontSize = 16.sp,
                fontWeight = if (isOutOfDay) FontWeight.SemiBold else FontWeight.Normal,
                color = Color(0xFFF5F5F5)
            )
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val isCancelled = ride.paymentMethod.trim().lowercase() in listOf("cancelado", "rechazado", "cancelada")
                if (isCancelled) {
                    Text(
                        text = formatCurrency(ride.price),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                        style = LocalTextStyle.current.tabular
                    )
                    Text(
                        text = formatCurrency(0.0),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                        style = LocalTextStyle.current.tabular
                    )
                } else {
                    val hasCommission = ride.netPrice != null && ride.netPrice != ride.price
                    if (hasCommission) {
                        Text(
                            text = formatCurrency(ride.price),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                            style = LocalTextStyle.current.tabular
                        )
                        Text(
                            text = formatCurrency(ride.netPrice!!),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CD07D),
                            style = LocalTextStyle.current.tabular
                        )
                    } else {
                        Text(
                            text = formatCurrency(ride.price),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CD07D),
                            style = LocalTextStyle.current.tabular
                        )
                    }
                }
                
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.options),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.edit)) },
                            onClick = { showMenu = false; onEdit() },
                            leadingIcon = { Icon(Icons.Default.Edit, null) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete)) },
                            onClick = { showMenu = false; onDelete() },
                            leadingIcon = { Icon(Icons.Default.Delete, null) }
                        )
                    }
                }
            }
        }
        
        // Ruta condicional: solo si hay origen y destino
        if (ride.origin.isNotBlank() && ride.destination.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF3B9C5C),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${ride.origin} → ${ride.destination}",
                    fontSize = 14.sp,
                    color = Color(0xFF9AA0A6),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        // Fila inferior de Chips y miniatura de foto
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Chips en FlowRow
            val isDirect = ride.servicePlatform.isNullOrBlank() || ride.servicePlatform.equals("directo", ignoreCase = true)
            val platformText = if (isDirect) stringResource(R.string.platform_direct).uppercase() else ride.servicePlatform!!.uppercase()
            val platformTextColor = if (isDirect) Color(0xFF66BB6A) else Color(0xFFC4B5FD)
            val platformBg = platformTextColor.copy(alpha = 0.15f)
            val cashLabel = stringResource(R.string.payment_cash)
            val cardLabel = stringResource(R.string.payment_card)
            val viaAppLabel = stringResource(R.string.payment_via_app)
            val cancelledLabel = stringResource(R.string.payment_cancelled)
            fun localizePayment(raw: String): String = when (raw.trim().lowercase()) {
                "efectivo", "cash" -> cashLabel
                "tarjeta", "card" -> cardLabel
                "via app" -> viaAppLabel
                "cancelado", "cancelada", "rechazado", "cancelled" -> cancelledLabel
                else -> raw
            }
            
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Chip(
                    label = platformText,
                    backgroundColor = platformBg,
                    textColor = platformTextColor
                )
                
                val paymentLower = ride.paymentMethod.trim().lowercase()
                val isCancelledMethod = paymentLower in listOf("cancelado", "rechazado", "cancelada")
                val paymentIcon = when {
                    isCancelledMethod -> Icons.Filled.Cancel
                    paymentLower == "efectivo" -> Icons.Filled.Payments
                    paymentLower == "tarjeta" -> Icons.Filled.CreditCard
                    else -> Icons.Filled.Smartphone
                }
                val sym = remember { com.moham.taxi.utils.CurrencyUtils.getCurrencySymbol() }
                val paymentDisplayLabel = if (isCancelledMethod) {
                    cancelledLabel
                } else if (ride.isSplitPayment && !ride.splitSecondaryMethod.isNullOrBlank()) {
                    val secP = ride.splitSecondaryPrice ?: 0.0
                    val primP = (ride.price - secP).coerceAtLeast(0.0)
                    "${localizePayment(ride.paymentMethod)} (${String.format(java.util.Locale.US, "%.0f", primP)}$sym) + ${localizePayment(ride.splitSecondaryMethod)} (${String.format(java.util.Locale.US, "%.0f", secP)}$sym)"
                } else {
                    localizePayment(ride.paymentMethod)
                }
                Chip(
                    label = paymentDisplayLabel,
                    icon = paymentIcon,
                    backgroundColor = if (isCancelledMethod) MaterialTheme.colorScheme.error.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.08f),
                    textColor = if (isCancelledMethod) MaterialTheme.colorScheme.error else Color(0xFFF5F5F5)
                )
                
                if (!ride.notes.isNullOrBlank()) {
                    Chip(
                        label = stringResource(R.string.chip_note),
                        icon = Icons.Filled.Edit,
                        backgroundColor = Color(0xFF66BB6A).copy(alpha = 0.15f),
                        textColor = Color(0xFF66BB6A)
                    )
                }
                
                val isTaximeter = ride.serviceType == TaxiRide.SERVICE_TYPE_METER || ride.serviceType == "METER" || ride.tariffId != null
                val tariffLabel = if (isTaximeter) stringResource(R.string.option_taximeter) else stringResource(R.string.tariff_fixed_short)
                Chip(
                    label = tariffLabel
                )
            }
            
            if (ride.ticketPhotoPath != null) {
                Spacer(modifier = Modifier.width(8.dp))
                TicketPhotoThumbnail(
                    photoPath = ride.ticketPhotoPath,
                    modifier = Modifier.size(36.dp),
                    onClick = { showPhotoDialog = true }
                )
            }
        }
        
        // Propina condicional
        if (ride.tip != null && ride.tip > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Propina: +${formatCurrency(ride.tip)}",
                fontSize = 12.sp,
                color = Color(0xFF4CD07D).copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
fun Chip(
    label: String,
    icon: ImageVector? = null,
    backgroundColor: Color = Color.White.copy(alpha = 0.08f),
    textColor: Color = Color(0xFFF5F5F5),
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
fun TaxiRideItem(
    ride: TaxiRide,
    jornadaDate: Date = Date(),
    firstDayOfWeek: Int = Calendar.MONDAY,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onItemClick: () -> Unit
) {
    RideListItem(
        ride = ride,
        jornadaDate = jornadaDate,
        firstDayOfWeek = firstDayOfWeek,
        onEdit = onEdit,
        onDelete = onDelete,
        onItemClick = onItemClick
    )
}

@Composable
fun ExpenseItem(
    expense: Expense,
    jornadaDate: Date = Date(),
    firstDayOfWeek: Int = Calendar.MONDAY,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onItemClick: () -> Unit
) {
    ExpenseListItem(
        expense = expense,
        jornadaDate = jornadaDate,
        firstDayOfWeek = firstDayOfWeek,
        onEdit = onEdit,
        onDelete = onDelete,
        onItemClick = onItemClick
    )
}

@Composable
fun ExpenseListItem(
    expense: Expense,
    jornadaDate: Date = Date(),
    firstDayOfWeek: Int = Calendar.MONDAY,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onItemClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    var showPhotoDialog by remember { mutableStateOf(false) }

    if (showPhotoDialog && expense.ticketPhotoPath != null) {
        TicketPhotoDialog(
            photoPath = expense.ticketPhotoPath,
            onDismiss = { showPhotoDialog = false }
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val expenseTime = DateUtils.formatDate(if (expense.realDate.time > 0L) expense.realDate else expense.date, "HH:mm").ifBlank { "00:00" }
            val timeText = DateUtils.formatServiceTimeWithDay(
                realDate = expense.realDate,
                jornadaDate = jornadaDate,
                timeStr = expenseTime,
                firstDayOfWeek = firstDayOfWeek
            )
            val isOutOfDay = expense.realDate.time > 0L && DateUtils.isDifferentDay(expense.realDate, jornadaDate)
            Text(
                text = timeText,
                fontSize = 16.sp,
                fontWeight = if (isOutOfDay) FontWeight.SemiBold else FontWeight.Normal,
                color = Color(0xFFF5F5F5)
            )
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formatCurrency(expense.amount),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    style = LocalTextStyle.current.tabular
                )
                
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.options),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.edit)) },
                            onClick = { showMenu = false; onEdit() },
                            leadingIcon = { Icon(Icons.Default.Edit, null) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete)) },
                            onClick = { showMenu = false; onDelete() },
                            leadingIcon = { Icon(Icons.Default.Delete, null) }
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (bgColor, textColor, icon) = when (expense.type) {
                ExpenseType.FUEL -> Triple(MaterialTheme.colorScheme.error.copy(alpha = 0.15f), MaterialTheme.colorScheme.error, Icons.Filled.LocalGasStation)
                else -> Triple(Color(0xFFFBBF24).copy(alpha = 0.15f), Color(0xFFFBBF24), Icons.Filled.Payments)
            }
            
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Chip(
                    label = if (expense.type == ExpenseType.FUEL) stringResource(R.string.label_fuel) else stringResource(R.string.label_misc),
                    icon = icon,
                    backgroundColor = bgColor,
                    textColor = textColor
                )
                
                if (expense.type == ExpenseType.OTHER && !expense.description.isNullOrBlank()) {
                    Text(
                        text = expense.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            if (expense.ticketPhotoPath != null) {
                Spacer(modifier = Modifier.width(8.dp))
                TicketPhotoThumbnail(
                    photoPath = expense.ticketPhotoPath,
                    modifier = Modifier.size(36.dp),
                    onClick = { showPhotoDialog = true }
                )
            }
        }
    }
}

@Composable
fun BottomBar(
    selectedItem: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BottomNavBar(
        selectedItem = selectedItem,
        onItemSelected = onItemSelected,
        modifier = modifier
    )
}
