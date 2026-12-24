package br.luan.familia

import android.util.Base64
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Problema que não passa sozinho (chave, permissão, repositório): a pessoa precisa agir. */
class RepoBlocked(message: String) : IOException(message)

/** Um repositório privado do GitHub, com uma chave limitada a ele. Chamar sempre fora da tela principal. */
class GitHubRepo(
    val repo: String,
    private val token: String,
    private val base: String = "https://api.github.com",
) {
    private class Response(val code: Int, val bytes: ByteArray, val limited: Boolean) {
        fun json(): JSONObject =
            try {
                JSONObject(bytes.decodeToString())
            } catch (e: JSONException) {
                throw IOException("Resposta inesperada do GitHub", e)
            }
    }

    /** Recusa repositório público: os dados ficariam à vista de todos. */
    fun check() {
        if (!NAME.matches(repo)) throw RepoBlocked("Escreva o repositório como dono/nome")
        if (token.length < 20 || token.any { it.isWhitespace() }) throw RepoBlocked("Cole a chave de acesso inteira")
        val r = request("GET", "/repos/$repo")
        if (r.code != 200) throw error(r)
        if (!r.json().optBoolean("private")) throw RepoBlocked("O repositório é público. Use um privado")
    }

    /** Grava [file] em [path], sobre a versão [known] se já houver uma. Devolve a nova versão. */
    fun put(path: String, file: File, message: String, known: String?): String {
        var sha = known
        repeat(ATTEMPTS) { attempt ->
            val r = request("PUT", contents(path), JSONObject().put("message", message).apply { if (sha != null) put("sha", sha) }, file)
            when (r.code) {
                200, 201 ->
                    return r
                        .json()
                        .optJSONObject("content")
                        ?.optString("sha")
                        .orEmpty()
                // O arquivo já existe em outra versão, ou outra gravação chegou junto. Na cópia, vale o que está no celular.
                409, 422 -> {
                    Thread.sleep(400L * attempt)
                    sha = sha(path)
                }
                else -> throw error(r)
            }
        }
        throw IOException("O GitHub recusou a gravação várias vezes")
    }

    /** Apaga o arquivo. O histórico do repositório ainda guarda as versões anteriores. */
    fun delete(path: String, message: String) {
        repeat(ATTEMPTS) {
            val sha = sha(path) ?: return
            val r = request("DELETE", contents(path), JSONObject().put("message", message).put("sha", sha))
            if (r.code == 200 || r.code == 404) return
            if (r.code != 409 && r.code != 422) throw error(r)
        }
        throw IOException("O GitHub recusou a exclusão várias vezes")
    }

    /** Os arquivos de uma pasta. */
    fun files(folder: String): List<String> {
        val r = request("GET", "/repos/$repo/git/trees/HEAD?recursive=1")
        // Repositório ainda vazio.
        if (r.code == 404 || r.code == 409) return emptyList()
        if (r.code != 200) throw error(r)
        val tree = r.json().optJSONArray("tree") ?: return emptyList()
        return List(tree.length()) { tree.getJSONObject(it) }
            .filter { it.optString("type") == "blob" }
            .map { it.optString("path") }
            .filter { it.startsWith("$folder/") }
    }

    fun read(path: String): ByteArray {
        val r = request("GET", contents(path), accept = "application/vnd.github.raw+json")
        if (r.code != 200) throw error(r)
        return r.bytes
    }

    private fun sha(path: String): String? {
        val r = request("GET", contents(path), accept = "application/vnd.github.object+json")
        if (r.code == 404) return null
        if (r.code != 200) throw error(r)
        return r.json().optString("sha").ifEmpty { null }
    }

    private fun contents(path: String) =
        "/repos/$repo/contents/" + path.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }

    private fun request(
        method: String,
        path: String,
        body: JSONObject? = null,
        file: File? = null,
        accept: String = "application/vnd.github+json",
    ): Response {
        val h = URL(base + path).openConnection() as HttpURLConnection
        try {
            h.requestMethod = method
            h.connectTimeout = 20_000
            h.readTimeout = 120_000
            // Um redirecionamento poderia levar a chave a outro endereço.
            h.instanceFollowRedirects = false
            h.useCaches = false
            h.setRequestProperty("Authorization", "Bearer $token")
            h.setRequestProperty("Accept", accept)
            h.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            h.setRequestProperty("User-Agent", "Familia-Android")
            if (body != null) send(h, body.toString(), file)
            val code = h.responseCode
            val bytes = (if (code < 400) h.inputStream else h.errorStream)?.use(InputStream::readBytes) ?: ByteArray(0)
            val limited = h.getHeaderField("X-RateLimit-Remaining") == "0" || h.getHeaderField("Retry-After") != null
            return Response(code, bytes, limited)
        } finally {
            h.disconnect()
        }
    }

    /** O arquivo vai em base64 e aos pedaços, para um PDF grande não ocupar a memória. */
    private fun send(h: HttpURLConnection, json: String, file: File?) {
        val start = (if (file == null) json else json.dropLast(1) + ",\"content\":\"").toByteArray()
        val end = (if (file == null) "" else "\"}").toByteArray()
        h.doOutput = true
        h.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        h.setFixedLengthStreamingMode(start.size + end.size + if (file == null) 0L else (file.length() + 2) / 3 * 4)
        h.outputStream.buffered().use { out ->
            out.write(start)
            file?.inputStream()?.buffered()?.use { input ->
                // Múltiplo de 3: o base64 não tem preenchimento no meio.
                val block = ByteArray(57 * 1024)
                while (true) {
                    var n = 0
                    while (n < block.size) n += input.read(block, n, block.size - n).takeIf { it > 0 } ?: break
                    if (n == 0) break
                    out.write(Base64.encode(block, 0, n, Base64.NO_WRAP))
                }
            }
            out.write(end)
        }
    }

    private fun error(r: Response): IOException =
        when {
            r.code == 429 || (r.code == 403 && r.limited) -> IOException("O GitHub pediu para esperar um pouco")
            r.code == 401 -> RepoBlocked("A chave de acesso venceu ou foi apagada. Desconecte e cole uma nova")
            r.code == 403 -> RepoBlocked("A chave não pode gravar neste repositório. Confira a permissão Contents")
            r.code in 300..399 || r.code == 404 -> RepoBlocked("Repositório não encontrado, ou a chave não dá acesso a ele")
            else -> IOException("O GitHub respondeu ${r.code}")
        }

    private companion object {
        const val ATTEMPTS = 4
        val NAME = Regex("[\\w-]+/(?!\\.{1,2}$)[\\w.-]+")
    }
}
