package app.virapasso

import app.virapasso.data.LabirintoParser
import app.virapasso.domain.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Garante que TODO labirinto em assets/niveis é válido e tem solução (BFS sobre a regra real). */
class LabirintosDosAssetsTest {
    private fun resolvivel(lab: Labirinto): Boolean {
        val ini = estadoInicial(lab)
        val vistos = HashSet<Any>()
        val fila = ArrayDeque<EstadoJogo>().apply { add(ini) }
        while (fila.isNotEmpty()) {
            val e = fila.removeFirst()
            for (d in Direcao.entries) {
                val n = mover(e, d)
                if (n.aviso != null) continue
                if (n.concluido) return true
                if (vistos.add(Triple(n.no, n.orientacao, n.sequenciaDeOrientacoes.takeLast(8)))) fila.add(n)
            }
        }
        return false
    }

    @Test fun todosOsLabirintosTemSolucao() {
        val arquivos = File("src/main/assets/niveis").listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }
        assertTrue(arquivos.size >= 3)
        val niveis = arquivos.mapIndexed { i, f -> LabirintoParser.nivel(f.readText(), i + 1) }
        assertTrue(niveis.sumOf { it.labirintos.size } >= 12)
        niveis.flatMap { it.labirintos }.forEach { assertTrue("sem solução: ${it.id}", resolvivel(it)) }
    }
}
