
package app.virapasso.data

import android.content.res.AssetManager
import app.virapasso.domain.Nivel

object Catalogo {
    fun carregar(assets: AssetManager): List<Nivel> {
        return assets.list("niveis")
            .orEmpty()
            .filter { it.endsWith(".json") }
            .sorted()
            .mapIndexed { i, arquivo ->
                val texto = assets.open("niveis/$arquivo")
                    .bufferedReader()
                    .use { it.readText() }

                LabirintoParser.nivel(texto, i + 1)
            }
    }
}
