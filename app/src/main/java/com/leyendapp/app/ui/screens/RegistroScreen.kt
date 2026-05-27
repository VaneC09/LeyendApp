package com.leyendapp.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.leyendapp.app.ui.theme.*

@Composable
fun RegistroScreen(
    onRegistroExitoso: () -> Unit,
    onIrALogin: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PurpleDark)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "🏛️", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "LeyendApp",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Gold
            )
            Text(
                text = "Crea tu cuenta de explorador",
                fontSize = 13.sp,
                color = Color(0xFFB09AD0),
                fontStyle = FontStyle.Italic,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Card registro
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Crear cuenta",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleMid,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                // Nombre
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; errorMsg = "" },
                    label = { Text("Nombre completo") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PurpleLight) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleMid,
                        focusedLabelColor = PurpleMid,
                        cursorColor = PurpleMid
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMsg = "" },
                    label = { Text("Correo electrónico") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PurpleLight) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleMid,
                        focusedLabelColor = PurpleMid,
                        cursorColor = PurpleMid
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMsg = "" },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PurpleLight) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = PurpleLight
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleMid,
                        focusedLabelColor = PurpleMid,
                        cursorColor = PurpleMid
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Confirmar password
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMsg = "" },
                    label = { Text("Confirmar contraseña") },
                    leadingIcon = { Icon(Icons.Default.LockOpen, contentDescription = null, tint = PurpleLight) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleMid,
                        focusedLabelColor = PurpleMid,
                        cursorColor = PurpleMid
                    ),
                    singleLine = true
                )

                // Error
                if (errorMsg.isNotEmpty()) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Botón registro
                Button(
                    onClick = {
                        when {
                            nombre.isBlank() || email.isBlank() || password.isBlank() -> {
                                errorMsg = "Por favor completa todos los campos"
                            }
                            password != confirmPassword -> {
                                errorMsg = "Las contraseñas no coinciden"
                            }
                            password.length < 6 -> {
                                errorMsg = "La contraseña debe tener al menos 6 caracteres"
                            }
                            else -> {
                                isLoading = true
                                auth.createUserWithEmailAndPassword(email.trim(), password.trim())
                                    .addOnSuccessListener { result ->
                                        val uid = result.user?.uid ?: ""
                                        val nuevoUsuario = hashMapOf(
                                            "uid" to uid,
                                            "nombre" to nombre.trim(),
                                            "email" to email.trim(),
                                            "rol" to "usuario",
                                            "puntos" to 0,
                                            "nivel" to 1,
                                            "insignias" to emptyList<String>(),
                                            "leyendasDesbloqueadas" to emptyList<String>()
                                        )
                                        db.collection("users").document(uid)
                                            .set(nuevoUsuario)
                                            .addOnSuccessListener {
                                                isLoading = false
                                                onRegistroExitoso()
                                            }
                                            .addOnFailureListener {
                                                isLoading = false
                                                errorMsg = "Error al guardar datos. Intenta de nuevo."
                                            }
                                    }
                                    .addOnFailureListener { e ->
                                        isLoading = false
                                        errorMsg = when {
                                            e.message?.contains("email") == true -> "Este correo ya está registrado"
                                            else -> "Error al crear cuenta. Intenta de nuevo."
                                        }
                                    }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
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
                        Text(
                            text = "Crear cuenta",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Gold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Ir a login
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("¿Ya tienes cuenta? ", color = TextMuted, fontSize = 13.sp)
                    TextButton(onClick = onIrALogin) {
                        Text("Inicia sesión", color = PurpleMid, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}