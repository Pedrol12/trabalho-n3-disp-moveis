package br.edu.unirv.lineup.ui.screens.rail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.Locomotive
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.Wagon
import br.edu.unirv.lineup.data.model.WagonRequest
import br.edu.unirv.lineup.ui.components.CampoSelecao
import br.edu.unirv.lineup.ui.components.ConfirmDeleteDialog
import br.edu.unirv.lineup.ui.components.EstadoVazio
import br.edu.unirv.lineup.ui.components.WagonDialog

private const val TODAS_AS_LOCOMOTIVAS = "Todas as locomotivas"

/**
 * RF014: modal (AlertDialog) de cadastro e inspeção de vagões. Seletor de locomotiva, lista interna rolável
 * dos vagões engatados (código, produto, capacidade, origem → destino), botão "+ Vagão" e remoção individual.
 * Abre pelo item Vagões, pelo atalho "Modal Vagões" do menu ou pelo cartão da locomotiva.
 */
@Composable
fun WagonsManagementModal(
    locomotivas: List<Locomotive>,
    vagoes: List<Wagon>,
    locomotivaInicial: String?,
    aoSalvarVagao: (WagonRequest, Boolean) -> Unit,
    aoExcluirVagao: (String) -> Unit,
    aoFechar: () -> Unit
) {
    var selecionada by rememberSaveable(locomotivaInicial) {
        mutableStateOf(locomotivaInicial ?: locomotivas.firstOrNull()?.locomotiveCode)
    }
    var novoAberto by rememberSaveable { mutableStateOf(false) }
    var editandoCodigo by rememberSaveable { mutableStateOf<String?>(null) }
    var excluindoCodigo by rememberSaveable { mutableStateOf<String?>(null) }

    val codigos = locomotivas.map { it.locomotiveCode }
    val opcoes = listOf(TODAS_AS_LOCOMOTIVAS) + codigos
    val lista = if (selecionada == null) vagoes else vagoes.filter { it.locomotiveCode == selecionada }

    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text("Vagões por locomotiva") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Malha ferroviária do Porto de Santos (FIPS)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CampoSelecao(
                    rotulo = "Locomotiva",
                    valor = selecionada ?: TODAS_AS_LOCOMOTIVAS,
                    opcoes = opcoes,
                    aoSelecionar = { i -> selecionada = if (i == 0) null else opcoes[i] }
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (selecionada == null) "${lista.size} vagão(ões) na malha" else "Vagões engatados (${lista.size})",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = { novoAberto = true }, enabled = selecionada != null) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Vagão")
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (lista.isEmpty()) {
                        item {
                            EstadoVazio(
                                if (selecionada == null) "Nenhum vagão cadastrado."
                                else "Nenhum vagão engatado nesta locomotiva."
                            )
                        }
                    }
                    itemsIndexed(lista, key = { i, v -> chaveDaLista(v.wagonCode, "vagao", i) }) { _, v ->
                        CartaoVagao(
                            vagao = v,
                            mostrarLocomotiva = selecionada == null,
                            aoEditar = { editandoCodigo = v.wagonCode },
                            aoExcluir = { excluindoCodigo = v.wagonCode }
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = aoFechar) { Text("Fechar") } }
    )

    if (novoAberto) {
        WagonDialog(
            vagao = null,
            locomotivaInicial = selecionada,
            locomotivas = locomotivas,
            vagoes = vagoes,
            aoSalvar = aoSalvarVagao,
            aoFechar = { novoAberto = false }
        )
    }
    vagoes.firstOrNull { it.wagonCode == editandoCodigo }?.let { alvo ->
        WagonDialog(
            vagao = alvo,
            locomotivaInicial = alvo.locomotiveCode,
            locomotivas = locomotivas,
            vagoes = vagoes,
            aoSalvar = aoSalvarVagao,
            aoFechar = { editandoCodigo = null }
        )
    }
    vagoes.firstOrNull { it.wagonCode == excluindoCodigo }?.let { alvo ->
        ConfirmDeleteDialog(
            titulo = "Remover vagão",
            texto = "Remover o vagão ${alvo.wagonCode} da composição de ${alvo.locomotiveCode ?: "nenhuma locomotiva"}?",
            aoConfirmar = {
                aoExcluirVagao(alvo.wagonCode)
                excluindoCodigo = null
            },
            aoCancelar = { excluindoCodigo = null }
        )
    }
}

@Composable
private fun CartaoVagao(vagao: Wagon, mostrarLocomotiva: Boolean, aoEditar: () -> Unit, aoExcluir: () -> Unit) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(vagao.wagonCode, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${vagao.product} • ${vagao.capacity}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "${vagao.originTerminal} → ${vagao.destinationTerminal}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                if (mostrarLocomotiva) {
                    Text(
                        "Locomotiva: ${vagao.locomotiveCode ?: "nenhuma"}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = aoEditar) { Icon(Icons.Default.Edit, contentDescription = "Editar vagão") }
            IconButton(onClick = aoExcluir) {
                Icon(Icons.Default.Delete, contentDescription = "Remover vagão", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/**
 * Tela "Vagões" do menu (Ferrovia): resume os vagões por composição. Ao entrar pelo menu, o MainViewModel
 * já abre o WagonsManagementModal; tocar numa locomotiva reabre o modal com ela selecionada.
 */
@Composable
fun RailWagonsScreen(
    locomotivas: List<Locomotive>,
    vagoes: List<Wagon>,
    aoAbrirModal: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val porLocomotiva = vagoes.groupBy { it.locomotiveCode }
    val semLocomotiva = porLocomotiva[null].orEmpty()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { ResumoTela("${vagoes.size} vagão(ões) em ${locomotivas.size} composição(ões) da malha FIPS") }
        item {
            OutlinedButton(onClick = { aoAbrirModal(null) }, modifier = Modifier.fillMaxWidth()) {
                Text("Abrir gestão de vagões")
            }
        }
        if (locomotivas.isEmpty()) item { EstadoVazio("Nenhuma locomotiva cadastrada.") }
        itemsIndexed(locomotivas, key = { i, l -> chaveDaLista(l.locomotiveCode, "locomotiva", i) }) { _, l ->
            val daLocomotiva = porLocomotiva[l.locomotiveCode].orEmpty()
            Card(
                onClick = { aoAbrirModal(l.locomotiveCode) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(l.locomotiveCode, style = MaterialTheme.typography.titleMedium)
                    Text(
                        l.modelPower,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "${daLocomotiva.size} vagão(ões) engatado(s) de até ${RailRules.MAX_VAGOES_COMPOSICAO}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    if (daLocomotiva.isNotEmpty()) {
                        Text(
                            daLocomotiva.map { it.product }.distinct().joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        if (semLocomotiva.isNotEmpty()) {
            item {
                EstadoVazio("${semLocomotiva.size} vagão(ões) sem locomotiva: abra a gestão de vagões em \"Todas as locomotivas\".")
            }
        }
    }
}
