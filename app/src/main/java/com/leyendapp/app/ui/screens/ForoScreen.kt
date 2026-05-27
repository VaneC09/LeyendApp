package com.leyendapp.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.leyendapp.app.model.Post
import com.leyendapp.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForoScreen(onVolver: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid ?: ""

    var posts by remember { mutableStateOf<List<Post>>(emptyList()) }
    var mostrarDialog by remember { mutableStateOf(false) }
    var nuevoContenido by remember { mutableStateOf("") }
    var nombreUsuario by remember { mutableStateOf("") }
    var tabSeleccionado by remember { mutableStateOf(0) }
    val tabs = listOf("Recientes", "Popular")

    // Cargar nombre del usuario
    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    nombreUsuario = doc.getString("nombre") ?: "Usuario"
                }
        }
    }

    // Cargar posts en tiempo real
    LaunchedEffect(Unit) {
        db.collection("posts")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    posts = it.documents.mapNotNull { doc ->
                        doc.toObject(Post::class.java)?.copy(id = doc.id)
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("💬 Foro", color = Gold, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = White)
                    }
                },
                actions = {
                    IconButton(onClick = { mostrarDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Nuevo post", tint = White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleMid)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialog = true },
                containerColor = PurpleMid,
                contentColor = Gold
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo post")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tabs
            TabRow(
                selectedTabIndex = tabSeleccionado,
                containerColor = SurfaceLight,
                contentColor = PurpleMid
            ) {
                tabs.forEachIndexed { index, tab ->
                    Tab(
                        selected = tabSeleccionado == index,
                        onClick = { tabSeleccionado = index },
                        text = {
                            Text(
                                text = tab,
                                fontSize = 13.sp,
                                fontWeight = if (tabSeleccionado == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            if (posts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "💬", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Aún no hay posts",
                            color = TextMuted,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "¡Sé el primero en compartir una leyenda!",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                val postsMostrados = when (tabSeleccionado) {
                    1 -> posts.sortedByDescending { it.likes }
                    else -> posts
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(postsMostrados) { post ->
                        PostCard(
                            post = post,
                            onLike = {
                                db.collection("posts").document(post.id)
                                    .update("likes", post.likes + 1)
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialog nuevo post
    if (mostrarDialog) {
        AlertDialog(
            onDismissRequest = { mostrarDialog = false },
            title = {
                Text(
                    "✏️ Nuevo post",
                    fontWeight = FontWeight.Bold,
                    color = PurpleMid
                )
            },
            text = {
                Column {
                    Text(
                        text = "Comparte tu versión o experiencia con una leyenda",
                        fontSize = 13.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    OutlinedTextField(
                        value = nuevoContenido,
                        onValueChange = { nuevoContenido = it },
                        placeholder = { Text("¿Qué leyenda quieres compartir?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurpleMid,
                            cursorColor = PurpleMid
                        ),
                        maxLines = 5
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nuevoContenido.isNotBlank()) {
                            val nuevoPost = hashMapOf(
                                "autorId" to uid,
                                "autorNombre" to nombreUsuario,
                                "leyendaId" to "",
                                "leyendaTitulo" to "",
                                "contenido" to nuevoContenido.trim(),
                                "likes" to 0,
                                "comentarios" to 0,
                                "fecha" to System.currentTimeMillis()
                            )
                            db.collection("posts").add(nuevoPost)
                            nuevoContenido = ""
                            mostrarDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleMid)
                ) {
                    Text("Publicar", color = Gold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    mostrarDialog = false
                    nuevoContenido = ""
                }) {
                    Text("Cancelar", color = TextMuted)
                }
            }
        )
    }
}

@Composable
fun PostCard(
    post: Post,
    onLike: () -> Unit
) {
    val tiempoTexto = remember(post.fecha) {
        val diff = System.currentTimeMillis() - post.fecha
        when {
            diff < 60_000 -> "ahora"
            diff < 3_600_000 -> "hace ${diff / 60_000} min"
            diff < 86_400_000 -> "hace ${diff / 3_600_000} h"
            else -> "hace ${diff / 86_400_000} d"
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header post
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .then(
                            Modifier.then(
                                androidx.compose.ui.Modifier
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = CircleShape,
                        color = PurpleLight
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = post.autorNombre.firstOrNull()?.toString() ?: "U",
                                color = White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.autorNombre,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextDark
                    )
                    Text(
                        text = tiempoTexto,
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                if (post.leyendaTitulo.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceLight
                    ) {
                        Text(
                            text = post.leyendaTitulo,
                            fontSize = 10.sp,
                            color = PurpleLight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Contenido
            Text(
                text = post.contenido,
                fontSize = 13.sp,
                color = TextDark,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderLight)
            Spacer(modifier = Modifier.height(8.dp))

            // Acciones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onLike,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "Like",
                        tint = Color(0xFFE53935),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${post.likes}",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }

                TextButton(
                    onClick = { },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        Icons.Default.ChatBubbleOutline,
                        contentDescription = "Comentarios",
                        tint = PurpleLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${post.comentarios}",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = { },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "Compartir",
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Compartir",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}