package com.moham.taxi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.moham.taxi.GestionTaxiApplication
import com.moham.taxi.R
import com.moham.taxi.data.model.TaxiRide
import com.moham.taxi.ui.components.InlineTicketPhoto
import com.moham.taxi.ui.components.TaxiTopAppBar
import com.moham.taxi.ui.components.formatCurrency
import com.moham.taxi.ui.navigation.AppScreens
import com.moham.taxi.ui.theme.DarkBackground
import com.moham.taxi.ui.theme.DarkCard
import com.moham.taxi.ui.theme.LocalTaxiColors
import com.moham.taxi.ui.theme.tabular
import com.moham.taxi.ui.viewmodel.TaxiRideViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxiRideDetailScreen(
    navController: NavHostController,
    rideId: Long
) {
    val context = LocalContext.current
    val application = context.applicationContext as GestionTaxiApplication
    val scope = rememberCoroutineScope()
    
    val taxiRideViewModel: TaxiRideViewModel = viewModel(
        factory = TaxiRideViewModel.TaxiRideViewModelFactory(
            repository = application.taxiRideRepository
        )
    )
    
    var ride by remember { mutableStateOf<TaxiRide?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(rideId) {
        if (rideId > 0) {
            ride = taxiRideViewModel.getTaxiRideById(rideId)
        }
    }

    val cashLabel = stringResource(R.string.payment_cash)
    val cardLabel = stringResource(R.string.payment_card)
    val appLabel = stringResource(R.string.payment_via_app)
    val subscribersLabel = stringResource(R.string.payment_subscribers)
    val pendingLabel = stringResource(R.string.payment_pending)
    val directLabel = stringResource(R.string.platform_direct)

    fun translatePaymentMethod(method: String): String {
        val lower = method.trim().lowercase()
        return when {
            lower == "efectivo" || lower == "cash" -> cashLabel
            lower == "tarjeta" || lower == "card" -> cardLabel
            lower.replace(" ", "") == "viaapp" || lower == "via app" -> appLabel
            lower == "abonados" || lower == "subscribers" || lower == "account" -> subscribersLabel
            lower == "pendientes" || lower == "pending" -> pendingLabel
            else -> method
        }
    }

    fun translatePlatform(platform: String): String {
        val lower = platform.trim().lowercase()
        return when {
            lower == "directo" || lower == "direct" -> directLabel
            else -> platform
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TaxiTopAppBar(
                title = stringResource(R.string.rides_title),
                navController = navController,
                containerColor = DarkBackground
            )
        },
        bottomBar = {
            ride?.let { currentRide ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkBackground)
                        .navigationBarsPadding()
                ) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        thickness = 1.dp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDeleteConfirmDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.delete), fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = {
                                val route = AppScreens.TaxiRideForm.createRouteWithDateAndId(currentRide.date.time, currentRide.id)
                                navController.navigate(route)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LocalTaxiColors.current.brandButton,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.edit), color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            ride?.let { currentRide ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Tarjeta Hero: fecha/hora + importe principal tabular
                    val isOutOfDay = currentRide.realDate.time > 0L && com.moham.taxi.utils.DateUtils.isDifferentDay(currentRide.realDate, currentRide.date)
                    val dateStr = com.moham.taxi.utils.DateUtils.formatDate(currentRide.date, "dd/MM/yyyy")
                    val timePart = if (isOutOfDay && currentRide.rideTime.isNotBlank()) {
                        "${com.moham.taxi.utils.DateUtils.getShortDayName(currentRide.realDate)} ${currentRide.rideTime}"
                    } else {
                        currentRide.rideTime
                    }
                    val dateTimeStr = if (timePart.isNotBlank()) "$dateStr  $timePart" else dateStr

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = dateTimeStr,
                            style = MaterialTheme.typography.bodyMedium.tabular,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val hasCommission = currentRide.netPrice != null && currentRide.netPrice != currentRide.price
                            if (hasCommission) {
                                Text(
                                    text = formatCurrency(currentRide.price),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 15.sp,
                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                                    style = LocalTextStyle.current.tabular
                                )
                            }
                            val displayPrice = currentRide.netPrice ?: currentRide.price
                            Text(
                                text = formatCurrency(displayPrice),
                                color = Color(0xFF4CD07D),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                style = LocalTextStyle.current.tabular
                            )
                        }
                    }

                    // Tarjeta de detalles ordenada
                    val hasOrigin = currentRide.origin.isNotBlank()
                    val hasDestination = currentRide.destination.isNotBlank()
                    val routeText = if (hasOrigin && hasDestination) {
                        "${currentRide.origin.trim()} → ${currentRide.destination.trim()}"
                    } else if (hasOrigin) {
                        currentRide.origin.trim()
                    } else if (hasDestination) {
                        currentRide.destination.trim()
                    } else {
                        null
                    }
                    val paymentMethodText = if (currentRide.isSplitPayment && !currentRide.splitSecondaryMethod.isNullOrBlank()) {
                        val secPrice = currentRide.splitSecondaryPrice ?: 0.0
                        val primPrice = (currentRide.price - secPrice).coerceAtLeast(0.0)
                        "${translatePaymentMethod(currentRide.paymentMethod)} (${String.format(java.util.Locale.US, "%.2f", primPrice)}€) + ${translatePaymentMethod(currentRide.splitSecondaryMethod)} (${String.format(java.util.Locale.US, "%.2f", secPrice)}€)"
                    } else {
                        translatePaymentMethod(currentRide.paymentMethod)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val platform = currentRide.servicePlatform?.takeIf { it.isNotBlank() }
                        if (platform != null) {
                            Text(
                                text = translatePlatform(platform).uppercase(),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }

                        Text(
                            text = stringResource(R.string.paid_via, paymentMethodText),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp
                        )

                        if (routeText != null) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            Text(
                                text = routeText,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp
                            )
                        }

                        if (!currentRide.notes.isNullOrBlank()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            Text(
                                text = "Nota: ${currentRide.notes}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // Ticket photo at the end if present
                    if (!currentRide.ticketPhotoPath.isNullOrBlank()) {
                        InlineTicketPhoto(photoPath = currentRide.ticketPhotoPath)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            } ?: run {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = DarkCard,
            title = { Text(stringResource(R.string.delete_ride_title), color = Color.White) },
            text = { Text(stringResource(R.string.delete_ride_confirm), color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirmDialog = false
                    ride?.let { 
                        scope.launch { 
                            taxiRideViewModel.delete(it) 
                            navController.popBackStack()
                        } 
                    }
                }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(stringResource(R.string.cancel), color = Color.White)
                }
            }
        )
    }
}
