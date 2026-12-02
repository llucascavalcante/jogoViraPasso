package app.virapasso.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import app.virapasso.domain.EstadoJogo
import app.virapasso.domain.GRADE
import app.virapasso.domain.TipoNo
import app.virapasso.domain.ladoDeCima

private val Verde = Color(0xFF2E7D32)
private val Vermelho = Color(0xFFC62828)

/**
 * Desenha o grafo da face atual. A rotação é só CONSEQUÊNCIA do estado (voltas):
 * as portas são avaliadas a partir de estado.orientacao, não da animação.
 */
@Composable
fun Tabuleiro(estado: EstadoJogo, modifier: Modifier = Modifier) {
    val rotacao by animateFloatAsState(estado.voltas * 90f, tween(450), label = "rotacao")
    val medidor = rememberTextMeasurer()
    val lab = estado.labirinto
    val face = estado.face
    val o = estado.orientacao
    val descricao = "Carta, face ${if (face == 0) "A" else "B"}, lado ${ladoDeCima(o)} para cima"

    Canvas(
        modifier
            .aspectRatio(1f)
            .graphicsLayer { rotationZ = rotacao }
            .semantics { contentDescription = descricao },
    ) {
        val cell = size.width / GRADE
        fun centro(x: Int, y: Int) = Offset((x + 0.5f) * cell, (y + 0.5f) * cell)

        drawRoundRect(
            if (face == 0) Color(0xFFFFF3E0) else Color(0xFFE3F2FD),
            cornerRadius = CornerRadius(cell * 0.3f),
        )
        // caminhos
        lab.passagens.forEach { p ->
            val a = lab.nos.getValue(p.de); val b = lab.nos.getValue(p.para)
            if (a.face != face) return@forEach
            drawLine(Color(0xFF9E9E9E), centro(a.x, a.y), centro(b.x, b.y), cell * 0.16f, StrokeCap.Round)
        }
        // rastro: cor = lado de cima da carta naquele momento
        estado.historico.forEach { h ->
            val a = lab.nos.getValue(h.de); val v = lab.nos.getValue(h.via)
            if (a.face == face && v.face == face) {
                drawLine(CoresRastro[h.voltasAntes.mod(4)], centro(a.x, a.y), centro(v.x, v.y), cell * 0.07f, StrokeCap.Round)
            }
        }
        // portas: seta (referencial da carta); aberta = branca com borda verde, fechada = vermelha cheia
        lab.passagens.forEach { p ->
            val seta = p.porta ?: return@forEach
            val a = lab.nos.getValue(p.de); val b = lab.nos.getValue(p.para)
            if (a.face != face) return@forEach
            val m = (centro(a.x, a.y) + centro(b.x, b.y)) / 2f
            val aberta = (seta + o).mod(4) == 0
            drawCircle(if (aberta) Color.White else Vermelho, cell * 0.21f, m)
            drawCircle(if (aberta) Verde else Color(0xFF7F0000), cell * 0.21f, m, style = Stroke(cell * 0.05f))
            rotate(seta * 90f, m) {
                val tri = Path().apply {
                    moveTo(m.x, m.y - cell * 0.14f)
                    lineTo(m.x + cell * 0.1f, m.y + cell * 0.1f)
                    lineTo(m.x - cell * 0.1f, m.y + cell * 0.1f)
                    close()
                }
                drawPath(tri, if (aberta) Verde else Color.White)
            }
        }
        // nós
        lab.nos.values.filter { it.face == face }.forEach { n ->
            val c = centro(n.x, n.y)
            val (cor, simbolo) = when (n.tipo) {
                TipoNo.COMUM -> Color(0xFFBDBDBD) to ""
                TipoNo.GIRO -> Color(0xFFFFD54F) to "↻" + if (n.giro > 1) "${n.giro}" else ""
                TipoNo.VIRAR -> Color(0xFFCE93D8) to "⇄"
                TipoNo.SAIDA -> Color(0xFF81C784) to "★"
            }
            drawCircle(cor, cell * 0.22f, c)
            if (n.id == lab.inicio) drawCircle(Color.Black, cell * 0.22f, c, style = Stroke(cell * 0.03f))
            if (simbolo.isNotEmpty()) {
                val r = medidor.measure(simbolo, TextStyle(fontSize = (cell * 0.26f).toSp(), color = Color.Black))
                drawText(r, topLeft = c - Offset(r.size.width / 2f, r.size.height / 2f))
            }
        }
        // jogador
        val atual = estado.noAtual
        drawCircle(Color(0xFF0D47A1), cell * 0.29f, centro(atual.x, atual.y), style = Stroke(cell * 0.07f))
    }
}
