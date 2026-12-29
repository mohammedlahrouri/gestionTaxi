package com.moham.taxi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.moham.taxi.GestionTaxiApplication
import com.moham.taxi.R
import com.moham.taxi.data.model.Tariff
import com.moham.taxi.ui.components.TaxiTopAppBar
import com.moham.taxi.ui.theme.LocalTaxiColors
import com.moham.taxi.ui.theme.tabular
import com.moham.taxi.ui.viewmodel.TariffViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TariffFormScreen(navController: NavController, tariffId: Long) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val application = context.applicationContext as GestionTaxiApplication
    val viewModel: TariffViewModel = viewModel(
        factory = TariffViewModel.Factory(application)
    )

    var name by remember { mutableStateOf("") }
    var isFixed by remember { mutableStateOf(false) }
    var fixedPrice by remember { mutableStateOf("") }
    var baseFare by remember { mutableStateOf("") }
    var pricePerKm by remember { mutableStateOf("") }
    var surcharge by remember { mutableStateOf("") }

    LaunchedEffect(tariffId) {
        if (tariffId != -1L) {
            val t = viewModel.getTariffById(tariffId)
            if (t != null) {
                name = t.name
                isFixed = t.isFixed
                fixedPrice = t.fixedPrice?.toString() ?: ""
                baseFare = t.baseFare?.toString() ?: ""
                pricePerKm = t.pricePerKm?.toString() ?: ""
                surcharge = t.surcharge?.toString() ?: ""
            }
        }
    }

    Scaffold(
        topBar = {
            TaxiTopAppBar(
                title = if (tariffId == -1L) stringResource(R.string.title_add_tariff) else stringResource(R.string.title_edit_tariff),
                navController = navController
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            val tariff = Tariff(
                                id = if (tariffId == -1L) 0L else tariffId,
                                name = name,
                                isFixed = isFixed,
                                fixedPrice = fixedPrice.toDoubleOrNull(),
                                baseFare = baseFare.toDoubleOrNull(),
                                pricePerKm = pricePerKm.toDoubleOrNull(),
                                surcharge = surcharge.toDoubleOrNull()
                            )
                            if (tariffId == -1L) {
                                viewModel.insert(tariff)
                            } else {
                                viewModel.update(tariff)
                            }
                            navController.popBackStack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LocalTaxiColors.current.brandButton,
                            contentColor = Color.White
                        ),
                        enabled = name.isNotBlank()
                    ) {
                        Text(stringResource(R.string.action_save), fontWeight = FontWeight.SemiBold)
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
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                }
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.label_tariff_name)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val fixedLabel = stringResource(R.string.label_is_fixed_price)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = fixedLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = isFixed,
                            onCheckedChange = { isFixed = it },
                            modifier = Modifier.semantics { contentDescription = fixedLabel }
                        )
                    }

                    if (isFixed) {
                        OutlinedTextField(
                            value = fixedPrice,
                            onValueChange = { fixedPrice = it },
                            label = { Text(stringResource(R.string.label_fixed_price)) },
                            textStyle = MaterialTheme.typography.bodyLarge.tabular,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        OutlinedTextField(
                            value = baseFare,
                            onValueChange = { baseFare = it },
                            label = { Text(stringResource(R.string.label_base_fare)) },
                            textStyle = MaterialTheme.typography.bodyLarge.tabular,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = pricePerKm,
                            onValueChange = { pricePerKm = it },
                            label = { Text(stringResource(R.string.label_price_per_km)) },
                            textStyle = MaterialTheme.typography.bodyLarge.tabular,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}