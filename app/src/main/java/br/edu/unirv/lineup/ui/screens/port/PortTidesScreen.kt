package br.edu.unirv.lineup.ui.screens.port

import br.edu.unirv.lineup.ui.components.CartaoKpi
import br.edu.unirv.lineup.ui.components.CampoSelecao
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.TideTable
import br.edu.unirv.lineup.ui.components.EstadoVazio
import br.edu.unirv.lineup.ui.components.Etiqueta
import br.edu.unirv.lineup.ui.theme.Paleta

/**
 * RF008: tábuas de marés de 30 em 30 minutos. Seletor de mês e lista dos 30 dias com mínima, máxima
 * e situação (Liberado/Bloqueado); ao tocar num dia, expande as 48 leituras e o gráfico da altura.
 */
@Composable
fun PortTidesScreen(
    mares: List<TideTable>,
    mesSelecionadoId: Long?,
    aoSelecionarMes: (Long?) -> Unit,
    aoAtivar: (Long) -> Unit,
    aoAlterarDia: (Long, Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val selecionada = mares.firstOrNull { it.id == mesSelecionadoId } ?: mares.firstOrNull()
    val leituras = remember(selecionada) { selecionada?.leiturasPorDia().orEmpty() }
    var diaAberto by remember(selecionada) { mutableStateOf<Int?>(null) }
    val resumos = remember(selecionada) {
        selecionada?.let { t -> leituras.keys.mapNotNull { t.resumoDoDia(it) } }.orEmpty()
    }

    var diaFiltro by remember(selecionada?.id) { mutableStateOf<Int?>(null) }
    var horaFiltro by remember(selecionada?.id) { mutableStateOf("") }
    val filtrando = diaFiltro != null || horaFiltro.isNotBlank()
    val encontradas = selecionada?.measurements.orEmpty()
        .filter { (diaFiltro == null || it.dayNumber == diaFiltro) && it.timeStr.contains(horaFiltro.trim()) }
        .sortedBy { it.fractionalDay }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(mares, key = { it.id ?: it.monthKey.hashCode().toLong() }) { t ->
                    FilterChip(
                        selected = t.id == selecionada?.id,
                        onClick = { aoSelecionarMes(t.id) },
                        label = { Text(if (t.activeMonth) "${t.monthLabel} (ativa)" else t.monthLabel) }
                    )
                }
            }
        }
        if (selecionada != null) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(selecionada.monthLabel, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${resumos.count { !it.liberado }} dia(s) bloqueado(s) por maré baixa",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!selecionada.activeMonth) {
                        Button(onClick = { selecionada.id?.let(aoAtivar) }) { Text("Definir como ativa") }
                    }
                }
            }
        }
        if (resumos.isEmpty()) item { EstadoVazio("Sem leituras de maré disponíveis.") }
        if (selecionada != null && resumos.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CartaoKpi("Medições", selecionada.measurements.size.toString(), Modifier.weight(1f))
                        CartaoKpi("Menor altura", "%.2f m".format(resumos.minOf { it.minimo }), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CartaoKpi("Dias liberados", resumos.count { it.liberado }.toString(), Modifier.weight(1f))
                        CartaoKpi("Dias bloqueados", resumos.count { !it.liberado }.toString(), Modifier.weight(1f))
                    }
                    Text("Maré mínima por dia (vermelho = bloqueado)", style = MaterialTheme.typography.labelMedium)
                    Canvas(Modifier.fillMaxWidth().height(90.dp)) {
                        val passo = size.width / resumos.size
                        val teto = resumos.maxOf { it.minimo }.coerceAtLeast(0.1)
                        resumos.forEachIndexed { i, r ->
                            val h = (size.height * (r.minimo / teto)).toFloat().coerceAtLeast(4f)
                            drawRect(
                                if (r.liberado) Paleta.Online else Paleta.Erro,
                                topLeft = Offset(i * passo, size.height - h),
                                size = Size(passo * 0.7f, h)
                            )
                        }
                    }
                    CampoSelecao(
                        "Filtrar por dia",
                        diaFiltro?.let { "Dia %02d".format(it) } ?: "Todos os dias",
                        listOf("Todos os dias") + resumos.map { "Dia %02d".format(it.dia) },
                        { diaFiltro = if (it == 0) null else resumos[it - 1].dia }
                    )
                    OutlinedTextField(
                        horaFiltro, { horaFiltro = it }, label = { Text("Buscar horário (ex.: 08:30)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        if (filtrando) {
            item { Text("${encontradas.size} registro(s) encontrado(s)") }
            items(encontradas) { m ->
                Text(
                    "Dia %02d • %s • %.2f m • %s".format(
                        m.dayNumber, m.timeStr, m.heightMeters,
                        if (m.highTide) "ALTA: atracação liberada" else "BAIXA: Lineup bloqueado"
                    ),
                    color = if (m.highTide) MaterialTheme.colorScheme.onSurface else Paleta.Erro
                )
            }
        }
        items(if (filtrando) emptyList() else resumos, key = { it.dia }) { r ->
            Card(
                onClick = { diaAberto = if (diaAberto == r.dia) null else r.dia },
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dia %02d".format(r.dia), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(0.8f))
                    Column(Modifier.weight(1.4f)) {
                        Text("Mín %.2f m".format(r.minimo), style = MaterialTheme.typography.bodyMedium)
                        Text("Máx %.2f m".format(r.maximo), style = MaterialTheme.typography.bodyMedium)
                    }
                    if (r.liberado) Etiqueta("Liberado", Paleta.Online) else Etiqueta("Bloqueado", Paleta.Erro)
                }
                if (diaAberto == r.dia) {
                    Button(
                        onClick = { selecionada?.id?.let { aoAlterarDia(it, r.dia, !r.liberado) } },
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) { Text(if (r.liberado) "Aplicar BAIXA (Bloqueado)" else "Aplicar ALTA (Liberado)") }
                    LeiturasDoDia(leituras[r.dia].orEmpty())
                }
            }
        }
    }
}
