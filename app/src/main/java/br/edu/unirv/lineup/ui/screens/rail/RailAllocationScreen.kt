package br.edu.unirv.lineup.ui.screens.rail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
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
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.RailTerminalBranch
import br.edu.unirv.lineup.data.model.Wagon
import br.edu.unirv.lineup.data.model.WagonAllocation
import br.edu.unirv.lineup.ui.components.AllocationDialog
import br.edu.unirv.lineup.ui.components.CampoBusca
import br.edu.unirv.lineup.ui.components.CartaoItem
import br.edu.unirv.lineup.ui.components.ConfirmDeleteDialog
import br.edu.unirv.lineup.ui.components.EstadoVazio

/**
 * RF015: formação sequencial das composições. Cada vagão ocupa uma posição (#001, #002...) na locomotiva
 * (RN012); a lista é agrupada por locomotiva e ordenada pela posição.
 */
@Composable
fun RailAllocationScreen(
    alocacoes: List<WagonAllocation>,
    locomotivas: List<Locomotive>,
    vagoes: List<Wagon>,
    ramais: List<RailTerminalBranch>,
    aoSalvar: (WagonAllocation, Boolean) -> Unit,
    aoExcluir: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var busca by rememberSaveable { mutableStateOf("") }
    var dialogoNovo by rememberSaveable { mutableStateOf(false) }
    var editandoId by rememberSaveable { mutableStateOf<String?>(null) }
    var excluindoId by rememberSaveable { mutableStateOf<String?>(null) }

    val q = busca.trim().lowercase()
    val filtradas = RailRules.ordenarAlocacoes(alocacoes).filter {
        q.isEmpty() || it.wagonCode.lowercase().contains(q) || it.locomotiveCode.lowercase().contains(q) ||
            it.product.lowercase().contains(q) || it.destinationTerminal.lowercase().contains(q) ||
            it.positionOrder.lowercase().contains(q)
    }
    val porLocomotiva = filtradas.groupBy { it.locomotiveCode }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ResumoTela("${alocacoes.size} vagão(ões) alocado(s) em ${alocacoes.map { it.locomotiveCode }.distinct().size} composição(ões) da malha FIPS")
        }
        item { CampoBusca(busca, { busca = it }, "Buscar por vagão, locomotiva, carga ou moega") }
        item {
            Button(
                onClick = { dialogoNovo = true },
                enabled = locomotivas.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nova alocação")
            }
        }
        if (filtradas.isEmpty()) item { EstadoVazio("Nenhuma alocação encontrada.") }
        porLocomotiva.forEach { (locomotiva, lista) ->
            item(key = "composicao-$locomotiva") {
                TituloSecao("$locomotiva • ${lista.size} vagão(ões)")
            }
            itemsIndexed(lista, key = { i, a -> chaveDaLista(a.allocationId, "alocacao-$locomotiva", i) }) { _, a ->
                CartaoItem(
                    titulo = "${a.positionOrder} • Vagão ${a.wagonCode}",
                    subtitulo = "Locomotiva: ${a.locomotiveCode}",
                    detalhes = listOf(
                        "Mercadoria: ${a.product} • ${a.capacity}",
                        "Moega de destino: ${a.destinationTerminal}"
                    ),
                    aoEditar = { editandoId = a.allocationId },
                    aoExcluir = { excluindoId = a.allocationId }
                )
            }
        }
    }

    if (dialogoNovo) {
        AllocationDialog(
            alocacao = null, todas = alocacoes, locomotivas = locomotivas, vagoes = vagoes, ramais = ramais,
            aoSalvar = aoSalvar, aoFechar = { dialogoNovo = false }
        )
    }
    alocacoes.firstOrNull { it.allocationId == editandoId }?.let { alvo ->
        AllocationDialog(
            alocacao = alvo, todas = alocacoes, locomotivas = locomotivas, vagoes = vagoes, ramais = ramais,
            aoSalvar = aoSalvar, aoFechar = { editandoId = null }
        )
    }
    alocacoes.firstOrNull { it.allocationId == excluindoId }?.let { alvo ->
        ConfirmDeleteDialog(
            titulo = "Excluir alocação",
            texto = "Retirar o vagão ${alvo.wagonCode} da ${alvo.positionOrder} de ${alvo.locomotiveCode}?",
            aoConfirmar = {
                aoExcluir(alvo.allocationId)
                excluindoId = null
            },
            aoCancelar = { excluindoId = null }
        )
    }
}
