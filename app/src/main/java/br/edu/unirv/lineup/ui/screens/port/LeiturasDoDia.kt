package br.edu.unirv.lineup.ui.screens.port

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.TideMeasurement
import br.edu.unirv.lineup.ui.theme.Paleta

/** RF008: leituras de um dia (horário, altura e estado) em grade de 3 colunas + mini-gráfico em Canvas. */
@Composable
fun LeiturasDoDia(leituras: List<TideMeasurement>) {
    if (leituras.isEmpty()) return
    Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 12.dp)) {
        GraficoDaMare(leituras)
        leituras.chunked(3).forEach { linha ->
            Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                linha.forEach { l ->
                    Text(
                        "${l.timeStr}  %.2f m  ${if (l.highTide) "ALTA" else "BAIXA"}".format(l.heightMeters),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (l.highTide) MaterialTheme.colorScheme.onSurface else Paleta.Erro,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun GraficoDaMare(leituras: List<TideMeasurement>) {
    val corLinha = Paleta.Marinho
    Canvas(Modifier.fillMaxWidth().height(70.dp).padding(bottom = 8.dp)) {
        val min = leituras.minOf { it.heightMeters }
        val max = leituras.maxOf { it.heightMeters }
        val faixa = (max - min).coerceAtLeast(0.01)
        val passo = if (leituras.size > 1) size.width / (leituras.size - 1) else 0f
        val caminho = Path()
        leituras.forEachIndexed { i, l ->
            val x = i * passo
            val y = (size.height * (1 - (l.heightMeters - min) / faixa)).toFloat()
            if (i == 0) caminho.moveTo(x, y) else caminho.lineTo(x, y)
        }
        drawLine(Color.LightGray, Offset(0f, size.height), Offset(size.width, size.height))
        drawPath(caminho, corLinha, style = Stroke(width = 3f))
    }
}
