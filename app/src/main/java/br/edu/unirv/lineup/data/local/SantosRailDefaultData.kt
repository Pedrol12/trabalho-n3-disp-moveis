package br.edu.unirv.lineup.data.local

import br.edu.unirv.lineup.data.model.Locomotive
import br.edu.unirv.lineup.data.model.LocomotiveArrival
import br.edu.unirv.lineup.data.model.PeraHourlyState
import br.edu.unirv.lineup.data.model.RailAxisYard
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.RailTerminalBranch
import br.edu.unirv.lineup.data.model.StatusChegada
import br.edu.unirv.lineup.data.model.TrainHourlySnapshot
import br.edu.unirv.lineup.data.model.Wagon
import br.edu.unirv.lineup.data.model.WagonAllocation
import java.time.LocalDate

/**
 * Dados de contingência do módulo Ferrovia (RN025), usados quando o backend não responde.
 * Não reproduzem o banco do professor: são uma amostra coerente (7 ramais, 6 eixos/pátios, 3 locomotivas,
 * 17 vagões, 7 alocações e 6 janelas de chegada de 4 horas) para o app funcionar offline.
 * O estado da Pera é calculado aqui, hora a hora, com as mesmas regras exibidas pelo backend.
 */
object SantosRailDefaultData {

    private const val LOC_RUMO_MT = "LOC-9042 (RUMO-MT-01)"
    private const val LOC_MRS_CR = "LOC-7710 (MRS-CR-02)"
    private const val LOC_RUMO_GO = "LOC-8815 (RUMO-GO-03)"

    private const val RUMO = "Rumo Logística (Mairinque–Santos)"
    private const val MRS = "MRS Logística (Paranapiacaba)"

    private const val T39 = "Moega Subterrânea T39 — Outeirinhos (Santos)"
    private const val TES = "Moega Subterrânea TES / Cofco — Outeirinhos"
    private const val CELULOSE = "Terminal Celulose Outeirinhos (T14/T15)"
    private const val FERTILIZANTES = "Terminal Fertilizantes Outeirinhos (T16/T17)"
    private const val ACUCAR = "Moega Açucareira Macuco / TEAG (Santos)"

    // ------------------------------------------------------------------ ramais e moegas (RF011)

    fun ramais(): List<RailTerminalBranch> = listOf(
        RailTerminalBranch("PATIO-CG (AMV-90)", "Pátio de Manobra Campo Grande / Areais", "Campo Grande", "Pátio de Manobra", "Composições em espera", 300, true, 0.06),
        RailTerminalBranch("RAMAL-01 (AMV-12)", "Moega Subterrânea T39 — Corredor de Exportação", "Outeirinhos", "Moega Subterrânea Dupla", "Grãos", 320, true, 0.19),
        RailTerminalBranch("RAMAL-02 (AMV-24)", "Moega Subterrânea TES / Cofco", "Outeirinhos", "Moega Subterrânea Dupla", "Grãos e Farelo", 320, true, 0.32),
        RailTerminalBranch("RAMAL-03 (AMV-41)", "Terminal Celulose Outeirinhos (T14/T15)", "Outeirinhos", "Descarga de Fardos", "Celulose", 180, true, 0.46),
        RailTerminalBranch("RAMAL-04 (AMV-58)", "Terminal Fertilizantes Outeirinhos (T16/T17)", "Outeirinhos", "Moega de Retorno", "Fertilizantes (KCl / MAP)", 160, true, 0.60),
        RailTerminalBranch("RAMAL-05 (AMV-73)", "Moega Açucareira Macuco / TEAG", "Macuco", "Moega Subterrânea Simples", "Açúcar VHP", 240, true, 0.74),
        RailTerminalBranch("PATIO-CZ (AMV-115)", "Pátio Conceiçãozinha / TGG / TEG", "Conceiçãozinha (Guarujá)", "Pátio de Triagem", "Grãos e Contêineres", 260, true, 0.88)
    )

    // ------------------------------------------------------------------ eixos e pátios (RF012)

    fun eixosPatios(): List<RailAxisYard> = listOf(
        RailAxisYard("EIXO-MRS-01", "Descida da Serra — Cremalheira Paranapiacaba", "Eixo tronco (Serra do Mar)", "MRS Logística", "2,4 km", 18, "Operacional (Fluxo Contínuo)"),
        RailAxisYard("EIXO-RUMO-02", "Ramal Mairinque–Santos (Via Embu-Guaçu)", "Eixo tronco (Serra do Mar)", "Rumo Logística", "2,4 km", 22, "Operacional (Fluxo Contínuo)"),
        RailAxisYard("PATIO-FIPS-CG", "Pátio de Triagem Campo Grande", "Pátio de triagem", "Consórcio FIPS", "2,4 km", 24, "Ativo (Recebendo Supertrens)"),
        RailAxisYard("PATIO-FIPS-AR", "Pátio de Manobra Areais / Cubatão", "Pátio de manobra", "Consórcio FIPS", "2,4 km", 16, "Ativo (Alimentando Pera)"),
        RailAxisYard("PATIO-FIPS-OT", "Anel da Pera Ferroviária de Outeirinhos", "Anel ferroviário (via única)", "Consórcio FIPS", "2,4 km", 30, "Ativo (Circuito Principal)"),
        RailAxisYard("PATIO-FIPS-CZ", "Pátio Ferroviário Conceiçãozinha (Guarujá)", "Pátio de triagem", "Consórcio FIPS", "2,4 km", 16, "Ativo (Margem Esquerda)")
    )

    // ------------------------------------------------------------------ locomotivas e vagões (RF013 / RF014)

    fun locomotivas(): List<Locomotive> = listOf(
        Locomotive(LOC_RUMO_MT, "Wabtec ES44ACi • 4.500 HP", RUMO),
        Locomotive(LOC_MRS_CR, "Stadler He 4/4 Cremalheira • 6.700 HP", MRS),
        Locomotive(LOC_RUMO_GO, "GE AC44i • 4.400 HP", RUMO)
    )

    fun vagoes(): List<Wagon> = listOf(
        Wagon("HPT-9042-001", "Soja em Grãos (Exportação)", "105,0 ton (Hopper HPT)", "Terminal Rondonópolis (MT) — Rumo", T39, LOC_RUMO_MT),
        Wagon("HPT-9042-002", "Soja em Grãos (Exportação)", "105,0 ton (Hopper HPT)", "Terminal Rondonópolis (MT) — Rumo", T39, LOC_RUMO_MT),
        Wagon("HPT-9042-003", "Farelo de Soja Peletizado", "100,0 ton (Hopper HPT)", "Terminal Rondonópolis (MT) — Rumo", TES, LOC_RUMO_MT),
        Wagon("HPT-9042-004", "Milho Granel Exportação", "105,0 ton (Hopper HPT)", "Terminal Lucas do Rio Verde (MT) — Rumo", T39, LOC_RUMO_MT),
        Wagon("HPT-9042-005", "Milho Granel Exportação", "105,0 ton (Hopper HPT)", "Terminal Lucas do Rio Verde (MT) — Rumo", T39, LOC_RUMO_MT),
        Wagon("FHT-9042-006", "Açúcar VHP Granel", "98,5 ton (Graneleiro FHT)", "Terminal Iturama / Fernandópolis (SP) — Rumo", ACUCAR, LOC_RUMO_MT),
        Wagon("HPT-9042-007", "Cloreto de Potássio (Retorno Interior)", "102,0 ton (Hopper Reverso)", FERTILIZANTES, "Terminal Rondonópolis (MT) — Rumo", LOC_RUMO_MT),

        Wagon("FHT-7710-001", "Açúcar VHP Granel", "105,0 ton (Graneleiro FHT)", "Terminal Uberaba (MG) — MRS", ACUCAR, LOC_MRS_CR),
        Wagon("FHT-7710-002", "Açúcar VHP Granel", "105,0 ton (Graneleiro FHT)", "Terminal Uberaba (MG) — MRS", ACUCAR, LOC_MRS_CR),
        Wagon("FBC-7710-003", "Celulose Fibra Curta (Eucalipto)", "105,0 ton (Fechado FBC)", "Terminal Jacareí (SP) — MRS", CELULOSE, LOC_MRS_CR),
        Wagon("FBC-7710-004", "Celulose Fibra Curta (Eucalipto)", "105,0 ton (Fechado FBC)", "Terminal Jacareí (SP) — MRS", CELULOSE, LOC_MRS_CR),
        Wagon("HPT-7710-005", "Farelo de Soja Peletizado", "100,0 ton (Hopper HPT)", "Terminal Uberaba (MG) — MRS", TES, LOC_MRS_CR),
        Wagon("HPT-7710-006", "Fosfato Monoamônico (MAP - Retorno)", "102,0 ton (Hopper Reverso)", FERTILIZANTES, "Terminal Uberaba (MG) — MRS", LOC_MRS_CR),

        Wagon("HPT-8815-001", "Milho Granel Exportação", "105,0 ton (Hopper HPT)", "Terminal Rio Verde (GO) — Rumo", T39, LOC_RUMO_GO),
        Wagon("HPT-8815-002", "Milho Granel Exportação", "105,0 ton (Hopper HPT)", "Terminal Rio Verde (GO) — Rumo", T39, LOC_RUMO_GO),
        Wagon("HPT-8815-003", "Soja em Grãos (Exportação)", "105,0 ton (Hopper HPT)", "Terminal Rio Verde (GO) — Rumo", TES, LOC_RUMO_GO),
        Wagon("HPT-8815-004", "Fosfato Monoamônico (MAP - Retorno)", "105,0 ton (Hopper Reverso)", FERTILIZANTES, "Terminal Rio Verde (GO) — Rumo", LOC_RUMO_GO)
    )

    // ------------------------------------------------------------------ alocações (RF015)

    fun alocacoes(): List<WagonAllocation> {
        val porCodigo = vagoes().associateBy { it.wagonCode }
        val ordem = listOf(
            Triple(LOC_RUMO_MT, 1, "HPT-9042-001"),
            Triple(LOC_RUMO_MT, 2, "HPT-9042-002"),
            Triple(LOC_RUMO_MT, 3, "HPT-9042-003"),
            Triple(LOC_MRS_CR, 1, "FHT-7710-001"),
            Triple(LOC_MRS_CR, 2, "FBC-7710-003"),
            Triple(LOC_RUMO_GO, 1, "HPT-8815-001"),
            Triple(LOC_RUMO_GO, 2, "HPT-8815-004")
        )
        return ordem.mapIndexed { i, (locomotiva, posicao, codigo) ->
            val v = porCodigo.getValue(codigo)
            WagonAllocation(
                allocationId = "ALC-" + (i + 1).toString().padStart(3, '0'),
                locomotiveCode = locomotiva,
                positionOrder = RailRules.rotuloPosicao(posicao),
                wagonCode = v.wagonCode,
                product = v.product,
                capacity = RailRules.pesoEmToneladas(v.capacity),
                originTerminal = v.originTerminal,
                destinationTerminal = v.destinationTerminal
            )
        }
    }

    // ------------------------------------------------------------------ cronograma diário (RF010 / RF016)

    private const val EIXO_RUMO = "RUMO_MAIRINQUE"
    private const val EIXO_MRS = "MRS_CREMALHEIRA"
    private const val TITULO_RUMO = "Eixo Sul — Rumo (Mairinque–Santos / Embu-Guaçu)"
    private const val TITULO_MRS = "Eixo Norte — MRS (Paranapiacaba / Cremalheira)"
    private const val COR_RUMO = "#0284c7"
    private const val COR_MRS = "#e67e22"

    /** Composição do cronograma diário. [chegaCarregado] falso = chega vazia para carregar no retorno (RN014). */
    private class Composicao(
        val prefixoBase: String,
        val locomotiva: String,
        val operador: String,
        val eixo: String,
        val uf: String,
        val produto: String,
        val vagoes: Int,
        val toneladas: Int,
        val extensaoKm: Double,
        val inicio: Int,
        val fim: Int,
        val origem: String,
        val destino: String,
        val chegaCarregado: Boolean = true
    ) {
        val mrs: Boolean get() = eixo == EIXO_MRS
    }

    private val composicoes = listOf(
        Composicao("RUMO-MT", "LOC-9042 • Wabtec ES44ACi", RUMO, EIXO_RUMO, "MT", "Soja em Grãos", 140, 14000, 2.4, 0, 4, "Terminal Rondonópolis (MT) — Rumo", T39),
        Composicao("MRS-MG", "LOC-7710 • Stadler He 4/4", MRS, EIXO_MRS, "MG", "Açúcar VHP & Farelo", 136, 13600, 2.3, 4, 8, "Terminal Uberaba (MG) — MRS", TES),
        Composicao("RUMO-GO", "LOC-8815 • GE AC44i", RUMO, EIXO_RUMO, "GO", "Milho Exportação", 140, 14200, 2.4, 8, 12, "Terminal Rio Verde (GO) — Rumo", T39),
        Composicao("MRS-SP", "LOC-6520 • EMD SD70ACe", MRS, EIXO_MRS, "SP", "Celulose Fibra Curta", 120, 10800, 2.1, 12, 16, "Terminal Jacareí (SP) — MRS", CELULOSE),
        Composicao("RUMO-MT", "LOC-9180 • Wabtec ES44ACi", RUMO, EIXO_RUMO, "MT", "Soja em Grãos", 140, 14000, 2.4, 16, 20, "Terminal Rondonópolis (MT) — Rumo", T39),
        Composicao("MRS-PL", "LOC-7890 • Stadler He 4/4", MRS, EIXO_MRS, "SP", "Fertilizantes (carga de retorno)", 136, 13600, 2.3, 20, 24, "Terminal Paulínia (SP) — MRS", FERTILIZANTES, chegaCarregado = false)
    )

    private fun prefixo(c: Composicao, indice: Int, data: LocalDate): String =
        "%s-%02d%02d".format(c.prefixoBase, data.dayOfMonth, indice + 1)

    private fun horario(hora: Int): String = if (hora >= 24) "23:59" else "%02d:00".format(hora)

    private fun janela(c: Composicao): String = "${horario(c.inicio)} às ${horario(c.fim)}"

    private fun situacao(c: Composicao, hora: Int): StatusChegada = when {
        hora >= c.fim -> StatusChegada.CONCLUIDA
        RailRules.horaNaJanela(hora, c.inicio, c.fim) -> StatusChegada.OCUPANDO
        c.inicio - hora in 1..4 -> StatusChegada.APROXIMACAO
        else -> StatusChegada.PROGRAMADA
    }

    /** RF016: as 6 janelas de chegada do dia, com o status conforme a [horaAtual]. */
    fun chegadas(data: LocalDate, horaAtual: Int): List<LocomotiveArrival> =
        composicoes.mapIndexed { i, c ->
            LocomotiveArrival(
                arrivalId = "ARR-" + (101 + i),
                locomotiveCode = "${c.locomotiva} (${prefixo(c, i, data)})",
                operatorAxis = c.operador,
                dateFormatted = RailRules.formatarData(data),
                startTime = horario(c.inicio),
                endTime = horario(c.fim),
                product = c.produto,
                wagonSummary = RailRules.montarResumoVagoes(c.vagoes, c.toneladas),
                originTerminal = c.origem,
                destinationTerminal = c.destino,
                status = situacao(c, horaAtual).textoPadrao
            )
        }

    /** RF010 / RN011: estado da Pera calculado localmente para a [data] e a [hora] consultadas. */
    fun estadoDaPera(data: LocalDate, hora: Int, ramais: List<RailTerminalBranch>): PeraHourlyState {
        val h = RailRules.horaValida(hora)
        val trens = composicoes.mapIndexed { i, c -> retrato(c, i, data, h) }
        return PeraHourlyState(
            date = data.toString(),
            queryHour = h,
            queryHourFormatted = RailRules.formatarHora(h),
            activeAmvBranches = ramais.count { it.switchActive },
            totalBranches = ramais.size,
            occupyingTrain = trens.firstOrNull { it.occupyingPera },
            approachingTrains = trens.filter { it.approaching },
            dailySchedule = trens
        )
    }

    private fun retrato(c: Composicao, indice: Int, data: LocalDate, hora: Int): TrainHourlySnapshot {
        val situacao = situacao(c, hora)
        val ocupando = situacao == StatusChegada.OCUPANDO
        // Meia hora depois da hora cheia, em fração da janela: 0 = entrada, 1 = saída do anel.
        val progresso = if (ocupando) (hora - c.inicio + 0.5) / (c.fim - c.inicio) else -1.0
        // Descarrega (ou carrega, no retorno) em movimento: na primeira metade do anel ainda está como chegou.
        val carregado = when (situacao) {
            StatusChegada.OCUPANDO -> if (c.chegaCarregado) progresso < 0.5 else progresso >= 0.5
            StatusChegada.CONCLUIDA -> !c.chegaCarregado
            else -> c.chegaCarregado
        }
        val status = when (situacao) {
            StatusChegada.OCUPANDO ->
                if (c.chegaCarregado) "Descarregando nas moegas em movimento contínuo"
                else "Carregando fertilizantes para o retorno ao interior"
            StatusChegada.CONCLUIDA ->
                if (c.chegaCarregado) "Ciclo concluído • Retornou vazio ao interior"
                else "Ciclo concluído • Retornou carregado com fertilizantes"
            StatusChegada.APROXIMACAO -> "Em aproximação • Descendo a Serra (chega às ${horario(c.inicio)})"
            StatusChegada.PROGRAMADA -> "Programada • Chegada às ${horario(c.inicio)}"
        }
        return TrainHourlySnapshot(
            id = (indice + 1).toLong(),
            prefix = prefixo(c, indice, data),
            trunkAxis = c.eixo,
            trunkAxisTitle = if (c.mrs) TITULO_MRS else TITULO_RUMO,
            originState = c.uf,
            destinationTerminal = c.destino,
            commodity = c.produto,
            wagonCount = c.vagoes,
            lengthKm = c.extensaoKm,
            tonnage = c.toneladas,
            scheduledDate = data.toString(),
            arrivalHour = c.inicio,
            departureHour = c.fim,
            durationHours = c.fim - c.inicio,
            scheduleWindowFormatted = janela(c),
            trainColorHex = if (c.mrs) COR_MRS else COR_RUMO,
            occupyingPera = ocupando,
            approaching = situacao == StatusChegada.APROXIMACAO,
            loopProgress = progresso,
            loaded = carregado,
            statusAtHour = status
        )
    }
}
