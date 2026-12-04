package br.edu.unirv.lineup.ui.screens.port

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.Berth
import br.edu.unirv.lineup.data.model.LineupRules
import br.edu.unirv.lineup.data.model.PortCargo
import br.edu.unirv.lineup.data.model.RegisteredVessel
import br.edu.unirv.lineup.data.model.ShipSchedule
import br.edu.unirv.lineup.data.model.ShipScheduleRequest
import br.edu.unirv.lineup.data.model.StatusNavio
import br.edu.unirv.lineup.data.model.corDeHex
import br.edu.unirv.lineup.ui.components.CampoBusca
import br.edu.unirv.lineup.ui.components.CartaoItem
import br.edu.unirv.lineup.ui.components.ConfirmDeleteDialog
import br.edu.unirv.lineup.ui.components.EstadoVazio
import br.edu.unirv.lineup.ui.components.Etiqueta
import br.edu.unirv.lineup.ui.components.ShipMooringDialog
import java.text.NumberFormat
import java.util.Locale

/**
 * RF009: programação geral de atracações. Lista plana (Pair<Berth, ShipSchedule>) de todas as atracações dos
 * berços, em ordem cronológica (ou agrupada por berço), com navio, berço/setor, período, descarga/carga,
 * tonelagem e status. Usa a mesma fonte de dados do Lineup: o que muda aqui aparece no Canvas e vice-versa.
 */
@Composable
fun PortArrivalsScreen(
    atracacoes: List<Pair<Berth, ShipSchedule>>,
    bercos: List<Berth>,
    navios: List<RegisteredVessel>,
    cargas: List<PortCargo>,
    diasMareBaixa: Set<Int>,
    aoSalvar: (Long?, ShipScheduleRequest) -> Boolean,
    aoExcluir: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var busca by rememberSaveable { mutableStateOf("") }
    var porBerco by rememberSaveable { mutableStateOf(false) }
    var dialogoNovo by rememberSaveable { mutableStateOf(false) }
    var editandoId by rememberSaveable { mutableStateOf<Long?>(null) }
    var excluindoId by rememberSaveable { mutableStateOf<Long?>(null) }

    val q = busca.trim().lowercase()
    val ordem = if (porBerco) {
        compareBy<Pair<Berth, ShipSchedule>>({ it.first.displayOrder }, { it.second.startDay })
    } else {
        compareBy<Pair<Berth, ShipSchedule>>({ it.second.startDay }, { it.second.endDay }, { it.first.displayOrder })
    }
    val filtradas = atracacoes.filter { (b, a) ->
        q.isEmpty() || a.shipName.lowercase().contains(q) || b.id.lowercase().contains(q) ||
            b.name.lowercase().contains(q) || b.sectorName.lowercase().contains(q) || a.status.lowercase().contains(q) ||
            a.unloadingProduct.lowercase().contains(q) || a.loadingProduct.lowercase().contains(q)
    }.sortedWith(ordem)
    val formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR"))
    val totalBercos = filtradas.map { it.first.id }.distinct().size
    val totalToneladas = filtradas.sumOf { it.second.tonnage.toLong() }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "${filtradas.size} atracação(ões) em $totalBercos berço(s) • ${formato.format(totalToneladas)} t",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item { CampoBusca(busca, { busca = it }, "Buscar por navio, berço, setor, produto ou status") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !porBerco, onClick = { porBerco = false }, label = { Text("Ordem cronológica") })
                FilterChip(selected = porBerco, onClick = { porBerco = true }, label = { Text("Por berço") })
            }
        }
        item {
            Button(
                onClick = { dialogoNovo = true },
                enabled = bercos.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nova atracação")
            }
        }
        if (filtradas.isEmpty()) item { EstadoVazio("Nenhuma atracação encontrada.") }
        items(filtradas, key = { it.second.id ?: it.second.hashCode().toLong() }) { (b, a) ->
            val dias = a.endDay - a.startDay
            CartaoItem(
                titulo = a.shipName,
                subtitulo = "${b.id}  ${b.name} (${b.sectorName})",
                detalhes = listOf(
                    "Período: dia ${LineupRules.formatarDia(a.startDay)} ao dia ${LineupRules.formatarDia(a.endDay)} " +
                        "(${LineupRules.formatarDia(dias)} ${if (dias == 1.0) "dia" else "dias"})  |  ${formato.format(a.tonnage)} t",
                    "Descarga: ${a.unloadingProduct}  |  Carga: ${a.loadingProduct}"
                ),
                aoEditar = { editandoId = a.id },
                aoExcluir = { excluindoId = a.id },
                etiqueta = {
                    Etiqueta(a.status, corDeHex(a.stripeColorHex.ifBlank { StatusNavio.corHex(a.status) }))
                }
            )
        }
    }

    if (dialogoNovo) {
        ShipMooringDialog(
            atracacao = null,
            bercoInicialId = bercos.firstOrNull()?.id.orEmpty(),
            bercos = bercos, navios = navios, cargas = cargas, diasMareBaixa = diasMareBaixa,
            aoSalvar = aoSalvar, aoExcluir = null, aoFechar = { dialogoNovo = false }
        )
    }
    atracacoes.firstOrNull { it.second.id != null && it.second.id == editandoId }?.second?.let { alvo ->
        ShipMooringDialog(
            atracacao = alvo,
            bercoInicialId = alvo.berthId,
            bercos = bercos, navios = navios, cargas = cargas, diasMareBaixa = diasMareBaixa,
            aoSalvar = aoSalvar, aoExcluir = aoExcluir, aoFechar = { editandoId = null }
        )
    }
    atracacoes.firstOrNull { it.second.id != null && it.second.id == excluindoId }?.let { (b, alvo) ->
        ConfirmDeleteDialog(
            titulo = "Excluir atracação",
            texto = "Excluir a atracação de ${alvo.shipName} no berço ${b.id} (${b.name})?",
            aoConfirmar = {
                alvo.id?.let(aoExcluir)
                excluindoId = null
            },
            aoCancelar = { excluindoId = null }
        )
    }
}
