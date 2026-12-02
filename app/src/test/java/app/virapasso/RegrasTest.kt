package app.virapasso

import app.virapasso.domain.*
import org.junit.Assert.*
import org.junit.Test

/** Testes da regra pura: rodam na JVM, sem emulador. */
class RegrasTest {
    private fun lab(nos: List<No>, passagens: List<Passagem>) =
        Labirinto("t", "teste", "", nos.first().id, nos.associateBy { it.id }, passagens)

    @Test fun movimentoValido() {
        val l = lab(listOf(No("a", 0, 0, 0), No("b", 0, 2, 0), No("s", 0, 2, 2, TipoNo.SAIDA)),
            listOf(Passagem("a", "b"), Passagem("b", "s")))
        var e = mover(estadoInicial(l), Direcao.DIREITA)
        assertEquals("b", e.no); assertNull(e.aviso); assertEquals(1, e.historico.size)
        e = mover(e, Direcao.BAIXO)
        assertTrue(e.concluido)
    }

    @Test fun portaBloqueadaPelaOrientacao() {
        // seta da porta aponta para a esquerda (3): fechada com a carta na orientação inicial
        val l = lab(listOf(No("a", 0, 0, 0), No("b", 0, 2, 0)), listOf(Passagem("a", "b", porta = 3)))
        val e = mover(estadoInicial(l), Direcao.DIREITA)
        assertEquals("a", e.no)
        assertEquals(Aviso.PortaFechada(Direcao.ESQUERDA), e.aviso)
        assertTrue(e.historico.isEmpty())
    }

    @Test fun giroDestravaPortaQueEstavaFechada() {
        val l = lab(
            listOf(No("a", 0, 0, 0), No("g", 0, 2, 0, TipoNo.GIRO), No("s", 0, 2, 2, TipoNo.SAIDA)),
            listOf(Passagem("a", "g"), Passagem("g", "s", porta = 3)),
        )
        // sem girar (carta na orientação 0), a porta g-s está fechada:
        val semGiro = mover(estadoInicial(l).copy(no = "g"), Direcao.BAIXO)
        assertTrue(semGiro.aviso is Aviso.PortaFechada)
        // chegando em g a carta gira 1/4; o "baixo" da carta vira "esquerda" na tela e a seta fica para cima:
        val girou = mover(estadoInicial(l), Direcao.DIREITA)
        assertEquals(1, girou.orientacao)
        val passou = mover(girou, Direcao.ESQUERDA)
        assertNull(passou.aviso)
        assertTrue(passou.concluido)
    }

    @Test fun desfazerRestauraPosicaoEOrientacao() {
        val l = lab(listOf(No("a", 0, 0, 0), No("g", 0, 2, 0, TipoNo.GIRO)), listOf(Passagem("a", "g")))
        val e = desfazer(mover(estadoInicial(l), Direcao.DIREITA))
        assertEquals("a", e.no); assertEquals(0, e.voltas); assertTrue(e.historico.isEmpty())
    }

    @Test fun virarLevaParaOutraFace() {
        val l = lab(
            listOf(No("a", 0, 0, 0), No("v", 0, 2, 0, TipoNo.VIRAR, par = "w"), No("w", 1, 2, 0, TipoNo.VIRAR, par = "v")),
            listOf(Passagem("a", "v")),
        )
        val e = mover(estadoInicial(l), Direcao.DIREITA)
        assertEquals("w", e.no); assertEquals(1, e.face)
    }

    @Test fun saidaExigeSequencia() {
        val l = lab(
            listOf(No("a", 0, 0, 0), No("g", 0, 2, 0, TipoNo.GIRO), No("s", 0, 2, 2, TipoNo.SAIDA, sequencia = listOf(2))),
            listOf(Passagem("a", "g"), Passagem("g", "s")),
        )
        val noG = mover(estadoInicial(l), Direcao.DIREITA) // orientação 1, sequência [0,1]
        val tentativa = mover(noG, Direcao.ESQUERDA)
        assertTrue(tentativa.aviso is Aviso.SaidaForaDeSequencia)
        assertFalse(tentativa.concluido)
    }
}
