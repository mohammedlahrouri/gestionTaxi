package com.moham.taxi.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.moham.taxi.utils.CurrencyUtils
import kotlinx.coroutines.delay
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.moham.taxi.GestionTaxiApplication
import com.moham.taxi.R
import com.moham.taxi.data.model.TaxiRide
import com.moham.taxi.data.model.PaymentMethod
import com.moham.taxi.ui.navigation.AppScreens
import com.moham.taxi.ui.theme.LocalTaxiColors
import com.moham.taxi.ui.viewmodel.PaymentMethodViewModel
import com.moham.taxi.ui.viewmodel.ServicePlatformViewModel
import com.moham.taxi.ui.viewmodel.TaxiRideViewModel
import com.moham.taxi.utils.CommissionUtils
import com.moham.taxi.utils.DateUtils
import com.moham.taxi.utils.ImageUtils
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Paleta de colores oficial para la pantalla de Nueva Carrera
 */
object CarreraColors {
    val Background = Color(0xFF121212)
    val Surface = Color(0xFF26262A)
    val SurfacePressed = Color(0xFF303036)
    val GreenPrimary = Color(0xFF2E9E4F)
    val GreenPressed = Color(0xFF268043)
    val RedPrimary = Color(0xFFD32F2F)
    val OnBackground = Color(0xFFFAFAFA)
    val TextSecondary = Color(0xFFA8A8AD)
    val BorderSubtle = Color(0x1EFFFFFF) // rgba(255,255,255,0.12)
    val DividerSubtle = Color(0x14FFFFFF) // rgba(255,255,255,0.08)
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TaxiRideFormScreen(
    navController: NavHostController,
    rideId: Long = -1L,
    selectedDate: Long = -1L
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val application = context.applicationContext as GestionTaxiApplication

    val taxiRideViewModel: TaxiRideViewModel = viewModel(
        factory = TaxiRideViewModel.TaxiRideViewModelFactory(
            repository = application.taxiRideRepository
        )
    )

    val paymentMethodViewModel: PaymentMethodViewModel = viewModel(
        factory = PaymentMethodViewModel.PaymentMethodViewModelFactory(
            repository = application.paymentMethodRepository
        )
    )

    val servicePlatformViewModel: ServicePlatformViewModel = viewModel(
        factory = ServicePlatformViewModel.ServicePlatformViewModelFactory(
            repository = application.servicePlatformRepository
        )
    )

    val useDate = remember(selectedDate) {
        if (selectedDate > 0) Date(selectedDate) else Date()
    }

    val isToday = remember(useDate) {
        val today = Calendar.getInstance()
        val selectedCal = Calendar.getInstance().apply { time = useDate }
        today.get(Calendar.YEAR) == selectedCal.get(Calendar.YEAR) &&
            today.get(Calendar.DAY_OF_MONTH) == selectedCal.get(Calendar.DAY_OF_MONTH) &&
            today.get(Calendar.MONTH) == selectedCal.get(Calendar.MONTH)
    }

    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val formattedDate = remember(useDate) { dateFormat.format(useDate) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    // Estados de datos
    var origin by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var tip by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isSplitPayment by remember { mutableStateOf(false) }
    var splitSecondaryMethod by remember { mutableStateOf("") }
    var splitPrimaryPriceText by remember { mutableStateOf("") }
    var splitError by remember { mutableStateOf(false) }
    var existingTip by remember { mutableStateOf<Double?>(null) }
    var existingRealDate by remember { mutableStateOf<Date?>(null) }
    var existingFirestoreId by remember { mutableStateOf<String?>(null) }
    var rideTime by remember { mutableStateOf(timeFormat.format(Date())) }
    var selectedPaymentMethod by remember { mutableStateOf("") }
    var selectedServiceType by remember { mutableStateOf(TaxiRide.SERVICE_TYPE_METER) }
    var selectedServicePlatform by remember { mutableStateOf(context.getString(R.string.platform_direct)) }
    var priceInputMode by remember { mutableStateOf(context.getString(R.string.label_net).uppercase()) }
    var ticketPhotoPath by remember { mutableStateOf<String?>(null) }
    var tempPhotoPath by rememberSaveable { mutableStateOf<String?>(null) }

    // Estados de error y carga
    var priceError by remember { mutableStateOf(false) }
    var paymentMethodError by remember { mutableStateOf(false) }
    var ticketPhotoError by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    // Estado del acordeón unificado de opcionales
    var isOptionalsExpanded by remember { mutableStateOf(false) }

    val priceFocusRequester = remember { FocusRequester() }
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
        if (rideId <= 0 && (price.toDoubleOrNull() ?: 0.0) > 0.0) {
            focusManager.clearFocus()
            showDiscardDialog = true
        } else {
            navigateBackToHome()
        }
    }
    val brandAccent = LocalTaxiColors.current.brandButton
    val smartDefaultPrefs = remember(context) {
        context.getSharedPreferences("taxi_ride_smart_defaults", Context.MODE_PRIVATE)
    }
    val savedDefaultPlatformStored = remember { smartDefaultPrefs.getString("last_platform", null) }
    val savedDefaultPaymentStored = remember { smartDefaultPrefs.getString("last_payment", null) }
    var appliedDefaultPayment by remember { mutableStateOf(false) }

    // Lanzador de cámara para foto
    val photoScope = rememberCoroutineScope()
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val currentPath = tempPhotoPath
        android.util.Log.d("ImageUtils", "cameraLauncher callback: success=$success, path=$currentPath")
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
                    ticketPhotoError = false
                }
            }
        } else if (currentPath != null) {
            photoScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                File(currentPath).delete()
            }
        }
        tempPhotoPath = null
    }

    // Datos del Viewmodel
    val servicePlatforms by servicePlatformViewModel.allServicePlatforms.collectAsStateWithLifecycle(initialValue = emptyList())
    val directLabel = context.getString(R.string.platform_direct)
    val directStoredName = "Directo"

    fun isDirectPlatformName(name: String): Boolean {
        return name.equals(directLabel, ignoreCase = true) ||
            name.equals(directStoredName, ignoreCase = true) ||
            name.equals("Direct", ignoreCase = true)
    }

    fun toPlatformDisplayName(storedName: String): String {
        return if (isDirectPlatformName(storedName)) directLabel else storedName
    }

    fun toPlatformStoredName(displayName: String): String {
        return if (displayName.equals(directLabel, ignoreCase = true)) directStoredName else displayName
    }

    val servicePlatformOptions = run {
        val fromDb = servicePlatforms.map { toPlatformDisplayName(it.name) }
        val base = fromDb.distinctBy { it.lowercase() }
        val withoutDirect = base.filter { !it.equals(directLabel, ignoreCase = true) }.sorted()
        listOf(directLabel) + withoutDirect
    }

    val selectedPlatformStoredName = remember(selectedServicePlatform, directLabel) { toPlatformStoredName(selectedServicePlatform) }
    val selectedPlatform = servicePlatforms.firstOrNull { it.name.equals(selectedPlatformStoredName, ignoreCase = true) }
    val selectedPlatformId = selectedPlatform?.id
    val platformServiceMode = selectedPlatform?.serviceMode ?: com.moham.taxi.data.model.ServiceMode.BOTH
    
    val serviceTypeOptions = when (platformServiceMode) {
        com.moham.taxi.data.model.ServiceMode.BOTH -> listOf(stringResource(R.string.option_taximeter), stringResource(R.string.option_fixed_price))
        com.moham.taxi.data.model.ServiceMode.METER_ONLY -> listOf(stringResource(R.string.option_taximeter))
        com.moham.taxi.data.model.ServiceMode.FIXED_ONLY -> listOf(stringResource(R.string.option_fixed_price))
    }

    val cashLabel = context.getString(R.string.payment_cash)
    val cardLabel = context.getString(R.string.payment_card)
    val appLabel = context.getString(R.string.payment_via_app)
    val cancelledLabel = context.getString(R.string.payment_cancelled)

    fun canonicalizePaymentMethodStoredName(value: String): String {
        val v = value.trim()
        val lower = v.lowercase()
        return when {
            lower == "efectivo" || lower == "cash" -> "Efectivo"
            lower == "tarjeta" || lower == "card" -> "Tarjeta"
            lower.replace(" ", "") == "viaapp" || lower == "via app" -> "Via App"
            lower == "cancelado" || lower == "rechazado" || lower == "cancelada" -> "Cancelado"
            else -> v
        }
    }

    fun toPaymentMethodDisplayName(storedName: String): String {
        val canonical = canonicalizePaymentMethodStoredName(storedName)
        return when {
            canonical.equals("Efectivo", ignoreCase = true) -> cashLabel
            canonical.equals("Tarjeta", ignoreCase = true) -> cardLabel
            canonical.equals("Via App", ignoreCase = true) -> appLabel
            canonical.equals("Cancelado", ignoreCase = true) -> cancelledLabel
            else -> storedName
        }
    }

    val platformPaymentMethods by remember(selectedPlatformId) {
        if (selectedPlatformId != null) {
            paymentMethodViewModel.paymentMethodsForPlatform(selectedPlatformId)
        } else {
            flowOf(emptyList())
        }
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val paymentMethodOptionsStored = run {
        val list = if (platformPaymentMethods.isNotEmpty()) {
            platformPaymentMethods.map { canonicalizePaymentMethodStoredName(it.name) }
        } else {
            emptyList()
        }.toMutableList()
        if (!list.any { it.equals("Cancelado", ignoreCase = true) }) {
            list.add("Cancelado")
        }
        if (rideId > 0 && selectedPaymentMethod.isNotBlank()) {
            val canonicalSelected = canonicalizePaymentMethodStoredName(selectedPaymentMethod)
            if (!list.any { it.equals(canonicalSelected, ignoreCase = true) }) {
                list.add(canonicalSelected)
            }
        }
        list.distinctBy { it.lowercase() }
            .sortedWith(
                compareBy<String> { PaymentMethod.getPaymentMethodSortOrder(it) }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it }
            )
    }

    val paymentMethodOptionsDisplay = paymentMethodOptionsStored
        .map { toPaymentMethodDisplayName(it) }
        .distinctBy { it.lowercase() }

    val paymentMethodDisplayToStored = remember(paymentMethodOptionsStored, paymentMethodOptionsDisplay) {
        paymentMethodOptionsDisplay.zip(paymentMethodOptionsStored).toMap()
    }

    val allPaymentMethodsList by paymentMethodViewModel.allPaymentMethods.collectAsStateWithLifecycle(initialValue = emptyList())
    val currentPaymentMethodObj = remember(platformPaymentMethods, allPaymentMethodsList, selectedPaymentMethod) {
        val canonical = canonicalizePaymentMethodStoredName(selectedPaymentMethod)
        platformPaymentMethods.firstOrNull { 
            canonicalizePaymentMethodStoredName(it.name).equals(canonical, ignoreCase = true) ||
            it.name.equals(selectedPaymentMethod, ignoreCase = true)
        } ?: allPaymentMethodsList.firstOrNull {
            canonicalizePaymentMethodStoredName(it.name).equals(canonical, ignoreCase = true) ||
            it.name.equals(selectedPaymentMethod, ignoreCase = true)
        }
    }
    val currentPhotoPolicy = currentPaymentMethodObj?.ticketPhotoPolicy ?: PaymentMethod.POLICY_OPTIONAL

    LaunchedEffect(currentPhotoPolicy) {
        if (currentPhotoPolicy == PaymentMethod.POLICY_NO_PHOTO && ticketPhotoPath != null) {
            ImageUtils.deleteTicketPhoto(context, ticketPhotoPath)
            ticketPhotoPath = null
            ticketPhotoError = false
        }
    }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val selectedPlatformCommission = selectedPlatform?.commissionPercentage
    val selectedPlatformVat = selectedPlatform?.commissionVat
    val hasPlatformCommission = selectedPlatformCommission != null

    // Carga de datos de carrera para edición
    LaunchedEffect(rideId) {
        if (rideId > 0) {
            scope.launch {
                val ride = taxiRideViewModel.getTaxiRideById(rideId)
                ride?.let {
                    origin = it.origin
                    destination = it.destination
                    price = it.price.toString()
                    existingTip = it.tip
                    tip = it.tip?.toString()?.takeIf { v -> v != "0.0" && v != "0" } ?: ""
                    selectedPaymentMethod = canonicalizePaymentMethodStoredName(it.paymentMethod)
                    selectedServiceType = it.serviceType ?: TaxiRide.SERVICE_TYPE_METER
                    val storedPlatform = it.servicePlatform?.ifBlank { directStoredName } ?: directStoredName
                    selectedServicePlatform = toPlatformDisplayName(storedPlatform)
                    rideTime = it.rideTime
                    ticketPhotoPath = it.ticketPhotoPath
                    existingRealDate = it.realDate
                    existingFirestoreId = it.firestoreId
                    notes = it.notes ?: ""
                    isSplitPayment = it.isSplitPayment
                    splitSecondaryMethod = it.splitSecondaryMethod?.let { m -> canonicalizePaymentMethodStoredName(m) } ?: ""
                    if (it.isSplitPayment && it.splitSecondaryPrice != null) {
                        val prim = (it.price - it.splitSecondaryPrice).coerceAtLeast(0.0)
                        splitPrimaryPriceText = String.format(Locale.US, "%.2f", prim)
                    }

                    // Si hay datos opcionales (ruta, propina o notas), expandir el acordeón
                    if (it.origin.isNotEmpty() || it.destination.isNotEmpty() || (it.tip != null && it.tip > 0.0) || !it.notes.isNullOrBlank()) {
                        isOptionalsExpanded = true
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(100)
        priceFocusRequester.requestFocus()
    }

    // Inicialización y actualización de métodos de pago cuando cambia la plataforma
    LaunchedEffect(paymentMethodOptionsStored, servicePlatformOptions, selectedServicePlatform, servicePlatforms, rideId) {
        if (rideId > 0) return@LaunchedEffect

        if (selectedServicePlatform.isBlank()) {
            val preferredDisplay = savedDefaultPlatformStored
                ?.takeIf { it.isNotBlank() }
                ?.let { toPlatformDisplayName(it) }
                ?.let { pref -> servicePlatformOptions.firstOrNull { it.equals(pref, ignoreCase = true) } }
            selectedServicePlatform = preferredDisplay
                ?: if (servicePlatformOptions.isEmpty()) context.getString(R.string.platform_direct) else servicePlatformOptions.first()
        }

        if (paymentMethodOptionsStored.isEmpty()) {
            selectedPaymentMethod = ""
            return@LaunchedEffect
        }

        val currentIsValid = paymentMethodOptionsStored.any { it.equals(selectedPaymentMethod, ignoreCase = true) }
        val isPrematureCancelled = selectedPaymentMethod.equals("Cancelado", ignoreCase = true) &&
            paymentMethodOptionsStored.size > 1 &&
            !paymentMethodOptionsStored.first().equals("Cancelado", ignoreCase = true)
        if (selectedPaymentMethod.isBlank() || !currentIsValid || isPrematureCancelled) {
            val preferredPayment = if (!appliedDefaultPayment) {
                appliedDefaultPayment = true
                savedDefaultPaymentStored
                    ?.takeIf { it.isNotBlank() && !it.equals("Cancelado", ignoreCase = true) }
                    ?.let { pref -> paymentMethodOptionsStored.firstOrNull { it.equals(pref, ignoreCase = true) } }
            } else {
                null
            }
            selectedPaymentMethod = preferredPayment ?: paymentMethodOptionsStored.first()
        }
    }

    LaunchedEffect(platformServiceMode, selectedServicePlatform) {
        when (platformServiceMode) {
            com.moham.taxi.data.model.ServiceMode.METER_ONLY -> selectedServiceType = TaxiRide.SERVICE_TYPE_METER
            com.moham.taxi.data.model.ServiceMode.FIXED_ONLY -> selectedServiceType = TaxiRide.SERVICE_TYPE_FIXED
            else -> {}
        }
    }

    LaunchedEffect(selectedServicePlatform, servicePlatforms) {
        if (!hasPlatformCommission) {
            priceInputMode = context.getString(R.string.label_gross).uppercase()
        }
    }

    // Guardado de carrera
    fun saveTaxiRide() {
        var isValid = true

        if (price.isBlank() || price.toDoubleOrNull() == null || price.toDouble() <= 0) {
            priceError = true
            isValid = false
        }

        if (selectedPaymentMethod.isBlank()) {
            paymentMethodError = true
            isValid = false
        }

        if (currentPhotoPolicy == PaymentMethod.POLICY_MANDATORY && ticketPhotoPath.isNullOrBlank()) {
            ticketPhotoError = true
            isValid = false
        }

        val isSplit = isSplitPayment && splitSecondaryMethod.isNotBlank() && !splitSecondaryMethod.equals(selectedPaymentMethod, ignoreCase = true)
        val splitPrimaryAmount = splitPrimaryPriceText.toDoubleOrNull() ?: 0.0
        val inputPriceVal = price.toDoubleOrNull() ?: 0.0
        val isCancelledInput = selectedPaymentMethod.equals("Cancelado", ignoreCase = true)
        val isNetMode = priceInputMode == context.getString(R.string.label_net).uppercase()
        val previewAmounts = CommissionUtils.calculateSafeRideAmounts(
            inputPrice = inputPriceVal,
            isCancelled = isCancelledInput,
            hasPlatformCommission = hasPlatformCommission,
            isNetInputMode = isNetMode,
            commissionPercent = selectedPlatformCommission,
            vatPercent = selectedPlatformVat,
            useAlternativeMath = selectedPlatform?.useAlternativeMath == true
        )
        val effectiveGrossForSplit = previewAmounts.grossPrice
        val splitSecondaryAmount = if (isSplit) {
            kotlin.math.round((effectiveGrossForSplit - splitPrimaryAmount).coerceAtLeast(0.0) * 100.0) / 100.0
        } else null

        if (isSplitPayment) {
            if (!isSplit || splitPrimaryAmount <= 0.0 || (splitSecondaryAmount ?: 0.0) <= 0.0) {
                splitError = true
                isValid = false
            }
        }

        if (isValid && !isSubmitting) {
            isSubmitting = true

            scope.launch {
                try {
                    val inputPrice = price.toDouble()
                    val isCancelled = selectedPaymentMethod.equals("Cancelado", ignoreCase = true)
                    val tipValue = if (isCancelled) null else tip.toDoubleOrNull()?.takeIf { it > 0.0 }
                    val finalCommission = if (isCancelled) null else selectedPlatformCommission
                    val finalVat = if (isCancelled) null else selectedPlatformVat
                    val safeAmounts = CommissionUtils.calculateSafeRideAmounts(
                        inputPrice = inputPrice,
                        isCancelled = isCancelled,
                        hasPlatformCommission = hasPlatformCommission,
                        isNetInputMode = isNetMode,
                        commissionPercent = finalCommission,
                        vatPercent = finalVat,
                        useAlternativeMath = selectedPlatform?.useAlternativeMath == true
                    )
                    val finalPrice = safeAmounts.grossPrice
                    val finalNetPrice = safeAmounts.netPrice
                    
                    val finalDate = DateUtils.assignProperDate(useDate)
                    val finalRideTime = if (rideTime.matches(Regex("^\\d{2}:\\d{2}$"))) {
                        rideTime
                    } else {
                        timeFormat.format(Date())
                    }

                    val finalRealDate = if (rideId > 0 && existingRealDate != null && existingRealDate!!.time > 0L) {
                        existingRealDate!!
                    } else {
                        val nowCal = Calendar.getInstance()
                        if (finalRideTime.matches(Regex("^\\d{2}:\\d{2}$"))) {
                            val parts = finalRideTime.split(":")
                            val h = parts[0].toIntOrNull()
                            val m = parts[1].toIntOrNull()
                            if (h != null && m != null) {
                                nowCal.set(Calendar.HOUR_OF_DAY, h)
                                nowCal.set(Calendar.MINUTE, m)
                                nowCal.set(Calendar.SECOND, 0)
                                nowCal.set(Calendar.MILLISECOND, 0)
                            }
                        }
                        nowCal.time
                    }

                    val taxiRide = TaxiRide(
                        id = if (rideId > 0) rideId else 0,
                        origin = origin,
                        destination = destination,
                        price = finalPrice,
                        tip = tipValue,
                        netPrice = finalNetPrice,
                        commissionPercentAtTime = if (hasPlatformCommission) finalCommission else null,
                        commissionVatAtTime = if (hasPlatformCommission) finalVat else null,
                        paymentMethod = selectedPaymentMethod,
                        date = finalDate,
                        rideTime = finalRideTime,
                        serviceType = selectedServiceType,
                        servicePlatform = toPlatformStoredName(selectedServicePlatform).ifBlank { directStoredName },
                        ticketPhotoPath = ticketPhotoPath,
                        realDate = finalRealDate,
                        firestoreId = existingFirestoreId,
                        notes = notes.trim().ifBlank { null },
                        isSplitPayment = isSplit,
                        splitSecondaryMethod = if (isSplit) splitSecondaryMethod else null,
                        splitSecondaryPrice = if (isSplit) splitSecondaryAmount else null,
                        isSynced = false
                    )

                    if (rideId > 0) {
                        taxiRideViewModel.updateSuspend(taxiRide)
                    } else {
                        taxiRideViewModel.insertSuspend(taxiRide)
                        smartDefaultPrefs.edit().apply {
                            putString("last_platform", taxiRide.servicePlatform)
                            if (!isCancelled) {
                                putString("last_payment", taxiRide.paymentMethod)
                            }
                            apply()
                        }
                    }

                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh_data", true)
                    navController.popBackStack()

                    val message = if (rideId > 0) context.getString(R.string.ride_updated_success) else context.getString(R.string.ride_saved_success)
                    snackbarHostState.showSnackbar(message)
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("${context.getString(R.string.error)}: ${e.message}")
                    isSubmitting = false
                }
            }
        }
    }

    val saveAndCameraButtons = @Composable {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón Guardar principal
            Button(
                onClick = {
                    focusManager.clearFocus()
                    if (!isSubmitting) {
                        saveTaxiRide()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = brandAccent,
                    contentColor = Color.White
                ),
                enabled = !isSubmitting,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = stringResource(R.string.save),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSubmitting) {
                            stringResource(R.string.saving)
                        } else if (rideId > 0) {
                            stringResource(R.string.update_upper)
                        } else {
                            stringResource(R.string.save_upper)
                        },
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Botón de Cámara secundario: Oculto si la política es Sin foto ticket
            if (currentPhotoPolicy != PaymentMethod.POLICY_NO_PHOTO) {
                val isPhotoMandatory = currentPhotoPolicy == PaymentMethod.POLICY_MANDATORY
                val isPhotoPresent = ticketPhotoPath != null
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CarreraColors.Surface)
                        .border(
                            1.dp,
                            if (ticketPhotoError && !isPhotoPresent) MaterialTheme.colorScheme.error else if (isPhotoMandatory && !isPhotoPresent) brandAccent.copy(alpha = 0.5f) else CarreraColors.BorderSubtle,
                            RoundedCornerShape(16.dp)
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
                        imageVector = if (isPhotoPresent) Icons.Default.CheckCircle else Icons.Default.PhotoCamera,
                        contentDescription = "Cámara",
                        tint = if (isPhotoPresent) brandAccent else if (ticketPhotoError && !isPhotoPresent) MaterialTheme.colorScheme.error else CarreraColors.OnBackground,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = CarreraColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CarreraColors.Background)
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            ) {
                HorizontalDivider(color = CarreraColors.DividerSubtle, thickness = 1.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    saveAndCameraButtons()
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CarreraColors.Background)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                    })
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
                    .widthIn(max = 480.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            focusManager.clearFocus()
                        })
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                val lifecycleOwner = LocalLifecycleOwner.current
                var closeTriggered by remember { mutableStateOf(false) }
                var showTimeEditor by remember { mutableStateOf(false) }

                val timePill = @Composable {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CarreraColors.Surface)
                            .border(
                                width = 1.dp,
                                color = if (showTimeEditor) brandAccent.copy(alpha = 0.6f) else CarreraColors.BorderSubtle,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                focusManager.clearFocus()
                                showTimeEditor = !showTimeEditor
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = "Hora",
                            tint = if (showTimeEditor) brandAccent else CarreraColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = rideTime.ifBlank { "HH:mm" },
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CarreraColors.OnBackground,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }

                // 1. TOPBAR MINIMALISTA: Hora compacta y botón cerrar seguro
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (rideId > 0) {
                        Text(
                            text = stringResource(R.string.edit_ride_title),
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CarreraColors.OnBackground
                            ),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        timePill()
                    } else {
                        timePill()
                    }
                    IconButton(
                        onClick = {
                            if (closeTriggered) return@IconButton
                            if (!lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                                return@IconButton
                            }
                            focusManager.clearFocus()
                            if (rideId <= 0 && (price.toDoubleOrNull() ?: 0.0) > 0.0) {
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
                            tint = CarreraColors.OnBackground
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showTimeEditor,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LabeledTextField(
                            label = stringResource(R.string.time),
                            value = rideTime,
                            onValueChange = { newValue ->
                                if (newValue.isEmpty() || (newValue.length <= 5 && newValue.matches(Regex("^\\d{0,2}:?\\d{0,2}$")))) {
                                    rideTime = newValue
                                }
                            },
                            placeholder = "HH:mm",
                            icon = Icons.Filled.AccessTime,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                            isSubtle = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Aviso si la fecha es distinta a la actual
                if (!isToday) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFFFFB300).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(1.dp, Color(0xFFFFB300).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = stringResource(R.string.warning),
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.warning_date_mismatch, formattedDate),
                            color = CarreraColors.OnBackground,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // 2. PRECIO DE LA CARRERA
                val currencySymbol = remember { CurrencyUtils.getCurrencySymbol() }
                LabeledTextField(
                    label = stringResource(R.string.ride_price_label),
                    value = price,
                    onValueChange = { newValue ->
                        val normalized = newValue.replace(',', '.')
                        if (normalized.isEmpty() || normalized.matches(Regex("^\\d*\\.?\\d*$"))) {
                            price = normalized
                            priceError = false
                        }
                    },
                    placeholder = "0.00",
                    suffixText = currencySymbol,
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            if (!isSubmitting && (price.toDoubleOrNull() ?: 0.0) > 0.0) {
                                saveTaxiRide()
                            }
                        }
                    ),
                    isError = priceError,
                    focusRequester = priceFocusRequester,
                    isLarge = true
                )

                if (priceError) {
                    Text(
                        text = stringResource(R.string.error_valid_price),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))



                // 7. SECCIÓN TIPO DE SERVICIO (Dos chips grandes)
                if (serviceTypeOptions.size > 1) {
                    Text(
                        text = stringResource(R.string.service_label),
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = CarreraColors.TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )

                    val selectedServiceTypeLabel = when (selectedServiceType) {
                        TaxiRide.SERVICE_TYPE_FIXED -> stringResource(R.string.option_fixed_price)
                        else -> stringResource(R.string.option_taximeter)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        serviceTypeOptions.forEach { optionLabel ->
                            val optionServiceType = when (optionLabel) {
                                stringResource(R.string.option_fixed_price) -> TaxiRide.SERVICE_TYPE_FIXED
                                else -> TaxiRide.SERVICE_TYPE_METER
                            }
                            ChoiceChip(
                                label = optionLabel,
                                selected = selectedServiceType == optionServiceType,
                                onClick = { selectedServiceType = optionServiceType },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 5. SECCIÓN PLATAFORMA (Chips limitados a 3 con opción 'Otros')
                Text(
                    text = stringResource(R.string.label_platform),
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = CarreraColors.TextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                val firstThreePlatforms = servicePlatformOptions.take(3)
                val isSelectedPlatformInFirstThree = firstThreePlatforms.any { it.equals(selectedServicePlatform, ignoreCase = true) }
                val autoExpandPlatforms = remember(selectedServicePlatform, servicePlatformOptions) {
                    !isSelectedPlatformInFirstThree && servicePlatformOptions.size > 3
                }
                var userToggledPlatforms by remember { mutableStateOf(false) }
                val showAllP = autoExpandPlatforms || userToggledPlatforms || servicePlatformOptions.size <= 3

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val platformsToRender = if (showAllP) servicePlatformOptions else firstThreePlatforms
                    platformsToRender.forEach { platformName ->
                        ChoiceChip(
                            label = platformName,
                            selected = selectedServicePlatform.equals(platformName, ignoreCase = true),
                            onClick = { selectedServicePlatform = platformName }
                        )
                    }
                    if (!showAllP && servicePlatformOptions.size > 3) {
                        ChoiceChip(
                            label = stringResource(R.string.expense_type_other),
                            selected = false,
                            onClick = { userToggledPlatforms = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 6. SECCIÓN MÉTODO DE PAGO
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.label_payment_method),
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = CarreraColors.TextSecondary
                        )
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSplitPayment) brandAccent.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable {
                                isSplitPayment = !isSplitPayment
                                splitError = false
                                if (isSplitPayment && splitSecondaryMethod.isBlank()) {
                                    val sec = paymentMethodOptionsStored.firstOrNull { !it.equals(selectedPaymentMethod, ignoreCase = true) }
                                    if (sec != null) splitSecondaryMethod = sec
                                    val currentP = price.toDoubleOrNull() ?: 0.0
                                    if (splitPrimaryPriceText.isBlank() && currentP > 0.0) {
                                        splitPrimaryPriceText = String.format(Locale.US, "%.2f", currentP * 0.66)
                                    }
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = brandAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isSplitPayment) stringResource(R.string.split_payment_active) else stringResource(R.string.split_payment_action),
                            color = brandAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    paymentMethodOptionsDisplay.forEach { paymentName ->
                        val storedName = paymentMethodDisplayToStored[paymentName] ?: paymentName
                        val isCancelled = storedName.equals("Cancelado", ignoreCase = true) ||
                                storedName.equals("Cancelada", ignoreCase = true) ||
                                storedName.equals("Rechazado", ignoreCase = true) ||
                                paymentName.equals(cancelledLabel, ignoreCase = true)
                        ChoiceChip(
                            label = paymentName,
                            selected = selectedPaymentMethod.equals(storedName, ignoreCase = true),
                            selectedColor = if (isCancelled) CarreraColors.RedPrimary else brandAccent,
                            selectedContentColor = Color.White,
                            onClick = {
                                selectedPaymentMethod = storedName
                                paymentMethodError = false
                                ticketPhotoError = false
                                if (isSplitPayment && splitSecondaryMethod.equals(storedName, ignoreCase = true)) {
                                    val alt = paymentMethodOptionsStored.firstOrNull { !it.equals(storedName, ignoreCase = true) }
                                    if (alt != null) splitSecondaryMethod = alt
                                }
                            }
                        )
                    }
                }

                // Tarjeta interactiva de Pago Dividido con auto-cálculo
                if (isSplitPayment) {
                    val inputP = price.toDoubleOrNull() ?: 0.0
                    val primP = splitPrimaryPriceText.toDoubleOrNull() ?: 0.0
                    val remP = (inputP - primP).coerceAtLeast(0.0)
                    val remPStr = String.format(Locale.US, "%.2f", remP)

                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CarreraColors.Surface, RoundedCornerShape(16.dp))
                            .border(1.dp, CarreraColors.BorderSubtle, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .background(brandAccent.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SwapHoriz,
                                        contentDescription = null,
                                        tint = brandAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.split_payment_title),
                                        style = TextStyle(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CarreraColors.OnBackground
                                        )
                                    )
                                    Text(
                                        text = stringResource(R.string.split_payment_subtitle),
                                        style = TextStyle(
                                            fontSize = 11.sp,
                                            color = CarreraColors.TextSecondary
                                        )
                                    )
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { isSplitPayment = false }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.split_payment_remove),
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = CarreraColors.TextSecondary
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.split_payment_primary_label, selectedPaymentMethod),
                            color = CarreraColors.TextSecondary,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LabeledTextField(
                            label = "",
                            value = splitPrimaryPriceText,
                            onValueChange = { newValue ->
                                val normalized = newValue.replace(',', '.')
                                if (normalized.isEmpty() || normalized.matches(Regex("^\\d*\\.?\\d*$"))) {
                                    splitPrimaryPriceText = normalized
                                    splitError = false
                                }
                            },
                            placeholder = "0.00",
                            suffixText = currencySymbol,
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next,
                            cornerRadius = 12
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.split_payment_secondary_label, splitSecondaryMethod),
                                color = CarreraColors.TextSecondary,
                                fontSize = 11.sp
                            )
                            Box(
                                modifier = Modifier
                                    .background(brandAccent.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                    .border(1.dp, brandAccent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "$remPStr $currencySymbol",
                                    style = TextStyle(
                                        color = brandAccent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            paymentMethodOptionsDisplay
                                .filter { display ->
                                    val stored = paymentMethodDisplayToStored[display] ?: display
                                    !stored.equals(selectedPaymentMethod, ignoreCase = true)
                                }
                                .forEach { paymentName ->
                                    val storedName = paymentMethodDisplayToStored[paymentName] ?: paymentName
                                    val isCancelled = storedName.equals("Cancelado", ignoreCase = true) ||
                                            storedName.equals("Cancelada", ignoreCase = true) ||
                                            storedName.equals("Rechazado", ignoreCase = true) ||
                                            paymentName.equals(cancelledLabel, ignoreCase = true)
                                    ChoiceChip(
                                        label = paymentName,
                                        selected = splitSecondaryMethod.equals(storedName, ignoreCase = true),
                                        selectedColor = if (isCancelled) CarreraColors.RedPrimary else brandAccent,
                                        selectedContentColor = Color.White,
                                        onClick = {
                                            splitSecondaryMethod = storedName
                                            splitError = false
                                        }
                                    )
                                }
                        }

                        if (splitError) {
                            Text(
                                text = stringResource(R.string.split_payment_error),
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }

                if (paymentMethodError) {
                    Text(
                        text = stringResource(R.string.error_select_payment),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }

                if (ticketPhotoError && currentPhotoPolicy == PaymentMethod.POLICY_MANDATORY && ticketPhotoPath.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.error_ticket_photo_required),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Selector de Bruto/Neto si la plataforma tiene comisión
                if (hasPlatformCommission) {
                    Text(
                        text = stringResource(R.string.label_amount_with_commission),
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = CarreraColors.TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChoiceChip(
                            label = stringResource(R.string.label_gross),
                            selected = priceInputMode == context.getString(R.string.label_gross).uppercase(),
                            onClick = { priceInputMode = context.getString(R.string.label_gross).uppercase() },
                            modifier = Modifier.weight(1f)
                        )
                        ChoiceChip(
                            label = stringResource(R.string.label_net),
                            selected = priceInputMode == context.getString(R.string.label_net).uppercase(),
                            onClick = { priceInputMode = context.getString(R.string.label_net).uppercase() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 8. ACORDEÓN UNIFICADO: OPCIONALES (Ruta, Propina, Notas)
                val optionalsSummary = remember(origin, destination, tip, notes) {
                    val parts = mutableListOf<String>()
                    if (origin.isNotEmpty() && destination.isNotEmpty()) {
                        parts.add("$origin → $destination")
                    } else if (origin.isNotEmpty()) {
                        parts.add(origin)
                    } else if (destination.isNotEmpty()) {
                        parts.add(destination)
                    }
                    val t = tip.toDoubleOrNull()
                    if (t != null && t > 0.0) {
                        parts.add("+$tip $currencySymbol")
                    }
                    if (notes.isNotBlank()) {
                        parts.add("Con nota")
                    }
                    parts.joinToString(" · ")
                }

                ExpandableSection(
                    title = stringResource(R.string.optionals_accordion_title),
                    icon = Icons.Default.Tune,
                    summary = optionalsSummary,
                    isExpanded = isOptionalsExpanded,
                    onToggle = { isOptionalsExpanded = !isOptionalsExpanded }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 1. Ruta
                        Column {
                            Text(
                                text = stringResource(R.string.label_route),
                                color = CarreraColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            LabeledTextField(
                                label = "",
                                value = origin,
                                onValueChange = { origin = it },
                                placeholder = stringResource(R.string.ride_origin),
                                icon = Icons.Default.MyLocation,
                                cornerRadius = 12
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LabeledTextField(
                                label = "",
                                value = destination,
                                onValueChange = { destination = it },
                                placeholder = stringResource(R.string.ride_destination),
                                icon = Icons.Default.Flag,
                                cornerRadius = 12
                            )
                        }

                        // 2. Propina
                        Column {
                            Text(
                                text = stringResource(R.string.tip),
                                color = CarreraColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            LabeledTextField(
                                label = "",
                                value = tip,
                                onValueChange = { newValue ->
                                    val normalized = newValue.replace(',', '.')
                                    if (normalized.isEmpty() || normalized.matches(Regex("^\\d*\\.?\\d*$"))) {
                                        tip = normalized
                                    }
                                },
                                placeholder = "0.00",
                                suffixText = currencySymbol,
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next,
                                cornerRadius = 12
                            )
                        }

                        // 3. Notas
                        Column {
                            Text(
                                text = stringResource(R.string.label_notes_observations),
                                color = CarreraColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            LabeledTextField(
                                label = "",
                                value = notes,
                                onValueChange = { notes = it },
                                placeholder = stringResource(R.string.label_notes_observations),
                                icon = Icons.Default.Description,
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done,
                                cornerRadius = 12
                            )
                        }
                    }
                }

                // Total de carrera + propina
                val totalText = remember(price, tip, currencySymbol) {
                    val p = price.toDoubleOrNull() ?: 0.0
                    val t = tip.toDoubleOrNull() ?: 0.0
                    if (p > 0.0 && t > 0.0) {
                        String.format(Locale.US, "%.2f %s", p + t, currencySymbol)
                    } else {
                        ""
                    }
                }
                
                if (totalText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CarreraColors.Surface, RoundedCornerShape(16.dp))
                            .border(1.dp, CarreraColors.BorderSubtle, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.total_ride_plus_tip),
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = CarreraColors.TextSecondary
                            )
                        )
                        Text(
                            text = totalText,
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = CarreraColors.OnBackground,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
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

/**
 * Componente para secciones expandibles y animadas (Ruta y Propina)
 */
@Composable
fun ExpandableSection(
    title: String,
    icon: ImageVector,
    summary: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "rotation"
    )

    val focusManager = LocalFocusManager.current
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CarreraColors.Surface)
                .border(1.dp, CarreraColors.BorderSubtle, RoundedCornerShape(16.dp))
                .clickable {
                    focusManager.clearFocus()
                    onToggle()
                }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CarreraColors.OnBackground,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = CarreraColors.OnBackground
                ),
                modifier = Modifier.weight(1f)
            )
            if (!isExpanded && summary.isNotEmpty()) {
                Text(
                    text = summary,
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = CarreraColors.TextSecondary
                    ),
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = if (isExpanded) "Contraer" else "Expandir",
                tint = CarreraColors.TextSecondary,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer(rotationZ = rotationState)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                content()
            }
        }
    }
}

/**
 * Chip de selección única personalizado con la paleta de colores indicada
 */
@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = LocalTaxiColors.current.brandButton,
    selectedContentColor: Color = Color.White
) {
    val focusManager = LocalFocusManager.current
    val backgroundColor = if (selected) selectedColor else CarreraColors.Surface
    val contentColor = if (selected) selectedContentColor else CarreraColors.OnBackground
    val borderModifier = if (selected) {
        Modifier
    } else {
        Modifier.border(1.dp, CarreraColors.BorderSubtle, RoundedCornerShape(16.dp))
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .then(borderModifier)
            .clickable {
                focusManager.clearFocus()
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = contentColor
            )
        )
    }
}

/**
 * Campo de texto personalizado con borde, fondo y diseño adaptativo
 */
@Composable
fun LabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    cornerRadius: Int = 16,
    isSubtle: Boolean = false,
    isLarge: Boolean = false,
    suffixText: String? = null,
    focusRequester: FocusRequester? = null,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    Column(modifier = modifier) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = TextStyle(
                    fontSize = if (isSubtle) 12.sp else 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSubtle) CarreraColors.TextSecondary.copy(alpha = 0.7f) else CarreraColors.TextSecondary
                ),
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        val useTabular = isLarge || keyboardType == KeyboardType.Decimal || keyboardType == KeyboardType.Number
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = TextStyle(
                fontSize = if (isLarge) 28.sp else if (isSubtle) 14.sp else 16.sp,
                fontWeight = if (isLarge) FontWeight.Bold else FontWeight.Medium,
                color = if (isSubtle) CarreraColors.OnBackground.copy(alpha = 0.8f) else CarreraColors.OnBackground,
                fontFeatureSettings = if (useTabular) "tnum" else null
            ),
            cursorBrush = SolidColor(LocalTaxiColors.current.brandButton),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = keyboardActions,
            singleLine = isLarge || keyboardType == KeyboardType.Decimal || keyboardType == KeyboardType.Number,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSubtle) Color.Transparent else CarreraColors.Surface,
                            RoundedCornerShape(cornerRadius.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isError) MaterialTheme.colorScheme.error else if (isSubtle) CarreraColors.BorderSubtle.copy(alpha = 0.6f) else CarreraColors.BorderSubtle,
                            shape = RoundedCornerShape(cornerRadius.dp)
                        )
                        .padding(
                            horizontal = if (isLarge) 18.dp else if (isSubtle) 12.dp else 16.dp,
                            vertical = if (isLarge) 18.dp else if (isSubtle) 10.dp else 14.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSubtle) CarreraColors.TextSecondary.copy(alpha = 0.6f) else CarreraColors.TextSecondary,
                            modifier = Modifier.size(if (isSubtle) 18.dp else 20.dp)
                        )
                        Spacer(modifier = Modifier.width(if (isSubtle) 8.dp else 12.dp))
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = TextStyle(
                                    fontSize = if (isLarge) 28.sp else if (isSubtle) 14.sp else 16.sp,
                                    fontWeight = if (isLarge) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSubtle) CarreraColors.TextSecondary.copy(alpha = 0.5f) else CarreraColors.TextSecondary,
                                    fontFeatureSettings = if (useTabular) "tnum" else null
                                )
                            )
                        }
                        innerTextField()
                    }
                    if (suffixText != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = suffixText,
                            style = TextStyle(
                                fontSize = if (isLarge) 22.sp else if (isSubtle) 14.sp else 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSubtle) CarreraColors.TextSecondary.copy(alpha = 0.6f) else CarreraColors.TextSecondary
                            )
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        )
    }
}

