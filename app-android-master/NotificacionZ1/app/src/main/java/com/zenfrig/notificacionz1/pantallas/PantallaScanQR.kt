@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalGetImage::class)

package com.zenfrig.notificacionz1.pantallas

import android.Manifest
import androidx.camera.core.ExperimentalGetImage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.zenfrig.notificacionz1.encargado.EncargadoDAO
import com.zenfrig.notificacionz1.encargado.EncargadoViewModel
import com.zenfrig.notificacionz1.encargado.EncargadoViewModelFactory

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PantallaScanQR(
    navegarAtras: () -> Unit,
    navegarAX: () -> Unit,
    nombreEncargado: String,
    telefonoEncargado: String
) {
    var tokenScaneado by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    var intentoInsercion by remember { mutableStateOf(false) }
    
    // Inicializar ViewModel
    val context = LocalContext.current
    val encargadoDAO = remember { EncargadoDAO(context) }
    val encargadoViewModel: EncargadoViewModel = viewModel(
        factory = EncargadoViewModelFactory(encargadoDAO)
    )
    
    // Observar resultado de operaciones
    val operationResult by encargadoViewModel.operationResult.collectAsState()
    
    // Manejar resultado de operaciones y navegación
    LaunchedEffect(operationResult) {
        operationResult?.let {
            snackbarHostState.showSnackbar(it)
            if (!it.startsWith("Error")) {
                navegarAX()
            }
            encargadoViewModel.clearOperationResult()
        }
    }

    val cameraPermissionState = rememberPermissionState(
        Manifest.permission.CAMERA
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = { Text(text = "Escanear QR") },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        modifier = Modifier.clickable {
                            if (!intentoInsercion) {
                                navegarAtras()
                            }
                        },
                        contentDescription = "Regresar"
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Mostrar datos del encargado
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Datos del Encargado:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Nombre: $nombreEncargado")
                    if (telefonoEncargado.isNotEmpty()) {
                        Text(text = "Teléfono: $telefonoEncargado")
                    }
                }
            }

            if (intentoInsercion) {
                // Mostrar mensaje de procesamiento
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Procesando registro...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Por favor, espere",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else if (!cameraPermissionState.status.isGranted) {
                // Solicitar permiso de cámara si no está concedido
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val textToShow = if (cameraPermissionState.status.shouldShowRationale) {
                        "La cámara es necesaria para escanear el código QR"
                    } else {
                        "Se requiere permiso de cámara para escanear el código QR"
                    }
                    Text(textToShow)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                        Text("Solicitar Permiso")
                    }
                }
            } else {
                // Mostrar escáner QR cuando se tiene permiso
                Box(modifier = Modifier.weight(1f)) {
                    QRScanner(
                        onQRCodeScanned = { code ->
                            if (!intentoInsercion) {
                                tokenScaneado = code
                                intentoInsercion = true
                                encargadoViewModel.insertarEncargado(
                                    nombre = nombreEncargado,
                                    telefono = telefonoEncargado,
                                    tokenFCM = code
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun RationaleDialog(onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text("Permiso de Cámara") },
        text = {
            Text(
                "El permiso de cámara es necesario para escanear códigos QR. " +
                        "Por favor, concede el permiso para continuar."
            )
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Conceder Permiso")
            }
        }
    )
}