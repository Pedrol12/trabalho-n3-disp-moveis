package br.edu.unirv.lineup.ui.screens.rail

import androidx.compose.material3.TextButton
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.RailAxisYard
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.ui.components.CartaoKpi
import br.edu.unirv.lineup.ui.components.EstadoVazio
import br.edu.unirv.lineup.ui.components.Etiqueta
import br.edu.unirv.lineup.ui.theme.Paleta

/** RF012: eixos tronco de descida da Serra (MRS e Rumo) e pátios de triagem da FIPS (somente consulta). */
@Composable
fun RailAxesScreen(
    eixos: List<RailAxisYard>,
    aoAlterarStatus: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val (troncos, patios) = eixos.partition { RailRules.ehEixoTronco(it) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ResumoTela("Corredores de descida da Serra do Mar (MRS Cremalheira e Rumo Mairinque) e pátios de triagem e manobra da FIPS.")
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CartaoKpi("Eixos", troncos.size.toString(), Modifier.weight(1f))
                CartaoKpi("Pátios", patios.size.toString(), Modifier.weight(1f))
                CartaoKpi("AMVs", eixos.sumOf { it.switchAmvCount }.toString(), Modifier.weight(1f))
            }
        }
        item { CartaoKpi("Composição máxima", "2,4 km (140 vagões)", Modifier.fillMaxWidth()) }
        val interditados = eixos.filter { it.operationalStatus.startsWith("Interditado") }
        if (interditados.isNotEmpty()) {
            item {
                Text(
                    "⚠ CONTINGÊNCIA: " + interditados.joinToString { it.code } + " interditado(s).",
                    color = Paleta.Erro, style = MaterialTheme.typography.titleMedium
                )
            }
        }
        if (eixos.isEmpty()) item { EstadoVazio("Nenhum eixo ou pátio disponível.") }
        if (troncos.isNotEmpty()) {
            item { TituloSecao("Eixos de descida da Serra") }
            itemsIndexed(troncos, key = { i, e -> chaveDaLista(e.code, "eixo", i) }) { _, e -> CartaoEixo(e, aoAlterarStatus) }
        }
        if (patios.isNotEmpty()) {
            item { TituloSecao("Pátios de triagem e manobra") }
            itemsIndexed(patios, key = { i, e -> chaveDaLista(e.code, "patio", i) }) { _, e -> CartaoEixo(e, aoAlterarStatus) }
        }
    }
}

@Composable
private fun CartaoEixo(e: RailAxisYard, aoAlterarStatus: (String, String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(e.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "${e.code} • Concessionária: ${e.concessionaire}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 2.dp)
            )
            if (e.categoryType.isNotBlank()) {
                Text(
                    e.categoryType,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "Capacidade operacional: ${e.maxTrainLengthKm} (${e.switchAmvCount} AMVs)",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Etiqueta(
                e.operationalStatus.ifBlank { "Sem status" },
                if (RailRules.statusOperacional(e.operationalStatus)) Paleta.Online else Paleta.Offline,
                Modifier.padding(top = 8.dp)
            )
            val interditado = e.operationalStatus.startsWith("Interditado")
            TextButton(onClick = { aoAlterarStatus(e.code, if (interditado) "Operacional" else "Interditado") }) {
                Text(if (interditado) "Liberar" else "Interditar")
            }
        }
    }
}
