package br.luan.familia

import android.content.Context

/**
 * Quanto do app aparece, do essencial ao completo. Trocar de modo nunca apaga dados nem ajustes.
 * Os nomes [MINIMAL] e [FULL] já estão gravados em aparelhos: não renomear.
 */
enum class AppMode(val label: String) {
    /** Só a função principal, sem nada para decidir. */
    ULTRA("Ultra minimalista"),

    /** O uso do dia a dia, já configurado. */
    MINIMAL("Minimalista"),

    /** Todas as opções. */
    FULL("Avançado"),
    ;

    val isFull: Boolean get() = this == FULL
    val isUltra: Boolean get() = this == ULTRA

    companion object {
        /** Lê o valor gravado; nulo quando ausente ou desconhecido. */
        fun parse(name: String?): AppMode? = entries.firstOrNull { it.name == name }

        /** Instalação nova começa no Minimalista. Quem atualiza de uma versão sem modos continua com tudo. */
        fun initial(context: Context): AppMode {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            return initial(info.firstInstallTime, info.lastUpdateTime)
        }

        internal fun initial(installed: Long, updated: Long): AppMode = if (installed == updated) MINIMAL else FULL
    }
}
