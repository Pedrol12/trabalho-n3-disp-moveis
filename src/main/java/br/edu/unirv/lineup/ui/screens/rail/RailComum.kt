package br.edu.unirv.lineup.ui.screens.rail

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.data.model.StatusChegada
import br.edu.unirv.lineup.ui.theme.Paleta

/** Cor da etiqueta de situação das composições (RF010) e das janelas de chegada (RF016). */
fun corDoStatus(status: StatusChegada): Color = when (status) {
    StatusChegada.CONCLUIDA -> Paleta.Online
    StatusChegada.OCUPANDO -> Color(0xFFE74C3C)
    StatusChegada.APROXIMACAO -> Paleta.Offline
    StatusChegada.PROGRAMADA -> Paleta.Aco
}

/**
 * Chave estável de item de LazyColumn a partir do id do backend. Se o id vier vazio, usa a posição na lista
 * (duas chaves iguais derrubariam a lista).
 */
fun chaveDaLista(id: String, prefixo: String, indice: Int): String = id.ifBlank { "$prefixo-sem-id-$indice" }

/** Linha de resumo no topo das listas (quantidades e totais). */
@Composable
fun ResumoTela(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

/** Título de seção dentro das listas da Ferrovia. */
@Composable
fun TituloSecao(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(top = 6.dp)
    )
}
