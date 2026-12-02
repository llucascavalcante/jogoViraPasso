package app.virapasso.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.virapasso.domain.Direcao
import app.virapasso.domain.TipoPasso
import app.virapasso.domain.ladoDeCima

@Composable
fun JogoScreen(vm: JogoViewModel, proximo: (() -> Unit)?, onMenu: () -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    Column(
        Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onMenu) { Text("‹ Menu") }
            Spacer(Modifier.weight(1f))
            Text(estado.labirinto.nome, style = MaterialTheme.typography.titleMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta("Face ${if (estado.face == 0) "A" else "B"}")
            Etiqueta("Lado de cima da carta: ${ladoDeCima(estado.orientacao)}")
        }
        Tabuleiro(estado, Modifier.widthIn(max = 380.dp).fillMaxWidth())

        estado.aviso?.let {
            Card(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
                Text(textoDoAviso(it), Modifier.padding(12.dp))
            }
        }

        if (estado.concluido) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("★ Saída encontrada em ${estado.historico.size} movimentos!", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        proximo?.let { Button(onClick = it) { Text("Próximo") } }
                        OutlinedButton(onClick = vm::aoReiniciar) { Text("Jogar de novo") }
                        OutlinedButton(onClick = onMenu) { Text("Menu") }
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BotaoDir("▲", "Mover para cima") { vm.aoMover(Direcao.CIMA) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotaoDir("◀", "Mover para a esquerda") { vm.aoMover(Direcao.ESQUERDA) }
                BotaoDir("▼", "Mover para baixo") { vm.aoMover(Direcao.BAIXO) }
                BotaoDir("▶", "Mover para a direita") { vm.aoMover(Direcao.DIREITA) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = vm::aoDesfazer, enabled = estado.historico.isNotEmpty()) { Text("Desfazer") }
            OutlinedButton(onClick = vm::aoReiniciar) { Text("Recomeçar") }
        }

        Text("Rastro — a cor indica o lado da carta que estava para cima", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            "NOSL".forEachIndexed { i, c -> Etiqueta("$c", CoresRastro[i]) }
        }
        if (estado.historico.isEmpty()) {
            Text("Ainda sem movimentos.", style = MaterialTheme.typography.bodySmall)
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(estado.historico) { i, p ->
                    val simbolo = when (p.tipo) { TipoPasso.ANDOU -> "•"; TipoPasso.GIROU -> "↻"; TipoPasso.VIROU -> "⇄" }
                    Etiqueta("${i + 1} $simbolo cima ${ladoDeCima(p.voltasAntes)}", CoresRastro[p.voltasAntes.mod(4)])
                }
            }
        }
    }
}

@Composable
private fun BotaoDir(texto: String, descricao: String, onClick: () -> Unit) {
    Button(onClick, Modifier.size(72.dp).semantics { contentDescription = descricao }) {
        Text(texto, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun Etiqueta(texto: String, borda: androidx.compose.ui.graphics.Color? = null) {
    Surface(
        shape = RoundedCornerShape(50),
        tonalElevation = 2.dp,
        border = borda?.let { BorderStroke(2.dp, it) },
    ) { Text(texto, Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium) }
}
