@file:OptIn(ExperimentalMaterial3Api::class)

package com.zenfrig.notificacionz1.pantallas

import android.content.Intent
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenfrig.notificacionz1.notificacion.NotificacionService
import com.zenfrig.notificacionz1.permisos.PermisoEscucharNotificaciones
import com.zenfrig.notificacionz1.utils.NotificacionServiceState

@Composable
fun PantallaInciio(navegarAPago: () -> Unit, navegarAEncargados: () -> Unit){
    Scaffold (
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = { Text(text = "Pantalla Inicio") }
            )
        }
    )
    {
        paddingValues -> CuerpoInicio(paddingValues, navegarAPago, navegarAEncargados)
    }
}

@Composable
fun CuerpoInicio(paddingValues: PaddingValues, navegarAPago: () -> Unit, navegarAEncargados: ()-> Unit){
    //Obtener contexto
    val contexto = LocalContext.current

    //Estado del NotificacionService
    val stateListenerService by NotificacionService.stateListenerService.collectAsState(initial = false)

    //Animación al cambiar de Dp la Imagen
    val animacionMedidaDp: Dp by animateDpAsState(targetValue = if(stateListenerService) 300.dp else 150.dp)

    Column(
        modifier = Modifier
            .padding(paddingValues) //Respeta el espacio del TopAppBar
            .fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        separadorAltura(50)

        //Texto "Activado o Desactivado"
        Text(if(stateListenerService) "Activado" else "Desactivado")
        separadorAltura(15)

        //Imagen
        miImagen(animacionMedidaDp, stateListenerService)
        separadorAltura(15)

        //Botón Activar o Desactivar
        Button(
            onClick = {
                if (stateListenerService) {
                    //Si está activo el botón rederigirá para deshabilitar el servicio
                    Toast.makeText(contexto, "Desactiva el servicio en la configuración", Toast.LENGTH_LONG).show()
                    contexto.startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                } else {
                    if(PermisoEscucharNotificaciones.verificarPermisoServicioNotificaciones(contexto)){
                        Log.d("NotificacionService", "PantallaInicio, la app tiene permiso, iniciando servicio con startForegroundService (Android O+)")
                        // Reiniciar Componente NotificacionService
                        NotificacionServiceState.reinciarComponente(contexto)
                    }
                    else{
                        Log.d("NotificacionService", "PantallaInicio, la app no tiene permiso, abriendo config")
                        //Si no tiene permiso, abrir confi de permisos
                        //Si está desactuvado el botón rederigirá para habilitar el servicio
                        Toast.makeText(contexto, "Active el servicio en la configuración", Toast.LENGTH_LONG).show()
                        contexto.startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                    }
                }
            }
        ) {
            Text(if(stateListenerService) "Desactivar" else "Activar")
        }
        separadorAltura(20)

        //Botón de pagos Recibidos
        Button( onClick = {
            navegarAPago()
            }
        ) {
            Text(text = "Ir a Pagos Recibidos")
        }
        Spacer(modifier = Modifier.height(16.dp))

        //Ir a transmisión
        Button(
            onClick = {
                navegarAEncargados()
            }
        ) {
            Text(text = "Ir a Encargados")
        }
        /*
        Button(
            onClick = {
                crearNotificacionPrueba(contexto)
            }
        ) {
            Text(text = "Crear Notificación de Prueba")
        }*/
    }
}


@Composable
fun miImagen(medidaImg: Dp, estadoServicio: Boolean = false){

    val escala = if(estadoServicio) animarPalpitacionImg() else 1f

    Image(
        //Propiedades:
        painter = painterResource(id = com.zenfrig.notificacionz1.R.drawable.auricular_azul),
        contentDescription = "Imagen de audífonos azules",
        contentScale = ContentScale.FillWidth,
        modifier = Modifier
            .size(medidaImg)
            .scale(escala) //Escala que puede ser fluida
            .clip(CircleShape)
            .border(5.dp, Color.DarkGray, CircleShape)
            .padding(5.dp) //separación del borde con la imagen
    )
}

@Composable
fun animarPalpitacionImg(): Float{

    val infinitaTransicion = rememberInfiniteTransition()

    val escala by infinitaTransicion.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000), //La anim. dura 1 segundo
            repeatMode = RepeatMode.Reverse //Se ejecuta para siempre
        )
    )
    return escala
}

@Composable
fun separadorAltura(y: Int){
    Spacer(modifier = Modifier.height(y.dp))
}