package br.edu.unirv.lineup.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.edu.unirv.lineup.ui.theme.Paleta

/**
 * RF001: menu lateral global com indicador de API (Online/Offline + URL atual) no topo,
 * navegação entre as telas dos módulos de Portos e Ferrovia e atalhos fixos no rodapé
 * (Modal Vagões, RF014, e Configurações).
 */
@Composable
fun AppDrawer(
    telaAtual: Screen,
    online: Boolean,
    url: String,
    aoNavegar: (Screen) -> Unit,
    aoAbrirModalVagoes: () -> Unit
) {
    ModalDrawerSheet {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxWidth().background(Paleta.Marinho).padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Text("Lineup Santos", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                    "Gêmeo digital do Porto de Santos",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
                Spacer(Modifier.height(14.dp))
                PilulaDeStatus(online)
                Text(
                    url,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
    
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
                listOf(GrupoMenu.PORTOS, GrupoMenu.FERROVIA, GrupoMenu.RODOVIA).forEach { grupo ->
                    Text(
                        grupo.titulo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
                    )
                    Screen.doGrupo(grupo).forEach { destino ->
                        NavigationDrawerItem(
                            label = { Text(destino.titulo) },
                            selected = destino == telaAtual,
                            onClick = { aoNavegar(destino) },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            }
    
            HorizontalDivider()
            Column(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = aoAbrirModalVagoes, modifier = Modifier.fillMaxWidth()) {
                    Text("Modal Vagões", maxLines = 1)
                }
                OutlinedButton(onClick = { aoNavegar(Screen.Settings) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Configurações", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun PilulaDeStatus(online: Boolean) {
    val cor = if (online) Paleta.Online else Paleta.Offline
    Surface(shape = RoundedCornerShape(50), color = cor) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(8.dp)) {}
            Spacer(Modifier.width(8.dp))
            Text(
                if (online) "API Online" else "Modo Local / Offline",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
        }
    }
}
