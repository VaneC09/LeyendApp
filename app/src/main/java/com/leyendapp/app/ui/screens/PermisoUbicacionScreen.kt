package com.leyendapp.app.ui.screens

import android.Manifest
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.*
import com.leyendapp.app.ui.theme.*

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermisoUbicacionScreen(
    onPermisoOtorgado: () -> Unit
) {
    val locationPermission = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    LaunchedEffect(locationPermission.allPermissionsGranted) {
        if (locationPermission.allPermissionsGranted) {
            onPermisoOtorgado()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.LocationOn,
            contentDescription = null,
            tint = PurpleMid,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Permiso de ubicación",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PurpleMid,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "LeyendApp necesita acceso a tu ubicación para mostrarte las leyendas cercanas y desbloquearlas al acercarte físicamente a ellas.",
            fontSize = 14.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { locationPermission.launchMultiplePermissionRequest() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurpleMid)
        ) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Gold)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Permitir ubicación",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Gold
            )
        }

        if (locationPermission.shouldShowRationale) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Sin este permiso no podrás descubrir las leyendas cerca de ti.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }
    }
}