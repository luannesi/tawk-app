package br.luan.vozes

import android.Manifest
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.media.AudioTrack
import android.os.Build
import android.os.Bundle
import android.os.Debug
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import br.luan.familia.AppFilterChip
import br.luan.familia.AppIcons
import br.luan.familia.AppTopBar
import br.luan.familia.BottomActions
import br.luan.familia.EmptyState
import br.luan.familia.Familia
import br.luan.familia.FamiliaTheme
import br.luan.familia.FilterRow
import br.luan.familia.IconAction
import br.luan.familia.InlineNotice
import br.luan.familia.PrimaryButton
import br.luan.familia.SecondaryButton
import br.luan.familia.SectionLabel
import br.luan.familia.Space
import br.luan.familia.ThinDivider
import br.luan.familia.tabular
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

data class Medida(
    val audio: Float,
    val trabalho: Float,
    val memoria: Int,
)

data class Estado(
    val gravando: Boolean = false,
    val tempo: Int = 0,
    val avanco: Float? = null,
    val pessoas: Int? = null,
    val falas: List<Fala> = emptyList(),
    val erradas: Set<Fala> = emptySet(),
    val medida: Medida? = null,
    val erro: String? = null,
) {
    /** Tempo de fala atribuído à pessoa certa, segundo quem ouviu. */
    val acerto: Int?
        get() {
            val total = falas.map { it.duracao }.sum()
            return if (total == 0f) null else (100 * (1 - erradas.map { it.duracao }.sum() / total)).roundToInt()
        }
}

class Modelo(app: Application) : AndroidViewModel(app) {
    private val audio = File(app.cacheDir, "gravacao.pcm")
    private val estado = MutableStateFlow(Estado())
    val ui: StateFlow<Estado> = estado.asStateFlow()
    private var partes = emptyList<Parte>()
    private var tocando: AudioTrack? = null

    init {
        // Sobra de uma vez em que o app foi encerrado pelo sistema.
        audio.delete()
    }

    fun gravar() {
        calar()
        partes = emptyList()
        estado.value = Estado(gravando = true, pessoas = estado.value.pessoas)
        val inicio = SystemClock.elapsedRealtime()

        fun passou() = ((SystemClock.elapsedRealtime() - inicio) / 1000).toInt()
        viewModelScope.launch {
            while (estado.value.gravando) {
                estado.update { it.copy(tempo = passou()) }
                delay(500)
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            val falha = runCatching { Som.gravar(audio) { !estado.value.gravando || passou() >= LIMITE } }.exceptionOrNull()
            estado.update { it.copy(gravando = false, erro = falha?.message) }
            if (falha == null) separar()
        }
    }

    fun parar() = estado.update { it.copy(gravando = false) }

    private fun separar() {
        estado.update { it.copy(avanco = 0f) }
        val inicio = SystemClock.elapsedRealtime()
        var pico = 0
        try {
            Vozes(getApplication<Application>().assets, LINHAS).use { v ->
                partes =
                    v.separar(audio) { a ->
                        pico = maxOf(pico, memoria())
                        estado.update { it.copy(avanco = a) }
                    }
            }
            val trabalho = (SystemClock.elapsedRealtime() - inicio) / 1000f
            estado.update { it.copy(avanco = null, medida = Medida(Som.segundos(audio), trabalho, pico)) }
            agrupar()
        } catch (e: RuntimeException) {
            estado.update { it.copy(avanco = null, erro = e.message ?: "Não consegui separar as vozes") }
        } catch (e: OutOfMemoryError) {
            estado.update { it.copy(avanco = null, erro = "Faltou memória") }
        }
    }

    private fun memoria() = Debug.MemoryInfo().also(Debug::getMemoryInfo).totalPss / 1024

    /** Mudar o número de pessoas só agrupa de novo: o trabalho pesado já foi feito. */
    fun pessoas(n: Int?) {
        estado.update { it.copy(pessoas = n) }
        if (partes.isNotEmpty()) agrupar()
    }

    private fun agrupar() = estado.update { it.copy(falas = Agrupar.juntar(partes, it.pessoas), erradas = emptySet()) }

    fun marcar(f: Fala) = estado.update { it.copy(erradas = if (f in it.erradas) it.erradas - f else it.erradas + f) }

    fun tocar(f: Fala) {
        calar()
        viewModelScope.launch(Dispatchers.IO) {
            val a = Som.ler(audio, f.inicio, minOf(f.fim, f.inicio + 15))
            if (a.isNotEmpty()) tocando = Som.tocar(a)
        }
    }

    private fun calar() {
        tocando?.release()
        tocando = null
    }

    fun relatorio(): String {
        val e = estado.value
        val m = e.medida ?: return ""
        val falas =
            e.falas.joinToString("\n") {
                "${hora(it.inicio)}-${hora(it.fim)} Pessoa ${it.pessoa}${if (it in e.erradas) " (errada)" else ""}"
            }
        return "Aparelho: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}\n${m.frase()}\n" +
            "Pessoas: ${e.falas.map { it.pessoa }.toSet().size} (informado: ${e.pessoas ?: "não"})\nAcerto: ${e.acerto}%\n\n$falas"
    }

    override fun onCleared() {
        estado.update { it.copy(gravando = false) }
        calar()
        audio.delete()
    }

    private companion object {
        /** Dois núcleos: o que os celulares intermediários têm de rápido. */
        const val LINHAS = 2
        const val LIMITE = 2 * 60 * 60
    }
}

fun hora(s: Float) = "%d:%02d".format(s.toInt() / 60, s.toInt() % 60)

fun Medida.frase(): String {
    val hora = if (audio > 0) (trabalho / audio * 60).let { if (it < 1) "menos de 1" else "${it.roundToInt()}" } else "?"
    return "Áudio de ${hora(audio)}, separado em ${hora(trabalho)}. Uma hora de reunião levaria $hora min. Memória: $memoria MB."
}

class Main : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { FamiliaTheme { Tela() } }
    }
}

@Composable
private fun Tela(modelo: Modelo = viewModel()) {
    val e by modelo.ui.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val pedir = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) modelo.gravar() }
    val ocupado = e.gravando || e.avanco != null
    val janela = (contexto as? ComponentActivity)?.window
    // Com a tela apagada, o Android corta o microfone deste protótipo.
    LaunchedEffect(ocupado) {
        val f = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        if (ocupado) janela?.addFlags(f) else janela?.clearFlags(f)
    }

    Scaffold(
        containerColor = Familia.tokens.bg,
        topBar = { AppTopBar("Quem falou") },
        bottomBar = {
            BottomActions {
                if (e.falas.isNotEmpty() && !ocupado) {
                    SecondaryButton("Copiar", {
                        contexto
                            .getSystemService(
                                ClipboardManager::class.java,
                            ).setPrimaryClip(ClipData.newPlainText("Vozes", modelo.relatorio()))
                    }, Modifier.weight(1f), AppIcons.Copy)
                }
                if (e.gravando) {
                    PrimaryButton("Parar · ${hora(e.tempo.toFloat())}", modelo::parar, Modifier.weight(1f), icon = AppIcons.Square)
                } else {
                    PrimaryButton("Gravar", {
                        val tem = contexto.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (tem) modelo.gravar() else pedir.launch(Manifest.permission.RECORD_AUDIO)
                    }, Modifier.weight(1f), icon = AppIcons.Mic, enabled = !ocupado)
                }
            }
        },
    ) { margem ->
        Column(Modifier.fillMaxSize().padding(margem)) {
            SectionLabel("Quantas pessoas falam?")
            FilterRow {
                listOf(null, 2, 3, 4, 5, 6).forEach { n ->
                    AppFilterChip(e.pessoas == n, n?.toString() ?: "Não sei", { modelo.pessoas(n) })
                }
            }
            val aviso = Modifier.padding(horizontal = Space.screen, vertical = Space.s)
            e.erro?.let { InlineNotice(it, aviso) }
            e.avanco?.let { InlineNotice("Separando as vozes: ${(it * 100).roundToInt()}%", aviso) }
            e.medida?.let { InlineNotice(it.frase() + "\nTempo de fala certo: ${e.acerto ?: 0}%.", aviso) }
            when {
                e.falas.isNotEmpty() -> Falas(e, modelo)
                e.medida != null -> EmptyState("Nenhuma fala", "Não achei vozes na gravação. Tente mais perto de quem fala.")
                !ocupado ->
                    EmptyState(
                        "Grave uma conversa",
                        "De 5 a 10 minutos, com o celular na mesa. Depois toque em cada fala para ouvir e marque com X as que foram " +
                            "para a pessoa errada. O áudio não sai do celular e é apagado ao fechar.",
                    )
            }
        }
    }
}

@Composable
private fun Falas(e: Estado, modelo: Modelo) =
    LazyColumn(Modifier.fillMaxSize()) {
        itemsIndexed(e.falas) { _, f ->
            val errada = f in e.erradas
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(
                        onClickLabel = "Ouvir",
                    ) { modelo.tocar(f) }
                    .padding(horizontal = Space.screen, vertical = Space.xs),
                horizontalArrangement = Arrangement.spacedBy(Space.l),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Pessoa ${f.pessoa}",
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (errada) Familia.tokens.danger else Familia.tokens.text,
                    textDecoration = if (errada) TextDecoration.LineThrough else null,
                )
                Text(
                    "${hora(f.inicio)} a ${hora(f.fim)}",
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = Familia.tokens.text2,
                )
                IconAction(
                    if (errada) AppIcons.Undo2 else AppIcons.X,
                    if (errada) "Desmarcar" else "Marcar como errada",
                    { modelo.marcar(f) },
                )
            }
            ThinDivider(Modifier.padding(horizontal = Space.screen))
        }
    }
