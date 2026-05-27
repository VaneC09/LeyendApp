package com.leyendapp.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.leyendapp.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAgregarLeyendaScreen(onVolver: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf("") }
    var latitud by remember { mutableStateOf("") }
    var longitud by remember { mutableStateOf("") }
    var radioDesbloqueo by remember { mutableStateOf("300") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var exitoMsg by remember { mutableStateOf("") }
    var expandedCategoria by remember { mutableStateOf(false) }

    val categorias = listOf("Terror", "Misterio", "Romance", "Histórica", "Sobrenatural", "Leyenda urbana")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Agregar leyenda", color = White, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleDark)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Información de la leyenda",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PurpleMid
            )

            // Título
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it; errorMsg = "" },
                label = { Text("Título de la leyenda") },
                leadingIcon = {
                    Icon(Icons.Default.AutoStories, contentDescription = null, tint = PurpleLight)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurpleMid,
                    focusedLabelColor = PurpleMid,
                    cursorColor = PurpleMid
                ),
                singleLine = true
            )

            // Categoría dropdown
            ExposedDropdownMenuBox(
                expanded = expandedCategoria,
                onExpandedChange = { expandedCategoria = it }
            ) {
                OutlinedTextField(
                    value = categoria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    leadingIcon = {
                        Icon(Icons.Default.Category, contentDescription = null, tint = PurpleLight)
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategoria)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleMid,
                        focusedLabelColor = PurpleMid
                    )
                )
                ExposedDropdownMenu(
                    expanded = expandedCategoria,
                    onDismissRequest = { expandedCategoria = false }
                ) {
                    categorias.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                categoria = cat
                                expandedCategoria = false
                            }
                        )
                    }
                }
            }

            // Descripción
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it; errorMsg = "" },
                label = { Text("Descripción / historia") },
                leadingIcon = {
                    Icon(Icons.Default.Description, contentDescription = null, tint = PurpleLight)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurpleMid,
                    focusedLabelColor = PurpleMid,
                    cursorColor = PurpleMid
                ),
                maxLines = 6
            )

            HorizontalDivider(color = BorderLight)

            Text(
                text = "Ubicación GPS",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PurpleMid
            )

            // Nombre ubicación
            OutlinedTextField(
                value = ubicacion,
                onValueChange = { ubicacion = it; errorMsg = "" },
                label = { Text("Nombre del lugar") },
                leadingIcon = {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = PurpleLight)
                },
                placeholder = { Text("Ej: Portal Madero, Toluca") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurpleMid,
                    focusedLabelColor = PurpleMid,
                    cursorColor = PurpleMid
                ),
                singleLine = true
            )

            // Coordenadas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = latitud,
                    onValueChange = { latitud = it; errorMsg = "" },
                    label = { Text("Latitud") },
                    placeholder = { Text("19.2826") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleMid,
                        focusedLabelColor = PurpleMid,
                        cursorColor = PurpleMid
                    ),
                    singleLine = true
                )
                OutlinedTextField(
                    value = longitud,
                    onValueChange = { longitud = it; errorMsg = "" },
                    label = { Text("Longitud") },
                    placeholder = { Text("-99.6557") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleMid,
                        focusedLabelColor = PurpleMid,
                        cursorColor = PurpleMid
                    ),
                    singleLine = true
                )
            }

            // Radio de desbloqueo
            OutlinedTextField(
                value = radioDesbloqueo,
                onValueChange = { radioDesbloqueo = it },
                label = { Text("Radio de desbloqueo (metros)") },
                leadingIcon = {
                    Icon(Icons.Default.RadioButtonChecked, contentDescription = null, tint = PurpleLight)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurpleMid,
                    focusedLabelColor = PurpleMid,
                    cursorColor = PurpleMid
                ),
                singleLine = true,
                supportingText = {
                    Text("Distancia mínima para desbloquear la leyenda", fontSize = 11.sp)
                }
            )

            // Mensajes
            if (errorMsg.isNotEmpty()) {
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            if (exitoMsg.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color(0xFF2E7D32),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = exitoMsg,
                            color = androidx.compose.ui.graphics.Color(0xFF2E7D32),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón guardar
            Button(
                onClick = {
                    when {
                        titulo.isBlank() -> errorMsg = "El título es obligatorio"
                        descripcion.isBlank() -> errorMsg = "La descripción es obligatoria"
                        categoria.isBlank() -> errorMsg = "Selecciona una categoría"
                        ubicacion.isBlank() -> errorMsg = "El nombre del lugar es obligatorio"
                        latitud.isBlank() || longitud.isBlank() -> errorMsg = "Las coordenadas son obligatorias"
                        else -> {
                            val lat = latitud.toDoubleOrNull()
                            val lng = longitud.toDoubleOrNull()
                            val radio = radioDesbloqueo.toDoubleOrNull() ?: 300.0

                            if (lat == null || lng == null) {
                                errorMsg = "Las coordenadas deben ser números válidos"
                                return@Button
                            }

                            isLoading = true
                            val nuevaLeyenda = hashMapOf(
                                "titulo" to titulo.trim(),
                                "descripcion" to descripcion.trim(),
                                "categoria" to categoria,
                                "ubicacion" to ubicacion.trim(),
                                "latitud" to lat,
                                "longitud" to lng,
                                "radioDesbloqueoMetros" to radio,
                                "imagenUrl" to "",
                                "creadoPor" to (auth.currentUser?.uid ?: ""),
                                "fechaCreacion" to System.currentTimeMillis()
                            )

                            db.collection("leyendas")
                                .add(nuevaLeyenda)
                                .addOnSuccessListener {
                                    isLoading = false
                                    exitoMsg = "¡Leyenda guardada exitosamente!"
                                    titulo = ""
                                    descripcion = ""
                                    categoria = ""
                                    ubicacion = ""
                                    latitud = ""
                                    longitud = ""
                                    radioDesbloqueo = "300"
                                }
                                .addOnFailureListener {
                                    isLoading = false
                                    errorMsg = "Error al guardar. Intenta de nuevo."
                                }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurpleMid),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Save, contentDescription = null, tint = Gold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Guardar leyenda",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}