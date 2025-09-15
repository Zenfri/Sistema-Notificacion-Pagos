@file:OptIn(ExperimentalMaterial3Api::class)

package com.zenfrig.notificacionz1.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

@Composable
fun PantallaEsqueleto(navegarAtras: () -> Unit, navegarAX: () -> Unit){
    Scaffold (
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = { Text(text = "Pantalla Inicio") },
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
        }
    )
    {
            paddingValues -> CuerpoEsqueleto(paddingValues, navegarAX)
    }
}

@Composable
fun CuerpoEsqueleto(paddingValues: PaddingValues, navegarAPago: () -> Unit) {
}