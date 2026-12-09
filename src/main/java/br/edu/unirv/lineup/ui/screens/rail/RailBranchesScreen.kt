package br.edu.unirv.lineup.ui.screens.rail

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.RailTerminalBranch
import br.edu.unirv.lineup.ui.components.CartaoKpi
import br.edu.unirv.lineup.ui.components.EstadoVazio
import br.edu.unirv.lineup.ui.theme.Paleta

/**
 * RF011: ramais subterrâneos e chaves AMV ligados ao anel da Pera. O Switch chama
 * toggleRailBranchAmv no MainViewModel, que envia PATCH /api/rail/branches/{code}/amv (RN015).
 */
@Composable
fun RailBranchesScreen(
    ramais: List<RailTerminalBranch>,
    aoAlternarAmv: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ativos = ramais.filter { it.switchActive }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ResumoTela("Controle dos desvios automatizados (Aparelhos de Mudança de Via) ligados ao anel da Pera. A chave é comutada no servidor na hora.")
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CartaoKpi("AMVs ativos", "${ativos.size}/${ramais.size}", Modifier.weight(1f))
                CartaoKpi(
                    "Capacidade ativa",
                    "${RailRules.formatarInteiro(ativos.sumOf { it.capacityCarsPerDay })} vag./dia",
                    Modifier.weight(1.3f)
                )
            }
        }
        if (ramais.isEmpty()) item { EstadoVazio("Nenhum ramal ou moega disponível.") }
        itemsIndexed(ramais.sortedBy { RailRules.posicaoNoAnel(it.loopAnglePosition) }, key = { i, r -> chaveDaLista(r.code, "ramal", i) }) { _, r ->
            CartaoRamal(r, aoAlternarAmv)
        }
    }
}

@Composable
private fun CartaoRamal(r: RailTerminalBranch, aoAlternarAmv: (String, Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        val prefs = LocalContext.current.getSharedPreferences("previsao_moegas", Context.MODE_PRIVATE)
        var digitado by remember(r.code) { mutableStateOf(prefs.getString(r.code, "").orEmpty()) }
        var previsao by remember(r.code) { mutableStateOf(prefs.getString(r.code, "").orEmpty().toIntOrNull()) }
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(r.code, style = MaterialTheme.typography.titleMedium)
                Text(r.terminalName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 2.dp))
                Text(
                    listOf(r.region, r.hopperType).filter { it.isNotBlank() }.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Carga: ${r.mainCommodity} • Capacidade: ${RailRules.formatarInteiro(r.capacityCarsPerDay)} vagões/dia",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Switch(checked = r.switchActive, onCheckedChange = { aoAlternarAmv(r.code, it) })
                Text(
                    if (r.switchActive) "AMV ativo" else "AMV desligado",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (r.switchActive) Paleta.Online else Paleta.Offline
                )
            }
        }
        Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
            OutlinedTextField(
                digitado, { digitado = it.filter(Char::isDigit).take(5) },
                label = { Text("Previsão diária (vagões)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = {
                previsao = digitado.toIntOrNull()
                prefs.edit().putString(r.code, digitado).apply()
            }) { Text("Salvar previsão") }
            previsao?.takeIf { it > r.capacityCarsPerDay }?.let {
                Surface(color = Color(0xFFFFE082), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "⚠ Sobrecarga: previsão de $it vagões excede a capacidade de ${r.capacityCarsPerDay} vagões/dia.",
                        color = Color.Black, modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
