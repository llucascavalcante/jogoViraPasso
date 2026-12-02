package app.virapasso.ui

import androidx.compose.ui.graphics.Color
import app.virapasso.domain.Aviso
import app.virapasso.domain.Direcao
import app.virapasso.domain.ladoDeCima

/** Cor do rastro = qual lado da carta estava para cima naquele trecho (N, O, S, L). */
val CoresRastro = listOf(Color(0xFF1E88E5), Color(0xFFF4511E), Color(0xFF43A047), Color(0xFF8E24AA))

private fun nome(d: Direcao) = when (d) {
    Direcao.CIMA -> "para cima"
    Direcao.DIREITA -> "para a direita"
    Direcao.BAIXO -> "para baixo"
    Direcao.ESQUERDA -> "para a esquerda"
}

private fun lados(l: List<Int>) = l.joinToString(" → ") { ladoDeCima(it).toString() }

fun textoDoAviso(a: Aviso): String = when (a) {
    is Aviso.PortaFechada ->
        "Esta porta abre quando a seta aponta para cima. Agora ela aponta ${nome(a.setaApontaPara)}."
    Aviso.SemPassagem -> "Não há caminho nessa direção. Siga as linhas da carta."
    is Aviso.SaidaForaDeSequencia ->
        "A saída só vale se a carta passou, em ordem, pelos lados de cima: ${lados(a.exigida)}. " +
            "Até agora: ${lados(a.feita)}."
}
