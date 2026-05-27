package com.leyendapp.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.leyendapp.app.ui.screens.AdminAgregarLeyendaScreen
import com.leyendapp.app.ui.screens.AdminEditarLeyendaScreen
import com.leyendapp.app.ui.screens.AdminPanelScreen
import com.leyendapp.app.ui.screens.DetalleLeyendaScreen
import com.leyendapp.app.ui.screens.ForoScreen
import com.leyendapp.app.ui.screens.ListaLeyendasScreen
import com.leyendapp.app.ui.screens.LoginScreen
import com.leyendapp.app.ui.screens.MapaScreen
import com.leyendapp.app.ui.screens.NotificacionesScreen
import com.leyendapp.app.ui.screens.PerfilScreen
import com.leyendapp.app.ui.screens.RegistroScreen

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginExitoso = { esAdmin ->
                    if (esAdmin) {
                        navController.navigate(Screen.AdminPanel.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Mapa.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                },
                onIrARegistro = {
                    navController.navigate(Screen.Registro.route)
                }
            )
        }

        composable(Screen.Registro.route) {
            RegistroScreen(
                onRegistroExitoso = {
                    navController.navigate(Screen.Mapa.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onIrALogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Mapa.route) {
            MapaScreen(
                navController = navController,
                onVerDetalle = { leyendaId ->
                    navController.navigate(Screen.DetalleleyEnda.createRoute(leyendaId))
                },
                onIrAPerfil = { navController.navigate(Screen.Perfil.route) },
                onIrAForo = { navController.navigate(Screen.Foro.route) },
                onIrANotificaciones = { navController.navigate(Screen.Notificaciones.route) }
            )
        }

        composable(
            route = Screen.DetalleleyEnda.route,
            arguments = listOf(navArgument("leyendaId") { type = NavType.StringType })
        ) { backStackEntry ->
            val leyendaId = backStackEntry.arguments?.getString("leyendaId") ?: ""
            DetalleLeyendaScreen(
                leyendaId = leyendaId,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Screen.Perfil.route) {
            PerfilScreen(
                onVolver = { navController.popBackStack() },
                onCerrarSesion = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Foro.route) {
            ForoScreen(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Screen.Notificaciones.route) {
            NotificacionesScreen(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Screen.AdminPanel.route) {
            AdminPanelScreen(
                onAgregarLeyenda = { navController.navigate(Screen.AdminAgregarLeyenda.route) },
                onEditarLeyenda = { leyendaId ->
                    navController.navigate(Screen.AdminEditarLeyenda.createRoute(leyendaId))
                },
                onCerrarSesion = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AdminAgregarLeyenda.route) {
            AdminAgregarLeyendaScreen(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Screen.ListaLeyendas.route) {
            ListaLeyendasScreen(
                onVerDetalle = { leyendaId ->
                    navController.navigate(Screen.DetalleleyEnda.createRoute(leyendaId))
                },
                onIrAMapa = { navController.navigate(Screen.Mapa.route) },
                onIrAPerfil = { navController.navigate(Screen.Perfil.route) },
                onIrAForo = { navController.navigate(Screen.Foro.route) },
                onIrANotificaciones = { navController.navigate(Screen.Notificaciones.route) }
            )
        }

        composable(
            route = Screen.AdminEditarLeyenda.route,
            arguments = listOf(navArgument("leyendaId") { type = NavType.StringType })
        ) { backStackEntry ->
            val leyendaId = backStackEntry.arguments?.getString("leyendaId") ?: ""
            AdminEditarLeyendaScreen(
                leyendaId = leyendaId,
                onVolver = { navController.popBackStack() }
            )
        }
    }
}