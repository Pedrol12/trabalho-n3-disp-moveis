package br.edu.unirv.lineup.data.model

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale

/** Situação de uma composição na Pera (RF010) e de uma janela de chegada (RF016). */
enum class StatusChegada(val rotulo: String, val textoPadrao: String) {
    CONCLUIDA("Concluída / Encerrada", "Concluída / Escoada"),
    OCUPANDO("Ocupando a Pera", "Ocupando a Pera (Em Operação)"),
    APROXIMACAO("Em Aproximação", "Em Aproximação (Descendo a Serra)"),
    PROGRAMADA("Programada", "Programada")
}

/** Regras de negócio da Ferrovia validadas localmente antes de chamar o servidor (testáveis em JVM puro). */
object RailRules {

    const val HORA_MIN = 0
    const val HORA_MAX = 23

    /** RN010: limite físico de um supertrem. */
    const val MAX_VAGOES_COMPOSICAO = 140
    const val MAX_EXTENSAO_KM = 2.4

    /** RN013: operadores das locomotivas de descida da Serra e da malha interna. */
    val operadoresPadrao = listOf(
        "Rumo Logística (Mairinque–Santos)",
        "MRS Logística (Paranapiacaba)",
        "Consórcio FIPS (Malha Interna)"
    )

    /** RN014: produto padrão do carregamento de retorno dos hoppers. */
    const val PRODUTO_RETORNO = "Fertilizante KCl / MAP (Retorno Interior)"

    private val ptBr: Locale = Locale.forLanguageTag("pt-BR")
    private val formatoData: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)
    private val padraoHorario = Regex("""([01]\d|2[0-3]):[0-5]\d""")

    // ------------------------------------------------------------------ Pera (RN009 / RN011)

    fun horaValida(hora: Int): Int = hora.coerceIn(HORA_MIN, HORA_MAX)

    fun formatarHora(hora: Int): String = "%02d:00".format(horaValida(hora))

    /** Verdadeiro se [hora] está dentro da janela [inicio, fim). */
    fun horaNaJanela(hora: Int, inicio: Int, fim: Int): Boolean = hora >= inicio && hora < fim

    /** Normaliza a posição de uma moega no anel para 0..1 (aceita fração 0..1 ou graus 0..360). */
    fun posicaoNoAnel(valor: Double): Double = when {
        valor.isNaN() || valor < 0.0 -> 0.0
        valor <= 1.0 -> valor
        valor <= 360.0 -> valor / 360.0
        else -> (valor % 360.0) / 360.0
    }

    /** Progresso da composição no anel (0..1) ou null quando ela não está na Pera. Aceita 0..1 ou 0..100. */
    fun progressoNoAnel(loopProgress: Double): Double? = when {
        loopProgress.isNaN() || loopProgress < 0.0 -> null
        loopProgress <= 1.0 -> loopProgress
        loopProgress <= 100.0 -> loopProgress / 100.0
        else -> null
    }

    /**
     * RN009: ângulo (em graus, sentido matemático) de uma posição do anel. A posição 0 é a entrada, no topo
     * do desenho, e o percurso segue em sentido anti-horário (topo, esquerda, base, direita).
     */
    fun anguloNoAnel(posicao: Double): Double = 90.0 + 360.0 * posicaoNoAnel(posicao)

    /** Situação de uma composição do cronograma na hora consultada. */
    fun situacaoDoTrem(trem: TrainHourlySnapshot, hora: Int): StatusChegada = when {
        trem.occupyingPera -> StatusChegada.OCUPANDO
        trem.approaching -> StatusChegada.APROXIMACAO
        trem.departureHour in 1..hora -> StatusChegada.CONCLUIDA
        else -> StatusChegada.PROGRAMADA
    }

    /** Código curto da moega para o diagrama: "RAMAL-01 (AMV-12)" vira "RAMAL-01". */
    fun codigoCurto(codigo: String): String = codigo.substringBefore(" (").substringBefore("(").trim()

    // ------------------------------------------------------------------ eixos e pátios (RF012)

    fun ehEixoTronco(e: RailAxisYard): Boolean =
        e.code.startsWith("EIXO", ignoreCase = true) || e.categoryType.contains("eixo", ignoreCase = true)

    fun statusOperacional(status: String): Boolean =
        status.trim().lowercase(ptBr).let { it.startsWith("oper") || it.startsWith("ativ") || it.startsWith("liber") }

    // ------------------------------------------------------------------ locomotivas (RF013 / RN013)

    /** Separa "Wabtec ES44ACi • 4.500 HP" em modelo ("Wabtec ES44ACi") e potência (4500). */
    fun separarModeloPotencia(modelPower: String): Pair<String, Int?> {
        val hp = Regex("""(\d[\d.,]*)\s*HP""", RegexOption.IGNORE_CASE).find(modelPower)
        val potencia = hp?.groupValues?.get(1)?.filter(Char::isDigit)?.toIntOrNull()
        val modelo = (if (hp != null) modelPower.removeRange(hp.range) else modelPower)
            .trim().trim('•', '-', '|', ' ').trim()
        return modelo to potencia
    }

    fun montarModeloPotencia(modelo: String, potenciaHp: Int): String =
        "${modelo.trim()} • ${formatarInteiro(potenciaHp)} HP"

    /** "4.500 HP" a partir do texto do backend, ou null se não houver potência informada. */
    fun potenciaFormatada(modelPower: String): String? =
        separarModeloPotencia(modelPower).second?.let { "${formatarInteiro(it)} HP" }

    fun formatarInteiro(valor: Int): String = NumberFormat.getIntegerInstance(ptBr).format(valor)

    // ------------------------------------------------------------------ vagões (RF014 / RN010 / RN014)

    /** RN010: a locomotiva já atingiu o limite de vagões de um supertrem? */
    fun atingiuLimiteDeVagoes(vagoesNaLocomotiva: Int): Boolean = vagoesNaLocomotiva >= MAX_VAGOES_COMPOSICAO

    /** Vagão hopper (código iniciado por "H", como HPT/HFT, ou capacidade descrita como Hopper). */
    fun ehHopper(codigo: String, capacidade: String): Boolean =
        codigo.trim().uppercase(ptBr).startsWith("H") || capacidade.contains("hopper", ignoreCase = true)

    /** RN014: hopper descarregado na moega volta ao interior com fertilizante (origem e destino invertidos). */
    fun redirecionarParaRetorno(v: WagonRequest): WagonRequest =
        v.copy(product = PRODUTO_RETORNO, originTerminal = v.destinationTerminal, destinationTerminal = v.originTerminal)

    /** Peso em toneladas a partir da capacidade do vagão: "105,0 ton (Hopper HPT)" vira "105,0 t". */
    fun pesoEmToneladas(capacidade: String): String {
        val m = Regex("""(\d+(?:[.,]\d+)?)\s*t""", RegexOption.IGNORE_CASE).find(capacidade) ?: return capacidade.trim()
        return m.groupValues[1] + " t"
    }

    // ------------------------------------------------------------------ alocações (RF015 / RN012)

    fun rotuloPosicao(n: Int): String = "Posição #" + n.coerceAtLeast(1).toString().padStart(3, '0')

    /** Número da posição em "Posição #003" (0 se não houver dígitos). */
    fun numeroDaPosicao(rotulo: String): Int = rotulo.filter(Char::isDigit).toIntOrNull() ?: 0

    /** Próxima posição livre na composição da locomotiva (maior posição + 1). */
    fun proximaPosicao(alocacoes: List<WagonAllocation>, locomotiva: String): Int =
        (alocacoes.filter { it.locomotiveCode == locomotiva }.maxOfOrNull { numeroDaPosicao(it.positionOrder) } ?: 0) + 1

    /** Ordena por locomotiva e depois pela posição sequencial (#001, #002...). */
    fun ordenarAlocacoes(lista: List<WagonAllocation>): List<WagonAllocation> =
        lista.sortedWith(compareBy<WagonAllocation>({ it.locomotiveCode }, { numeroDaPosicao(it.positionOrder) }))

    /** RN010 + RN012: mensagem de erro da alocação ou null quando ela é válida. */
    fun validarAlocacao(nova: WagonAllocation, existentes: List<WagonAllocation>): String? {
        if (nova.locomotiveCode.isBlank()) return "Selecione a locomotiva."
        if (nova.wagonCode.isBlank()) return "Selecione o vagão."
        val n = numeroDaPosicao(nova.positionOrder)
        if (n !in 1..MAX_VAGOES_COMPOSICAO) {
            return "A posição deve ficar entre #001 e #$MAX_VAGOES_COMPOSICAO (limite de um supertrem)."
        }
        val outras = existentes.filter { nova.allocationId.isBlank() || it.allocationId != nova.allocationId }
        outras.firstOrNull { it.locomotiveCode == nova.locomotiveCode && numeroDaPosicao(it.positionOrder) == n }?.let {
            return "A ${rotuloPosicao(n)} de ${nova.locomotiveCode} já está ocupada pelo vagão ${it.wagonCode}."
        }
        outras.firstOrNull { it.wagonCode.equals(nova.wagonCode, ignoreCase = true) }?.let {
            return "O vagão ${nova.wagonCode} já está alocado em ${it.locomotiveCode} (${it.positionOrder})."
        }
        return null
    }

    // ------------------------------------------------------------------ chegadas (RF016)

    /** Classifica o texto de status das chegadas numa das 4 situações. */
    fun categoriaDeStatus(status: String): StatusChegada {
        val s = status.trim().lowercase(ptBr)
        return when {
            s.startsWith("conclu") || s.contains("encerrad") || s.contains("escoad") -> StatusChegada.CONCLUIDA
            s.contains("ocupando") || s.contains("em operação") || s.contains("em operacao") -> StatusChegada.OCUPANDO
            s.contains("aproxima") || s.contains("descendo") -> StatusChegada.APROXIMACAO
            else -> StatusChegada.PROGRAMADA
        }
    }

    fun horarioValido(texto: String): Boolean = padraoHorario.matches(texto.trim())

    /** Lê "04/11/2026" (ou "2026-11-04"); null se a data não existir. */
    fun lerData(texto: String): LocalDate? {
        val t = texto.trim()
        return try {
            if (t.length == 10 && t[4] == '-') LocalDate.parse(t) else LocalDate.parse(t, formatoData)
        } catch (e: DateTimeParseException) {
            null
        }
    }

    fun dataValida(texto: String): Boolean = lerData(texto) != null

    fun formatarData(data: LocalDate): String = data.format(formatoData)

    private fun minutos(hhmm: String): Int {
        val (h, m) = hhmm.trim().split(":")
        return h.toInt() * 60 + m.toInt()
    }

    /** Faixa horária hh:mm válida e com início anterior ao fim. */
    fun faixaValida(inicio: String, fim: String): Boolean =
        horarioValido(inicio) && horarioValido(fim) && minutos(inicio) < minutos(fim)

    /** "136 vagões • 13600 t", mesmo formato usado pelo backend no resumo da composição. */
    fun montarResumoVagoes(vagoes: Int, toneladas: Int): String = "$vagoes vagões • $toneladas t"

    /** Lê a quantidade de vagões e a tonelagem de "136 vagões • 13600 t" (ou "14.000 t"). */
    fun lerResumoVagoes(resumo: String): Pair<Int?, Int?> {
        val vagoes = Regex("""(\d[\d.]*)\s*vag""", RegexOption.IGNORE_CASE).find(resumo)
            ?.groupValues?.get(1)?.filter(Char::isDigit)?.toIntOrNull()
        val toneladas = Regex("""(\d[\d.]*)\s*t(?:on)?\b""", RegexOption.IGNORE_CASE).find(resumo)
            ?.groupValues?.get(1)?.filter(Char::isDigit)?.toIntOrNull()
        return vagoes to toneladas
    }

    /** RN010 + formato: mensagem de erro da janela de chegada ou null quando ela é válida. */
    fun validarChegada(c: LocomotiveArrival): String? {
        if (c.locomotiveCode.isBlank()) return "Informe a locomotiva da composição."
        if (!dataValida(c.dateFormatted)) return "Data inválida. Use dd/mm/aaaa."
        if (!faixaValida(c.startTime, c.endTime)) return "Faixa horária inválida. Use hh:mm, com o início antes do fim."
        if (c.product.isBlank()) return "Informe o produto."
        val vagoes = lerResumoVagoes(c.wagonSummary).first
        if (vagoes == null || vagoes <= 0) return "Informe a quantidade de vagões."
        if (vagoes > MAX_VAGOES_COMPOSICAO) return "Uma composição tem no máximo $MAX_VAGOES_COMPOSICAO vagões (2,4 km)."
        if (c.destinationTerminal.isBlank()) return "Informe o terminal de destino."
        return null
    }

    /** Ordena as chegadas por data e horário de início. */
    fun ordenarChegadas(lista: List<LocomotiveArrival>): List<LocomotiveArrival> =
        lista.sortedWith(
            compareBy<LocomotiveArrival>({ lerData(it.dateFormatted) ?: LocalDate.MAX }, { it.startTime }, { it.arrivalId })
        )

    /** Data mais frequente nas janelas de chegada, usada como cenário inicial da Pera; null se não houver. */
    fun dataDoCenario(chegadas: List<LocomotiveArrival>): LocalDate? =
        chegadas.mapNotNull { lerData(it.dateFormatted) }
            .groupingBy { it }.eachCount()
            .maxByOrNull { it.value }?.key

    // ------------------------------------------------------------------ identificadores

    /** Próximo id livre, como "ALC-008" ou "ARR-107" (maior número existente + 1, nunca abaixo de [base] + 1). */
    fun proximoId(prefixo: String, existentes: List<String>, base: Int, digitos: Int): String {
        val maior = existentes.maxOfOrNull { it.filter(Char::isDigit).toIntOrNull() ?: 0 } ?: base
        return prefixo + (maxOf(maior, base) + 1).toString().padStart(digitos, '0')
    }
}
