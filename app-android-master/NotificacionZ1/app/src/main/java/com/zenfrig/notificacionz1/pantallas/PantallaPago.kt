@file:OptIn(ExperimentalMaterial3Api::class)

package com.zenfrig.notificacionz1.pantallas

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
import com.zenfrig.notificacionz1.pago.Pago
import com.zenfrig.notificacionz1.pago.PagoDAO
import com.zenfrig.notificacionz1.pago.PagoViewModel
import com.zenfrig.notificacionz1.pago.PagoViewModelFactory
import kotlinx.coroutines.coroutineScope


private val lPagosPrueba : List<Pago> = listOf(
    Pago(1, "Yape", "Noemi Y. Apolinario C.", "154.50", "24-05-2025 | 17:05:02", "403"),
    Pago(2, "Yape", "Mariela Ramirez L.", "20.00", "24-03-2025 | 14:05:02", "401"),
    Pago(3, "BCP", "Luis A. Isidro S.", "200.00", "22-05-2025 | 12:00:02"),
    Pago(4, "Yape", "Carlos M. Fernandez", "320.75", "23-05-2025 | 09:15:45", "502"),
    Pago(5, "Yape", "Ana L. Gonzales", "75.00", "21-05-2025 | 18:30:10", "499"),
    Pago(6, "BCP", "Miguel A. Soto", "1500.00", "20-05-2025 | 11:22:33"),
    Pago(7, "Yape", "Patricia R. López", "45.20", "25-05-2025 | 08:05:55", "510"),
    Pago(8, "BCP", "Jorge D. Castillo", "980.00", "19-05-2025 | 14:40:00"),
    Pago(9, "Yape", "Sofía M. Alvarez", "100.00", "18-05-2025 | 16:00:20", "488"),
    Pago(10, "Yape", "Ricardo F. Pérez", "215.30", "17-05-2025 | 20:45:12", "475")
)

@Composable
fun PantallaPago(navegarAtras: () -> Unit){
    val contexto = LocalContext.current //Obtiene el contexto actual
    val pagoDAO = remember { PagoDAO(contexto) }

    val pagoViewModel: PagoViewModel = viewModel(factory = PagoViewModelFactory(pagoDAO))
    val listaPagos by pagoViewModel.listaPagos.collectAsState()

    // Estado para controlar el indicador de refresh
    val isLoading by pagoViewModel.isRefreshing.collectAsState()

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
    )
    {
        paddingValues ->

        //Deslizar para actualizar la Lista
        PullToRefreshBox(
            modifier = Modifier.padding(paddingValues),
            isRefreshing = isLoading, //Controla si se muestra el indicador de carga
            onRefresh = { pagoViewModel.cargarPagos() } //Ación cuando deslizamos hacia abajo
        ){
            CuerpoPagos(PaddingValues(), listaPagos)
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
        if (pago.entidad == "Yape" && pago.codigo.isNotEmpty()) {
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