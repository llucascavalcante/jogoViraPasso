package app.virapasso.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.virapasso.domain.Nivel
import app.virapasso.domain.nivelLiberado

@Composable
fun MenuScreen(
    niveis: List<Nivel>,
    concluidos: Set<String>,
    onJogar: (String) -> Unit,
    onZerar: () -> Unit,
) {
    var confirmar by rememberSaveable { mutableStateOf(false) }
    LazyColumn(
        Modifier.fillMaxSize().systemBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Virapasso", style = MaterialTheme.typography.headlineLarge)
                Text("Labirintos que ensinam a pensar. Siga o caminho, gire a carta, vire a face.")
            }
        }
        itemsIndexed(niveis) { i, nivel ->
            val liberado = nivelLiberado(niveis, concluidos, i)
            val feitos = nivel.labirintos.count { it.id in concluidos }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Nível ${nivel.id} — ${nivel.nome}  ($feitos/${nivel.labirintos.size})", style = MaterialTheme.typography.titleMedium)
                    if (!liberado) {
                        val ant = niveis[i - 1]
                        val feitosAnt = ant.labirintos.count { it.id in concluidos }
                        Text("🔒 Conclua ${nivel.exigeDoAnterior} labirintos do nível ${ant.id} (${ant.nome}) para liberar. Você concluiu $feitosAnt.")
                    }
                    nivel.labirintos.forEachIndexed { k, lab ->
                        val feito = lab.id in concluidos
                        Button(onClick = { onJogar(lab.id) }, enabled = liberado, modifier = Modifier.fillMaxWidth()) {
                            Text("${if (feito) "✓ " else ""}${k + 1}. ${lab.nome} · ${lab.ensina}")
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { confirmar = true }) { Text("Zerar progresso") }
                Text("Inspirado no jogo de cartas One Card Maze — onecardmaze.com", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Zerar progresso?") },
            text = { Text("Todos os labirintos voltam a ficar sem conclusão e os níveis são bloqueados de novo.") },
            confirmButton = { TextButton(onClick = { onZerar(); confirmar = false }) { Text("Zerar") } },
            dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Cancelar") } },
        )
    }
}
