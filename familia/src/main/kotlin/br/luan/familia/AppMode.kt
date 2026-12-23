package br.luan.familia

import android.content.Context

/**
 * Quanto do app aparece, do essencial ao completo. Trocar de modo nunca apaga dados nem ajustes.
 * Os nomes [ULTRA], [MINIMAL] e [FULL] já estão gravados em aparelhos: só o rótulo pode mudar.
 */
enum class AppMode(val label: String) {
    /** Uma coisa em foco e uma ação. Sem lista nem busca na tela inicial. */
    ULTRA("Zen"),

    /** Lista, busca e uma ação: o uso do dia a dia, já configurado. */
    MINIMAL("Minimal"),

    /** O Minimal com filtros, ações e ajustes. */
    FULL("Pro"),
    ;

    val isFull: Boolean get() = this == FULL
    val isUltra: Boolean get() = this == ULTRA

    companion object {
        /** Lê o valor gravado; nulo quando ausente ou desconhecido. */
        fun parse(name: String?): AppMode? = entries.firstOrNull { it.name == name }

        /** Instalação nova começa no Minimal. Quem atualiza de uma versão sem modos continua com tudo. */
        fun initial(context: Context): AppMode {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            return initial(info.firstInstallTime, info.lastUpdateTime)
        }

        internal fun initial(installed: Long, updated: Long): AppMode = if (installed == updated) MINIMAL else FULL
    }
}
