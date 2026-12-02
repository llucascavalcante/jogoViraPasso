package app.virapasso

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.virapasso.data.Catalogo
import app.virapasso.data.ProgressoRepository
import app.virapasso.domain.Nivel
import app.virapasso.domain.nivelLiberado
import app.virapasso.ui.JogoScreen
import app.virapasso.ui.JogoViewModel
import app.virapasso.ui.MenuScreen
import app.virapasso.ui.MenuViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = ProgressoRepository(this)
        val niveis = Catalogo.carregar(assets)
        setContent {
            MaterialTheme { Surface(Modifier.fillMaxSize()) { App(niveis, repo) } }
        }
    }
}

@Composable
private fun App(niveis: List<Nivel>, repo: ProgressoRepository) {
    val menuVm: MenuViewModel = viewModel(factory = viewModelFactory { initializer { MenuViewModel(niveis, repo) } })
    val ui by menuVm.ui.collectAsStateWithLifecycle()
    var atual by rememberSaveable { mutableStateOf<String?>(null) }
    var sessao by rememberSaveable { mutableIntStateOf(0) } // cada vez que se entra num labirinto, estado novo

    val id = atual
    if (id == null) {
        MenuScreen(niveis, ui.concluidos, onJogar = { atual = it; sessao++ }, onZerar = menuVm::zerarProgresso)
    } else {
        val todos = niveis.flatMap { it.labirintos }
        val lab = todos.first { it.id == id }
        val vm: JogoViewModel = viewModel(
            key = "${lab.id}#$sessao",
            factory = viewModelFactory { initializer { JogoViewModel(lab, repo) } },
        )
        val prox = todos.getOrNull(todos.indexOf(lab) + 1)?.takeIf { p ->
            val idx = niveis.indexOfFirst { n -> n.labirintos.any { it.id == p.id } }
            nivelLiberado(niveis, ui.concluidos + lab.id, idx)
        }
        BackHandler { atual = null }
        val irParaProximo: (() -> Unit)? = prox?.let { p ->
            { atual = p.id; sessao += 1 }
        }
        JogoScreen(vm, proximo = irParaProximo, onMenu = { atual = null })
    }
}
