package app.virapasso.data

import app.virapasso.domain.GRADE
import app.virapasso.domain.Labirinto
import app.virapasso.domain.Nivel
import app.virapasso.domain.No
import app.virapasso.domain.Passagem
import app.virapasso.domain.TipoNo
import org.json.JSONArray
import org.json.JSONObject

/** Lê o formato JSON documentado no README e valida o labirinto (erros dizem exatamente o que está errado). */
object LabirintoParser {

    fun nivel(json: String, id: Int): Nivel {
        val o = JSONObject(json)
        val labs = o.getJSONArray("labirintos").objetos().map(::labirinto)
        require(labs.map { it.id }.toSet().size == labs.size) { "ids de labirinto repetidos" }
        return Nivel(id, o.getString("nome"), o.optInt("exigeDoAnterior", 0), labs)
    }

    fun labirinto(o: JSONObject): Labirinto {
        val id = o.getString("id")
        val nos = o.getJSONArray("nos").objetos().map { n ->
            No(
                id = n.getString("id"),
                face = n.optInt("face", 0),
                x = n.getInt("x"),
                y = n.getInt("y"),
                tipo = when (val t = n.optString("tipo", "comum")) {
                    "comum" -> TipoNo.COMUM
                    "giro" -> TipoNo.GIRO
                    "virar" -> TipoNo.VIRAR
                    "saida" -> TipoNo.SAIDA
                    else -> throw IllegalArgumentException("[$id] tipo de nó desconhecido: $t")
                },
                giro = n.optInt("giro", 1),
                par = if (n.has("par")) n.getString("par") else null,
                sequencia = n.optJSONArray("sequencia")?.inteiros() ?: emptyList(),
            )
        }
        val passagens = o.getJSONArray("passagens").objetos().map {
            Passagem(it.getString("de"), it.getString("para"), if (it.has("porta")) it.getInt("porta") else null)
        }
        val mapa = nos.associateBy { it.id }
        require(mapa.size == nos.size) { "[$id] ids de nós repetidos" }
        val inicio = o.getString("inicio")
        require(inicio in mapa) { "[$id] início '$inicio' não existe" }
        require(nos.any { it.tipo == TipoNo.SAIDA }) { "[$id] não tem saída" }
        nos.forEach { n ->
            require(n.x in 0 until GRADE && n.y in 0 until GRADE) { "[$id] nó ${n.id} fora da grade ${GRADE}x$GRADE" }
            require(n.face in 0..1) { "[$id] nó ${n.id}: face deve ser 0 ou 1" }
            if (n.tipo == TipoNo.VIRAR) {
                val par = n.par?.let { mapa[it] }
                require(par != null && par.face != n.face) { "[$id] nó ${n.id}: 'par' deve existir e estar na outra face" }
            }
        }
        passagens.forEach { p ->
            val a = mapa[p.de]; val b = mapa[p.para]
            require(a != null && b != null) { "[$id] passagem ${p.de}-${p.para} usa nó inexistente" }
            require(a.face == b.face) { "[$id] passagem ${p.de}-${p.para} liga faces diferentes" }
            require((a.x == b.x) != (a.y == b.y)) { "[$id] passagem ${p.de}-${p.para} deve ser reta (mesma linha ou coluna)" }
            require(p.porta == null || p.porta in 0..3) { "[$id] 'porta' deve ser 0 a 3" }
        }
        return Labirinto(id, o.getString("nome"), o.optString("ensina", ""), inicio, mapa, passagens)
    }

    private fun JSONArray.objetos() = (0 until length()).map { getJSONObject(it) }
    private fun JSONArray.inteiros() = (0 until length()).map { getInt(it) }
}
