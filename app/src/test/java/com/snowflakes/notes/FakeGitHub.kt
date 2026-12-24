package com.snowflakes.notes

import java.net.ServerSocket
import java.net.Socket
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/** O pedaço da API do GitHub que a cópia usa, em um servidor local. */
class FakeGitHub : AutoCloseable {
    class Stored(
        val content: ByteArray,
        val sha: String,
    )

    private val server = ServerSocket(0)
    private val files = ConcurrentHashMap<String, Stored>()
    private val count = AtomicInteger()
    val writes = AtomicInteger()
    val unchanged = AtomicInteger()

    @Volatile var private = true

    @Volatile var token = "github_pat_teste_1234567890"

    /** Roda antes de cada gravação: serve para outra pessoa gravar no meio. */
    @Volatile var beforeWrite: (() -> Unit)? = null
    val url = "http://127.0.0.1:${server.localPort}"

    init {
        thread(isDaemon = true) {
            while (!server.isClosed) {
                val s = runCatching { server.accept() }.getOrNull() ?: continue
                thread(isDaemon = true) { runCatching { s.use(::answer) } }
            }
        }
    }

    fun text(path: String) = files[path]?.content?.decodeToString()

    fun delete(path: String) = files.remove(path)

    fun write(
        path: String,
        content: ByteArray,
    ) {
        files[path] = Stored(content, "%040x".format(count.incrementAndGet()))
    }

    private fun answer(s: Socket) {
        val input = s.getInputStream().buffered()

        fun line(): String {
            val b = StringBuilder()
            while (true) {
                val c = input.read()
                if (c < 0 || c == '\n'.code) return b.toString().trimEnd('\r')
                b.append(c.toChar())
            }
        }
        val (method, path) = line().split(" ")
        val headers =
            generateSequence { line().ifEmpty { null } }.associate {
                it.substringBefore(":").lowercase() to
                    it.substringAfter(":").trim()
            }
        val size = headers["content-length"]?.toInt() ?: 0
        val body = ByteArray(size)
        var read = 0
        while (read < size) read += input.read(body, read, size - read)
        val (code, json, etag) =
            when {
                headers["authorization"] != "Bearer $token" -> Triple(401, "{}", null)
                "/git/trees/" in path -> tree()
                "/contents/" !in path -> Triple(200, "{\"private\": $private}", null)
                "raw" in headers["accept"].orEmpty() -> raw(path.substringAfter("/contents/"))
                method == "DELETE" -> remove(path.substringAfter("/contents/"), body.decodeToString())
                method == "GET" -> get(path.substringAfter("/contents/"), headers["if-none-match"])
                else -> put(path.substringAfter("/contents/"), body.decodeToString())
            }
        val bytes = json.toByteArray()
        val head =
            "HTTP/1.1 $code X\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n" + (etag?.let { "ETag: $it\r\n" } ?: "") + "\r\n"
        s.getOutputStream().apply {
            write(head.toByteArray())
            if (code != 304) write(bytes)
            flush()
        }
    }

    val paths get() = files.keys.sorted()

    private fun tree(): Triple<Int, String, String?> =
        if (files.isEmpty()) {
            Triple(409, "{}", null)
        } else {
            Triple(200, paths.joinToString(",", "{\"tree\":[", "]}") { "{\"type\":\"blob\",\"path\":\"$it\"}" }, null)
        }

    private fun raw(path: String): Triple<Int, String, String?> =
        files[path]?.let { Triple(200, it.content.decodeToString(), null) } ?: Triple(404, "{}", null)

    private fun remove(
        path: String,
        body: String,
    ): Triple<Int, String, String?> {
        if (files[path] == null) return Triple(404, "{}", null)
        if ("\"sha\":\"${files[path]!!.sha}\"" !in body) return Triple(409, "{}", null)
        files.remove(path)
        return Triple(200, "{}", null)
    }

    private fun get(
        path: String,
        known: String?,
    ): Triple<Int, String, String?> {
        val f = files[path] ?: return Triple(404, "{}", null)
        val etag = "\"${f.sha}\""
        if (known == etag) {
            unchanged.incrementAndGet()
            return Triple(304, "", etag)
        }
        // O GitHub quebra o base64 em linhas.
        val content = Base64.getMimeEncoder(60, "\n".toByteArray()).encodeToString(f.content).replace("\n", "\\n")
        return Triple(200, "{\"sha\":\"${f.sha}\",\"content\":\"$content\"}", etag)
    }

    private fun put(
        path: String,
        body: String,
    ): Triple<Int, String, String?> {
        beforeWrite?.let {
            beforeWrite = null
            it()
        }

        fun field(name: String) = Regex("\"$name\":\"([^\"]*)\"").find(body)?.groupValues?.get(1)
        if (files[path]?.sha != field("sha")) return Triple(if (field("sha") == null) 422 else 409, "{}", null)
        write(path, Base64.getDecoder().decode(field("content")))
        writes.incrementAndGet()
        return Triple(200, "{\"content\":{\"sha\":\"${files[path]!!.sha}\"}}", null)
    }

    override fun close() = server.close()
}
