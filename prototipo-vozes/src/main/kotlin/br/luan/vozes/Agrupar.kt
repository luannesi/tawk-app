package br.luan.vozes

import kotlin.math.max
import kotlin.math.sqrt

/** Uma fala, em segundos desde o começo da gravação. */
data class Fala(
    val inicio: Float,
    val fim: Float,
    val pessoa: Int = -1,
) {
    val duracao get() = fim - inicio
}

/** As falas de uma mesma voz dentro de um bloco. [voz] é a "impressão" dela, ou nula se falou pouco demais. */
class Parte(
    val voz: FloatArray?,
    val falas: List<Fala>,
) {
    val duracao = falas.map { it.duracao }.sum()
}

/**
 * Junta as partes de todos os blocos que são da mesma pessoa. Processar a reunião em blocos mantém a memória baixa, mas em
 * cada um a numeração recomeça: é a comparação das vozes que liga os blocos.
 */
object Agrupar {
    /** Semelhança mínima para duas partes serem a mesma pessoa, medida com conversas simuladas. */
    private const val PARECIDAS = 0.5f
    private const val CURTA = 2f

    private class Grupo(
        val soma: FloatArray,
        val falas: MutableList<Fala>,
    )

    /** [pessoas]: quantas são, se a pessoa souber. As pessoas saem numeradas pela ordem em que falam. */
    fun juntar(
        partes: List<Parte>,
        pessoas: Int?,
    ): List<Fala> {
        val (firmes, soltas) = partes.partition { it.voz != null && it.duracao >= CURTA }
        val grupos = firmes.map { p -> Grupo(FloatArray(p.voz!!.size) { p.voz[it] * p.duracao }, p.falas.toMutableList()) }.toMutableList()
        while (grupos.size > (pessoas ?: 1)) {
            var melhor = -2f
            var a = 0
            var b = 0
            for (i in grupos.indices) {
                for (j in i + 1 until grupos.size) {
                    val s = semelhanca(grupos[i].soma, grupos[j].soma)
                    if (s > melhor) {
                        melhor = s
                        a = i
                        b = j
                    }
                }
            }
            if (pessoas == null && melhor < PARECIDAS) break
            val outro = grupos.removeAt(b)
            for (k in outro.soma.indices) grupos[a].soma[k] += outro.soma[k]
            grupos[a].falas += outro.falas
        }
        // O que durou pouco vai para a voz mais parecida.
        for (p in soltas) {
            val g = if (p.voz == null) grupos.firstOrNull() else grupos.maxByOrNull { semelhanca(it.soma, p.voz) }
            if (g != null) g.falas += p.falas else grupos += Grupo(p.voz ?: FloatArray(1), p.falas.toMutableList())
        }
        val ordem = grupos.sortedBy { g -> g.falas.minOf { it.inicio } }
        return emendar(ordem.flatMapIndexed { i, g -> g.falas.map { it.copy(pessoa = i + 1) } }.sortedBy { it.inicio })
    }

    /** Falas seguidas da mesma pessoa viram uma só. */
    private fun emendar(falas: List<Fala>): List<Fala> {
        val r = mutableListOf<Fala>()
        for (f in falas) {
            val u = r.lastOrNull()
            if (u != null && u.pessoa == f.pessoa && f.inicio - u.fim < 1f) r[r.lastIndex] = u.copy(fim = max(u.fim, f.fim)) else r += f
        }
        return r
    }

    fun semelhanca(
        a: FloatArray,
        b: FloatArray,
    ): Float {
        var ab = 0f
        var aa = 0f
        var bb = 0f
        for (i in a.indices) {
            ab += a[i] * b[i]
            aa += a[i] * a[i]
            bb += b[i] * b[i]
        }
        return if (aa == 0f || bb == 0f) -1f else ab / sqrt(aa * bb)
    }
}
