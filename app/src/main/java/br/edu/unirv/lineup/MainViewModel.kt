package br.edu.unirv.lineup

import android.app.Application
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unirv.lineup.data.local.SantosPortDefaultData
import br.edu.unirv.lineup.data.local.TideCsvParser
import br.edu.unirv.lineup.data.model.Berth
import br.edu.unirv.lineup.data.model.BerthRequest
import br.edu.unirv.lineup.data.model.CargoCategory
import br.edu.unirv.lineup.data.model.LineupRules
import br.edu.unirv.lineup.data.model.PortCargo
import br.edu.unirv.lineup.data.model.RegisteredVessel
import br.edu.unirv.lineup.data.model.ShipSchedule
import br.edu.unirv.lineup.data.model.ShipScheduleRequest
import br.edu.unirv.lineup.data.model.ShipScheduleWindowUpdateRequest
import br.edu.unirv.lineup.data.model.StatusNavio
import br.edu.unirv.lineup.data.model.TideTable
import br.edu.unirv.lineup.data.remote.ApiException
import br.edu.unirv.lineup.data.remote.BackendApiClient
import br.edu.unirv.lineup.data.remote.BackendConfig
import br.edu.unirv.lineup.ui.navigation.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

data class ResultadoConexao(val sucesso: Boolean, val texto: String)

data class KpisLineup(val bercos: Int, val navios: Int, val toneladas: Long)

/**
 * Único ViewModel do app. Guarda todo o estado (sobrevive à rotação) e é o único ponto que fala com
 * o BackendApiClient; as telas Compose só recebem estado e lambdas (state hoisting).
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val TAMANHO_PAGINA = 5
    }

    // ------------------------------------------------------------------ estado geral

    var telaAtual by mutableStateOf<Screen>(Screen.Lineup)
        private set
    var urlBackend by mutableStateOf(BackendConfig.carregarUrl(application))
        private set
    var online by mutableStateOf(false)
        private set
    var carregando by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set
    var resultadoConexao by mutableStateOf<ResultadoConexao?>(null)
        private set

    // ------------------------------------------------------------------ dados do porto

    val bercos = mutableStateListOf<Berth>()
    val navios = mutableStateListOf<RegisteredVessel>()
    val cargas = mutableStateListOf<PortCargo>()
    val mares = mutableStateListOf<TideTable>()


    // ------------------------------------------------------------------ filtros / paginação

    var busca by mutableStateOf("")
        private set
    val categoriasSelecionadas = mutableStateListOf<CargoCategory>()
    var pagina by mutableIntStateOf(1)
        private set
    var mesSelecionadoId by mutableStateOf<Long?>(null)
        private set

    // ------------------------------------------------------------------ derivados

    val mareAtiva: TideTable? by derivedStateOf { mares.firstOrNull { it.activeMonth } }

    val diasMareBaixa: Set<Int> by derivedStateOf { mareAtiva?.diasMareBaixa() ?: emptySet() }

    val bercosFiltrados: List<Berth> by derivedStateOf {
        val q = busca.trim().lowercase()
        bercos.filter { b ->
            (categoriasSelecionadas.isEmpty() || b.category in categoriasSelecionadas) &&
                (q.isEmpty() || correspondeABusca(b, q))
        }
    }

    val totalPaginas: Int by derivedStateOf {
        maxOf(1, (bercosFiltrados.size + TAMANHO_PAGINA - 1) / TAMANHO_PAGINA)
    }

    val bercosDaPagina: List<Berth> by derivedStateOf {
        val p = pagina.coerceIn(1, totalPaginas)
        bercosFiltrados.drop((p - 1) * TAMANHO_PAGINA).take(TAMANHO_PAGINA)
    }

    val kpis: KpisLineup by derivedStateOf {
        val navs = bercosFiltrados.flatMap { it.schedules }
        KpisLineup(bercosFiltrados.size, navs.size, navs.sumOf { it.tonnage.toLong() })
    }

    val todasAtracacoes: List<ShipSchedule> by derivedStateOf {
        bercos.flatMap { b -> b.schedules.map { it.copy(berthId = b.id, berthName = b.name) } }
    }

    private fun correspondeABusca(b: Berth, q: String): Boolean =
        b.id.lowercase().contains(q) || b.name.lowercase().contains(q) ||
            b.sectorName.lowercase().contains(q) || b.category.rotulo.lowercase().contains(q) ||
            b.schedules.any {
                it.shipName.lowercase().contains(q) || it.status.lowercase().contains(q) ||
                    it.unloadingProduct.lowercase().contains(q) || it.loadingProduct.lowercase().contains(q)
            }

    init {
        BackendApiClient.baseUrl = urlBackend
        loadAllData()
    }

    // ------------------------------------------------------------------ navegação e UI

    fun navegarPara(tela: Screen) {
        telaAtual = tela
    }

    fun consumirMensagem() {
        mensagem = null
    }

    fun mostrarMensagem(texto: String) {
        mensagem = texto
    }

    fun alterarBusca(texto: String) {
        busca = texto
        pagina = 1
    }

    fun alternarCategoria(categoria: CargoCategory) {
        if (categoria in categoriasSelecionadas) categoriasSelecionadas.remove(categoria)
        else categoriasSelecionadas.add(categoria)
        pagina = 1
    }

    fun limparCategorias() {
        categoriasSelecionadas.clear()
        pagina = 1
    }

    fun irParaPagina(nova: Int) {
        pagina = nova.coerceIn(1, totalPaginas)
    }

    fun selecionarMes(id: Long?) {
        mesSelecionadoId = id
    }

    // ------------------------------------------------------------------ carga de dados (RF001)

    fun loadAllData() {
        viewModelScope.launch {
            carregando = true
            try {
                val ok = carregarDoServidor()
                if (!ok) {
                    mensagem = "Sem resposta do backend em $urlBackend. Usando dados locais."
                }
            } finally {
                carregando = false
            }
        }
    }

    /** Busca tudo no servidor. Em caso de falha marca offline e, se preciso, usa os dados padrão. */
    private suspend fun carregarDoServidor(): Boolean {
        BackendApiClient.baseUrl = urlBackend
        try {
            val dados = withContext(Dispatchers.IO) {
                coroutineScope {
                    val b = async { BackendApiClient.listarBercos() }
                    val n = async { BackendApiClient.listarNavios() }
                    val c = async { BackendApiClient.listarCargas() }
                    val m = async { BackendApiClient.listarMaresCompletas() }
                    DadosServidor(b.await(), n.await(), c.await(), m.await())
                }
            }
            bercos.clear()
            bercos.addAll(dados.bercos.map { b ->
                b.copy(schedules = b.schedules.map { it.copy(berthId = b.id, berthName = b.name) })
            })
            navios.clear(); navios.addAll(dados.navios)
            cargas.clear(); cargas.addAll(dados.cargas)
            mares.clear(); mares.addAll(dados.mares)
            online = true
            ajustarSelecaoDeMes()
            return true
        } catch (e: ApiException) {
            usarDadosLocais(e.message)
        } catch (e: IOException) {
            usarDadosLocais(e.message)
        } catch (e: RuntimeException) {
            usarDadosLocais(e.message)
        }
        return false
    }

    private class DadosServidor(
        val bercos: List<Berth>,
        val navios: List<RegisteredVessel>,
        val cargas: List<PortCargo>,
        val mares: List<TideTable>
    )

    private suspend fun usarDadosLocais(@Suppress("UNUSED_PARAMETER") motivo: String?) {
        val estavaOnline = online
        online = false
        if (bercos.isEmpty() || estavaOnline) {
            val tabuas = withContext(Dispatchers.IO) { TideCsvParser.carregarDosAssets(getApplication()) }
            bercos.clear(); bercos.addAll(SantosPortDefaultData.bercos())
            navios.clear(); navios.addAll(SantosPortDefaultData.navios())
            cargas.clear(); cargas.addAll(SantosPortDefaultData.cargas())
            mares.clear(); mares.addAll(tabuas)
            ajustarSelecaoDeMes()
        }
    }

    private fun ajustarSelecaoDeMes() {
        if (mares.none { it.id == mesSelecionadoId }) {
            mesSelecionadoId = (mareAtiva ?: mares.firstOrNull())?.id
        }
    }

    // ------------------------------------------------------------------ configurações (RF002)

    fun salvarETestarConexao(urlDigitada: String) {
        val url = BackendConfig.normalizar(urlDigitada)
        if (url.isEmpty()) {
            resultadoConexao = ResultadoConexao(false, "Informe a URL do backend.")
            return
        }
        urlBackend = url
        BackendConfig.salvarUrl(getApplication(), url)
        BackendApiClient.baseUrl = url
        viewModelScope.launch {
            carregando = true
            resultadoConexao = null
            try {
                withContext(Dispatchers.IO) { BackendApiClient.checkConnection() }
                resultadoConexao = ResultadoConexao(true, "Conexão estabelecida com $url.")
                online = true
            } catch (e: ApiException) {
                resultadoConexao = ResultadoConexao(false, "O servidor respondeu com erro ${e.codigo}: ${e.message}")
                online = false
            } catch (e: IOException) {
                resultadoConexao = ResultadoConexao(false, "Não foi possível conectar a $url (${e.message ?: "sem resposta"}).")
                online = false
            } catch (e: RuntimeException) {
                resultadoConexao = ResultadoConexao(false, "Erro inesperado: ${e.message}")
                online = false
            }
            carregarDoServidor()
            carregando = false
        }
    }

    fun limparResultadoConexao() {
        resultadoConexao = null
    }

    // ------------------------------------------------------------------ operação genérica

    /**
     * Executa [remoto] quando online (e recarrega tudo depois); quando offline, ou se a rede falhar,
     * aplica [local] apenas na memória do aparelho. Erros HTTP viram Snackbar e os dados são recarregados.
     */
    private fun operar(descricao: String, remoto: suspend () -> Unit, local: () -> Unit) {
        viewModelScope.launch {
            if (!online) {
                local()
                mensagem = "Modo offline: $descricao salvo apenas neste aparelho."
                return@launch
            }
            carregando = true
            try {
                withContext(Dispatchers.IO) { remoto() }
                mensagem = "$descricao concluído."
                carregarDoServidor()
            } catch (e: ApiException) {
                mensagem = e.message ?: "Erro ${e.codigo} do servidor."
                carregarDoServidor()
            } catch (e: IOException) {
                online = false
                local()
                mensagem = "Sem conexão com o backend: $descricao salvo apenas neste aparelho."
            } catch (e: RuntimeException) {
                mensagem = "Erro inesperado: ${e.message}"
            } finally {
                carregando = false
            }
        }
    }

    private fun proximoIdLocal(): Long =
        (minOf(0L, todasAtracacoes.minOfOrNull { it.id ?: 0L } ?: 0L)) - 1

    private fun substituirBerco(id: String, transformar: (Berth) -> Berth) {
        val i = bercos.indexOfFirst { it.id == id }
        if (i >= 0) bercos[i] = transformar(bercos[i])
    }

    // ------------------------------------------------------------------ berços (RF005)

    fun salvarBerco(req: BerthRequest, novo: Boolean) {
        if (novo && bercos.any { it.id.equals(req.id.trim(), ignoreCase = true) }) {
            mensagem = "Já existe um berço com o código ${req.id}."
            return
        }
        operar(
            if (novo) "Cadastro do berço ${req.id}" else "Alteração do berço ${req.id}",
            remoto = {
                if (novo) BackendApiClient.criarBerco(req) else BackendApiClient.atualizarBerco(req.id, req)
            },
            local = {
                if (novo) {
                    bercos.add(
                        Berth(
                            req.id.trim(), req.name.trim(),
                            req.sectorName?.ifBlank { null } ?: "Santos APS",
                            req.maxDraft?.ifBlank { null } ?: "14.0m",
                            req.category, (bercos.maxOfOrNull { it.displayOrder } ?: 0) + 1
                        )
                    )
                } else {
                    substituirBerco(req.id) {
                        it.copy(
                            name = req.name.trim(),
                            sectorName = req.sectorName?.ifBlank { null } ?: it.sectorName,
                            maxDraft = req.maxDraft?.ifBlank { null } ?: it.maxDraft,
                            category = req.category
                        )
                    }
                }
            }
        )
    }

    fun excluirBerco(id: String) {
        operar("Exclusão do berço $id", { BackendApiClient.excluirBerco(id) }, { bercos.removeAll { it.id == id } })
    }

    // ------------------------------------------------------------------ cargas (RF006)

    fun salvarCarga(carga: PortCargo, nova: Boolean) {
        if (nova && cargas.any { it.productCode.equals(carga.productCode, ignoreCase = true) }) {
            mensagem = "Já existe uma carga com o código ${carga.productCode}."
            return
        }
        operar(
            if (nova) "Cadastro da carga ${carga.productCode}" else "Alteração da carga ${carga.productCode}",
            remoto = {
                if (nova) BackendApiClient.criarCarga(carga) else BackendApiClient.atualizarCarga(carga.productCode, carga)
            },
            local = {
                val i = cargas.indexOfFirst { it.productCode == carga.productCode }
                if (i >= 0) cargas[i] = carga else cargas.add(carga)
            }
        )
    }

    fun excluirCarga(codigo: String) {
        operar("Exclusão da carga $codigo", { BackendApiClient.excluirCarga(codigo) }, { cargas.removeAll { it.productCode == codigo } })
    }

    // ------------------------------------------------------------------ navios (RF007)

    fun salvarNavio(navio: RegisteredVessel, novo: Boolean) {
        if (novo && navio.imoCode.isNotBlank() && navios.any { it.imoCode.equals(navio.imoCode, ignoreCase = true) }) {
            mensagem = "Já existe um navio com o IMO ${navio.imoCode}."
            return
        }
        operar(
            if (novo) "Cadastro do navio ${navio.shipName}" else "Alteração do navio ${navio.shipName}",
            remoto = {
                if (novo) BackendApiClient.criarNavio(navio) else BackendApiClient.atualizarNavio(navio.imoCode, navio)
            },
            local = {
                val imo = navio.imoCode.ifBlank { "IMO-LOCAL-${navios.size + 1}" }
                val salvo = navio.copy(imoCode = imo)
                val i = navios.indexOfFirst { it.imoCode == imo }
                if (i >= 0) navios[i] = salvo else navios.add(salvo)
            }
        )
    }

    fun excluirNavio(imo: String) {
        operar("Exclusão do navio $imo", { BackendApiClient.excluirNavio(imo) }, { navios.removeAll { it.imoCode == imo } })
    }

    // ------------------------------------------------------------------ marés (RF003 / RF008)

    fun ativarMare(id: Long) {
        if (mares.firstOrNull { it.id == id }?.activeMonth == true) return
        operar(
            "Ativação da tábua de marés",
            remoto = { BackendApiClient.ativarMare(id) },
            local = {
                val atualizadas = mares.map { it.copy(activeMonth = it.id == id) }
                mares.clear(); mares.addAll(atualizadas)
            }
        )
    }

    // ------------------------------------------------------------------ atracações (RF003/RF004/RF009)

    private fun requisicaoParaAtracacao(id: Long?, req: ShipScheduleRequest): ShipSchedule {
        val berco = bercos.firstOrNull { it.id == req.berthId }
        return ShipSchedule(
            id = id ?: proximoIdLocal(),
            berthId = req.berthId,
            berthName = berco?.name.orEmpty(),
            shipName = req.shipName.trim(),
            unloadingProduct = req.unloadingProduct?.ifBlank { null } ?: "Nenhum (Lastro)",
            loadingProduct = req.loadingProduct?.ifBlank { null } ?: "Nenhum",
            tonnage = if (req.tonnage > 0) req.tonnage else 50000,
            startDay = req.startDay,
            endDay = req.endDay,
            stripeColorHex = req.stripeColorHex?.ifBlank { null } ?: StatusNavio.corHex(req.status),
            status = req.status?.ifBlank { null } ?: StatusNavio.PROGRAMADO,
            durationDays = req.endDay - req.startDay
        )
    }

    /** Valida localmente (RN001/RN002) e persiste. Retorna false se a validação local reprovou. */
    fun salvarAtracacao(id: Long?, req: ShipScheduleRequest): Boolean {
        if (req.shipName.isBlank()) {
            mensagem = "Informe o nome do navio."
            return false
        }
        val destino = bercos.firstOrNull { it.id == req.berthId }
        if (destino == null) {
            mensagem = "Selecione um berço válido."
            return false
        }
        val erro = LineupRules.validarJanela(destino, req.startDay, req.endDay, id, diasMareBaixa)
        if (erro != null) {
            mensagem = erro
            return false
        }
        val novo = id == null
        operar(
            if (novo) "Atracação de ${req.shipName}" else "Alteração da atracação de ${req.shipName}",
            remoto = {
                if (id == null) BackendApiClient.criarAtracacao(req) else BackendApiClient.atualizarAtracacao(id, req)
            },
            local = {
                val nova = requisicaoParaAtracacao(id, req)
                if (id != null) {
                    bercos.forEachIndexed { i, b ->
                        if (b.schedules.any { it.id == id }) bercos[i] = b.copy(schedules = b.schedules.filter { it.id != id })
                    }
                }
                substituirBerco(req.berthId) { it.copy(schedules = (it.schedules + nova).sortedBy { s -> s.startDay }) }
            }
        )
        return true
    }

    fun excluirAtracacao(id: Long) {
        operar(
            "Exclusão da atracação",
            remoto = { BackendApiClient.excluirAtracacao(id) },
            local = {
                bercos.forEachIndexed { i, b ->
                    if (b.schedules.any { it.id == id }) bercos[i] = b.copy(schedules = b.schedules.filter { it.id != id })
                }
            }
        )
    }

    /** Valida (RN001 + RN002) sem persistir; usado para colorir o arrasto no Canvas. */
    fun janelaValida(atracacao: ShipSchedule, ini: Double, fim: Double): Boolean {
        val berco = bercos.firstOrNull { it.id == atracacao.berthId } ?: return false
        return LineupRules.validarJanela(berco, ini, fim, atracacao.id, diasMareBaixa) == null
    }

    /**
     * RF004: move/redimensiona uma atracação. Valida localmente; se inválido nada muda (o Canvas volta à
     * posição original) e um alerta é exibido. Aplica de forma otimista e reverte se o servidor recusar.
     */
    fun moverAtracacao(atracacao: ShipSchedule, ini: Double, fim: Double) {
        val id = atracacao.id ?: return
        if (ini == atracacao.startDay && fim == atracacao.endDay) return
        val berco = bercos.firstOrNull { it.id == atracacao.berthId }
        if (berco == null) {
            mensagem = "Berço da atracação não encontrado."
            return
        }
        val erro = LineupRules.validarJanela(berco, ini, fim, id, diasMareBaixa)
        if (erro != null) {
            mensagem = "$erro A atracação voltou para a posição original."
            return
        }
        val copia = bercos.toList()
        fun aplicar() = substituirBerco(berco.id) { b ->
            b.copy(schedules = b.schedules.map { if (it.id == id) it.copy(startDay = ini, endDay = fim, durationDays = fim - ini) else it }
                .sortedBy { it.startDay })
        }
        aplicar()
        if (!online) {
            mensagem = "Modo offline: alteração salva apenas neste aparelho."
            return
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    BackendApiClient.moverAtracacao(id, ShipScheduleWindowUpdateRequest(ini, fim, berco.id))
                }
            } catch (e: ApiException) {
                bercos.clear(); bercos.addAll(copia)
                mensagem = (e.message ?: "O servidor recusou a alteração (${e.codigo}).") + " A atracação voltou para a posição original."
            } catch (e: IOException) {
                online = false
                mensagem = "Sem conexão com o backend: alteração salva apenas neste aparelho."
            } catch (e: RuntimeException) {
                bercos.clear(); bercos.addAll(copia)
                mensagem = "Erro inesperado: ${e.message}. A atracação voltou para a posição original."
            }
        }
    }

}
