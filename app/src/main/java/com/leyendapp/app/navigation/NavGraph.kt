package com.leyendapp.app.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Registro : Screen("registro")
    object Mapa : Screen("mapa")
    object DetalleleyEnda : Screen("detalle/{leyendaId}") {
        fun createRoute(leyendaId: String) = "detalle/$leyendaId"
    }
    object Perfil : Screen("perfil")
    object Foro : Screen("foro")
    object Notificaciones : Screen("notificaciones")
    object AdminPanel : Screen("admin")
    object AdminAgregarLeyenda : Screen("admin/agregar")
    object ListaLeyendas : Screen("lista_leyendas")
    object AdminEditarLeyenda : Screen("admin/editar/{leyendaId}") {
        fun createRoute(leyendaId: String) = "admin/editar/$leyendaId"
    }
}