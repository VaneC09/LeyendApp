package com.leyendapp.app.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leyendapp.app.ui.theme.*

@Composable
fun ConexionBanner() {
    val context = LocalContext.current
    var hayConexion by remember { mutableStateOf(true) }
    var mostrarBannerConectado by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (!hayConexion) mostrarBannerConectado = true
                hayConexion = true
            }
            override fun onLost(network: Network) {
                hayConexion = false
                mostrarBannerConectado = false
            }
        }

        cm.registerNetworkCallback(request, callback)
        onDispose { cm.unregisterNetworkCallback(callback) }
    }

    // Ocultar banner de "conectado" después de 3 segundos
    LaunchedEffect(mostrarBannerConectado) {
        if (mostrarBannerConectado) {
            kotlinx.coroutines.delay(3000)
            mostrarBannerConectado = false
        }
    }

    AnimatedVisibility(
        visible = !hayConexion || mostrarBannerConectado,
        enter = slideInVertically() + fadeIn(),
        exit = slideOutVertically() + fadeOut()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (hayConexion) Color(0xFF2E7D32) else Color(0xFFB71C1C)
                )
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                if (hayConexion) Icons.Default.Wifi else Icons.Default.WifiOff,
                contentDescription = null,
                tint = White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (hayConexion)
                    "✅ Conexión restaurada — sincronizando..."
                else
                    "📵 Sin conexión — datos guardados localmente",
                color = White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}