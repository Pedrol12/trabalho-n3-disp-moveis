package br.edu.unirv.lineup.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.MainViewModel
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.ui.screens.highway.HighwayAppointmentsScreen
import br.edu.unirv.lineup.ui.screens.highway.HighwayCargosScreen
import br.edu.unirv.lineup.ui.screens.highway.HighwayDocksScreen
import br.edu.unirv.lineup.ui.screens.highway.HighwayGanttScreen
import br.edu.unirv.lineup.ui.screens.highway.HighwaySectorsScreen
import br.edu.unirv.lineup.ui.screens.highway.HighwayTrucksScreen
import br.edu.unirv.lineup.ui.screens.port.PortArrivalsScreen
import br.edu.unirv.lineup.ui.screens.port.PortBerthsScreen
import br.edu.unirv.lineup.ui.screens.port.PortCargosScreen
import br.edu.unirv.lineup.ui.screens.port.LineupScreen
import br.edu.unirv.lineup.ui.screens.port.PortTidesScreen
import br.edu.unirv.lineup.ui.screens.port.PortShipsScreen
import br.edu.unirv.lineup.ui.screens.rail.RailAllocationScreen
import br.edu.unirv.lineup.ui.screens.rail.RailArrivalsScreen
import br.edu.unirv.lineup.ui.screens.rail.RailAxesScreen
import br.edu.unirv.lineup.ui.screens.rail.RailBranchesScreen
import br.edu.unirv.lineup.ui.screens.rail.RailLocomotivesScreen
import br.edu.unirv.lineup.ui.screens.rail.RailPeraScreen
import br.edu.unirv.lineup.ui.screens.rail.RailWagonsScreen
import br.edu.unirv.lineup.ui.screens.rail.WagonsManagementModal
import br.edu.unirv.lineup.ui.screens.settings.SettingsScreen
import br.edu.unirv.lineup.ui.theme.Paleta
import kotlinx.coroutines.launch

/**
 * RF001: raiz do app, com o AppDrawer (menu lateral), a barra superior e o roteamento por estado.
 * É o único composable que conhece o MainViewModel; as telas recebem apenas estado e lambdas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(vm: MainViewModel) {
    val gaveta = rememberDrawerState(DrawerValue.Closed)
    val escopo = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val tela = vm.telaAtual

    LaunchedEffect(vm.mensagem) {
        vm.mensagem?.let {
            snackbar.showSnackbar(it)
            vm.consumirMensagem()
        }
    }

    BackHandler(enabled = gaveta.isOpen || tela != Screen.Lineup) {
        if (gaveta.isOpen) escopo.launch { gaveta.close() } else vm.navegarPara(Screen.Lineup)
    }

    fun ir(destino: Screen) {
        vm.navegarPara(destino)
        escopo.launch { gaveta.close() }
    }

    ModalNavigationDrawer(
        drawerState = gaveta,
        drawerContent = {
            AppDrawer(
                telaAtual = tela,
                online = vm.online,
                url = vm.urlBackend,
                aoNavegar = ::ir,
                aoAbrirModalVagoes = {
                    vm.abrirModalVagoes(null)
                    escopo.launch { gaveta.close() }
                }
            )
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(tela.titulo, style = MaterialTheme.typography.titleLarge)
                            Text(
                                tela.grupo.titulo,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { escopo.launch { gaveta.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Abrir menu")
                        }
                    },
                    actions = {
                        Surface(
                            shape = CircleShape,
                            color = if (vm.online) Paleta.Online else Paleta.Offline,
                            modifier = Modifier.size(10.dp)
                        ) {}
                        Spacer(Modifier.width(8.dp))
                        if (vm.carregando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        IconButton(onClick = { vm.loadAllData() }, enabled = !vm.carregando) {
                            Icon(Icons.Default.Refresh, contentDescription = "Atualizar")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Paleta.Marinho,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            val corpo = Modifier.fillMaxSize().padding(padding)
            when (tela) {
                Screen.Lineup -> LineupScreen(
                    kpis = vm.kpis,
                    bercosDaPagina = vm.bercosDaPagina,
                    todosBercos = vm.bercos,
                    navios = vm.navios,
                    cargas = vm.cargas,
                    mares = vm.mares,
                    mareAtiva = vm.mareAtiva,
                    diasMareBaixa = vm.diasMareBaixa,
                    busca = vm.busca,
                    categoriasSelecionadas = vm.categoriasSelecionadas,
                    pagina = vm.pagina,
                    totalPaginas = vm.totalPaginas,
                    janelaValida = vm::janelaValida,
                    aoBuscar = vm::alterarBusca,
                    aoAlternarCategoria = vm::alternarCategoria,
                    aoLimparCategorias = vm::limparCategorias,
                    aoAtivarMare = vm::ativarMare,
                    aoMudarPagina = vm::irParaPagina,
                    aoSalvarAtracacao = vm::salvarAtracacao,
                    aoExcluirAtracacao = vm::excluirAtracacao,
                    aoMoverAtracacao = vm::moverAtracacao,
                    aoSalvarBerco = vm::salvarBerco,
                    modifier = corpo
                )
                Screen.Bercos -> PortBerthsScreen(vm.bercos, vm::salvarBerco, vm::excluirBerco, corpo)
                Screen.Cargas -> PortCargosScreen(vm.cargas, vm::salvarCarga, vm::excluirCarga, corpo)
                Screen.Navios -> PortShipsScreen(vm.navios, vm::salvarNavio, vm::excluirNavio, corpo)
                Screen.Mares -> PortTidesScreen(vm.mares, vm.mesSelecionadoId, vm::selecionarMes, vm::ativarMare, vm::alterarDiaDaMare, corpo)
                Screen.Atracacoes -> PortArrivalsScreen(
                    atracacoes = vm.atracacoesComBerco,
                    bercos = vm.bercos,
                    navios = vm.navios,
                    cargas = vm.cargas,
                    diasMareBaixa = vm.diasMareBaixa,
                    aoSalvar = vm::salvarAtracacao,
                    aoExcluir = vm::excluirAtracacao,
                    modifier = corpo
                )
                Screen.Pera -> RailPeraScreen(
                    estado = vm.peraEstado,
                    data = vm.peraData,
                    hora = vm.peraHora,
                    trens = vm.trensDoDia,
                    ramais = vm.ramais,
                    eixos = vm.eixosPatios,
                    aoMudarHora = vm::alterarPeraHora,
                    aoMudarData = vm::alterarPeraData,
                    aoAlternarAmv = vm::toggleRailBranchAmv,
                    modifier = corpo
                )
                Screen.Moegas -> RailBranchesScreen(vm.ramais, vm::toggleRailBranchAmv, corpo)
                Screen.EixosPatios -> RailAxesScreen(vm.eixosPatios, vm::alterarStatusDoEixo, corpo)
                Screen.Locomotivas -> RailLocomotivesScreen(
                    locomotivas = vm.locomotivas,
                    vagoes = vm.vagoes,
                    aoSalvar = vm::salvarLocomotiva,
                    aoExcluir = vm::excluirLocomotiva,
                    aoAbrirVagoes = vm::abrirModalVagoes,
                    modifier = corpo
                )
                Screen.Vagoes -> RailWagonsScreen(vm.locomotivas, vm.vagoes, vm::abrirModalVagoes, corpo)
                Screen.Alocacao -> RailAllocationScreen(
                    alocacoes = vm.alocacoes,
                    locomotivas = vm.locomotivas,
                    vagoes = vm.vagoes,
                    ramais = vm.ramais,
                    aoSalvar = vm::salvarAlocacao,
                    aoExcluir = vm::excluirAlocacao,
                    modifier = corpo
                )
                Screen.Chegadas -> RailArrivalsScreen(
                    chegadas = vm.chegadas,
                    locomotivas = vm.locomotivas,
                    ramais = vm.ramais,
                    dataPadrao = RailRules.formatarData(vm.peraData),
                    aoSalvar = vm::salvarChegada,
                    aoExcluir = vm::excluirChegada,
                    modifier = corpo
                )
                Screen.Gantt -> HighwayGanttScreen(vm.highwayLines.toList(), vm.registeredTrucks, vm::addOrUpdateTruck, vm::deleteTruck, corpo)
                Screen.Docas -> HighwayDocksScreen(vm.highwayLines.toList(), vm.highwaySectors, vm::cadastrarDoca, corpo)
                Screen.Setores -> HighwaySectorsScreen(vm.highwaySectors, vm.highwayLines.toList(), corpo)
                Screen.Caminhoes -> HighwayTrucksScreen(vm.registeredTrucks, vm::addOrUpdateRegisteredTruck, vm::deleteRegisteredTruck, corpo)
                Screen.CargasRodovia -> HighwayCargosScreen(vm.highwayCargos, vm::addOrUpdateHighwayCargo, vm::deleteHighwayCargo, corpo)
                Screen.Agendamentos -> HighwayAppointmentsScreen(vm.highwayLines.toList(), vm.registeredTrucks, vm::addOrUpdateTruck, vm::deleteTruck, corpo)
                Screen.Settings -> SettingsScreen(
                    urlAtual = vm.urlBackend,
                    resultado = vm.resultadoConexao,
                    testando = vm.carregando,
                    aoSalvarETestar = vm::salvarETestarConexao,
                    modifier = corpo
                )
            }
        }

        // RF014: modal de vagões global (menu "Vagões", atalho "Modal Vagões" e cartão da locomotiva).
        if (vm.modalVagoesAberto) {
            WagonsManagementModal(
                locomotivas = vm.locomotivas,
                vagoes = vm.vagoes,
                locomotivaInicial = vm.modalVagoesLocomotiva,
                aoSalvarVagao = vm::salvarVagao,
                aoExcluirVagao = vm::excluirVagao,
                aoFechar = vm::fecharModalVagoes
            )
        }
    }
}
