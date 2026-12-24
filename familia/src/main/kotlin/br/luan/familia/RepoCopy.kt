package br.luan.familia

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * Um arquivo da cópia. [stamp] muda quando o conteúdo muda; [write] só é chamado se for preciso enviar. O [path] pode mudar
 * com o título: o [id] é que diz que é o mesmo item. Com [waiting], ele ainda está mudando e fica para depois.
 */
class CopyItem(
    val id: String,
    val path: String,
    val stamp: String,
    val waiting: Boolean = false,
    val write: (File) -> Unit,
)

data class CopyState(
    val repo: String = "",
    val on: Boolean = false,
    val wifiOnly: Boolean = true,
    val running: Boolean = false,
    val lastOk: Long = 0,
    val error: String = "",
) {
    val connected get() = repo.isNotEmpty()
}

/**
 * Cópia dos dados de um app em um repositório privado do GitHub (docs/adr/familia/0015). Vai só do celular para o
 * repositório: envia o que mudou e tira o que foi excluído. Desligada até a pessoa configurar.
 */
class RepoCopy(
    context: Context,
    private val job: Class<out RepoCopyJob>,
    private val connect: (repo: String, token: String) -> GitHubRepo = { r, t -> GitHubRepo(r, t) },
) {
    private val context = context.applicationContext
    private val saved = this.context.getSharedPreferences("copia_github", Context.MODE_PRIVATE)
    private val busy = AtomicBoolean()

    /** Algo mudou durante uma cópia: é preciso outra em seguida. */
    @Volatile private var again = false
    private val current = MutableStateFlow(load())
    val state: StateFlow<CopyState> = current.asStateFlow()

    private fun load() =
        CopyState(
            repo = saved.getString("repo", null).orEmpty(),
            on = saved.getBoolean("on", false),
            wifiOnly = saved.getBoolean("wifi", true),
            running = busy.get(),
            lastOk = saved.getLong("ok", 0),
            error = saved.getString("error", null).orEmpty(),
        )

    private fun refresh() {
        current.value = load()
    }

    private fun github() = connect(state.value.repo, saved.getString("token", null).orEmpty())

    /** Confere o repositório e a chave e liga a cópia. Lança [IOException] com a explicação se não der. */
    fun connectTo(repo: String, token: String) {
        connect(repo, token).check()
        saved.edit {
            if (repo != state.value.repo) remove("sent")
            putString("repo", repo)
            putString("token", token)
            putBoolean("on", true)
            putString("error", "")
        }
        refresh()
        schedule()
    }

    /** Esquece o repositório e a chave. O que já foi copiado continua lá. */
    fun disconnect() {
        cancel()
        saved.edit { clear() }
        refresh()
    }

    fun turn(on: Boolean) {
        saved.edit { putBoolean("on", on) }
        refresh()
        if (on) schedule() else cancel()
    }

    fun wifiOnly(only: Boolean) {
        saved.edit { putBoolean("wifi", only) }
        refresh()
        schedule()
    }

    private val jobs get() = context.getSystemService(JobScheduler::class.java)

    /** Copia dali a alguns segundos; chamadas seguidas só adiam. */
    fun schedule() {
        val s = state.value
        if (!s.connected || !s.on) return
        if (busy.get()) {
            again = true
            return
        }
        jobs.schedule(
            JobInfo
                .Builder(JOB, ComponentName(context, job))
                .setRequiredNetworkType(if (s.wifiOnly) JobInfo.NETWORK_TYPE_UNMETERED else JobInfo.NETWORK_TYPE_ANY)
                .setMinimumLatency(20_000)
                .setBackoffCriteria(60_000, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
                .build(),
        )
    }

    fun cancel() = jobs.cancel(JOB)

    /** Põe o repositório em dia com [items]. Verdadeiro se vale a pena tentar de novo depois. */
    fun run(items: List<CopyItem>): Boolean {
        if (!state.value.connected || !busy.compareAndSet(false, true)) return false
        refresh()
        var error = ""
        var retry = false
        try {
            error = send(items)
        } catch (e: RepoBlocked) {
            error = e.message.orEmpty()
        } catch (e: IOException) {
            Log.w(TAG, "cópia", e)
            error = "Sem conexão com o GitHub. O app tenta de novo sozinho"
            retry = true
        } finally {
            busy.set(false)
            // Quem desconectou durante a cópia não quer o registro de volta.
            if (state.value.connected) {
                saved.edit {
                    putString("error", error)
                    if (error.isEmpty()) putLong("ok", System.currentTimeMillis())
                }
            }
            refresh()
            if (again) {
                again = false
                schedule()
            }
        }
        return retry
    }

    /** O que já foi enviado: para cada item, o caminho, o carimbo e a versão no GitHub. */
    private fun sent() = JSONObject(saved.getString("sent", null) ?: "{}")

    private fun send(items: List<CopyItem>): String {
        val github = github()
        val sent = sent()
        var tooBig = 0

        fun keep() {
            if (!state.value.connected) throw RepoBlocked("Cópia desconectada")
            saved.edit { putString("sent", sent.toString()) }
        }
        val ids = items.map { it.id }.toSet()
        for (gone in sent
            .keys()
            .asSequence()
            .toList()
            .filter { it !in ids }) {
            github.delete(sent.getJSONObject(gone).getString("path"), "Exclui")
            sent.remove(gone)
            keep()
        }
        for (item in items) {
            if (item.waiting) continue
            val before = sent.optJSONObject(item.id)
            val samePath = before?.getString("path") == item.path
            if (samePath && before?.getString("stamp") == item.stamp) continue
            val file = File.createTempFile("copia", null, context.cacheDir)
            try {
                item.write(file)
                if (file.length() > LIMIT) {
                    tooBig++
                    continue
                }
                val sha =
                    github.put(
                        item.path,
                        file,
                        if (before ==
                            null
                        ) {
                            "Adiciona"
                        } else {
                            "Atualiza"
                        },
                        before?.getString("sha")?.takeIf { samePath },
                    )
                if (before != null && !samePath) github.delete(before.getString("path"), "Renomeia")
                sent.put(item.id, JSONObject().put("path", item.path).put("stamp", item.stamp).put("sha", sha))
                keep()
            } finally {
                file.delete()
            }
        }
        return when (tooBig) {
            0 -> ""
            1 -> "Um item passa de 40 MB e ficou de fora"
            else -> "$tooBig itens passam de 40 MB e ficaram de fora"
        }
    }

    /** Lê os arquivos de uma pasta do repositório, para restaurar. */
    fun readAll(folder: String): List<ByteArray> = github().let { g -> g.files(folder).map(g::read) }

    private companion object {
        const val TAG = "RepoCopy"
        const val JOB = 7042
        const val LIMIT = 40L shl 20
    }
}

/** Envio agendado, quando há rede. */
abstract class RepoCopyJob : JobService() {
    /** Roda fora da tela principal. Verdadeiro para tentar de novo depois. */
    protected abstract fun copy(): Boolean

    override fun onStartJob(params: JobParameters): Boolean {
        thread(name = "copia") {
            val retry =
                try {
                    copy()
                } catch (e: RuntimeException) {
                    Log.e("RepoCopy", "cópia", e)
                    false
                }
            jobFinished(params, retry)
        }
        return true
    }

    override fun onStopJob(params: JobParameters) = true
}
