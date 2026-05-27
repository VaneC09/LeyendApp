package com.leyendapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.leyendapp.app.model.User
import com.leyendapp.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid ?: ""

    var user by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var mostrarDialogSesion by remember { mutableStateOf(false) }
    var irACamara by remember { mutableStateOf(false) }

    val insigniasDisponibles = listOf(
        Triple("🦇", "Iniciado", 1),
        Triple("🔮", "Vidente", 3),
        Triple("🗺️", "Explorador", 5),
        Triple("🏛️", "Cronista", 10),
        Triple("👻", "Espectral", 15),
        Triple("🌙", "Nocturno", 20),
        Triple("⚡", "Legendario", 30),
        Triple("🔥", "Inmortal", 50)
    )

    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            db.collection("users").document(uid)
                .addSnapshotListener { doc, _ ->
                    doc?.let {
                        user = User(
                            uid = it.getString("uid") ?: "",
                            nombre = it.getString("nombre") ?: "",
                            email = it.getString("email") ?: "",
                            rol = it.getString("rol") ?: "usuario",
                            puntos = (it.getLong("puntos") ?: 0L).toInt(),
                            nivel = (it.getLong("nivel") ?: 1L).toInt(),
                            insignias = (it.get("insignias") as? List<*>)
                                ?.filterIsInstance<String>() ?: emptyList(),
                            leyendasDesbloqueadas = (it.get("leyendasDesbloqueadas") as? List<*>)
                                ?.filterIsInstance<String>() ?: emptyList(),
                            fotoPerfil = it.getString("fotoPerfil") // Cargar la URL de la foto
                        )
                        isLoading = false
                    }
                }
        }
    }

    if (irACamara) {
        CamaraScreen(
            titulo = "Foto de perfil",
            onFotoSubida = { url -> 
                irACamara = false 
            },
            onVolver = { irACamara = false }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("👤 Mi perfil", color = White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = White)
                    }
                },
                actions = {
                    IconButton(onClick = { mostrarDialogSesion = true }) {
                        Icon(Icons.Default.Logout, contentDescription = "Cerrar sesión", tint = White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleMid)
            )
        }
    ) { paddingValues ->

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PurpleMid)
            }
            return@Scaffold
        }

        user?.let { u ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().background(PurpleDark).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(88.dp), contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(PurpleLight)
                                .clickable { irACamara = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (!u.fotoPerfil.isNullOrEmpty()) {
                                AsyncImage(
                                    model = u.fotoPerfil,
                                    contentDescription = "Foto de perfil",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = u.nombre.firstOrNull()?.toString() ?: "U",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                            }
                        }
                        Box(
                            modifier = Modifier.size(26.dp).clip(CircleShape).background(Gold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = PurpleDark, modifier = Modifier.size(14.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "📷 Toca para cambiar foto", fontSize = 10.sp, color = Color(0xFFB09AD0))
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = u.nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = White)
                    Text(text = "🧭 Explorador · Nivel ${u.nivel}", fontSize = 13.sp, color = Color(0xFFB09AD0))

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        StatItem(valor = "⭐ ${u.puntos}", label = "Puntos")
                        StatItem(valor = "🏛️ ${u.leyendasDesbloqueadas.size}", label = "Leyendas")
                        StatItem(valor = "🏆 ${u.insignias.size}", label = "Insignias")
                    }
                }

                Column(modifier = Modifier.padding(20.dp)) {
                    val progreso = (u.puntos % 100) / 100f
                    Text(text = "📈 Progreso al Nivel ${u.nivel + 1}", fontSize = 13.sp, color = TextMuted, modifier = Modifier.padding(bottom = 6.dp))
                    LinearProgressIndicator(progress = { progreso }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = PurpleLight, trackColor = BorderLight)
                    Text(text = "${u.puntos % 100} / 100 pts", fontSize = 11.sp, color = TextMuted, modifier = Modifier.padding(top = 4.dp))

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(text = "🏅 Mis insignias", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PurpleMid, modifier = Modifier.padding(bottom = 12.dp))

                    val filas = insigniasDisponibles.chunked(4)
                    filas.forEach { fila ->
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            fila.forEach { (emoji, nombre, requeridas) ->
                                val desbloqueada = u.leyendasDesbloqueadas.size >= requeridas
                                InsigniaItem(emoji = emoji, nombre = nombre, desbloqueada = desbloqueada)
                            }
                            repeat(4 - fila.size) { Spacer(modifier = Modifier.width(60.dp)) }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = BorderLight)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = "ℹ️ Información de cuenta", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PurpleMid, modifier = Modifier.padding(bottom = 12.dp))
                    InfoRow(icon = Icons.Default.Email, label = "Correo", valor = u.email)
                    InfoRow(icon = Icons.Default.Shield, label = "Rol", valor = u.rol.replaceFirstChar { it.uppercase() })

                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedButton(onClick = { mostrarDialogSesion = true }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(25.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)) {
                        Icon(Icons.Default.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("🚪 Cerrar sesión", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (mostrarDialogSesion) {
        AlertDialog(
            onDismissRequest = { mostrarDialogSesion = false },
            title = { Text("🚪 Cerrar sesión", fontWeight = FontWeight.Bold, color = PurpleMid) },
            text = { Text("¿Estás segura de que deseas cerrar sesión?") },
            confirmButton = {
                Button(onClick = { auth.signOut(); mostrarDialogSesion = false; onCerrarSesion() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Cerrar sesión", color = White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogSesion = false }) { Text("Cancelar", color = TextMuted) }
            }
        )
    }
}

@Composable
fun StatItem(valor: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = valor, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold)
        Text(text = label, fontSize = 11.sp, color = Color(0xFFB09AD0))
    }
}

@Composable
fun InsigniaItem(emoji: String, nombre: String, desbloqueada: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(60.dp)) {
        Text(text = if (desbloqueada) emoji else "🔒", fontSize = 28.sp, color = if (desbloqueada) Color.Unspecified else Color.Gray)
        Text(text = if (desbloqueada) nombre else "???", fontSize = 9.sp, color = if (desbloqueada) TextDark else TextMuted, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = PurpleLight, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, color = TextMuted, fontSize = 13.sp, modifier = Modifier.width(80.dp))
        Text(text = valor, color = TextDark, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
