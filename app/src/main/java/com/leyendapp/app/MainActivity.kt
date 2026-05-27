package com.leyendapp.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.messaging.FirebaseMessaging
import com.leyendapp.app.navigation.AppNavGraph
import com.leyendapp.app.ui.components.ConexionBanner
import com.leyendapp.app.ui.theme.LeyendAppTheme

class MainActivity : ComponentActivity() {

    private val permisosLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge to edge primero
        enableEdgeToEdge()

        // Habilitar persistencia offline de Firestore
        val db = FirebaseFirestore.getInstance()
        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(
                PersistentCacheSettings.newBuilder()
                    .setSizeBytes(50 * 1024 * 1024)
                    .build()
            )
            .build()
        db.firestoreSettings = settings

        // Pedir permisos al inicio
        pedirPermisos()

        // Guardar token FCM
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                android.util.Log.e("FCM_TOKEN", "TOKEN: $token")
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                if (uid != null) {
                    db.collection("users")
                        .document(uid)
                        .update("fcmToken", token)
                }
            }

        setContent {
            LeyendAppTheme {
                val navController = rememberNavController()
                Column {
                    ConexionBanner()
                    AppNavGraph(navController = navController)
                }
            }
        }
    }

    private fun pedirPermisos() {
        val permisosPendientes = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permisosPendientes.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permisosPendientes.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permisosPendientes.add(Manifest.permission.CAMERA)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permisosPendientes.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permisosPendientes.isNotEmpty()) {
            permisosLauncher.launch(permisosPendientes.toTypedArray())
        }
    }
}