package com.leyendapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.leyendapp.app.ui.theme.*

data class NotificacionReal(
    val id: String = "",
    val titulo: String = "",
    val mensaje: String = "",
    val fecha: Long = 0L,
    val tipo: String = "masiva"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificacionesScreen(onVolver: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    var notificaciones by remember { mutableStateOf<List<NotificacionReal>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var leidas by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) {
        db.collection("notificaciones")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    notificaciones = it.documents.mapNotNull { doc ->
                        NotificacionReal(
                            id = doc.id,
                            titulo = doc.getString("titulo") ?: "",
                            mensaje = doc.getString("mensaje") ?: "",
                            fecha = doc.getLong("fecha") ?: 0L,
                            tipo = doc.getString("tipo") ?: "masiva"
                        )
                    }
                    isLoading = false
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("🔔 Notificaciones", color = Gold, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = White)
                    }
                },
                actions = {
                    // Marcar todas como leídas
                    if (notificaciones.any { it.id !in leidas }) {
                        TextButton(onClick = {
                            leidas = notificaciones.map { it.id }.toSet()
                        }) {
                            Text("Marcar todas", color = Gold, fontSize = 12.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleMid)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PurpleMid)
                }
            } else if (notificaciones.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🔔", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Sin notificaciones",
                            color = TextMuted,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "El admin aún no ha enviado mensajes",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notificaciones) { notif ->
                        val esLeida = notif.id in leidas
                        NotificacionRealCard(
                            notificacion = notif,
                            esLeida = esLeida,
                            onClick = {
                                leidas = leidas + notif.id
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificacionRealCard(
    notificacion: NotificacionReal,
    esLeida: Boolean,
    onClick: () -> Unit
) {
    val tiempoTexto = remember(notificacion.fecha) {
        val diff = System.currentTimeMillis() - notificacion.fecha
        when {
            diff < 60_000 -> "ahora"
            diff < 3_600_000 -> "hace ${diff / 60_000} min"
            diff < 86_400_000 -> "hace ${diff / 3_600_000} h"
            else -> "hace ${diff / 86_400_000} d"
        }
    }

    val colorBorde = when (notificacion.tipo) {
        "masiva" -> PurpleLight
        "evento" -> Color(0xFF2E7D32)
        "logro" -> Gold
        else -> PurpleMid
    }

    val emoji = when (notificacion.tipo) {
        "masiva" -> "🔔"
        "evento" -> "📅"
        "logro" -> "🏆"
        else -> "🏛️"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            // No leída = fondo morado claro, leída = blanco
            containerColor = if (esLeida) White else SurfaceLight
        ),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Punto azul si no leída
            if (!esLeida) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(PurpleMid, RoundedCornerShape(4.dp))
                        .align(Alignment.CenterVertically)
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Spacer(modifier = Modifier.width(16.dp))
            }

            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(50.dp)
                    .background(colorBorde, RoundedCornerShape(2.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$emoji ${notificacion.titulo}",
                    fontWeight = if (esLeida) FontWeight.Normal else FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (esLeida) TextMuted else PurpleMid
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = notificacion.mensaje,
                    fontSize = 12.sp,
                    color = if (esLeida) TextMuted else TextDark,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tiempoTexto,
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
        }
    }
}