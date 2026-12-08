package br.edu.unirv.lineup.ui.screens.rail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.PeraHourlyState
import br.edu.unirv.lineup.data.model.RailAxisYard
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.RailTerminalBranch
import br.edu.unirv.lineup.data.model.TrainHourlySnapshot
import br.edu.unirv.lineup.data.model.corDeHex
import br.edu.unirv.lineup.ui.components.CartaoKpi
import br.edu.unirv.lineup.ui.components.CorEixoRumo
import br.edu.unirv.lineup.ui.components.EstadoVazio
import br.edu.unirv.lineup.ui.components.Etiqueta
import br.edu.unirv.lineup.ui.components.TopologiaDaPera
import br.edu.unirv.lineup.ui.theme.Paleta
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import kotlin.math.roundToInt

/** Extensão de referência da malha interna da FIPS (indicador fixo do DERS). */
private const val EXTENSAO_MALHA_FIPS = "+100 km"

private val PT_BR: Locale = Locale.forLanguageTag("pt-BR")

/**
 * RF010: Pera Ferroviária de Outeirinhos consultada por data e hora (botões -1h/+1h e Slider de 00h a 23h),
 * KPIs da malha e dos AMVs, Canvas topológico do anel (TopologiaDaPera), cronograma diário dos trens e
 * estado dos ramais/moegas. Cada mudança de data ou hora consulta GET /api/rail/pera/state no MainViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RailPeraScreen(
    estado: PeraHourlyState?,
    data: LocalDate,
    hora: Int,
    trens: List<TrainHourlySnapshot>,
    ramais: List<RailTerminalBranch>,
    eixos: List<RailAxisYard>,
    aoMudarHora: (Int) -> Unit,
    aoMudarData: (LocalDate) -> Unit,
    aoAlternarAmv: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var seletorDataAberto by rememberSaveable { mutableStateOf(false) }
    var moegaSelecionada by rememberSaveable { mutableStateOf<String?>(null) }
    var tremSelecionado by rememberSaveable { mutableStateOf<String?>(null) }

    val dataTexto = RailRules.formatarData(data)
    val ramaisNoAnel = ramais.sortedBy { RailRules.posicaoNoAnel(it.loopAnglePosition) }
    val todosOsTrens = trens + listOfNotNull(estado?.occupyingTrain) + estado?.approachingTrains.orEmpty()
    val moega = ramais.firstOrNull { it.code == moegaSelecionada }
    val trem = todosOsTrens.firstOrNull { it.prefix == tremSelecionado }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ResumoTela("Inspeção hora a hora do anel da Pera de Outeirinhos (via única, sentido anti-horário) e das moegas ligadas a ele.")
        }
        item {
            CartaoConsultaHora(
                dataTexto = dataTexto,
                hora = hora,
                aoMudarHora = aoMudarHora,
                aoEscolherData = { seletorDataAberto = true }
            )
        }
        item { FaixaDeOcupacao(estado?.occupyingTrain, hora) }
        val bloqueados = eixos.filter { it.operationalStatus.startsWith("Interditado") }
        if (bloqueados.isNotEmpty()) {
            item {
                Text(
                    "⚠ BLOQUEIO: " + bloqueados.joinToString { "${it.code} (${it.name})" },
                    color = Paleta.Erro, style = MaterialTheme.typography.titleMedium
                )
            }
        }
        item {
            val amvs = eixos.sumOf { it.switchAmvCount }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CartaoKpi("Malha interna FIPS", EXTENSAO_MALHA_FIPS, Modifier.weight(1f))
                    CartaoKpi("AMVs instalados", if (amvs > 0) amvs.toString() else "-", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CartaoKpi("Moegas com AMV ativo", "${ramais.count { it.switchActive }}/${ramais.size}", Modifier.weight(1f))
                    CartaoKpi("Trens no dia", trens.size.toString(), Modifier.weight(1f))
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("Pera ferroviária", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Cenário em $dataTexto às ${RailRules.formatarHora(hora)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LegendaDaPera()
                    TopologiaDaPera(
                        estado = estado,
                        ramais = ramais,
                        hora = hora,
                        moegaSelecionada = moegaSelecionada,
                        tremSelecionado = tremSelecionado,
                        aoTocarMoega = { moegaSelecionada = it },
                        aoTocarTrem = { tremSelecionado = it },
                        aoMudarHora = aoMudarHora,
                        mrsInterditado = bloqueados.any { it.code.startsWith("EIXO-MRS") },
                        rumoInterditado = bloqueados.any { it.code.startsWith("EIXO-RUMO") },
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    DetalheDaSelecao(moega, trem, hora, aoAlternarAmv)
                }
            }
        }
        item { TituloSecao("Cronograma de trens (chegada e ocupação da Pera)") }
        if (trens.isEmpty()) {
            item { EstadoVazio(if (estado == null) "Sem dados da Pera. Atualize ou verifique a conexão." else "Nenhuma composição programada para $dataTexto.") }
        }
        itemsIndexed(trens, key = { i, t -> "trem-$i-${t.prefix}" }) { _, t ->
            CartaoTrem(
                t = t,
                hora = hora,
                selecionado = t.prefix == tremSelecionado,
                aoTocar = {
                    tremSelecionado = t.prefix
                    moegaSelecionada = null
                }
            )
        }
        item { TituloSecao("Ramais, moegas subterrâneas e chaves AMV") }
        if (ramais.isEmpty()) item { EstadoVazio("Nenhum ramal ou moega disponível.") }
        itemsIndexed(ramaisNoAnel, key = { i, r -> "ramal-" + chaveDaLista(r.code, "ramal", i) }) { _, r -> LinhaDoRamal(r) }
    }

    if (seletorDataAberto) {
        val estadoSeletor = rememberDatePickerState(
            initialSelectedDateMillis = data.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { seletorDataAberto = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoSeletor.selectedDateMillis?.let { ms ->
                        aoMudarData(Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    seletorDataAberto = false
                }) { Text("Aplicar") }
            },
            dismissButton = { TextButton(onClick = { seletorDataAberto = false }) { Text("Cancelar") } }
        ) {
            DatePicker(state = estadoSeletor)
        }
    }
}

/** Controles de data e hora: botões -1h/+1h, Slider de 00h a 23h e seletor de data. */
@Composable
private fun CartaoConsultaHora(
    dataTexto: String,
    hora: Int,
    aoMudarHora: (Int) -> Unit,
    aoEscolherData: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Consulta hora a hora",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(dataTexto, style = MaterialTheme.typography.titleMedium)
                }
                OutlinedButton(onClick = aoEscolherData) {
                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Data")
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = { aoMudarHora(hora - 1) }, enabled = hora > RailRules.HORA_MIN) { Text("-1h") }
                Text(
                    RailRules.formatarHora(hora),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = { aoMudarHora(hora + 1) }, enabled = hora < RailRules.HORA_MAX) { Text("+1h") }
            }
            Slider(
                value = hora.toFloat(),
                onValueChange = { aoMudarHora(it.roundToInt()) },
                valueRange = RailRules.HORA_MIN.toFloat()..RailRules.HORA_MAX.toFloat(),
                steps = RailRules.HORA_MAX - RailRules.HORA_MIN - 1
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(0, 6, 12, 18, 23).forEach { h ->
                    Text(
                        "%02dh".format(h),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (h == hora) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** Composição que ocupa o anel na hora consultada (ou aviso de anel livre). */
@Composable
private fun FaixaDeOcupacao(trem: TrainHourlySnapshot?, hora: Int) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            if (trem == null) {
                "Às ${RailRules.formatarHora(hora)} nenhuma composição ocupa o anel da Pera."
            } else {
                "${trem.prefix} (${trem.commodity}) na Pera, janela ${janelaDoTrem(trem)} • ${trem.statusAtHour} • " +
                    "${trem.wagonCount} vagões (${km(trem.lengthKm)} / ${RailRules.formatarInteiro(trem.tonnage)} t)"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun LegendaDaPera() {
    Column(Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ItemDaLegenda("Vagão cheio", CorEixoRumo, cheio = true)
            ItemDaLegenda("Vagão vazio", CorEixoRumo, cheio = false)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ItemDaLegenda("AMV ativo", Paleta.Online, cheio = true)
            ItemDaLegenda("AMV desligado", Paleta.Offline, cheio = true)
        }
    }
}

@Composable
private fun ItemDaLegenda(texto: String, cor: Color, cheio: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val marcador = if (cheio) Modifier.background(cor, CircleShape) else Modifier.border(1.5.dp, cor, CircleShape)
        Box(Modifier.size(10.dp).then(marcador))
        Spacer(Modifier.width(5.dp))
        Text(texto, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Detalhe do que foi tocado no Canvas: moega (com a chave AMV) ou composição. */
@Composable
private fun DetalheDaSelecao(
    moega: RailTerminalBranch?,
    trem: TrainHourlySnapshot?,
    hora: Int,
    aoAlternarAmv: (String, Boolean) -> Unit
) {
    when {
        moega != null -> Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(moega.code, style = MaterialTheme.typography.titleMedium)
                Text(moega.terminalName, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${moega.region} • ${moega.hopperType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Carga: ${moega.mainCommodity} • ${moega.capacityCarsPerDay} vagões/dia",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Switch(checked = moega.switchActive, onCheckedChange = { aoAlternarAmv(moega.code, it) })
                Text(
                    if (moega.switchActive) "AMV ativo" else "AMV desligado",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (moega.switchActive) Paleta.Online else Paleta.Offline
                )
            }
        }
        trem != null -> Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text("${trem.prefix} • ${trem.commodity}", style = MaterialTheme.typography.titleMedium)
            Text(
                "Janela ${janelaDoTrem(trem)} • ${trem.wagonCount} vagões • " +
                    "${RailRules.formatarInteiro(trem.tonnage)} t • ${km(trem.lengthKm)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "${trem.trunkAxisTitle} → ${trem.destinationTerminal}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Às ${RailRules.formatarHora(hora)}: ${trem.statusAtHour}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        else -> Text(
            "Toque numa moega ou numa composição para ver os detalhes. Arraste o diagrama para os lados para avançar ou voltar a hora.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

/** Cartão do cronograma diário: prefixo, carga, vagões, eixo, horário na Pera e situação na hora consultada. */
@Composable
private fun CartaoTrem(t: TrainHourlySnapshot, hora: Int, selecionado: Boolean, aoTocar: () -> Unit) {
    val cor = corDeHex(t.trainColorHex, Paleta.Aco)
    val situacao = RailRules.situacaoDoTrem(t, hora)
    val destaque = t.occupyingPera || selecionado
    Card(
        onClick = aoTocar,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (destaque) 2.dp else 1.dp, if (destaque) cor else MaterialTheme.colorScheme.outline)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(cor, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(
                    "${t.prefix} • ${t.commodity}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(janelaDoTrem(t), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Text(
                "${t.wagonCount} vagões (${RailRules.formatarInteiro(t.tonnage)} t, ${km(t.lengthKm)}) • ${t.trunkAxisTitle}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                "${t.originState} → ${t.destinationTerminal}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                "Às ${RailRules.formatarHora(hora)}: ${t.statusAtHour}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 2.dp)
            )
            Etiqueta(situacao.rotulo, corDoStatus(situacao), Modifier.padding(top = 8.dp))
        }
    }
}

/** Linha compacta do estado de um ramal (a chave é comutada na tela Moegas & AMVs ou tocando na moega). */
@Composable
private fun LinhaDoRamal(r: RailTerminalBranch) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(r.code, style = MaterialTheme.typography.titleMedium)
                Text(r.terminalName, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "Carga: ${r.mainCommodity} • ${r.capacityCarsPerDay} vagões/dia",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Etiqueta(
                if (r.switchActive) "AMV ativo" else "AMV desligado",
                if (r.switchActive) Paleta.Online else Paleta.Offline
            )
        }
    }
}

private fun horario(hora: Int): String = if (hora >= 24) "23:59" else "%02d:00".format(hora)

private fun janelaDoTrem(t: TrainHourlySnapshot): String =
    t.scheduleWindowFormatted.ifBlank { "${horario(t.arrivalHour)} às ${horario(t.departureHour)}" }

private fun km(valor: Double): String = "%.1f km".format(PT_BR, valor)
