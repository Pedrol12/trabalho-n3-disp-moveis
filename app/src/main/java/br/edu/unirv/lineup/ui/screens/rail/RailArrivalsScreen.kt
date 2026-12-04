package br.edu.unirv.lineup.ui.screens.rail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.Locomotive
import br.edu.unirv.lineup.data.model.LocomotiveArrival
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.RailTerminalBranch
import br.edu.unirv.lineup.data.model.StatusChegada
import br.edu.unirv.lineup.ui.components.ArrivalDialog
import br.edu.unirv.lineup.ui.components.CampoBusca
import br.edu.unirv.lineup.ui.components.CartaoItem
import br.edu.unirv.lineup.ui.components.ConfirmDeleteDialog
import br.edu.unirv.lineup.ui.components.EstadoVazio
import br.edu.unirv.lineup.ui.components.Etiqueta

/**
 * RF016: janelas diárias de chegada das composições na Baixada Santista e entrada na Pera, com locomotiva,
 * faixa horária, vagões, tonelagem, terminal de destino e status (Concluída, Ocupando a Pera, Em Aproximação
 * ou Programada). Busca, filtro por status e CRUD completo.
 */
@Composable
fun RailArrivalsScreen(
    chegadas: List<LocomotiveArrival>,
    locomotivas: List<Locomotive>,
    ramais: List<RailTerminalBranch>,
    dataPadrao: String,
    aoSalvar: (LocomotiveArrival, Boolean) -> Unit,
    aoExcluir: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var busca by rememberSaveable { mutableStateOf("") }
    var filtroStatus by rememberSaveable { mutableStateOf<String?>(null) }
    var dialogoNovo by rememberSaveable { mutableStateOf(false) }
    var editandoId by rememberSaveable { mutableStateOf<String?>(null) }
    var excluindoId by rememberSaveable { mutableStateOf<String?>(null) }

    val q = busca.trim().lowercase()
    val porStatus = chegadas.groupingBy { RailRules.categoriaDeStatus(it.status) }.eachCount()
    val filtradas = RailRules.ordenarChegadas(chegadas).filter {
        (filtroStatus == null || RailRules.categoriaDeStatus(it.status).name == filtroStatus) &&
            (q.isEmpty() || it.locomotiveCode.lowercase().contains(q) || it.product.lowercase().contains(q) ||
                it.destinationTerminal.lowercase().contains(q) || it.status.lowercase().contains(q) ||
                it.operatorAxis.lowercase().contains(q) || it.arrivalId.lowercase().contains(q))
    }
    val toneladas = chegadas.sumOf { RailRules.lerResumoVagoes(it.wagonSummary).second ?: 0 }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ResumoTela("${chegadas.size} janela(s) de chegada programada(s) • ${RailRules.formatarInteiro(toneladas)} t previstas na Pera")
        }
        item { CampoBusca(busca, { busca = it }, "Buscar por locomotiva, carga, moega ou status") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filtroStatus == null,
                        onClick = { filtroStatus = null },
                        label = { Text("Todas (${chegadas.size})") }
                    )
                }
                items(StatusChegada.entries.toList()) { s ->
                    FilterChip(
                        selected = filtroStatus == s.name,
                        onClick = { filtroStatus = if (filtroStatus == s.name) null else s.name },
                        label = { Text("${s.rotulo} (${porStatus[s] ?: 0})") }
                    )
                }
            }
        }
        item {
            Button(onClick = { dialogoNovo = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nova chegada")
            }
        }
        if (filtradas.isEmpty()) item { EstadoVazio("Nenhuma janela de chegada encontrada.") }
        itemsIndexed(filtradas, key = { i, c -> chaveDaLista(c.arrivalId, "chegada", i) }) { _, c ->
            val situacao = RailRules.categoriaDeStatus(c.status)
            CartaoItem(
                titulo = c.locomotiveCode,
                subtitulo = c.operatorAxis,
                detalhes = listOf(
                    "Horário: ${c.startTime} às ${c.endTime} • ${c.dateFormatted}",
                    "${c.product} • ${c.wagonSummary}",
                    "Destino: ${c.destinationTerminal}"
                ),
                aoEditar = { editandoId = c.arrivalId },
                aoExcluir = { excluindoId = c.arrivalId },
                etiqueta = { Etiqueta(c.status.ifBlank { situacao.rotulo }, corDoStatus(situacao)) }
            )
        }
    }

    if (dialogoNovo) {
        ArrivalDialog(
            chegada = null, dataPadrao = dataPadrao, locomotivas = locomotivas, ramais = ramais,
            aoSalvar = aoSalvar, aoFechar = { dialogoNovo = false }
        )
    }
    chegadas.firstOrNull { it.arrivalId == editandoId }?.let { alvo ->
        ArrivalDialog(
            chegada = alvo, dataPadrao = dataPadrao, locomotivas = locomotivas, ramais = ramais,
            aoSalvar = aoSalvar, aoFechar = { editandoId = null }
        )
    }
    chegadas.firstOrNull { it.arrivalId == excluindoId }?.let { alvo ->
        ConfirmDeleteDialog(
            titulo = "Excluir chegada",
            texto = "Excluir a janela ${alvo.arrivalId} de ${alvo.locomotiveCode} (${alvo.startTime} às ${alvo.endTime})?",
            aoConfirmar = {
                aoExcluir(alvo.arrivalId)
                excluindoId = null
            },
            aoCancelar = { excluindoId = null }
        )
    }
}
