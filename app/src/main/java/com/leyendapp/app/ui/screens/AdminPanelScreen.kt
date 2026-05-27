package com.leyendapp.app.ui.screens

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
import com.leyendapp.app.model.Leyenda
import com.leyendapp.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    onAgregarLeyenda: () -> Unit,
    onEditarLeyenda: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()

    var leyendas by remember { mutableStateOf<List<Leyenda>>(emptyList()) }
    var totalUsuarios by remember { mutableStateOf(0) }
    var leyendaAEliminar by remember { mutableStateOf<Leyenda?>(null) }
    var mostrarDialogNotif by remember { mutableStateOf(false) }
    var mensajeNotif by remember { mutableStateOf("") }
    var tituloNotif by remember { mutableStateOf("🏛️ LeyendApp") }
    var mostrarDialogSesion by remember { mutableStateOf(false) }
    var notifEnviada by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        db.collection("leyendas")
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    leyendas = it.documents.mapNotNull { doc ->
                        doc.toObject(Leyenda::class.java)?.copy(id = doc.id)
                    }
                }
            }
        db.collection("users")
            .addSnapshotListener { snapshot, _ ->
                totalUsuarios = snapshot?.size() ?: 0
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("⚙️ Panel Admin", color = Gold, fontWeight = FontWeight.Bold)
                },
                actions = {
                    IconButton(onClick = { mostrarDialogSesion = true }) {
                        Icon(Icons.Default.Logout, contentDescription = "Cerrar sesión", tint = White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleDark)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAgregarLeyenda,
                containerColor = Gold,
                contentColor = PurpleDark
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar leyenda")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AdminStatCard(
                        emoji = "🏛️",
                        valor = "${leyendas.size}",
                        label = "Leyendas",
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        emoji = "👥",
                        valor = "$totalUsuarios",
                        label = "Usuarios",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Notif enviada exitosamente
            if (notifEnviada) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "✅ Notificación registrada y enviada a $totalUsuarios usuarios",
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Botón notificación masiva
            item {
                OutlinedButton(
                    onClick = {
                        notifEnviada = false
                        mostrarDialogNotif = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PurpleMid)
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("🔔 Enviar notificación masiva", fontWeight = FontWeight.Bold)
                }
            }

            // Header lista
            item {
                Text(
                    text = "🏛️ Leyendas registradas",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleMid
                )
            }

            if (leyendas.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🏛️", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No hay leyendas aún",
                                color = TextMuted,
                                fontSize = 14.sp
                            )
                            TextButton(onClick = onAgregarLeyenda) {
                                Text("➕ Agregar primera leyenda", color = PurpleMid)
                            }
                        }
                    }
                }
            } else {
                items(leyendas) { leyenda ->
                    AdminLeyendaCard(
                        leyenda = leyenda,
                        onEditar = { onEditarLeyenda(leyenda.id) },
                        onEliminar = { leyendaAEliminar = leyenda }
                    )
                }
            }
        }
    }

    // Dialog eliminar leyenda
    leyendaAEliminar?.let { leyenda ->
        AlertDialog(
            onDismissRequest = { leyendaAEliminar = null },
            title = {
                Text("🗑️ Eliminar leyenda", fontWeight = FontWeight.Bold, color = Color.Red)
            },
            text = {
                Text("¿Estás segura de eliminar \"${leyenda.titulo}\"? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        db.collection("leyendas").document(leyenda.id).delete()
                        leyendaAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Eliminar", color = White)
                }
            },
            dismissButton = {
                TextButton(onClick = { leyendaAEliminar = null }) {
                    Text("Cancelar", color = TextMuted)
                }
            }
        )
    }

    // Dialog notificación masiva
    if (mostrarDialogNotif) {
        AlertDialog(
            onDismissRequest = { mostrarDialogNotif = false },
            title = {
                Text("🔔 Notificación masiva", fontWeight = FontWeight.Bold, color = PurpleMid)
            },
            text = {
                Column {
                    Text(
                        text = "Se enviará a todos los usuarios de LeyendApp",
                        fontSize = 13.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    OutlinedTextField(
                        value = tituloNotif,
                        onValueChange = { tituloNotif = it },
                        label = { Text("Título") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurpleMid,
                            cursorColor = PurpleMid
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = mensajeNotif,
                        onValueChange = { mensajeNotif = it },
                        label = { Text("Mensaje") },
                        placeholder = { Text("Ej: Nueva leyenda disponible cerca de ti") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurpleMid,
                            cursorColor = PurpleMid
                        ),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mensajeNotif.isNotBlank()) {
                            // Guardar notificación en Firestore
                            val notificacion = hashMapOf(
                                "titulo" to tituloNotif,
                                "mensaje" to mensajeNotif,
                                "fecha" to System.currentTimeMillis(),
                                "tipo" to "masiva",
                                "enviadoPor" to "admin"
                            )
                            db.collection("notificaciones").add(notificacion)
                                .addOnSuccessListener {
                                    notifEnviada = true
                                    mensajeNotif = ""
                                    tituloNotif = "🏛️ LeyendApp"
                                    mostrarDialogNotif = false
                                }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleMid),
                    enabled = mensajeNotif.isNotBlank()
                ) {
                    Text("📤 Enviar", color = Gold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    mostrarDialogNotif = false
                    mensajeNotif = ""
                    tituloNotif = "🏛️ LeyendApp"
                }) {
                    Text("Cancelar", color = TextMuted)
                }
            }
        )
    }

    // Dialog cerrar sesión
    if (mostrarDialogSesion) {
        AlertDialog(
            onDismissRequest = { mostrarDialogSesion = false },
            title = {
                Text("🚪 Cerrar sesión", fontWeight = FontWeight.Bold, color = PurpleMid)
            },
            text = { Text("¿Deseas cerrar sesión del panel de administrador?") },
            confirmButton = {
                Button(
                    onClick = {
                        com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                        mostrarDialogSesion = false
                        onCerrarSesion()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Cerrar sesión", color = White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogSesion = false }) {
                    Text("Cancelar", color = TextMuted)
                }
            }
        )
    }
}

@Composable
fun AdminStatCard(
    emoji: String,
    valor: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = valor,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PurpleMid
            )
            Text(
                text = label,
                fontSize = 12.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
fun AdminLeyendaCard(
    leyenda: Leyenda,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = leyenda.titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = PurpleMid
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "📍 ${leyenda.ubicacion}",
                    fontSize = 12.sp,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceLight
                ) {
                    Text(
                        text = when (leyenda.categoria) {
                            "Terror" -> "👻 Terror"
                            "Misterio" -> "🔮 Misterio"
                            "Sobrenatural" -> "⚡ Sobrenatural"
                            "Histórica" -> "📜 Histórica"
                            "Leyenda urbana" -> "🌆 Urbana"
                            else -> leyenda.categoria
                        },
                        fontSize = 10.sp,
                        color = PurpleLight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onEditar) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = PurpleMid,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = Color.Red,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}