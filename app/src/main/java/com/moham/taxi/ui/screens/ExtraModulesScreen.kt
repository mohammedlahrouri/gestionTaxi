package com.moham.taxi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import com.moham.taxi.ui.components.TaxiTopAppBar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.moham.taxi.GestionTaxiApplication
import com.moham.taxi.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtraModulesScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as GestionTaxiApplication
    val scope = rememberCoroutineScope()

    val dailyChallengeEnabled by application.isDailyChallengeEnabled().collectAsStateWithLifecycle(initialValue = false)
    val oldVersionEnabled by application.isOldVersionEnabled().collectAsStateWithLifecycle(initialValue = false)
    val modernThemeEnabled by application.isModernThemeEnabled().collectAsStateWithLifecycle(initialValue = true)
    val bottomButtonsEnabled by application.isBottomButtonsEnabled().collectAsStateWithLifecycle(initialValue = false)


    Scaffold(
        topBar = {
            TaxiTopAppBar(
                title = stringResource(R.string.settings_active_options_title),
                navController = navController
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Daily Challenge
            val dailyChallengeLabel = stringResource(R.string.daily_challenge)
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = dailyChallengeLabel, fontWeight = FontWeight.Medium)
                        Text(
                            text = stringResource(R.string.settings_daily_challenge_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = dailyChallengeEnabled,
                        onCheckedChange = { isChecked ->
                            scope.launch { application.saveDailyChallengeEnabled(isChecked) }
                        },
                        modifier = Modifier.semantics { contentDescription = dailyChallengeLabel }
                    )
                }
            }

            // Diseño Antiguo
            val oldVersionLabel = stringResource(R.string.settings_old_version_title)
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = oldVersionLabel, fontWeight = FontWeight.Medium)
                        Text(
                            text = stringResource(R.string.settings_old_version_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = oldVersionEnabled,
                        onCheckedChange = { isChecked ->
                            scope.launch { application.saveOldVersionEnabled(isChecked) }
                        },
                        modifier = Modifier.semantics { contentDescription = oldVersionLabel }
                    )
                }
            }

            // Diseño Moderno
            val modernThemeLabel = stringResource(R.string.settings_modern_theme_title)
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = modernThemeLabel, fontWeight = FontWeight.Medium)
                        Text(
                            text = stringResource(R.string.settings_modern_theme_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = modernThemeEnabled,
                        onCheckedChange = { isChecked ->
                            scope.launch { application.saveModernThemeEnabled(isChecked) }
                        },
                        modifier = Modifier.semantics { contentDescription = modernThemeLabel }
                    )
                }
            }

            // Botones abajo (Beta)
            val bottomButtonsLabel = stringResource(R.string.settings_bottom_buttons_title)
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = bottomButtonsLabel, fontWeight = FontWeight.Medium)
                        Text(
                            text = stringResource(R.string.settings_bottom_buttons_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = bottomButtonsEnabled,
                        onCheckedChange = { isChecked ->
                            scope.launch { application.saveBottomButtonsEnabled(isChecked) }
                        },
                        modifier = Modifier.semantics { contentDescription = bottomButtonsLabel }
                    )
                }
            }
            
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // Proximamente modules
            // Gps automático destino
            val gpsDestLabel = stringResource(R.string.module_gps_dest)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = gpsDestLabel,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = false,
                        onCheckedChange = null,
                        enabled = false,
                        modifier = Modifier.semantics { contentDescription = gpsDestLabel }
                    )
                }
            }
            
            // KM inicio y Final
            val kmStartEndLabel = stringResource(R.string.module_km_start_end)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = kmStartEndLabel,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = false,
                        onCheckedChange = null,
                        enabled = false,
                        modifier = Modifier.semantics { contentDescription = kmStartEndLabel }
                    )
                }
            }
        }
    }
}
