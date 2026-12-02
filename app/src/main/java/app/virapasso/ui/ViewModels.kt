package app.virapasso.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.virapasso.data.ProgressoRepository
import app.virapasso.domain.Direcao
import app.virapasso.domain.EstadoJogo
import app.virapasso.domain.Labirinto
import app.virapasso.domain.Nivel
import app.virapasso.domain.desfazer
import app.virapasso.domain.estadoInicial
import app.virapasso.domain.mover
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado do jogo num único objeto imutável. A regra vive em domain/Regras.kt; aqui só se orquestra. */
class JogoViewModel(
    private val labirinto: Labirinto,
    private val repo: ProgressoRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(estadoInicial(labirinto))
    val estado: StateFlow<EstadoJogo> = _estado.asStateFlow()

    fun aoMover(direcao: Direcao) {
        val antes = _estado.value
        val depois = mover(antes, direcao)
        _estado.value = depois
        if (depois.concluido && !antes.concluido) {
            viewModelScope.launch { repo.marcarConcluido(labirinto.id) }
        }
    }

    fun aoDesfazer() = _estado.update { desfazer(it) }

    fun aoReiniciar() { _estado.value = estadoInicial(labirinto) }
}

data class MenuUi(val niveis: List<Nivel>, val concluidos: Set<String>)

class MenuViewModel(
    niveis: List<Nivel>,
    private val repo: ProgressoRepository,
) : ViewModel() {
    val ui: StateFlow<MenuUi> = repo.concluidos
        .map { MenuUi(niveis, it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuUi(niveis, emptySet()))

    fun zerarProgresso() { viewModelScope.launch { repo.zerar() } }
}
