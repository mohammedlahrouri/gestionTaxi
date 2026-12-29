package com.moham.taxi.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Info
import androidx.compose.ui.draw.clip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import com.moham.taxi.utils.CurrencyUtils
import com.moham.taxi.utils.DateUtils
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import com.moham.taxi.utils.ImageUtils
import java.io.File
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.moham.taxi.GestionTaxiApplication
import com.moham.taxi.R
import com.moham.taxi.data.model.Expense
import com.moham.taxi.data.model.ExpenseType
import com.moham.taxi.ui.components.AutoSizeText
import com.moham.taxi.ui.components.TaxiTextField
import com.moham.taxi.ui.navigation.AppScreens
import com.moham.taxi.ui.theme.AccentRed
import com.moham.taxi.ui.theme.DarkBackground
import com.moham.taxi.ui.theme.LocalTaxiColors
import com.moham.taxi.ui.viewmodel.ExpenseViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormScreen(
    navController: NavHostController,
    expenseId: Long = -1L, // Si es -1, es un nuevo gasto, si no, estamos editando
    selectedDate: Long = -1L // Fecha seleccionada desde la pantalla principal, -1 significa usar fecha actual
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val amountFocusRequester = remember { FocusRequester() }
    val application = context.applicationContext as GestionTaxiApplication
    
    // ViewModel
    val expenseViewModel: ExpenseViewModel = viewModel(
        factory = ExpenseViewModel.ExpenseViewModelFactory(
            repository = application.expenseRepository
        )
    )

    val ticketPhotosEnabled by application.isTicketPhotosEnabled().collectAsStateWithLifecycle(initialValue = false)

    
    // Determinar la fecha a usar
    val useDate = remember(selectedDate) {
        if (selectedDate > 0) Date(selectedDate) else Date()
    }
    
    // Verificar si es la fecha de hoy
    val isToday = remember(useDate) {
        val today = Calendar.getInstance()
        val selectedCal = Calendar.getInstance().apply { time = useDate }
        today.get(Calendar.YEAR) == selectedCal.get(Calendar.YEAR) &&
        today.get(Calendar.DAY_OF_MONTH) == selectedCal.get(Calendar.DAY_OF_MONTH) &&
        today.get(Calendar.MONTH) == selectedCal.get(Calendar.MONTH)
    }
    
    // Formato para mostrar la fecha
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val formattedDate = remember(useDate) { dateFormat.format(useDate) }
    
    // Estado para los campos del formulario
    var selectedExpenseType by remember { mutableStateOf(ExpenseType.FUEL) }
    var description by remember { mutableStateOf("") }
    var maintenanceKilometers by remember { mutableStateOf("") }
    var maintenanceDetails by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var ticketPhotoPath by remember { mutableStateOf<String?>(null) }
    var existingRealDate by remember { mutableStateOf<Date?>(null) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val navigateBackToHome = {
        navController.navigate(AppScreens.Home.route) {
            popUpTo(AppScreens.Home.route) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    BackHandler {
        if (expenseId <= 0 && (amount.toDoubleOrNull() ?: 0.0) > 0.0) {
            focusManager.clearFocus()
            showDiscardDialog = true
        } else {
            navigateBackToHome()
        }
    }

    LaunchedEffect(expenseId) {
        if (expenseId <= 0) {
            delay(100)
            amountFocusRequester.requestFocus()
            keyboardController?.show()
        }
    }
    var existingFirestoreId by remember { mutableStateOf<String?>(null) }
    var tempPhotoPath by rememberSaveable { mutableStateOf<String?>(null) }

    val photoScope = rememberCoroutineScope()
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val currentPath = tempPhotoPath
        android.util.Log.d("ImageUtils", "cameraLauncher callback in ExpenseForm: success=$success, path=$currentPath")
        if (success && currentPath != null) {
            val previousPhotoPath = ticketPhotoPath
            photoScope.launch {
                val relativePath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val file = File(currentPath)
                    val saved = if (file.exists() && file.length() > 0L) {
                        val uri = android.net.Uri.fromFile(file)
                        ImageUtils.compressAndSaveTicketPhoto(context, uri)
                    } else {
                        android.util.Log.e("ImageUtils", "Temp photo file does not exist or has 0 bytes: $currentPath")
                        null
                    }
                    if (saved != null) {
                        ImageUtils.deleteTicketPhoto(context, previousPhotoPath)
                    }
                    file.delete()
                    saved
                }
                android.util.Log.d("ImageUtils", "compressAndSaveTicketPhoto returned: $relativePath")
                if (relativePath != null) {
                    ticketPhotoPath = relativePath
                }
            }
        } else if (currentPath != null) {
            photoScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                File(currentPath).delete()
            }
        }
        tempPhotoPath = null
    }

    // Estado para errores
    var descriptionError by remember { mutableStateOf(false) }
    var maintenanceKilometersError by remember { mutableStateOf(false) }
    var maintenanceDetailsError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }
    
    // Estado para manejar si el formulario está siendo enviado
    var isSubmitting by remember { mutableStateOf(false) }
    
    // Coroutine scope y SnackbarHostState
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Si estamos editando, cargar los datos del gasto
    LaunchedEffect(expenseId) {
        if (expenseId > 0) {
            expenseViewModel.getExpenseById(expenseId)?.let { expense ->
                selectedExpenseType = expense.type
                description = expense.description ?: ""
                maintenanceKilometers = expense.maintenanceKilometers?.toString() ?: ""
                maintenanceDetails = expense.maintenanceDetails ?: ""
                amount = expense.amount.toString()
                ticketPhotoPath = expense.ticketPhotoPath
                existingRealDate = expense.realDate
                existingFirestoreId = expense.firestoreId
            }
        }
    }
    
    // Función para guardar o actualizar el gasto
    fun saveExpense() {
        // Validar campos
        var isValid = true
        
        if (selectedExpenseType == ExpenseType.OTHER && description.isBlank()) {
            descriptionError = true
            isValid = false
        }

        if (selectedExpenseType == ExpenseType.MAINTENANCE) {
            val kmValue = maintenanceKilometers.toIntOrNull()
            if (maintenanceKilometers.isBlank() || kmValue == null || kmValue <= 0) {
                maintenanceKilometersError = true
                isValid = false
            }
            if (maintenanceDetails.isBlank()) {
                maintenanceDetailsError = true
                isValid = false
            }
        }
        
        if (amount.isBlank() || amount.toDoubleOrNull() == null || amount.toDouble() <= 0) {
            amountError = true
            isValid = false
        }
        
        if (isValid && !isSubmitting) {
            isSubmitting = true // Prevenir múltiples envíos
            
            scope.launch {
                try {
                    // Determinar la fecha final usando la función de utilidad
                    val finalDate = DateUtils.assignProperDate(useDate)
                    
                    val expense = Expense(
                        id = if (expenseId > 0) expenseId else 0,
                        type = selectedExpenseType,
                        description = when (selectedExpenseType) {
                            ExpenseType.FUEL -> null
                            ExpenseType.MAINTENANCE -> null
                            else -> description
                        },
                        maintenanceKilometers = if (selectedExpenseType == ExpenseType.MAINTENANCE) maintenanceKilometers.toInt() else null,
                        maintenanceDetails = if (selectedExpenseType == ExpenseType.MAINTENANCE) maintenanceDetails else null,
                        amount = amount.toDouble(),
                        date = finalDate,
                        ticketPhotoPath = ticketPhotoPath,
                        realDate = existingRealDate ?: Date(),
                        firestoreId = existingFirestoreId,
                        isSynced = false
                    )
                    
                    if (expenseId > 0) {
                        expenseViewModel.updateSuspend(expense)
                    } else {
                        expenseViewModel.insertSuspend(expense)
                    }

                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                    // Notificar a HomeScreen que debe actualizar los datos
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh_data", true)
                    
                    // Navegar inmediatamente de vuelta
                    navController.popBackStack()
                    
                    // Mostrar snackbar después de navegar
                    val message = if (expenseId > 0) {
                        context.getString(R.string.expense_updated_success)
                    } else {
                        context.getString(R.string.expense_saved_success)
                    }
                    snackbarHostState.showSnackbar(message)
                } catch (e: Exception) {
                    // Mostrar error
                    // Mostrar error
                    e.printStackTrace()
                    e.printStackTrace()
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.expense_save_error, e.message ?: "")
                    )
                    isSubmitting = false // Permitir reintento en caso de error
                }
            }
        }
    }
    
    val lifecycleOwner = LocalLifecycleOwner.current
    var closeTriggered by remember { mutableStateOf(false) }
    val currencySymbol = remember { CurrencyUtils.getCurrencySymbol() }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (expenseId > 0) stringResource(R.string.edit_expense_title) else stringResource(R.string.new_expense_title),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
                actions = {
                    IconButton(
                        onClick = {
                            if (closeTriggered) return@IconButton
                            if (!lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                                return@IconButton
                            }
                            focusManager.clearFocus()
                            if (expenseId <= 0 && (amount.toDoubleOrNull() ?: 0.0) > 0.0) {
                                showDiscardDialog = true
                            } else if (navController.previousBackStackEntry != null) {
                                closeTriggered = true
                                navController.popBackStack()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            ) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    thickness = 1.dp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Botón Guardar en AccentRed (coherente con Gasto en Home)
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            if (!isSubmitting) {
                                saveExpense()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentRed,
                            contentColor = Color.White,
                            disabledContainerColor = AccentRed.copy(alpha = 0.5f),
                            disabledContentColor = Color.White.copy(alpha = 0.7f)
                        ),
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSubmitting) {
                                stringResource(R.string.saving)
                            } else if (expenseId > 0) {
                                stringResource(R.string.update_expense_button)
                            } else {
                                stringResource(R.string.save_expense_button)
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (ticketPhotosEnabled) {
                        val isPhotoPresent = ticketPhotoPath != null
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isPhotoPresent) LocalTaxiColors.current.brandButton
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isPhotoPresent) Color.Transparent else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    focusManager.clearFocus()
                                    val file = ImageUtils.createTempImageFile(context)
                                    tempPhotoPath = file.absolutePath
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${application.packageName}.provider",
                                        file
                                    )
                                    cameraLauncher.launch(uri)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPhotoPresent) Icons.Filled.CheckCircle else Icons.Filled.PhotoCamera,
                                contentDescription = "Camera",
                                tint = if (isPhotoPresent) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .widthIn(max = 480.dp)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                    })
                }
        ) {
            // Banner de aviso de fecha compacto y coherente (ámbar cuando es fecha distinta de hoy)
            val noticeAccent = if (!isToday) Color(0xFFF59E0B) else MaterialTheme.colorScheme.primary
            val noticeIconTint = if (!isToday) Color(0xFFFBBF24) else MaterialTheme.colorScheme.primary
            val noticeIcon = if (!isToday) Icons.Filled.Warning else Icons.Outlined.Info
            val noticeText = if (isToday) {
                stringResource(R.string.expense_warning_today)
            } else {
                stringResource(R.string.expense_warning_date, formattedDate)
            }
            val noticeContentDesc = if (isToday) {
                stringResource(R.string.warning)
            } else {
                stringResource(R.string.info)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, noticeAccent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(noticeAccent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = noticeIcon,
                        contentDescription = noticeContentDesc,
                        tint = noticeIconTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = noticeText,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. IMPORTE PROTAGONISTA ARRIBA (mismo estilo rápido que Nuevo Ingreso)
            Text(
                text = "${stringResource(R.string.amount)} ($currencySymbol)",
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.padding(bottom = 6.dp)
            )

            BasicTextField(
                value = amount,
                onValueChange = { newValue ->
                    val normalized = newValue.replace(',', '.')
                    if (normalized.isEmpty() || normalized.matches(Regex("^\\d*\\.?\\d*$"))) {
                        amount = normalized
                        amountError = false
                    }
                },
                textStyle = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFeatureSettings = "tnum"
                ),
                cursorBrush = SolidColor(AccentRed),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        if (!isSubmitting && (amount.toDoubleOrNull() ?: 0.0) > 0.0) {
                            saveExpense()
                        }
                    }
                ),
                singleLine = true,
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceContainer,
                                RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (amountError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (amount.isEmpty()) {
                                Text(
                                    text = "0.00",
                                    style = TextStyle(
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                            innerTextField()
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currencySymbol,
                            style = TextStyle(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(amountFocusRequester)
            )

            if (amountError) {
                Text(
                    text = stringResource(R.string.error_valid_amount),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. TIPO DE GASTO: 3 chips táctiles modernos en vez de 3 RadioButton
            Text(
                text = stringResource(R.string.expense_type_label),
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExpenseTypeChip(
                    label = stringResource(R.string.expense_type_fuel),
                    icon = Icons.Default.LocalGasStation,
                    selected = selectedExpenseType == ExpenseType.FUEL,
                    onClick = {
                        focusManager.clearFocus()
                        selectedExpenseType = ExpenseType.FUEL
                        descriptionError = false
                        maintenanceKilometersError = false
                        maintenanceDetailsError = false
                    },
                    modifier = Modifier.weight(1f)
                )
                ExpenseTypeChip(
                    label = stringResource(R.string.expense_type_maintenance),
                    icon = Icons.Default.Build,
                    selected = selectedExpenseType == ExpenseType.MAINTENANCE,
                    onClick = {
                        focusManager.clearFocus()
                        selectedExpenseType = ExpenseType.MAINTENANCE
                        descriptionError = false
                        maintenanceKilometersError = false
                        maintenanceDetailsError = false
                    },
                    modifier = Modifier.weight(1f)
                )
                ExpenseTypeChip(
                    label = stringResource(R.string.expense_type_other),
                    icon = Icons.Default.Description,
                    selected = selectedExpenseType == ExpenseType.OTHER,
                    onClick = {
                        focusManager.clearFocus()
                        selectedExpenseType = ExpenseType.OTHER
                        descriptionError = false
                        maintenanceKilometersError = false
                        maintenanceDetailsError = false
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. CAMPOS CONDICIONALES con iconos integrados (leadingIcon)
            AnimatedVisibility(
                visible = selectedExpenseType == ExpenseType.OTHER,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                val quickDescriptions = listOf(
                    stringResource(R.string.expense_quick_wash),
                    stringResource(R.string.expense_quick_toll),
                    stringResource(R.string.expense_quick_parking)
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickDescriptions.forEach { preset ->
                            val isSelected = description.trim().equals(preset, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) AccentRed.copy(alpha = 0.16f)
                                        else MaterialTheme.colorScheme.surfaceContainer
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) AccentRed
                                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        focusManager.clearFocus()
                                        description = preset
                                        descriptionError = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) AccentRed else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    TaxiTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            descriptionError = false
                        },
                        label = stringResource(R.string.label_description),
                        isError = descriptionError,
                        errorMessage = stringResource(R.string.error_description_required),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        imeAction = ImeAction.Done,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 3
                    )
                }
            }

            AnimatedVisibility(
                visible = selectedExpenseType == ExpenseType.MAINTENANCE,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TaxiTextField(
                        value = maintenanceKilometers,
                        onValueChange = { newValue ->
                            if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                                maintenanceKilometers = newValue
                                maintenanceKilometersError = false
                            }
                        },
                        label = stringResource(R.string.label_kilometers),
                        isError = maintenanceKilometersError,
                        errorMessage = stringResource(R.string.error_valid_kilometers),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.fillMaxWidth()
                    )

                    TaxiTextField(
                        value = maintenanceDetails,
                        onValueChange = {
                            maintenanceDetails = it
                            maintenanceDetailsError = false
                        },
                        label = stringResource(R.string.label_maintenance_details),
                        isError = maintenanceDetailsError,
                        errorMessage = stringResource(R.string.error_maintenance_details_required),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        imeAction = ImeAction.Done,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 3
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.discard_changes_title)) },
            text = { Text(stringResource(R.string.discard_changes_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        if (navController.previousBackStackEntry != null) {
                            navController.popBackStack()
                        } else {
                            navigateBackToHome()
                        }
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_discard),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.action_keep_editing))
                }
            }
        )
    }
}

@Composable
private fun ExpenseTypeChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) AccentRed else MaterialTheme.colorScheme.surfaceContainer)
            .border(
                width = 1.dp,
                color = if (selected) AccentRed else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        AutoSizeText(
            text = label,
            maxFontSize = 13.sp,
            minFontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
