package app.virapasso.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "progresso")

/** Progresso local (DataStore): ids dos labirintos concluídos. Sem conta, sem rede. */
class ProgressoRepository(context: Context) {
    private val store = context.applicationContext.dataStore
    private val chave = stringSetPreferencesKey("concluidos")

    val concluidos: Flow<Set<String>> = store.data.map { it[chave] ?: emptySet() }

    suspend fun marcarConcluido(id: String) {
        store.edit { it[chave] = (it[chave] ?: emptySet()) + id }
    }

    suspend fun zerar() {
        store.edit { it.remove(chave) }
    }
}
