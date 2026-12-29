package com.moham.taxi.ui.screens

import androidx.compose.ui.res.stringResource
import com.moham.taxi.R

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.moham.taxi.ui.components.TaxiTopAppBar
import com.moham.taxi.ui.theme.LocalTaxiColors
import com.moham.taxi.ui.theme.tabular
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.Scope
import com.google.api.services.drive.DriveScopes
import com.moham.taxi.GestionTaxiApplication
import com.moham.taxi.ui.navigation.AppScreens
import com.moham.taxi.ui.viewmodel.OnlineBackupViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineBackupScreen(navController: NavHostController) {
    BackHandler {
        navController.navigate(AppScreens.Settings.route) {
            popUpTo(AppScreens.Settings.route) { inclusive = false }
            launchSingleTop = true
        }
    }

    val context = LocalContext.current
    val activity = context as? Activity
    val app = context.applicationContext as GestionTaxiApplication
    val viewModel: OnlineBackupViewModel = viewModel(factory = OnlineBackupViewModel.Factory(app))
    val signedIn by viewModel.signedIn.collectAsStateWithLifecycle()
    val lastBackupDate by viewModel.lastBackupDate.collectAsStateWithLifecycle()
    val restorePoints by viewModel.restorePoints.collectAsStateWithLifecycle()
    val inProgress by viewModel.inProgress.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val enabled by app.isOnlineBackupEnabled().collectAsStateWithLifecycle(initialValue = false)
    val snackbarHostState = remember { SnackbarHostState() }
    var showRestoreConfirm by remember { mutableStateOf(false) }
    var pendingRestorePointId by remember { mutableStateOf<String?>(null) }
    var showPermissionExplanationDialog by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (data != null) {
            try {
                GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException::class.java)
                viewModel.refreshStatus()
                viewModel.enableAutoBackup(true)
                return@rememberLauncherForActivityResult
            } catch (e: ApiException) {
                val reason = when (e.statusCode) {
                    GoogleSignInStatusCodes.SIGN_IN_CANCELLED -> context.getString(R.string.backup_status_cancelled)
                    GoogleSignInStatusCodes.NETWORK_ERROR -> context.getString(R.string.backup_status_network_error)
                    GoogleSignInStatusCodes.DEVELOPER_ERROR -> context.getString(R.string.backup_status_developer_error)
                    GoogleSignInStatusCodes.SIGN_IN_FAILED -> context.getString(R.string.backup_status_sign_in_failed)
                    GoogleSignInStatusCodes.SIGN_IN_REQUIRED -> context.getString(R.string.backup_status_sign_in_required)
                    GoogleSignInStatusCodes.INTERNAL_ERROR -> context.getString(R.string.backup_status_internal_error)
                    else -> context.getString(R.string.backup_status_code_error, e.statusCode)
                }
                if (e.statusCode != GoogleSignInStatusCodes.SIGN_IN_CANCELLED) {
                    viewModel.setErrorMessage("${context.getString(R.string.error_google_connection)} ($reason - Código: ${e.statusCode})")
                    return@rememberLauncherForActivityResult
                }
            } catch (e: Exception) {
                viewModel.setErrorMessage("${context.getString(R.string.error_google_connection)} (${e.localizedMessage ?: "Error"})")
                return@rememberLauncherForActivityResult
            }
        }

        val account = GoogleSignIn.getLastSignedInAccount(context)
        val hasScope = account != null && GoogleSignIn.hasPermissions(account, Scope(DriveScopes.DRIVE_APPDATA))
        if (hasScope) {
            viewModel.refreshStatus()
            viewModel.enableAutoBackup(true)
        } else {
            viewModel.setErrorMessage("${context.getString(R.string.error_google_connection)} (${context.getString(R.string.backup_status_cancelled)})")
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshStatus()
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(errorMessage!!)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TaxiTopAppBar(
                title = stringResource(R.string.title_online_backup),
                navController = navController
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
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
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Cloud,
                            contentDescription = null,
                            tint = if (signedIn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = if (signedIn) stringResource(R.string.status_connected) else stringResource(R.string.status_disconnected),
                            fontWeight = FontWeight.SemiBold,
                            color = if (signedIn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.label_last_backup_available),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val dateText = lastBackupDate?.let {
                        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it)
                    } ?: stringResource(R.string.label_backup_not_available)
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodyLarge.tabular,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (!signedIn) {
                Button(
                    onClick = { showPermissionExplanationDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LocalTaxiColors.current.brandButton,
                        contentColor = Color.White
                    ),
                    enabled = activity != null
                ) {
                    Text(stringResource(R.string.action_connect_google), fontWeight = FontWeight.SemiBold)
                }
            } else {
                OutlinedButton(
                    onClick = { viewModel.signOut(activity) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !inProgress
                ) {
                    Text(stringResource(R.string.action_sign_out))
                }
            }

            val autoBackupLabel = stringResource(R.string.label_auto_backup)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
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
                            text = autoBackupLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = stringResource(R.string.desc_auto_backup),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { viewModel.enableAutoBackup(it) },
                        enabled = signedIn,
                        modifier = Modifier.semantics { contentDescription = autoBackupLabel }
                    )
                }
            }
            
            if (enabled || signedIn) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.backup_photos_cloud_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Button(
                onClick = { viewModel.forceSync() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LocalTaxiColors.current.brandButton,
                    contentColor = Color.White
                ),
                enabled = signedIn && !inProgress
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_create_point_now), fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = {
                    pendingRestorePointId = null
                    showRestoreConfirm = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = signedIn && !inProgress
            ) {
                Text(stringResource(R.string.action_restore_latest))
            }

            if (restorePoints.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.label_restore_points), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        restorePoints.forEachIndexed { index, point ->
                            val dateText = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(point.createdTime)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (index == 0) stringResource(R.string.label_latest_point, dateText) else dateText,
                                    style = MaterialTheme.typography.bodyMedium.tabular,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        pendingRestorePointId = point.id
                                        showRestoreConfirm = true
                                    }
                                ) {
                                    Text(stringResource(R.string.action_restore))
                                }
                            }
                            if (index < restorePoints.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirm = false },
            title = { Text(stringResource(R.string.dialog_restore_confirm_title)) },
            text = { Text(stringResource(R.string.dialog_restore_confirm_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestoreConfirm = false
                        val id = pendingRestorePointId
                        if (id == null) {
                            viewModel.restoreLatest()
                        } else {
                            viewModel.restorePoint(id)
                        }
                    }
                ) { Text(stringResource(R.string.action_yes_restore)) }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirm = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (showPermissionExplanationDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionExplanationDialog = false },
            title = { Text(stringResource(R.string.dialog_permissions_title)) },
            text = {
                Text(
                    stringResource(R.string.dialog_permissions_msg)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionExplanationDialog = false
                        activity?.let {
                            val playServices = GoogleApiAvailability.getInstance()
                            val status = playServices.isGooglePlayServicesAvailable(context)
                            if (status != ConnectionResult.SUCCESS) {
                                viewModel.setErrorMessage("${context.getString(R.string.error_google_connection)} (Google Play Services)")
                                return@let
                            }
                            launcher.launch(app.googleDriveAuthManager.getSignInClient().signInIntent)
                        }
                    }
                ) { Text(stringResource(R.string.action_understood_continue)) }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionExplanationDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
