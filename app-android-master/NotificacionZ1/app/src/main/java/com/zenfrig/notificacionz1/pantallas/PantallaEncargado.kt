@file:OptIn(ExperimentalMaterial3Api::class)

package com.zenfrig.notificacionz1.pantallas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import android.util.Log
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zenfrig.notificacionz1.R
import com.zenfrig.notificacionz1.encargado.Encargado
import com.zenfrig.notificacionz1.encargado.EncargadoDAO
import com.zenfrig.notificacionz1.encargado.EncargadoViewModel
import com.zenfrig.notificacionz1.encargado.EncargadoViewModelFactory

@Composable
fun PantallaEncargado(navegarAtras: () -> Unit, navegarAScanQR: (String, String) -> Unit){
    // Estado para mostrar mensajes de resultado
    var mensajeResultado by remember { mutableStateOf<String?>(null) }
    // Estado para controlar la visibilidad del diálogo
    val mostrarDialogo = remember { mutableStateOf(false) }
    
    // Inicializar ViewModel
    val context = LocalContext.current
    val encargadoDAO = remember { EncargadoDAO(context) }
    val encargadoViewModel: EncargadoViewModel = viewModel(
        factory = EncargadoViewModelFactory(encargadoDAO)
    )
    
    // Obtener lista de encargados y estado de operaciones
    val encargados by encargadoViewModel.encargados.collectAsState()
    val isLoading by encargadoViewModel.isLoading.collectAsState()
    val operationResult by encargadoViewModel.operationResult.collectAsState()
    
    // Mostrar mensaje de resultado si existe
    LaunchedEffect (operationResult) {
        operationResult?.let {
            mensajeResultado = it
            // Limpiar el resultado después de mostrarlo
            encargadoViewModel.clearOperationResult()
        }
    }
    
    // Mostrar Snackbar con el resultado si hay un mensaje
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(mensajeResultado) {
        mensajeResultado?.let {
            snackbarHostState.showSnackbar(it)
            mensajeResultado = null
        }
    }
    
    Scaffold (
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = { Text(text = "Vendedor Autorizado") },
                //Icono para navegar hacia atrás
                navigationIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        modifier = Modifier.clickable {
                            navegarAtras()
                        },
                        contentDescription = "Regresar"
                    )
                }
            )
        },
        floatingActionButton = {
            // Solo mostrar el botón si hay menos de 3 encargados
            if (encargados.size < 3) {
                FloatingActionButton(
                    onClick = { mostrarDialogo.value = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Agregar Encargado"
                    )
                }
            }
        }
    )
    {
        paddingValues -> CuerpoEncargado(
            paddingValues = paddingValues, 
            mostrarDialogo = mostrarDialogo, 
            navegarAScanQR = navegarAScanQR,
            encargados = encargados,
            isLoading = isLoading,
            onRefresh = { encargadoViewModel.cargarEncargados() },
            viewModel = encargadoViewModel
        )
    }
}

@Composable
fun CuerpoEncargado(
    paddingValues: PaddingValues, 
    mostrarDialogo: androidx.compose.runtime.MutableState<Boolean>, 
    navegarAScanQR: (String, String) -> Unit,
    encargados: List<Encargado>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    viewModel: EncargadoViewModel
) {
    Box(modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
        Column (
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Top
        ) {
            // Mostrar lista de encargados
            LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                items(encargados) { encargado ->
                    EncargadoItem(encargado = encargado, viewModel = viewModel)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            
            // Mensaje cuando no hay encargados
            if (encargados.isEmpty() && !isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No hay encargados registrados",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
        
        //Mostrar o no el Dialogo
        if (mostrarDialogo.value) {
            DialogoAgregarEncargado(
                onDismiss = { mostrarDialogo.value = false },
                onContinuar = { nombre, telefono ->
                    mostrarDialogo.value = false
                    if (nombre.isNotBlank()) {
                        navegarAScanQR(nombre, telefono)
                    }
                }
            )
        }
    }
}

// Estado para mostrar diálogo de confirmación de eliminación
@Composable
fun DialogoConfirmacionEliminar(
    encargado: Encargado,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onCancelar() },
        title = { Text("Confirmar eliminación") },
        text = { Text("¿Está seguro que desea eliminar al encargado ${encargado.nombre}?") },
        confirmButton = {
            Button(
                onClick = { onConfirmar() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C))
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = { onCancelar() }) {
                Text("Cancelar")
            }
        }
    )
}

// El DialogoActualizarEncargado ha sido reemplazado por el DialogoAgregarEncargado en modo edición

@Composable
fun EncargadoItem(encargado: Encargado, viewModel: EncargadoViewModel) {
    var mostrarDialogoActualizar = remember { mutableStateOf(false) }
    var mostrarDialogoEliminar = remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(end = 48.dp) // Espacio para el icono
            ) {
                // Fila superior con nombre y switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Nombre del encargado
                    Text(
                        text = encargado.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Switch de activación/desactivación
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = if (encargado.isActive) "Desactivar" else "Activar",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (encargado.isActive) Color(0xFF2A5B8C) else Color.Gray
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = encargado.isActive,
                            onCheckedChange = { isActive ->
                                if (isActive) {
                                    viewModel.activarEncargado(encargado.id)
                                } else {
                                    viewModel.desactivarEncargado(encargado.id)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF2A5B8C),
                                checkedTrackColor = Color(0xFF2A5B8C).copy(alpha = 0.5f),
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color.Gray.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Teléfono
                Text(
                    text = "Teléfono",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth()
                )
                
                if (encargado.telefono.isNotEmpty()) {
                    Text(
                        text = encargado.telefono,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "-",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Botones de acción
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Botón Actualizar
                    Button(
                        onClick = { mostrarDialogoActualizar.value = true },
                        modifier = Modifier.wrapContentWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2A5B8C)
                        ),
                        shape = RoundedCornerShape(0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Actualizar",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Actualizar",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    // Botón Eliminar
                    Button(
                        onClick = { mostrarDialogoEliminar.value = true },
                        modifier = Modifier.wrapContentWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB71C1C)
                        ),
                        shape = RoundedCornerShape(0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Eliminar",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            
            // Icono de usuario a la derecha
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Usuario",
                    tint = Color(0xFF2A5B8C),
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
    
    // Diálogos
    if (mostrarDialogoActualizar.value) {
        DialogoAgregarEncargado(
            onDismiss = { mostrarDialogoActualizar.value = false },
            onContinuar = { nombre, telefono ->
                viewModel.actualizarEncargado(
                    encargado.copy(
                        nombre = nombre,
                        telefono = telefono
                    )
                )
                mostrarDialogoActualizar.value = false
            },
            encargado = encargado,
            modoEdicion = true
        )
    }
    
    if (mostrarDialogoEliminar.value) {
        DialogoConfirmacionEliminar(
            encargado = encargado,
            onConfirmar = {
                viewModel.eliminarEncargado(encargado.id)
                mostrarDialogoEliminar.value = false
            },
            onCancelar = { mostrarDialogoEliminar.value = false }
        )
    }
}

@Composable
fun DialogoAgregarEncargado(
    onDismiss: () -> Unit,
    onContinuar: (String, String) -> Unit,
    encargado: Encargado? = null,
    modoEdicion: Boolean = false
) {
    var nombre by remember { mutableStateOf(encargado?.nombre ?: "") }
    var telefono by remember { mutableStateOf(encargado?.telefono ?: "") }
    var mostrarErrorNombre by remember { mutableStateOf(false) }
    var mostrarErrorTelefono by remember { mutableStateOf(false) }
    var mensajeErrorNombre by remember { mutableStateOf("") }
    
    // Obtener el DAO para verificar nombres existentes
    val context = LocalContext.current
    val encargadoDAO = remember { EncargadoDAO(context) }
    
    // Función para validar el nombre
    fun validarNombre(nuevoNombre: String): Boolean {
        return when {
            nuevoNombre.isBlank() -> {
                mensajeErrorNombre = "El nombre es requerido"
                false
            }
            encargadoDAO.existeNombre(nuevoNombre) && !modoEdicion -> {
                mensajeErrorNombre = "Ya existe un encargado con ese nombre"
                false
            }
            else -> true
        }
    }
    
    // Función para validar el teléfono
    fun validarTelefono(nuevoTelefono: String): Boolean {
        return nuevoTelefono.isEmpty() || nuevoTelefono.length == 9
    }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text(if (modoEdicion) "Editar Encargado" else "Agregar Encargado") },
        text = {
            Column {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { 
                        nombre = it
                        mostrarErrorNombre = !validarNombre(it)
                    },
                    label = { Text("Nombre") },
                    isError = mostrarErrorNombre,
                    supportingText = {
                        if (mostrarErrorNombre) {
                            Text(mensajeErrorNombre)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { nuevoTelefono ->
                        // Solo permitir dígitos y limitar a 9 caracteres
                        if (nuevoTelefono.all { it.isDigit() } && nuevoTelefono.length <= 9) {
                            telefono = nuevoTelefono
                            mostrarErrorTelefono = !validarTelefono(nuevoTelefono)
                        }
                    },
                    label = { Text("Teléfono (opcional)") },
                    isError = mostrarErrorTelefono,
                    supportingText = {
                        if (mostrarErrorTelefono) {
                            Text("El teléfono debe tener 9 dígitos")
                        } else if (telefono.isNotEmpty()) {
                            Text("${telefono.length}/9 dígitos")
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val nombreValido = validarNombre(nombre)
                    val telefonoValido = validarTelefono(telefono)
                    
                    mostrarErrorNombre = !nombreValido
                    mostrarErrorTelefono = !telefonoValido
                    
                    if (nombreValido && telefonoValido) {
                        onContinuar(nombre.trim(), telefono)
                    }
                },
                enabled = nombre.isNotBlank() && (telefono.isEmpty() || telefono.length == 9)
            ) {
                Text(if (modoEdicion) "Actualizar" else "Continuar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}