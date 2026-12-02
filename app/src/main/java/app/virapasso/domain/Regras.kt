package app.virapasso.domain

// ---------------------------------------------------------------------------------------------
// Regras do jogo. NADA aqui conhece Compose ou Android: tudo é função pura sobre dados imutáveis.
// ---------------------------------------------------------------------------------------------

enum class TipoPasso { ANDOU, GIROU, VIROU }

/** Um movimento. [via] é o nó em que o jogador pisou; [para] é onde terminou (difere de [via] ao virar). */
data class Passo(
    val de: String,
    val via: String,
    val para: String,
    val voltasAntes: Int,
    val voltasDepois: Int,
    val tipo: TipoPasso,
)

/** Por que o último movimento não aconteceu (a tela traduz em texto). */
sealed interface Aviso {
    data class PortaFechada(val setaApontaPara: Direcao) : Aviso
    data object SemPassagem : Aviso
    data class SaidaForaDeSequencia(val exigida: List<Int>, val feita: List<Int>) : Aviso
}

/**
 * Estado completo e imutável do jogo. [voltas] é o total de quartos de volta (horário) dados na carta;
 * a orientação é voltas mod 4. A face é consequência do nó atual.
 */
data class EstadoJogo(
    val labirinto: Labirinto,
    val no: String,
    val voltas: Int = 0,
    val historico: List<Passo> = emptyList(),
    val concluido: Boolean = false,
    val aviso: Aviso? = null,
) {
    val orientacao: Int get() = voltas.mod(4)
    val noAtual: No get() = labirinto.nos.getValue(no)
    val face: Int get() = noAtual.face

    /** Orientações pelas quais a carta passou: começa em 0 e acrescenta uma a cada giro. */
    val sequenciaDeOrientacoes: List<Int>
        get() = listOf(0) + historico.filter { it.tipo == TipoPasso.GIROU }.map { it.voltasDepois.mod(4) }
}

fun estadoInicial(labirinto: Labirinto) = EstadoJogo(labirinto, labirinto.inicio)

/** Direção (no referencial da carta) que leva de [de] até [para]; -1 se não estão alinhados. */
fun direcaoNaCarta(de: No, para: No): Int {
    val dx = para.x - de.x
    val dy = para.y - de.y
    return when {
        dx == 0 && dy < 0 -> 0
        dy == 0 && dx > 0 -> 1
        dx == 0 && dy > 0 -> 2
        dy == 0 && dx < 0 -> 3
        else -> -1
    }
}

/** Qual lado da carta está para cima: 0=N, 1=O, 2=S, 3=L (a carta girou no sentido horário). */
fun ladoDeCima(orientacao: Int): Char = "NOSL"[orientacao.mod(4)]

private fun List<Int>.terminaCom(sufixo: List<Int>) = size >= sufixo.size && takeLast(sufixo.size) == sufixo

/**
 * A regra do jogo. [direcao] é a direção NA TELA (para onde o jogador quer ir vendo a carta).
 * Como a carta está girada [EstadoJogo.orientacao] quartos de volta, a direção na carta é (direcao - orientacao).
 * Uma seta de porta p (no referencial da carta) aparece na tela em (p + orientacao); a porta abre se for CIMA (0).
 */
fun mover(estado: EstadoJogo, direcao: Direcao): EstadoJogo {
    if (estado.concluido) return estado
    val lab = estado.labirinto
    val o = estado.orientacao
    val atual = estado.noAtual
    val cartaDir = (direcao.ordinal - o).mod(4)

    val passagem = lab.passagens.firstOrNull {
        it.liga(atual.id) && direcaoNaCarta(atual, lab.nos.getValue(it.outroLado(atual.id))) == cartaDir
    } ?: return estado.copy(aviso = Aviso.SemPassagem)

    passagem.porta?.let { seta ->
        val naTela = (seta + o).mod(4)
        if (naTela != 0) return estado.copy(aviso = Aviso.PortaFechada(Direcao.entries[naTela]))
    }

    val destino = lab.nos.getValue(passagem.outroLado(atual.id))
    if (destino.tipo == TipoNo.SAIDA && destino.sequencia.isNotEmpty() &&
        !estado.sequenciaDeOrientacoes.terminaCom(destino.sequencia)
    ) {
        return estado.copy(aviso = Aviso.SaidaForaDeSequencia(destino.sequencia, estado.sequenciaDeOrientacoes))
    }

    var voltas = estado.voltas
    var noFinal = destino.id
    var tipo = TipoPasso.ANDOU
    when (destino.tipo) {
        TipoNo.GIRO -> { voltas += destino.giro; tipo = TipoPasso.GIROU }
        TipoNo.VIRAR -> { noFinal = requireNotNull(destino.par); tipo = TipoPasso.VIROU }
        else -> Unit
    }
    val passo = Passo(atual.id, destino.id, noFinal, estado.voltas, voltas, tipo)
    return estado.copy(
        no = noFinal,
        voltas = voltas,
        historico = estado.historico + passo,
        concluido = destino.tipo == TipoNo.SAIDA,
        aviso = null,
    )
}

/** Desfaz o último movimento (inclusive giros e viradas). */
fun desfazer(estado: EstadoJogo): EstadoJogo {
    val ultimo = estado.historico.lastOrNull() ?: return estado.copy(aviso = null)
    return estado.copy(
        no = ultimo.de,
        voltas = ultimo.voltasAntes,
        historico = estado.historico.dropLast(1),
        concluido = false,
        aviso = null,
    )
}

/** O nível [indice] está liberado? O primeiro sempre; os demais exigem N labirintos do nível anterior. */
fun nivelLiberado(niveis: List<Nivel>, concluidos: Set<String>, indice: Int): Boolean {
    if (indice <= 0) return true
    val anterior = niveis[indice - 1]
    val exigido = minOf(niveis[indice].exigeDoAnterior, anterior.labirintos.size)
    return anterior.labirintos.count { it.id in concluidos } >= exigido
}
