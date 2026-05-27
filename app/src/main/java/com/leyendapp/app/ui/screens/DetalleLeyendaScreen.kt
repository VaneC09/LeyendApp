package com.leyendapp.app.ui.screens

import android.annotation.SuppressLint
import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.leyendapp.app.model.Leyenda
import com.leyendapp.app.ui.theme.*

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleLeyendaScreen(
    leyendaId: String,
    onVolver: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid ?: ""
    val context = LocalContext.current

    var leyenda by remember { mutableStateOf<Leyenda?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var yaDesbloqueada by remember { mutableStateOf(false) }
    var mostrarLogroDialog by remember { mutableStateOf(false) }
    var favorito by remember { mutableStateOf(false) }
    var errorDistancia by remember { mutableStateOf("") }

    // Cargar leyenda
    LaunchedEffect(leyendaId) {
        db.collection("leyendas").document(leyendaId).get()
            .addOnSuccessListener { doc ->
                leyenda = doc.toObject(Leyenda::class.java)?.copy(id = doc.id)
                isLoading = false
            }

        if (uid.isNotEmpty()) {
            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    val desbloqueadas = doc.get("leyendasDesbloqueadas") as? List<*>
                    yaDesbloqueada = desbloqueadas?.contains(leyendaId) == true
                }
        }
    }

    // Desbloquear leyenda con verificación de distancia GPS
    fun desbloquearLeyenda() {
        if (uid.isEmpty() || yaDesbloqueada) return
        errorDistancia = ""

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val cancellationToken = CancellationTokenSource()

        fusedClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationToken.token
        ).addOnSuccessListener { location ->
            if (location == null) {
                errorDistancia = "❌ No se pudo obtener tu ubicación. Activa el GPS e intenta de nuevo."
                return@addOnSuccessListener
            }

            val resultado = FloatArray(1)
            Location.distanceBetween(
                location.latitude, location.longitude,
                leyenda!!.latitud, leyenda!!.longitud,
                resultado
            )
            val distanciaMetros = resultado[0]
            val radioRequerido = leyenda!!.radioDesbloqueoMetros

            if (distanciaMetros <= radioRequerido) {
                db.collection("users").document(uid)
                    .update(
                        "leyendasDesbloqueadas", FieldValue.arrayUnion(leyendaId),
                        "puntos", FieldValue.increment(50)
                    )
                    .addOnSuccessListener {
                        yaDesbloqueada = true
                        mostrarLogroDialog = true
                        errorDistancia = ""
                    }
            } else {
                errorDistancia = "📍 Estás a ${distanciaMetros.toInt()}m de esta leyenda. " +
                        "Necesitas estar a menos de ${radioRequerido.toInt()}m para desbloquearla. " +
                        "¡Acércate al lugar!"
            }
        }.addOnFailureListener {
            errorDistancia = "❌ Error al obtener ubicación. Verifica tu GPS."
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = leyenda?.titulo ?: "Leyenda",
                        color = White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = White)
                    }
                },
                actions = {
                    IconButton(onClick = { favorito = !favorito }) {
                        Icon(
                            if (favorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = if (favorito) Gold else White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleDark)
            )
        }
    ) { paddingValues ->

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PurpleMid)
            }
            return@Scaffold
        }

        leyenda?.let { l ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // Hero header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(PurpleDark),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (l.categoria) {
                            "Terror" -> "👻"
                            "Misterio" -> "🔮"
                            "Sobrenatural" -> "⚡"
                            "Histórica" -> "📜"
                            "Leyenda urbana" -> "🌆"
                            "Romance" -> "💀"
                            else -> "🏛️"
                        },
                        fontSize = 72.sp
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PurpleLight
                        ) {
                            Text(
                                text = l.categoria.uppercase(),
                                color = Gold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = l.titulo,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = PurpleMid
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PurpleLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = l.ubicacion,
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = Gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "4.8",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderLight)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "🏛️ La leyenda",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PurpleMid,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = l.descripcion,
                        fontSize = 14.sp,
                        color = TextDark,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Justify
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Mensaje de distancia
                    if (errorDistancia.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFFF3E0)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(text = "📍", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errorDistancia,
                                    fontSize = 13.sp,
                                    color = Color(0xFFE65100),
                                    lineHeight = 18.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Botón desbloquear / ya desbloqueada
                    if (yaDesbloqueada) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF2E7D32),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "✅ ¡Leyenda desbloqueada! +50 pts",
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { desbloquearLeyenda() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(25.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PurpleMid)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Gold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "🔓 Desbloquear leyenda (+50 pts)",
                                color = Gold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PurpleMid)
                    ) {
                        Icon(Icons.Default.Forum, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "💬 Compartir al foro",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }

    // Dialog logro desbloqueado
    if (mostrarLogroDialog) {
        AlertDialog(
            onDismissRequest = { mostrarLogroDialog = false },
            title = {
                Text(
                    text = "🏆 ¡Logro desbloqueado!",
                    fontWeight = FontWeight.Bold,
                    color = PurpleMid,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🦇", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Obtuviste la insignia \"Iniciado\"",
                        textAlign = TextAlign.Center,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "+50 puntos agregados a tu perfil",
                        color = PurpleLight,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { mostrarLogroDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleMid)
                ) {
                    Text("¡Genial! 🎉", color = Gold)
                }
            },
            containerColor = White
        )
    }
}