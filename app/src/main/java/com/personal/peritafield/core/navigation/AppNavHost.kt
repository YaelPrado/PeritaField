package com.personal.peritafield.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Login.route,   // TODO(auth): Cases si ya hay sesión guardada
) {
    val caseArg = listOf(navArgument(NavArgs.CASE_ID) { type = NavType.StringType })

    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {

        composable(Screen.Login.route) {
            // TODO(features/auth): LoginScreen
            PlaceholderScreen(
                title = "Acceso",
                actions = listOf("Entrar" to {
                    navController.navigate(Screen.Cases.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }   // "Atrás" no vuelve al login
                    }
                }),
            )
        }

        composable(Screen.Cases.route) {
            // TODO(features/cases): CasesScreen
            PlaceholderScreen(
                title = "Mis expedientes",
                actions = listOf("Abrir expediente de ejemplo" to {
                    navController.navigate(Screen.CaseDetail.createRoute("demo"))
                }),
            )
        }

        composable(Screen.CaseDetail.route, arguments = caseArg) { entry ->
            val caseId = entry.arguments?.getString(NavArgs.CASE_ID).orEmpty()
            // TODO(features/cases): CaseDetailScreen
            PlaceholderScreen(
                title = "Expediente $caseId",
                actions = listOf(
                    "Agregar indicio" to { navController.navigate(Screen.CaptureEvidence.createRoute(caseId)) },
                    "Volver" to { navController.popBackStack() },
                ),
            )
        }

        composable(Screen.CaptureEvidence.route, arguments = caseArg) { entry ->
            val caseId = entry.arguments?.getString(NavArgs.CASE_ID).orEmpty()
            // TODO(features/evidences): CaptureEvidenceScreen (PermissionGate + CameraPreview)
            PlaceholderScreen(
                title = "Registrar indicio ($caseId)",
                actions = listOf("Cancelar" to { navController.popBackStack() }),
            )
        }
    }
}
