package br.edu.unirv.lineup.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.Locomotive
import br.edu.unirv.lineup.data.model.LocomotiveArrival
import br.edu.unirv.lineup.data.model.LocomotiveRequest
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.RailTerminalBranch
import br.edu.unirv.lineup.data.model.StatusChegada
import br.edu.unirv.lineup.data.model.Wagon
import br.edu.unirv.lineup.data.model.WagonAllocation
import br.edu.unirv.lineup.data.model.WagonRequest

private val TecladoInteiro = KeyboardOptions(keyboardType = KeyboardType.Number)

@Composable
private fun CampoTexto(
    valor: String,
    aoMudar: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    numerico: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        label = { Text(rotulo) },
        singleLine = true,
        enabled = habilitado,
        keyboardOptions = if (numerico) TecladoInteiro else KeyboardOptions.Default,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun TextoDeErro(erro: String?) {
    erro?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
}

/** RF013 / RN013: cadastro e edição de locomotiva (modelo, potência nominal em HP e operador). */
@Composable
fun LocomotiveDialog(
    locomotiva: Locomotive?,
    aoSalvar: (LocomotiveRequest, Boolean) -> Unit,
    aoFechar: () -> Unit
) {
    val chave = locomotiva?.locomotiveCode ?: "nova"
    val (modeloAtual, potenciaAtual) = remember(chave) { RailRules.separarModeloPotencia(locomotiva?.modelPower.orEmpty()) }
    var codigo by rememberSaveable(chave) { mutableStateOf(locomotiva?.locomotiveCode.orEmpty()) }
    var modelo by rememberSaveable(chave) { mutableStateOf(modeloAtual) }
    var potencia by rememberSaveable(chave) { mutableStateOf(potenciaAtual?.toString().orEmpty()) }
    var operador by rememberSaveable(chave) { mutableStateOf(locomotiva?.operatorAxis ?: RailRules.operadoresPadrao.first()) }
    var erro by rememberSaveable(chave) { mutableStateOf<String?>(null) }
    val operadores = (RailRules.operadoresPadrao + operador).distinct()

    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text(if (locomotiva == null) "Nova locomotiva" else "Editar ${locomotiva.locomotiveCode}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CampoTexto(codigo, { codigo = it.uppercase() }, "Código (ex.: LOC-9042 (RUMO-MT-01))", habilitado = locomotiva == null)
                CampoTexto(modelo, { modelo = it }, "Modelo (ex.: Wabtec ES44ACi)")
                CampoTexto(potencia, { potencia = it.filter(Char::isDigit).take(5) }, "Potência nominal (HP)", numerico = true)
                CampoSelecao("Operador", operador, operadores, { operador = operadores[it] })
                TextoDeErro(erro)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val hp = potencia.toIntOrNull()
                when {
                    codigo.isBlank() || modelo.isBlank() -> erro = "Código e modelo são obrigatórios."
                    hp == null || hp <= 0 -> erro = "Informe a potência nominal da locomotiva em HP."
                    else -> {
                        aoSalvar(
                            LocomotiveRequest(codigo.trim(), RailRules.montarModeloPotencia(modelo, hp), operador.trim()),
                            locomotiva == null
                        )
                        aoFechar()
                    }
                }
            }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } }
    )
}

/**
 * RF014: cadastro e edição de vagão engatado numa locomotiva. Para hoppers, o botão de logística reversa
 * (RN014) troca o produto por fertilizante e inverte origem e destino.
 */
@Composable
fun WagonDialog(
    vagao: Wagon?,
    locomotivaInicial: String?,
    locomotivas: List<Locomotive>,
    vagoes: List<Wagon>,
    aoSalvar: (WagonRequest, Boolean) -> Unit,
    aoFechar: () -> Unit
) {
    val chave = vagao?.wagonCode ?: "novo"
    var codigo by rememberSaveable(chave) { mutableStateOf(vagao?.wagonCode.orEmpty()) }
    var locomotiva by rememberSaveable(chave) {
        mutableStateOf(vagao?.locomotiveCode ?: locomotivaInicial ?: locomotivas.firstOrNull()?.locomotiveCode.orEmpty())
    }
    var produto by rememberSaveable(chave) { mutableStateOf(vagao?.product.orEmpty()) }
    var capacidade by rememberSaveable(chave) { mutableStateOf(vagao?.capacity.orEmpty()) }
    var origem by rememberSaveable(chave) { mutableStateOf(vagao?.originTerminal.orEmpty()) }
    var destino by rememberSaveable(chave) { mutableStateOf(vagao?.destinationTerminal.orEmpty()) }
    var aviso by rememberSaveable(chave) { mutableStateOf<String?>(null) }
    var erro by rememberSaveable(chave) { mutableStateOf<String?>(null) }
    val codigos = locomotivas.map { it.locomotiveCode }

    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text(if (vagao == null) "Novo vagão" else "Editar ${vagao.wagonCode}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CampoTexto(codigo, { codigo = it.uppercase() }, "Código do vagão (ex.: HPT-9042-008)", habilitado = vagao == null)
                CampoSelecao("Locomotiva", locomotiva.ifBlank { "Selecione" }, codigos, { locomotiva = codigos[it] })
                CampoTexto(produto, { produto = it }, "Produto")
                CampoTexto(capacidade, { capacidade = it }, "Capacidade (ex.: 105,0 ton (Hopper HPT))")
                CampoTexto(origem, { origem = it }, "Terminal de origem")
                CampoTexto(destino, { destino = it }, "Terminal de destino (moega)")
                if (RailRules.ehHopper(codigo, capacidade)) {
                    OutlinedButton(
                        onClick = {
                            // RN014: hopper descarregado nas moegas de grãos volta ao interior com fertilizante.
                            val retorno = RailRules.redirecionarParaRetorno(
                                WagonRequest(codigo, produto, capacidade, origem, destino, locomotiva)
                            )
                            produto = retorno.product
                            origem = retorno.originTerminal
                            destino = retorno.destinationTerminal
                            aviso = "Origem e destino invertidos: o hopper volta ao interior carregado de fertilizante."
                        },
                        enabled = origem.isNotBlank() && destino.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Redirecionar para retorno com fertilizante") }
                }
                aviso?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextoDeErro(erro)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val codigoLimpo = codigo.trim()
                val naLocomotiva = vagoes.count { it.locomotiveCode == locomotiva && it.wagonCode != codigoLimpo }
                when {
                    listOf(codigo, produto, capacidade, origem, destino).any { it.isBlank() } ->
                        erro = "Preencha código, produto, capacidade, origem e destino."
                    locomotiva.isBlank() -> erro = "Selecione a locomotiva."
                    vagao == null && vagoes.any { it.wagonCode.equals(codigoLimpo, ignoreCase = true) } ->
                        erro = "Já existe um vagão com o código $codigoLimpo."
                    RailRules.atingiuLimiteDeVagoes(naLocomotiva) ->
                        erro = "Essa locomotiva já tem ${RailRules.MAX_VAGOES_COMPOSICAO} vagões (limite de um supertrem)."
                    else -> {
                        aoSalvar(
                            WagonRequest(codigoLimpo, produto.trim(), capacidade.trim(), origem.trim(), destino.trim(), locomotiva),
                            vagao == null
                        )
                        aoFechar()
                    }
                }
            }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } }
    )
}

/**
 * RF015 / RN012: alocação de um vagão numa posição sequencial (#001, #002...) da composição de uma locomotiva.
 * Só lista vagões da locomotiva que ainda não estão alocados; a posição sugerida é a próxima livre.
 */
@Composable
fun AllocationDialog(
    alocacao: WagonAllocation?,
    todas: List<WagonAllocation>,
    locomotivas: List<Locomotive>,
    vagoes: List<Wagon>,
    ramais: List<RailTerminalBranch>,
    aoSalvar: (WagonAllocation, Boolean) -> Unit,
    aoFechar: () -> Unit
) {
    val chave = alocacao?.allocationId ?: "nova"
    var locomotiva by rememberSaveable(chave) {
        mutableStateOf(alocacao?.locomotiveCode ?: locomotivas.firstOrNull()?.locomotiveCode.orEmpty())
    }
    var codigoVagao by rememberSaveable(chave) { mutableStateOf(alocacao?.wagonCode.orEmpty()) }
    var posicao by rememberSaveable(chave) {
        val n = alocacao?.let { RailRules.numeroDaPosicao(it.positionOrder) } ?: RailRules.proximaPosicao(todas, locomotiva)
        mutableStateOf(n.toString())
    }
    var moega by rememberSaveable(chave) { mutableStateOf(alocacao?.destinationTerminal.orEmpty()) }
    var erro by rememberSaveable(chave) { mutableStateOf<String?>(null) }

    val codigosLocomotiva = locomotivas.map { it.locomotiveCode }
    val alocadosEmOutras = todas.filter { it.allocationId != alocacao?.allocationId }.map { it.wagonCode }.toSet()
    val disponiveis = vagoes.filter { it.locomotiveCode == locomotiva && it.wagonCode !in alocadosEmOutras }
    val vagaoEscolhido = vagoes.firstOrNull { it.wagonCode == codigoVagao }
    val opcoesMoega = (ramais.map { it.terminalName } + listOfNotNull(vagaoEscolhido?.destinationTerminal, moega))
        .filter { it.isNotBlank() }
        .distinct()

    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text(if (alocacao == null) "Nova alocação" else "Editar ${alocacao.allocationId}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CampoSelecao(
                    rotulo = "Locomotiva",
                    valor = locomotiva.ifBlank { "Selecione" },
                    opcoes = codigosLocomotiva,
                    aoSelecionar = { i ->
                        locomotiva = codigosLocomotiva[i]
                        codigoVagao = ""
                        if (alocacao == null) posicao = RailRules.proximaPosicao(todas, locomotiva).toString()
                    }
                )
                CampoSelecao(
                    rotulo = "Vagão",
                    valor = codigoVagao.ifBlank { if (disponiveis.isEmpty()) "Nenhum vagão livre nesta locomotiva" else "Selecione" },
                    opcoes = disponiveis.map { "${it.wagonCode} • ${it.product}" },
                    aoSelecionar = { i ->
                        val v = disponiveis[i]
                        codigoVagao = v.wagonCode
                        moega = v.destinationTerminal
                    },
                    habilitado = disponiveis.isNotEmpty()
                )
                CampoTexto(
                    posicao, { posicao = it.filter(Char::isDigit).take(3) },
                    "Posição na composição (1 a ${RailRules.MAX_VAGOES_COMPOSICAO})", numerico = true
                )
                CampoSelecao(
                    rotulo = "Moega de destino",
                    valor = moega.ifBlank { "Selecione" },
                    opcoes = opcoesMoega,
                    aoSelecionar = { moega = opcoesMoega[it] },
                    habilitado = opcoesMoega.isNotEmpty()
                )
                vagaoEscolhido?.let { v ->
                    Text(
                        "Mercadoria: ${v.product} • ${RailRules.pesoEmToneladas(v.capacity)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Origem: ${v.originTerminal}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextoDeErro(erro)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val n = posicao.toIntOrNull()
                if (n == null || n !in 1..RailRules.MAX_VAGOES_COMPOSICAO) {
                    erro = "A posição deve ficar entre 1 e ${RailRules.MAX_VAGOES_COMPOSICAO} (limite de um supertrem)."
                    return@TextButton
                }
                val v = vagaoEscolhido
                val nova = WagonAllocation(
                    allocationId = alocacao?.allocationId.orEmpty(),
                    locomotiveCode = locomotiva,
                    positionOrder = RailRules.rotuloPosicao(n),
                    wagonCode = codigoVagao,
                    product = v?.product ?: alocacao?.product.orEmpty(),
                    capacity = v?.let { RailRules.pesoEmToneladas(it.capacity) } ?: alocacao?.capacity.orEmpty(),
                    originTerminal = v?.originTerminal ?: alocacao?.originTerminal.orEmpty(),
                    destinationTerminal = moega.ifBlank { v?.destinationTerminal ?: alocacao?.destinationTerminal.orEmpty() }
                )
                val problema = RailRules.validarAlocacao(nova, todas)
                if (problema != null) {
                    erro = problema
                } else {
                    aoSalvar(nova, alocacao == null)
                    aoFechar()
                }
            }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } }
    )
}

/** RF016: cadastro e edição de uma janela de chegada de composição na Pera. */
@Composable
fun ArrivalDialog(
    chegada: LocomotiveArrival?,
    dataPadrao: String,
    locomotivas: List<Locomotive>,
    ramais: List<RailTerminalBranch>,
    aoSalvar: (LocomotiveArrival, Boolean) -> Unit,
    aoFechar: () -> Unit
) {
    val chave = chegada?.arrivalId ?: "nova"
    val resumo = remember(chave) { RailRules.lerResumoVagoes(chegada?.wagonSummary.orEmpty()) }
    var locomotiva by rememberSaveable(chave) { mutableStateOf(chegada?.locomotiveCode.orEmpty()) }
    var operador by rememberSaveable(chave) { mutableStateOf(chegada?.operatorAxis.orEmpty()) }
    var data by rememberSaveable(chave) { mutableStateOf(chegada?.dateFormatted ?: dataPadrao) }
    var inicio by rememberSaveable(chave) { mutableStateOf(chegada?.startTime.orEmpty()) }
    var fim by rememberSaveable(chave) { mutableStateOf(chegada?.endTime.orEmpty()) }
    var produto by rememberSaveable(chave) { mutableStateOf(chegada?.product.orEmpty()) }
    var vagoes by rememberSaveable(chave) { mutableStateOf(resumo.first?.toString().orEmpty()) }
    var toneladas by rememberSaveable(chave) { mutableStateOf(resumo.second?.toString().orEmpty()) }
    var origem by rememberSaveable(chave) { mutableStateOf(chegada?.originTerminal.orEmpty()) }
    var destino by rememberSaveable(chave) { mutableStateOf(chegada?.destinationTerminal.orEmpty()) }
    var status by rememberSaveable(chave) { mutableStateOf(chegada?.status ?: StatusChegada.PROGRAMADA.textoPadrao) }
    var erro by rememberSaveable(chave) { mutableStateOf<String?>(null) }

    val codigosLocomotiva = locomotivas.map { it.locomotiveCode }
    val moegas = ramais.map { it.terminalName }.filter { it.isNotBlank() }.distinct()
    val opcoesStatus = (StatusChegada.entries.map { it.textoPadrao } + status).distinct()

    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text(if (chegada == null) "Nova chegada" else "Editar ${chegada.arrivalId}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (codigosLocomotiva.isNotEmpty()) {
                    CampoSelecao(
                        rotulo = "Locomotiva cadastrada (opcional)",
                        valor = codigosLocomotiva.firstOrNull { it == locomotiva } ?: "Escolher do cadastro",
                        opcoes = codigosLocomotiva,
                        aoSelecionar = { i ->
                            locomotiva = locomotivas[i].locomotiveCode
                            operador = locomotivas[i].operatorAxis
                        }
                    )
                }
                CampoTexto(locomotiva, { locomotiva = it }, "Locomotiva / composição")
                CampoTexto(operador, { operador = it }, "Operador / eixo")
                CampoTexto(data, { data = it }, "Data (dd/mm/aaaa)")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoTexto(inicio, { inicio = it.take(5) }, "Início (hh:mm)", Modifier.weight(1f))
                    CampoTexto(fim, { fim = it.take(5) }, "Fim (hh:mm)", Modifier.weight(1f))
                }
                CampoTexto(produto, { produto = it }, "Produto")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoTexto(vagoes, { vagoes = it.filter(Char::isDigit).take(3) }, "Vagões (até 140)", Modifier.weight(1f), numerico = true)
                    CampoTexto(toneladas, { toneladas = it.filter(Char::isDigit).take(6) }, "Toneladas", Modifier.weight(1f), numerico = true)
                }
                CampoTexto(origem, { origem = it }, "Terminal de origem")
                if (moegas.isNotEmpty()) {
                    CampoSelecao(
                        rotulo = "Moega da Pera (opcional)",
                        valor = moegas.firstOrNull { it == destino } ?: "Escolher moega",
                        opcoes = moegas,
                        aoSelecionar = { destino = moegas[it] }
                    )
                }
                CampoTexto(destino, { destino = it }, "Terminal de destino")
                CampoSelecao("Status", status, opcoesStatus, { status = opcoesStatus[it] })
                TextoDeErro(erro)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = vagoes.toIntOrNull()
                val t = toneladas.toIntOrNull()
                val nova = LocomotiveArrival(
                    arrivalId = chegada?.arrivalId.orEmpty(),
                    locomotiveCode = locomotiva.trim(),
                    operatorAxis = operador.trim(),
                    dateFormatted = data.trim(),
                    startTime = inicio.trim(),
                    endTime = fim.trim(),
                    product = produto.trim(),
                    wagonSummary = if (v != null) RailRules.montarResumoVagoes(v, t ?: 0) else "",
                    originTerminal = origem.trim(),
                    destinationTerminal = destino.trim(),
                    status = status
                )
                val problema = RailRules.validarChegada(nova) ?: if (t == null) "Informe a tonelagem da composição." else null
                if (problema != null) {
                    erro = problema
                } else {
                    aoSalvar(nova, chegada == null)
                    aoFechar()
                }
            }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } }
    )
}
