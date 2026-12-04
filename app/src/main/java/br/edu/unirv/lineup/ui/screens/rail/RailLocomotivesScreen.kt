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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.Locomotive
import br.edu.unirv.lineup.data.model.LocomotiveRequest
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.Wagon
import br.edu.unirv.lineup.ui.components.CampoBusca
import br.edu.unirv.lineup.ui.components.CartaoItem
import br.edu.unirv.lineup.ui.components.ConfirmDeleteDialog
import br.edu.unirv.lineup.ui.components.EstadoVazio
import br.edu.unirv.lineup.ui.components.LocomotiveDialog

/**
 * RF013: cadastro e gestão de locomotivas (modelo, potência, operador e vagões engatados). O botão "Vagões (N)"
 * abre o modal de vagões (RF014) já com a locomotiva selecionada.
 */
@Composable
fun RailLocomotivesScreen(
    locomotivas: List<Locomotive>,
    vagoes: List<Wagon>,
    aoSalvar: (LocomotiveRequest, Boolean) -> Unit,
    aoExcluir: (String) -> Unit,
    aoAbrirVagoes: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var busca by rememberSaveable { mutableStateOf("") }
    var dialogoNovo by rememberSaveable { mutableStateOf(false) }
    var editandoCodigo by rememberSaveable { mutableStateOf<String?>(null) }
    var excluindoCodigo by rememberSaveable { mutableStateOf<String?>(null) }

    val q = busca.trim().lowercase()
    val filtradas = locomotivas.filter {
        q.isEmpty() || it.locomotiveCode.lowercase().contains(q) || it.modelPower.lowercase().contains(q) ||
            it.operatorAxis.lowercase().contains(q)
    }
    val vagoesPorLocomotiva = vagoes.groupingBy { it.locomotiveCode }.eachCount()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ResumoTela("${locomotivas.size} locomotiva(s) operando na malha FIPS • ${vagoes.size} vagão(ões) engatado(s)")
        }
        item { CampoBusca(busca, { busca = it }, "Buscar por código, modelo ou operador") }
        item {
            Button(onClick = { dialogoNovo = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nova locomotiva")
            }
        }
        if (filtradas.isEmpty()) item { EstadoVazio("Nenhuma locomotiva encontrada.") }
        itemsIndexed(filtradas, key = { i, l -> chaveDaLista(l.locomotiveCode, "locomotiva", i) }) { _, l ->
            val total = vagoesPorLocomotiva[l.locomotiveCode] ?: 0
            val (modelo, _) = RailRules.separarModeloPotencia(l.modelPower)
            CartaoItem(
                titulo = l.locomotiveCode,
                subtitulo = modelo.ifBlank { l.modelPower },
                detalhes = listOfNotNull(
                    RailRules.potenciaFormatada(l.modelPower)?.let { "Potência nominal: $it" },
                    "Operador: ${l.operatorAxis}",
                    "Composição: $total vagão(ões) engatado(s)"
                ),
                aoEditar = { editandoCodigo = l.locomotiveCode },
                aoExcluir = { excluindoCodigo = l.locomotiveCode },
                etiqueta = {
                    OutlinedButton(onClick = { aoAbrirVagoes(l.locomotiveCode) }) { Text("Vagões ($total)") }
                }
            )
        }
    }

    if (dialogoNovo) LocomotiveDialog(locomotiva = null, aoSalvar = aoSalvar, aoFechar = { dialogoNovo = false })
    locomotivas.firstOrNull { it.locomotiveCode == editandoCodigo }?.let { alvo ->
        LocomotiveDialog(locomotiva = alvo, aoSalvar = aoSalvar, aoFechar = { editandoCodigo = null })
    }
    locomotivas.firstOrNull { it.locomotiveCode == excluindoCodigo }?.let { alvo ->
        val total = vagoesPorLocomotiva[alvo.locomotiveCode] ?: 0
        ConfirmDeleteDialog(
            titulo = "Excluir locomotiva",
            texto = "Excluir ${alvo.locomotiveCode} do cadastro? Ela tem $total vagão(ões) engatado(s), que saem junto da composição.",
            aoConfirmar = {
                aoExcluir(alvo.locomotiveCode)
                excluindoCodigo = null
            },
            aoCancelar = { excluindoCodigo = null }
        )
    }
}
