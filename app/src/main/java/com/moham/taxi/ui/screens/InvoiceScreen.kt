package com.moham.taxi.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.moham.taxi.ui.components.TaxiTopAppBar
import com.moham.taxi.ui.theme.LocalTaxiColors
import com.moham.taxi.ui.theme.tabular
import com.moham.taxi.R
import com.moham.taxi.ui.navigation.AppScreens
import kotlinx.coroutines.launch
import com.moham.taxi.GestionTaxiApplication
import java.text.SimpleDateFormat
import java.util.*
import android.content.Intent
import androidx.core.content.FileProvider
import com.moham.taxi.utils.InvoicePdfGenerator
import com.moham.taxi.utils.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.ui.graphics.Color
import android.widget.Toast
import android.app.TimePickerDialog
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen(navController: NavController) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val application = context.applicationContext as GestionTaxiApplication
    val scope = rememberCoroutineScope()
    val billingDataFlow = application.getBillingData().collectAsStateWithLifecycle(initialValue = com.moham.taxi.BillingData("", "", "", "", "", ""))
    val lastInvoiceNumber by application.getLastInvoiceNumber().collectAsStateWithLifecycle(initialValue = 0)

    // Configurar el manejo del botón Atrás para volver a la pantalla Otras opciones
    BackHandler {
        navController.navigate(AppScreens.Other.route) {
            popUpTo(AppScreens.Other.route) {
                inclusive = false
            }
            launchSingleTop = true
            // Las animaciones se manejan en AppNavigation.kt
        }
    }

    // Comprobar si los datos de facturación están completos
    val billingData = billingDataFlow.value
    val billingComplete = billingData.name.isNotBlank() && billingData.nif.isNotBlank() && billingData.license.isNotBlank() && billingData.street.isNotBlank() && billingData.city.isNotBlank() && billingData.postalCode.isNotBlank()

    // Datos de la factura
    var origin by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var clientNif by remember { mutableStateOf("") }
    var clientAddress by remember { mutableStateOf("") }
    var showSummary by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var generatedPdfFile by remember { mutableStateOf<File?>(null) }
    var isGeneratingPdf by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var invoiceNumberInput by remember { mutableStateOf("") }
    val invoiceNumber by remember { derivedStateOf { invoiceNumberInput.toIntOrNull() ?: 0 } }

    // Formateadores de fecha y hora
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val initialCalendar = remember { Calendar.getInstance() }
    var selectedDate by remember { mutableStateOf(initialCalendar.time) }
    var selectedHour by remember { mutableStateOf(initialCalendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableStateOf(initialCalendar.get(Calendar.MINUTE)) }
    var showDatePicker by remember { mutableStateOf(false) }
    val formattedDate = remember(selectedDate) { dateFormat.format(selectedDate) }
    val formattedTime = remember(selectedHour, selectedMinute) { String.format("%02d:%02d", selectedHour, selectedMinute) }

    LaunchedEffect(lastInvoiceNumber) {
        if (invoiceNumberInput.isEmpty()) {
            invoiceNumberInput = (lastInvoiceNumber + 1).toString()
        }
    }

    // Cálculo del IVA
    val totalAmount = amount.toDoubleOrNull() ?: 0.0
    val baseAmount = totalAmount / 1.10  // Base imponible = Total / 1.10
    val ivaAmount = totalAmount - baseAmount   // IVA = Total - Base

    fun generateAndSharePdf() {
        scope.launch {
            try {
                isGeneratingPdf = true
                errorMessage = null
                val pdfGenerator = InvoicePdfGenerator(context)
                val file = withContext(Dispatchers.IO) {
                    pdfGenerator.generateInvoice(
                        billingData = billingData,
                        clientName = clientName,
                        clientNif = clientNif,
                        clientAddress = clientAddress,
                        origin = origin,
                        destination = destination,
                        invoiceNumber = invoiceNumber,
                        totalAmount = totalAmount,
                        baseAmount = baseAmount,
                        ivaAmount = ivaAmount,
                        date = formattedDate,
                        time = formattedTime
                    )
                }
                generatedPdfFile = file
                application.saveLastInvoiceNumber(invoiceNumber)
                invoiceNumberInput = (invoiceNumber + 1).toString()
                isGeneratingPdf = false
                Toast.makeText(context, context.getString(R.string.pdf_generated_success), Toast.LENGTH_SHORT).show()
                showShareDialog = true
            } catch (e: Exception) {
                isGeneratingPdf = false
                errorMessage = context.getString(R.string.pdf_generation_error, e.message)
                Toast.makeText(context, context.getString(R.string.pdf_generation_error, e.message), Toast.LENGTH_LONG).show()
            }
        }
    }

    fun sharePdf() {
        try {
            generatedPdfFile?.let { file ->
                if (!file.exists()) {
                    Toast.makeText(context, context.getString(R.string.pdf_not_found), Toast.LENGTH_SHORT).show()
                    return
                }
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_invoice_title)))
            } ?: run {
                Toast.makeText(context, context.getString(R.string.pdf_no_file), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, context.getString(R.string.pdf_share_error_msg, e.message), Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            TaxiTopAppBar(
                title = stringResource(R.string.invoice_title),
                navController = navController
            )
        },
        bottomBar = {
            if (billingComplete && !showSummary) {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    showSummary = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LocalTaxiColors.current.brandButton,
                                    contentColor = Color.White
                                ),
                                enabled = origin.isNotBlank() && destination.isNotBlank() && amount.isNotBlank() && clientName.isNotBlank() && clientNif.isNotBlank() && clientAddress.isNotBlank() && invoiceNumber > 0
                            ) {
                                Text(stringResource(R.string.generate_invoice_button), fontWeight = FontWeight.SemiBold)
                            }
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
                .pointerInput(Unit) {
                    detectTapGestures { focusManager.clearFocus() }
                }
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!billingComplete) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.invoice_billing_data_missing),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { navController.navigate(com.moham.taxi.ui.navigation.AppScreens.BillingData.route) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(stringResource(R.string.go_to_billing_data))
                        }
                    }
                }
            } else if (!showSummary) {
                // Tarjeta 1: Datos de factura
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.invoice_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = invoiceNumberInput,
                            onValueChange = { newValue ->
                                if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                                    invoiceNumberInput = newValue
                                }
                            },
                            label = { Text(stringResource(R.string.invoice_number_label)) },
                            textStyle = MaterialTheme.typography.bodyLarge.tabular,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = formattedDate,
                                onValueChange = {},
                                label = { Text(stringResource(R.string.date)) },
                                textStyle = MaterialTheme.typography.bodyMedium.tabular,
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = { showDatePicker = true }) {
                                        Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.date))
                                    }
                                }
                            )
                            OutlinedTextField(
                                value = formattedTime,
                                onValueChange = {},
                                label = { Text(stringResource(R.string.time)) },
                                textStyle = MaterialTheme.typography.bodyMedium.tabular,
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            TimePickerDialog(
                                                context,
                                                { _, hour, minute ->
                                                    selectedHour = hour
                                                    selectedMinute = minute
                                                    val calendar = Calendar.getInstance().apply {
                                                        time = selectedDate
                                                        set(Calendar.HOUR_OF_DAY, hour)
                                                        set(Calendar.MINUTE, minute)
                                                    }
                                                    selectedDate = calendar.time
                                                },
                                                selectedHour,
                                                selectedMinute,
                                                true
                                            ).show()
                                        }
                                    ) {
                                        Icon(Icons.Filled.Schedule, contentDescription = stringResource(R.string.time))
                                    }
                                }
                            )
                        }
                    }
                }

                // Tarjeta 2: Datos del servicio e importe
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.amount),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = origin,
                            onValueChange = { origin = it },
                            label = { Text(stringResource(R.string.ride_origin)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = destination,
                            onValueChange = { destination = it },
                            label = { Text(stringResource(R.string.ride_destination)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { newValue ->
                                // Permitir entrada de números decimales
                                if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                                    amount = newValue
                                }
                            },
                            label = { Text(stringResource(R.string.amount)) },
                            textStyle = MaterialTheme.typography.bodyLarge.tabular,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Tarjeta 3: Datos del cliente
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.client_name_label),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = clientName,
                            onValueChange = { clientName = it },
                            label = { Text(stringResource(R.string.client_name_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = clientNif,
                            onValueChange = { clientNif = it },
                            label = { Text(stringResource(R.string.client_nif_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = clientAddress,
                            onValueChange = { clientAddress = it },
                            label = { Text(stringResource(R.string.client_address_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                // Resumen de la factura
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(stringResource(R.string.invoice_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stringResource(R.string.invoice_number_display, invoiceNumber), style = MaterialTheme.typography.bodyMedium.tabular)
                        Text("${stringResource(R.string.date)}: $formattedDate", style = MaterialTheme.typography.bodyMedium.tabular)
                        Text("${stringResource(R.string.time)}: $formattedTime", style = MaterialTheme.typography.bodyMedium.tabular)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(stringResource(R.string.owner_label, billingData.name))
                        Text(stringResource(R.string.nif_display, billingData.nif))
                        Text(stringResource(R.string.license_label, billingData.license))
                        Text(
                            stringResource(
                                R.string.address_label,
                                "${billingData.street}, ${billingData.city}, ${stringResource(R.string.postal_code_short, billingData.postalCode)}"
                            )
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                        )
                        Text(stringResource(R.string.client_label, clientName))
                        Text(stringResource(R.string.nif_cif_display, clientNif))
                        Text(stringResource(R.string.address_display, clientAddress))
                        Text(stringResource(R.string.origin_display, origin))
                        Text(stringResource(R.string.destination_display, destination))
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                        )
                        Text(stringResource(R.string.base_amount_label, String.format("%.2f", baseAmount)), style = MaterialTheme.typography.bodyMedium.tabular)
                        Text(stringResource(R.string.vat_amount_label, String.format("%.2f", ivaAmount)), style = MaterialTheme.typography.bodyMedium.tabular)
                        Text(
                            stringResource(R.string.total_amount_label, String.format("%.2f", totalAmount)),
                            style = MaterialTheme.typography.titleMedium.tabular,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                // Mostrar mensaje de error si existe
                errorMessage?.let { message ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(
                            text = message,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { generateAndSharePdf() },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LocalTaxiColors.current.brandButton,
                            contentColor = Color.White
                        ),
                        enabled = !isGeneratingPdf
                    ) {
                        if (isGeneratingPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.generating_pdf))
                        } else {
                            Icon(Icons.Default.Description, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.generate_pdf_button))
                        }
                    }
                    Button(
                        onClick = { showShareDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        enabled = generatedPdfFile != null && !isGeneratingPdf
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.share_button))
                    }
                }
                OutlinedButton(
                    onClick = { showSummary = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.edit))
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.dateToUtcStartOfDayMillis(selectedDate)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val calendar = Calendar.getInstance().apply {
                                time = DateUtils.utcStartOfDayMillisToLocalDate(millis)
                                set(Calendar.HOUR_OF_DAY, selectedHour)
                                set(Calendar.MINUTE, selectedMinute)
                            }
                            selectedDate = calendar.time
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
                    selectedDayContainerColor = LocalTaxiColors.current.brandButton,
                    selectedDayContentColor = Color.White,
                    todayContentColor = MaterialTheme.colorScheme.primary,
                    todayDateBorderColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }

    if (showShareDialog && generatedPdfFile != null) {
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text(stringResource(R.string.share_invoice_title)) },
            text = { Text(stringResource(R.string.share_invoice_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        sharePdf()
                        showShareDialog = false
                    }
                ) {
                    Text(stringResource(R.string.share_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
