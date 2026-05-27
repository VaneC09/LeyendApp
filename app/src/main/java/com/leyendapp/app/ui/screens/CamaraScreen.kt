package com.leyendapp.app.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.google.accompanist.permissions.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.leyendapp.app.ui.theme.*
import java.io.File

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CamaraScreen(
    titulo: String = "Subir foto",
    onFotoSubida: (String) -> Unit,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val storage = FirebaseStorage.getInstance()
    val db = FirebaseFirestore.getInstance()

    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var isSubiendo by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var exitoMsg by remember { mutableStateOf("") }

    val archivoFoto = remember {
        File.createTempFile("foto_leyendapp_", ".jpg", context.cacheDir)
    }
    val uriFoto = remember {
        FileProvider.getUriForFile(context, "${context.packageName}.provider", archivoFoto)
    }

    val camaraPermiso = rememberPermissionState(Manifest.permission.CAMERA)

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito -> if (exito) fotoUri = uriFoto }

    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { fotoUri = it } }

    fun subirFoto() {
        val uri = fotoUri ?: return
        val uid = auth.currentUser?.uid ?: return
        isSubiendo = true
        errorMsg = ""
        exitoMsg = ""

        // Usamos un nombre con timestamp para evitar problemas de caché
        val ref = storage.reference.child("fotos_usuarios/$uid/perfil_${System.currentTimeMillis()}.jpg")

        ref.putFile(uri)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { downloadUrl ->
                    val urlFinal = downloadUrl.toString()
                    // Actualizar Firestore
                    db.collection("users").document(uid)
                        .update("fotoPerfil", urlFinal)
                        .addOnSuccessListener {
                            isSubiendo = false
                            exitoMsg = "¡Foto actualizada!"
                            // Notificamos al PerfilScreen
                            onFotoSubida(urlFinal)
                        }
                        .addOnFailureListener { e ->
                            isSubiendo = false
                            errorMsg = "Error en Firestore: ${e.localizedMessage}"
                        }
                }
            }
            .addOnFailureListener { e ->
                isSubiendo = false
                errorMsg = "Error en Storage: ${e.localizedMessage}"
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📷 $titulo", color = White, fontWeight = FontWeight.Bold) },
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
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier.size(280.dp).clip(RoundedCornerShape(20.dp))
                    .background(SurfaceLight).border(2.dp, BorderLight, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (fotoUri != null) {
                    AsyncImage(model = fotoUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Text(text = "📷 Selecciona una foto", color = TextMuted)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        if (camaraPermiso.status.isGranted) launcherCamara.launch(uriFoto)
                        else camaraPermiso.launchPermissionRequest()
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleMid)
                ) {
                    Icon(Icons.Default.CameraAlt, null, tint = Gold)
                    Spacer(Modifier.width(6.dp))
                    Text("Cámara", color = Gold)
                }

                OutlinedButton(
                    onClick = { launcherGaleria.launch("image/*") },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Galería")
                }
            }

            if (errorMsg.isNotEmpty()) Text(text = "❌ $errorMsg", color = Color.Red, fontSize = 12.sp)

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { subirFoto() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurpleMid),
                enabled = fotoUri != null && !isSubiendo
            ) {
                if (isSubiendo) {
                    CircularProgressIndicator(color = White, modifier = Modifier.size(20.dp))
                } else {
                    Text("Guardar cambios", color = Gold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
