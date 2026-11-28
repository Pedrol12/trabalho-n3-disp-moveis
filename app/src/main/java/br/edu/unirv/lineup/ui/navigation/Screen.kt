package br.edu.unirv.lineup.ui.navigation

enum class GrupoMenu(val titulo: String) {
    PORTOS("PORTOS"),
    SISTEMA("SISTEMA")
}

/** Todas as telas do app (Lineup + 5 cadastros de Portos + Configurações). */
sealed class Screen(val rota: String, val titulo: String, val grupo: GrupoMenu) {

    // Portos
    data object Lineup : Screen("lineup", "Lineup", GrupoMenu.PORTOS)
    data object Bercos : Screen("bercos", "Berços", GrupoMenu.PORTOS)
    data object Cargas : Screen("cargas", "Cargas", GrupoMenu.PORTOS)
    data object Navios : Screen("navios", "Navios", GrupoMenu.PORTOS)
    data object Mares : Screen("mares", "Marés", GrupoMenu.PORTOS)
    data object Atracacoes : Screen("atracacoes", "Atracações", GrupoMenu.PORTOS)

    // Sistema
    data object Settings : Screen("settings", "Configurações", GrupoMenu.SISTEMA)

    companion object {
        val todas: List<Screen> by lazy {
            listOf(
                Lineup, Bercos, Cargas, Navios, Mares, Atracacoes,
                Settings
            )
        }

        fun doGrupo(grupo: GrupoMenu): List<Screen> = todas.filter { it.grupo == grupo }
    }
}
