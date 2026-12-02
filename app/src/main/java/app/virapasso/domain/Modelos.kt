package app.virapasso.domain

/** Tamanho da grade (GRADE x GRADE). Coordenadas dos nós vão de 0 a GRADE-1. */
const val GRADE = 5

/** Direções em sentido horário a partir de cima. A ordem do enum é usada como aritmética módulo 4. */
enum class Direcao { CIMA, DIREITA, BAIXO, ESQUERDA }

enum class TipoNo { COMUM, GIRO, VIRAR, SAIDA }

/**
 * Um nó do grafo. [face] é 0 (A) ou 1 (B).
 * - GIRO: ao chegar, a carta gira [giro] quartos de volta no sentido horário.
 * - VIRAR: ao chegar, o jogador passa para o nó [par], que fica na outra face.
 * - SAIDA: termina o labirinto; se [sequencia] não for vazia, só vale se as orientações
 *   por onde a carta passou (após cada giro) terminarem com essa sequência.
 */
data class No(
    val id: String,
    val face: Int,
    val x: Int,
    val y: Int,
    val tipo: TipoNo = TipoNo.COMUM,
    val giro: Int = 1,
    val par: String? = null,
    val sequencia: List<Int> = emptyList(),
)

/**
 * Aresta do grafo (sem direção). [porta] é a direção da seta no referencial da CARTA
 * (0=cima, 1=direita, 2=baixo, 3=esquerda); null significa passagem livre.
 */
data class Passagem(val de: String, val para: String, val porta: Int? = null) {
    fun liga(id: String) = id == de || id == para
    fun outroLado(id: String) = if (id == de) para else de
}

data class Labirinto(
    val id: String,
    val nome: String,
    val ensina: String,
    val inicio: String,
    val nos: Map<String, No>,
    val passagens: List<Passagem>,
)

data class Nivel(
    val id: Int,
    val nome: String,
    val exigeDoAnterior: Int,
    val labirintos: List<Labirinto>,
)
