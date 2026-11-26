package com.personal.peritafield.core.navigation

object NavArgs {
    const val CASE_ID = "caseId"
}

/** Rutas de la app: Login + las 3 pantallas principales del MVP. */
sealed class Screen(val route: String) {
    data object Login : Screen("login")

    /** Dashboard / Mis expedientes (CasesScreen). */
    data object Cases : Screen("cases")

    data object CaseDetail : Screen("cases/{${NavArgs.CASE_ID}}") {
        fun createRoute(caseId: String) = "cases/$caseId"
    }

    data object CaptureEvidence : Screen("cases/{${NavArgs.CASE_ID}}/capture") {
        fun createRoute(caseId: String) = "cases/$caseId/capture"
    }
}
