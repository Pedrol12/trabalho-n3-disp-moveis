package br.edu.unirv.lineup.ui.navigation

enum class GrupoMenu(val titulo: String) {
    PORTOS("PORTOS"),
    FERROVIA("FERROVIA"),
    SISTEMA("SISTEMA")
}

/** Todas as telas do app (Lineup + 5 cadastros de Portos, 7 telas da Ferrovia + Configurações). */
sealed class Screen(val rota: String, val titulo: String, val grupo: GrupoMenu) {

    // Portos
    data object Lineup : Screen("lineup", "Lineup", GrupoMenu.PORTOS)
    data object Bercos : Screen("bercos", "Berços", GrupoMenu.PORTOS)
    data object Cargas : Screen("cargas", "Cargas", GrupoMenu.PORTOS)
    data object Navios : Screen("navios", "Navios", GrupoMenu.PORTOS)
    data object Mares : Screen("mares", "Marés", GrupoMenu.PORTOS)
    data object Atracacoes : Screen("atracacoes", "Atracações", GrupoMenu.PORTOS)

    // Ferrovia
    data object Pera : Screen("pera", "Pera & Ramais", GrupoMenu.FERROVIA)
    data object Moegas : Screen("moegas", "Moegas & AMVs", GrupoMenu.FERROVIA)
    data object EixosPatios : Screen("eixos-patios", "Eixos & Pátios", GrupoMenu.FERROVIA)
    data object Locomotivas : Screen("locomotivas", "Locomotivas", GrupoMenu.FERROVIA)
    data object Vagoes : Screen("vagoes", "Vagões", GrupoMenu.FERROVIA)
    data object Alocacao : Screen("alocacao", "Alocação", GrupoMenu.FERROVIA)
    data object Chegadas : Screen("chegadas", "Chegadas", GrupoMenu.FERROVIA)

    // Sistema
    data object Settings : Screen("settings", "Configurações", GrupoMenu.SISTEMA)

    companion object {
        val todas: List<Screen> by lazy {
            listOf(
                Lineup, Bercos, Cargas, Navios, Mares, Atracacoes,
                Pera, Moegas, EixosPatios, Locomotivas, Vagoes, Alocacao, Chegadas,
                Settings
            )
        }

        fun doGrupo(grupo: GrupoMenu): List<Screen> = todas.filter { it.grupo == grupo }
    }
}
