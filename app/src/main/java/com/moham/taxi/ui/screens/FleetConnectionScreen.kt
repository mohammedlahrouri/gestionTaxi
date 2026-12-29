package com.moham.taxi.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.moham.taxi.GestionTaxiApplication
import com.moham.taxi.R
import com.moham.taxi.data.online.FleetConnectionStatus
import com.moham.taxi.ui.components.TaxiTopAppBar
import com.moham.taxi.ui.navigation.AppScreens
import com.moham.taxi.ui.theme.LocalTaxiColors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FleetConnectionScreen(
    navController: NavController,
    initialTab: String = "auto"
) {
    val context = LocalContext.current
    val application = context.applicationContext as GestionTaxiApplication
    val isConnected by application.isFleetConnected().collectAsStateWithLifecycle(initialValue = false)
    val isFleetUnlinkedNoticePending by application.isFleetUnlinkedNoticePending().collectAsStateWithLifecycle(initialValue = false)
    val fleetName by application.getFleetName().collectAsStateWithLifecycle(initialValue = null)
    val fleetCode by application.getFleetCode().collectAsStateWithLifecycle(initialValue = null)

    val isFromOnboarding = remember {
        navController.previousBackStackEntry?.destination?.route == AppScreens.OnboardingStep1.route
    }

    // 0 = Panel Web (TaxiManagement Console), 1 = Soy conductor (vincular cuenta)
    var userChangedTab by remember { mutableStateOf(false) }
    var selectedTab by remember {
        mutableStateOf(
            when {
                isFromOnboarding -> 1
                initialTab == "driver" -> 1
                initialTab == "web" -> 0
                else -> 0
            }
        )
    }

    LaunchedEffect(isConnected) {
        if (isConnected && !userChangedTab) {
            selectedTab = 1
        }
    }

    var showDisconnectDialog by remember { mutableStateOf(false) }
    var showLeaveFleetDialog by remember { mutableStateOf(false) }
    var pendingFleetChange by remember { mutableStateOf<FleetConnectionStatus.ChangedFleet?>(null) }
    var nameInput by remember { mutableStateOf("") }
    var showErrorMsg by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    var firebaseUser by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }

    val appIconBitmap = remember(context) {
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

    val openFleetManagerWeb = {
        val uri = Uri.parse("https://taximanagementconsole.com")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No se pudo abrir el navegador", Toast.LENGTH_SHORT).show()
        }
    }

    val shareText: (String, String) -> Unit = { message, chooserTitle ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
        } catch (_: Exception) {
            Toast.makeText(context, "No se pudo compartir el enlace", Toast.LENGTH_SHORT).show()
        }
    }

    val openWhatsappHelp = {
        val uri = Uri.parse(WHATSAPP_SUPPORT_URL)
        val whatsappIntent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.whatsapp")
        try {
            context.startActivity(whatsappIntent)
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: Exception) {
                Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show()
            }
        }
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        FirebaseAuth.getInstance().addAuthStateListener(listener)
        onDispose {
            FirebaseAuth.getInstance().removeAuthStateListener(listener)
        }
    }

    LaunchedEffect(firebaseUser) {
        if (firebaseUser != null) {
            if (nameInput.isEmpty()) {
                nameInput = firebaseUser?.displayName ?: ""
            }
            val alreadyConnected = application.isFleetConnected().first()
            if (!alreadyConnected) {
                isLoading = true
            }
            try {
                val status = application.firebaseSyncRepository.checkAndConnectFleet(nameInput.ifBlank { null })
                when (status) {
                    is FleetConnectionStatus.Connected -> {
                        showErrorMsg = null
                        val previousRoute = navController.previousBackStackEntry?.destination?.route
                        if (previousRoute == AppScreens.OnboardingStep1.route) {
                            application.setHasCompletedOnboarding(true)
                            application.setFirstRunCompleted()
                            navController.navigate(AppScreens.Home.route) {
                                popUpTo(AppScreens.Startup.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                    is FleetConnectionStatus.ChangedFleet -> {
                        showErrorMsg = null
                        pendingFleetChange = status
                    }
                    is FleetConnectionStatus.NotFound -> {
                        if (alreadyConnected) {
                            application.saveFleetUnlinkedNotice(true)
                            application.firebaseSyncRepository.disconnectFromFleet()
                        }
                    }
                    is FleetConnectionStatus.Error -> {
                        if (!alreadyConnected) {
                            showErrorMsg = "Error al intentar conectar automáticamente: ${status.message}"
                        }
                    }
                }
            } catch (e: Exception) {
                if (!alreadyConnected) {
                    showErrorMsg = "Error al intentar conectar automáticamente: ${e.localizedMessage}"
                }
            } finally {
                if (!alreadyConnected) {
                    isLoading = false
                }
            }
        }
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                val idToken = account.idToken
                isLoading = true
                scope.launch {
                    try {
                        val credential = GoogleAuthProvider.getCredential(idToken, null)
                        FirebaseAuth.getInstance().signInWithCredential(credential).await()
                        showErrorMsg = null
                    } catch (e: Exception) {
                        showErrorMsg = "Error al iniciar sesión en Firebase: ${e.localizedMessage}"
                    } finally {
                        isLoading = false
                    }
                }
            } catch (e: ApiException) {
                showErrorMsg = "Error en Google Sign-In: ${e.message} (Código: ${e.statusCode})"
                isLoading = false
            }
        } else {
            var extraError = ""
            if (data != null) {
                try {
                    val task = GoogleSignIn.getSignedInAccountFromIntent(data)
                    task.getResult(ApiException::class.java)
                } catch (e: ApiException) {
                    val errorStr = when (e.statusCode) {
                        GoogleSignInStatusCodes.DEVELOPER_ERROR -> "DEVELOPER_ERROR (10)"
                        GoogleSignInStatusCodes.SIGN_IN_FAILED -> "SIGN_IN_FAILED (12500)"
                        GoogleSignInStatusCodes.NETWORK_ERROR -> "NETWORK_ERROR (7)"
                        GoogleSignInStatusCodes.SIGN_IN_CANCELLED -> "CANCELLED (12501)"
                        else -> "Código: ${e.statusCode}"
                    }
                    extraError = " - $errorStr"
                }
            }
            showErrorMsg = "Inicio de sesión con Google cancelado$extraError"
            isLoading = false
        }
    }

    BackHandler {
        if (!navController.popBackStack()) {
            navController.navigate(AppScreens.Home.route) {
                popUpTo(AppScreens.Home.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val sharePcMessage = stringResource(R.string.fleet_web_share_pc_text)
    val shareBossMessage = stringResource(R.string.fleet_driver_share_boss_text)
    val shareChooserTitle = stringResource(R.string.fleet_web_share_chooser)

    Scaffold(
        topBar = {
            TaxiTopAppBar(
                title = stringResource(R.string.fleet_screen_title),
                navController = navController
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- SELECTOR DE 2 PESTAÑAS: PANEL WEB / SOY CONDUCTOR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FleetTabChip(
                    label = stringResource(R.string.fleet_tab_web),
                    icon = Icons.Default.LaptopMac,
                    selected = selectedTab == 0,
                    showStatusDot = false,
                    onClick = {
                        userChangedTab = true
                        selectedTab = 0
                    },
                    modifier = Modifier.weight(1f)
                )
                FleetTabChip(
                    label = stringResource(R.string.fleet_tab_driver),
                    icon = Icons.Default.DirectionsCar,
                    selected = selectedTab == 1,
                    showStatusDot = isConnected,
                    onClick = {
                        userChangedTab = true
                        selectedTab = 1
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            if (selectedTab == 0) {
                // =========================================================
                // PESTAÑA 1: PANEL WEB (TAXIMANAGEMENT CONSOLE)
                // =========================================================

                // Cabecera visual con icono de la app
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (appIconBitmap != null) {
                                Image(
                                    bitmap = appIconBitmap,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Business,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Text(
                                text = stringResource(R.string.fleet_web_hero_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text(
                            text = stringResource(R.string.fleet_web_hero_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Botón principal: abrir la consola web
                        Button(
                            onClick = { openFleetManagerWeb() },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LocalTaxiColors.current.brandButton,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.fleet_web_btn_open),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Botón secundario: enviarse el enlace para abrirlo en el ordenador
                        OutlinedButton(
                            onClick = { shareText(sharePcMessage, shareChooserTitle) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.fleet_web_btn_send_pc),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Bloque: Cómo funciona en 3 pasos
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.fleet_web_how_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FleetStepRow(
                            number = "1",
                            text = stringResource(R.string.fleet_web_step1)
                        )
                        FleetStepRow(
                            number = "2",
                            text = stringResource(R.string.fleet_web_step2)
                        )
                        FleetStepRow(
                            number = "3",
                            text = stringResource(R.string.fleet_web_step3)
                        )
                    }
                }

                // Bloque: 4 beneficios clave
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.fleet_web_benefits_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FleetBenefitRow(
                            icon = Icons.Default.Speed,
                            title = stringResource(R.string.fleet_web_benefit1_title),
                            description = stringResource(R.string.fleet_web_benefit1_desc)
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        FleetBenefitRow(
                            icon = Icons.Default.Calculate,
                            title = stringResource(R.string.fleet_web_benefit2_title),
                            description = stringResource(R.string.fleet_web_benefit2_desc)
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        FleetBenefitRow(
                            icon = Icons.Default.Description,
                            title = stringResource(R.string.fleet_web_benefit3_title),
                            description = stringResource(R.string.fleet_web_benefit3_desc)
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        FleetBenefitRow(
                            icon = Icons.Default.Business,
                            title = stringResource(R.string.fleet_web_benefit4_title),
                            description = stringResource(R.string.fleet_web_benefit4_desc)
                        )
                    }
                }

                // Tarjeta de soporte WhatsApp
                FleetWhatsappCard(onClick = openWhatsappHelp)
            } else {
                // =========================================================
                // PESTAÑA 2: SOY CONDUCTOR (CONECTAR + RECOMENDAR A TITULAR)
                // =========================================================

                if (isConnected) {
                    // Estado conectado
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Text(
                                text = stringResource(R.string.fleet_connected_status_connected),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            if (!fleetName.isNullOrEmpty()) {
                                Text(
                                    text = stringResource(R.string.fleet_connected_name_label, fleetName!!),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (!fleetCode.isNullOrEmpty()) {
                                Text(
                                    text = stringResource(R.string.fleet_connected_code_label, fleetCode!!),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = stringResource(R.string.fleet_connection_explanation),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }

                    // Botón: Abandonar flota actual (Desvinculación en la nube y local)
                    Button(
                        onClick = { showLeaveFleetDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.fleet_btn_leave),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Botón: Desconectar sesión (solo local)
                    OutlinedButton(
                        onClick = { showDisconnectDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(text = stringResource(R.string.fleet_btn_disconnect))
                    }
                } else {
                    // Estado no conectado: tarjeta clara de vinculación
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Group,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.fleet_driver_intro_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Text(
                                text = stringResource(R.string.fleet_driver_intro_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 20.sp
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.fleet_driver_local_safe_note),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (firebaseUser == null) {
                                // STEP 1: Google Sign-In
                                Button(
                                    onClick = {
                                        showErrorMsg = null
                                        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                            .requestIdToken(context.getString(R.string.default_web_client_id))
                                            .requestEmail()
                                            .build()
                                        val googleSignInClient = GoogleSignIn.getClient(context, gso)
                                        scope.launch {
                                            try {
                                                googleSignInClient.signOut().await()
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }
                                            googleSignInLauncher.launch(googleSignInClient.signInIntent)
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LocalTaxiColors.current.brandButton,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.fleet_google_signin_btn),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (showErrorMsg != null) {
                                    Text(
                                        text = showErrorMsg!!,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                // STEP 2: Fleet pairing form
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                                Text(
                                    text = stringResource(
                                        R.string.fleet_signed_in_as,
                                        firebaseUser?.email ?: firebaseUser?.displayName ?: "User"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it; showErrorMsg = null },
                                    label = { Text(stringResource(R.string.fleet_driver_name_label)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    isError = showErrorMsg != null
                                )

                                if (showErrorMsg != null) {
                                    Text(
                                        text = showErrorMsg!!,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (nameInput.isBlank()) {
                                            showErrorMsg = "El nombre del conductor no puede estar vacío."
                                        } else {
                                            scope.launch {
                                                isLoading = true
                                                try {
                                                    val status = application.firebaseSyncRepository.checkAndConnectFleet(nameInput.trim())
                                                    when (status) {
                                                        is FleetConnectionStatus.Connected -> {
                                                            showErrorMsg = null
                                                            val previousRoute = navController.previousBackStackEntry?.destination?.route
                                                            if (previousRoute == AppScreens.OnboardingStep1.route) {
                                                                application.setHasCompletedOnboarding(true)
                                                                application.setFirstRunCompleted()
                                                                navController.navigate(AppScreens.Home.route) {
                                                                    popUpTo(AppScreens.Startup.route) { inclusive = true }
                                                                    launchSingleTop = true
                                                                }
                                                            }
                                                        }
                                                        is FleetConnectionStatus.ChangedFleet -> {
                                                            showErrorMsg = null
                                                            pendingFleetChange = status
                                                        }
                                                        is FleetConnectionStatus.NotFound -> {
                                                            showErrorMsg = "No se encontró ninguna invitación por correo para esta cuenta (${firebaseUser?.email}). Pídele al gestor que añada tu correo desde Ajustes en la Web App."
                                                        }
                                                        is FleetConnectionStatus.Error -> {
                                                            showErrorMsg = "Error al conectar: ${status.message}"
                                                        }
                                                    }
                                                } catch (e: Exception) {
                                                    showErrorMsg = "Error al conectar: ${e.localizedMessage}"
                                                } finally {
                                                    isLoading = false
                                                }
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LocalTaxiColors.current.brandButton,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.fleet_check_invite_btn),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            isLoading = true
                                            try {
                                                FirebaseAuth.getInstance().signOut()
                                                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
                                                GoogleSignIn.getClient(context, gso).signOut().await()
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            } finally {
                                                isLoading = false
                                            }
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text(text = stringResource(R.string.fleet_google_signout_btn))
                                }
                            }
                        }
                    }

                    // Tarjeta viral: compartir con el titular o gestor
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.fleet_driver_share_boss_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.fleet_driver_share_boss_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                            OutlinedButton(
                                onClick = { shareText(shareBossMessage, shareChooserTitle) },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.fleet_driver_share_boss_btn),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Tarjeta de soporte WhatsApp
                FleetWhatsappCard(onClick = openWhatsappHelp)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Disconnect Confirm Dialog
    if (showDisconnectDialog) {
        AlertDialog(
            onDismissRequest = { showDisconnectDialog = false },
            title = { Text(text = stringResource(R.string.fleet_disconnect_confirm_title)) },
            text = { Text(text = stringResource(R.string.fleet_disconnect_confirm_desc)) },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            application.firebaseSyncRepository.disconnectFromFleet()
                            try {
                                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
                                GoogleSignIn.getClient(context, gso).signOut().await()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                            isLoading = false
                        }
                        showDisconnectDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(text = stringResource(R.string.fleet_btn_disconnect))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisconnectDialog = false }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }

    // Leave Fleet Confirm Dialog
    if (showLeaveFleetDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveFleetDialog = false },
            title = { Text(text = stringResource(R.string.fleet_leave_confirm_title)) },
            text = { Text(text = stringResource(R.string.fleet_leave_confirm_desc, fleetName ?: "")) },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveFleetDialog = false
                        scope.launch {
                            isLoading = true
                            try {
                                application.firebaseSyncRepository.unlinkFromCurrentFleet()
                            } catch (e: Exception) {
                                showErrorMsg = "Error al desvincularse: ${e.localizedMessage}"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(text = stringResource(R.string.fleet_btn_confirm_leave))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveFleetDialog = false }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }

    if (isFleetUnlinkedNoticePending) {
        AlertDialog(
            onDismissRequest = {
                scope.launch { application.saveFleetUnlinkedNotice(false) }
            },
            title = {
                Text(
                    text = stringResource(R.string.fleet_unlinked_notice_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(text = stringResource(R.string.fleet_unlinked_notice_desc))
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch { application.saveFleetUnlinkedNotice(false) }
                    }
                ) {
                    Text(text = stringResource(R.string.fleet_unlinked_notice_button))
                }
            }
        )
    }

    // Diálogo de Cambio de Flota (Opción 2)
    pendingFleetChange?.let { change ->
        AlertDialog(
            onDismissRequest = { pendingFleetChange = null },
            title = {
                Text(
                    text = "Cambio de Flota Detectado",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Has estado conectado previamente con otra flota. Te estás conectando a \"${change.newFleetName}\".",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Elige cómo gestionar tus carreras y gastos:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Card Opción A: Transferir Historial
                    OutlinedCard(
                        onClick = {
                            val c = change
                            pendingFleetChange = null
                            scope.launch {
                                isLoading = true
                                try {
                                    val ok = application.firebaseSyncRepository.completeFleetConnection(
                                        fleetId = c.newFleetId,
                                        fleetName = c.newFleetName,
                                        email = c.email,
                                        isFleetChange = true,
                                        transferHistory = true,
                                        invitationId = c.invitationId
                                    )
                                    if (ok) {
                                        showErrorMsg = null
                                        val previousRoute = navController.previousBackStackEntry?.destination?.route
                                        if (previousRoute == AppScreens.OnboardingStep1.route) {
                                            application.setHasCompletedOnboarding(true)
                                            application.setFirstRunCompleted()
                                            navController.navigate(AppScreens.Home.route) {
                                                popUpTo(AppScreens.Startup.route) { inclusive = true }
                                                launchSingleTop = true
                                            }
                                        }
                                    } else {
                                        showErrorMsg = "Error al completar la conexión con la nueva flota."
                                    }
                                } catch (e: Exception) {
                                    showErrorMsg = "Error: ${e.localizedMessage}"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Sincronizar mi historial",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Transfiere tus carreras y gastos existentes al panel de la nueva flota. Tus datos locales se conservan íntegros.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Card Opción B: Empezar desde hoy
                    OutlinedCard(
                        onClick = {
                            val c = change
                            pendingFleetChange = null
                            scope.launch {
                                isLoading = true
                                try {
                                    val ok = application.firebaseSyncRepository.completeFleetConnection(
                                        fleetId = c.newFleetId,
                                        fleetName = c.newFleetName,
                                        email = c.email,
                                        isFleetChange = true,
                                        transferHistory = false,
                                        invitationId = c.invitationId
                                    )
                                    if (ok) {
                                        showErrorMsg = null
                                        val previousRoute = navController.previousBackStackEntry?.destination?.route
                                        if (previousRoute == AppScreens.OnboardingStep1.route) {
                                            application.setHasCompletedOnboarding(true)
                                            application.setFirstRunCompleted()
                                            navController.navigate(AppScreens.Home.route) {
                                                popUpTo(AppScreens.Startup.route) { inclusive = true }
                                                launchSingleTop = true
                                            }
                                        }
                                    } else {
                                        showErrorMsg = "Error al completar la conexión con la nueva flota."
                                    }
                                } catch (e: Exception) {
                                    showErrorMsg = "Error: ${e.localizedMessage}"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Empezar desde hoy",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Conserva todo tu historial previo en tu teléfono y sincroniza con la nueva flota solo a partir de este momento.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "🔒 Tus datos locales en la app NUNCA se sobrescriben ni se eliminan.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pendingFleetChange = null }) {
                    Text(text = "Cancelar")
                }
            }
        )
    }

    if (isLoading) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(text = stringResource(R.string.fleet_processing_title)) },
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    CircularProgressIndicator()
                    Text(text = stringResource(R.string.fleet_connecting_msg))
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun FleetTabChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    showStatusDot: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) LocalTaxiColors.current.brandButton else Color.Transparent
    val contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showStatusDot) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF10B981))
            )
        }
    }
}

@Composable
private fun FleetStepRow(
    number: String,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun FleetBenefitRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun FleetWhatsappCard(onClick: () -> Unit) {
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF25D366).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = null,
                    tint = Color(0xFF25D366),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.fleet_option_whatsapp_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.fleet_option_whatsapp_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}
