@file:OptIn(ExperimentalMaterial3Api::class)

package com.zenfrig.apiclienteyape.pantallas

import android.content.Context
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zenfrig.apiclienteyape.pago.*
import kotlinx.coroutines.coroutineScope

@Composable
fun PantallaPago(navegarAtras: () -> Unit){
    val contexto = LocalContext.current
    val pagoDAO = remember { PagoDAO(contexto) }

    val pagoViewModel: PagoViewModel = viewModel(factory = PagoViewModelFactory(pagoDAO))
    val listaPagos by pagoViewModel.listaPagos.collectAsState()
    val isLoading by pagoViewModel.isRefreshing.collectAsState()

    // Cargar pagos al entrar a la pantalla
    LaunchedEffect(Unit) {
        pagoViewModel.cargarPagos()
    }

    Scaffold (
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = { Text(text = "Pagos Recibidos") },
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
        }
    ) { paddingValues ->

        PullToRefreshBox(
            modifier = Modifier.padding(paddingValues),
            isRefreshing = isLoading,
            onRefresh = { pagoViewModel.cargarPagos() }
        ){
            if (listaPagos.isEmpty() && !isLoading) {
                // Mostrar mensaje cuando no hay pagos
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay pagos registrados",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
            } else {
                CuerpoPagos(PaddingValues(), listaPagos)
            }
        }
    }
}

@Composable
fun CuerpoPagos(paddingValues: PaddingValues, listaPagos: List<Pago>){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues) // Aplica padding correctamente
    ) {
        //Lista de pagos
        ComponentesPagos(listaPagos)
    }
}

@Composable
fun ComponentesPagos(pagos: List<Pago>){
    LazyColumn (
        modifier = Modifier.padding(horizontal = 16.dp) //margen de separación horizontal en ambos lados
    ){
        items(pagos){
            pago ->
            MiComponente(pago)
            HorizontalDivider(
                modifier = Modifier.padding(top = 8.dp),
                thickness = 0.5.dp,
                color = Color.LightGray
            )
        }
    }
}

@Composable
fun MiComponente(pago: Pago){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        // Primera fila: Nombre y Entidad
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Nombre (limitado a 20 caracteres)
            val nombreAcortado = if (pago.nombre.length > 20) {
                pago.nombre.substring(0, 20)
            } else {
                pago.nombre
            }

            Text(
                text = nombreAcortado,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp
            )
            // Entidad (Yape/BCP)
            Text(
                text = pago.entidad,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp
            )
        }

        // Segunda fila: Monto y Fecha
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Monto con S/ prefix
            Text(
                text = "S/${pago.monto}",
                fontSize = 16.sp
            )
            // Fecha
            Text(
                text = pago.tiempo,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }

        // Tercera fila: Código de seguridad (solo si es Yape y el código no está vacío)
        if (pago.entidad == "Yape" && pago.codigo.isNotEmpty() && pago.codigo != "No encontrado" && pago.codigo != "Desconocido" && pago.codigo != "Error obtencion") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Cod. seguridad: ${pago.codigo}",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}