package com.leyendapp.app.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.leyendapp.app.model.Leyenda
import com.leyendapp.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaLeyendasScreen(
    onVerDetalle: (String) -> Unit,
    onIrAMapa: () -> Unit,
    onIrAPerfil: () -> Unit,
    onIrAForo: () -> Unit,
    onIrANotificaciones: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    var leyendas by remember { mutableStateOf<List<Leyenda>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var busqueda by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf("Todas") }

    val categorias = listOf("Todas", "Terror", "Misterio", "Sobrenatural", "Histórica", "Leyenda urbana")

    LaunchedEffect(Unit) {
        db.collection("leyendas")
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    leyendas = it.documents.mapNotNull { doc ->
                        doc.toObject(Leyenda::class.java)?.copy(id = doc.id)
                    }
                    isLoading = false
                }
            }
    }

    val leyendasFiltradas = leyendas.filter { leyenda ->
        val coincideBusqueda = busqueda.isEmpty() ||
                leyenda.titulo.contains(busqueda, ignoreCase = true) ||
                leyenda.ubicacion.contains(busqueda, ignoreCase = true)
        val coincideCategoria = categoriaSeleccionada == "Todas" ||
                leyenda.categoria == categoriaSeleccionada
        coincideBusqueda && coincideCategoria
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("📖 Leyendas", color = Gold, fontWeight = FontWeight.Bold)
                },
                actions = {
                    IconButton(onClick = onIrANotificaciones) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = White)
                    }
                    IconButton(onClick = onIrAPerfil) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleMid)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = White) {
                NavigationBarItem(
                    selected = false,
                    onClick = onIrAMapa,
                    icon = { Icon(Icons.Default.Map, contentDescription = "Mapa") },
                    label = { Text("🗺️ Mapa", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PurpleMid,
                        selectedTextColor = PurpleMid,
                        indicatorColor = SurfaceLight
                    )
                )
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Leyendas") },
                    label = { Text("📖 Leyendas", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PurpleMid,
                        selectedTextColor = PurpleMid,
                        indicatorColor = SurfaceLight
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
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Buscador
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                placeholder = { Text("🔍 Buscar leyenda o lugar...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = PurpleLight)
                },
                trailingIcon = {
                    if (busqueda.isNotEmpty()) {
                        IconButton(onClick = { busqueda = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = null, tint = TextMuted)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurpleMid,
                    cursorColor = PurpleMid
                ),
                singleLine = true
            )

            // Filtros de categoría
            ScrollableTabRow(
                selectedTabIndex = categorias.indexOf(categoriaSeleccionada),
                containerColor = SurfaceLight,
                contentColor = PurpleMid,
                edgePadding = 8.dp
            ) {
                categorias.forEachIndexed { index, categoria ->
                    Tab(
                        selected = categoriaSeleccionada == categoria,
                        onClick = { categoriaSeleccionada = categoria },
                        text = {
                            Text(
                                text = when (categoria) {
                                    "Todas" -> "🏛️ Todas"
                                    "Terror" -> "👻 Terror"
                                    "Misterio" -> "🔮 Misterio"
                                    "Sobrenatural" -> "⚡ Sobrenatural"
                                    "Histórica" -> "📜 Histórica"
                                    "Leyenda urbana" -> "🌆 Urbana"
                                    else -> categoria
                                },
                                fontSize = 12.sp,
                                fontWeight = if (categoriaSeleccionada == categoria)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PurpleMid)
                }
            } else if (leyendasFiltradas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🏛️", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No hay leyendas",
                            color = TextMuted,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Intenta con otra búsqueda o categoría",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                // Contador
                Text(
                    text = "✨ ${leyendasFiltradas.size} leyendas encontradas",
                    fontSize = 12.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(leyendasFiltradas) { leyenda ->
                        LeyendaListaCard(
                            leyenda = leyenda,
                            onClick = { onVerDetalle(leyenda.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LeyendaListaCard(
    leyenda: Leyenda,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = CardDefaults.outlinedCardBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji según categoría
            Box(
                modifier = Modifier
                    .size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (leyenda.categoria) {
                        "Terror" -> "👻"
                        "Misterio" -> "🔮"
                        "Sobrenatural" -> "⚡"
                        "Histórica" -> "📜"
                        "Leyenda urbana" -> "🌆"
                        "Romance" -> "💀"
                        else -> "🏛️"
                    },
                    fontSize = 36.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceLight
                    ) {
                        Text(
                            text = leyenda.categoria,
                            fontSize = 9.sp,
                            color = PurpleLight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(text = "🔓", fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = leyenda.titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = PurpleMid
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "📍 ${leyenda.ubicacion}",
                    fontSize = 12.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = leyenda.descripcion.take(80) + "...",
                    fontSize = 11.sp,
                    color = TextDark,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "👁️ Ver leyenda →",
                    fontSize = 11.sp,
                    color = Gold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}