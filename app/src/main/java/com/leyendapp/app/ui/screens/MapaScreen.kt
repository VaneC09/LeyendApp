package com.leyendapp.app.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.accompanist.permissions.*
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.maps.android.compose.*
import com.leyendapp.app.model.Leyenda
import com.leyendapp.app.navigation.Screen
import com.leyendapp.app.ui.theme.*

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun MapaScreen(
    navController: NavHostController,
    onVerDetalle: (String) -> Unit,
    onIrAPerfil: () -> Unit,
    onIrAForo: () -> Unit,
    onIrANotificaciones: () -> Unit
) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    var leyendas by remember { mutableStateOf<List<Leyenda>>(emptyList()) }
    var leyendaSeleccionada by remember { mutableStateOf<Leyenda?>(null) }
    var ubicacionActual by remember { mutableStateOf<Location?>(null) }
    var leyendasCercanas by remember { mutableStateOf<List<Leyenda>>(emptyList()) }

    val toluca = LatLng(19.2826, -99.6557)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(toluca, 14f)
    }

    val locationPermission = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    // Pedir permiso automáticamente como popup sin pantalla extra
    LaunchedEffect(Unit) {
        if (!locationPermission.allPermissionsGranted) {
            locationPermission.launchMultiplePermissionRequest()
        }
    }

    // Obtener ubicación real cuando se otorga el permiso
    LaunchedEffect(locationPermission.allPermissionsGranted) {
        if (locationPermission.allPermissionsGranted) {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            val cancellationToken = CancellationTokenSource()
            fusedClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            ).addOnSuccessListener { location ->
                location?.let {
                    ubicacionActual = it
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(
                        LatLng(it.latitude, it.longitude), 15f
                    )
                }
            }
        }
    }

    // Filtrar leyendas cercanas menos de 1km
    LaunchedEffect(ubicacionActual, leyendas) {
        ubicacionActual?.let { loc ->
            leyendasCercanas = leyendas.filter { leyenda ->
                val resultado = FloatArray(1)
                Location.distanceBetween(
                    loc.latitude, loc.longitude,
                    leyenda.latitud, leyenda.longitud,
                    resultado
                )
                resultado[0] <= 1000f
            }
        } ?: run {
            leyendasCercanas = leyendas
        }
    }

    // Cargar leyendas desde Firestore
    LaunchedEffect(Unit) {
        db.collection("leyendas")
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    leyendas = it.documents.mapNotNull { doc ->
                        doc.toObject(Leyenda::class.java)?.copy(id = doc.id)
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "🗺️ Mapa de leyendas",
                        fontWeight = FontWeight.Bold,
                        color = Gold,
                        fontSize = 18.sp
                    )
                },
                actions = {
                    IconButton(onClick = onIrANotificaciones) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = White)
                    }
                    IconButton(onClick = onIrAPerfil) {
                        Icon(Icons.Default.Person, contentDescription = "Perfil", tint = White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleMid)
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = White) {
                NavigationBar(containerColor = White) {
                    NavigationBarItem(
                        selected = true,
                        onClick = {},
                        icon = { Icon(Icons.Default.Map, contentDescription = "Mapa") },
                        label = { Text("🗺️ Mapa", fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PurpleMid,
                            selectedTextColor = PurpleMid,
                            indicatorColor = SurfaceLight
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(Screen.ListaLeyendas.route) },
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = "Leyendas") },
                        label = { Text("📖 Leyendas", fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PurpleMid,
                            selectedTextColor = PurpleMid
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onIrAPerfil,
                        icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Logros") },
                        label = { Text("🏆 Logros", fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PurpleMid,
                            selectedTextColor = PurpleMid
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onIrAForo,
                        icon = { Icon(Icons.Default.Forum, contentDescription = "Foro") },
                        label = { Text("💬 Foro", fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PurpleMid,
                            selectedTextColor = PurpleMid
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = locationPermission.allPermissionsGranted
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    myLocationButtonEnabled = locationPermission.allPermissionsGranted
                )
            ) {
                leyendas.forEach { leyenda ->
                    val pos = LatLng(leyenda.latitud, leyenda.longitud)
                    Marker(
                        state = MarkerState(position = pos),
                        title = leyenda.titulo,
                        snippet = "📍 ${leyenda.ubicacion}",
                        onClick = {
                            leyendaSeleccionada = leyenda
                            false
                        }
                    )
                }
            }

            // Bottom sheet leyendas cercanas
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(White)
                    .padding(16.dp)
            ) {
                Text(
                    text = if (ubicacionActual != null)
                        "📍 Cerca de ti (${leyendasCercanas.size})"
                    else
                        "🏛️ Todas las leyendas",
                    fontWeight = FontWeight.Bold,
                    color = PurpleMid,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                if (leyendas.isEmpty()) {
                    Text(
                        text = "✨ Cargando leyendas...",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                } else {
                    val mostrar = if (leyendasCercanas.isNotEmpty()) leyendasCercanas else leyendas
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(mostrar) { leyenda ->
                            LeyendaCard(
                                leyenda = leyenda,
                                onClick = { onVerDetalle(leyenda.id) }
                            )
                        }
                    }
                }
            }

            // Dialog al tocar un marker
            leyendaSeleccionada?.let { leyenda ->
                AlertDialog(
                    onDismissRequest = { leyendaSeleccionada = null },
                    title = {
                        Text(
                            "🏛️ ${leyenda.titulo}",
                            fontWeight = FontWeight.Bold,
                            color = PurpleMid
                        )
                    },
                    text = {
                        Column {
                            Text("📍 ${leyenda.ubicacion}", fontSize = 13.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                leyenda.descripcion.take(120) + "...",
                                fontSize = 13.sp,
                                color = TextDark
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                leyendaSeleccionada = null
                                onVerDetalle(leyenda.id)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PurpleMid)
                        ) {
                            Text("👁️ Ver leyenda", color = Gold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { leyendaSeleccionada = null }) {
                            Text("Cerrar", color = TextMuted)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun LeyendaCard(
    leyenda: Leyenda,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = leyenda.categoria,
                    fontSize = 8.sp,
                    color = PurpleLight,
                    modifier = Modifier
                        .background(PurpleSurface, RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Text(text = "🔓", fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = leyenda.titulo,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = PurpleMid,
                maxLines = 1
            )
            Text(
                text = "📍 ${leyenda.ubicacion}",
                fontSize = 10.sp,
                color = TextMuted,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "👁️ Ver leyenda →",
                fontSize = 10.sp,
                color = Gold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}