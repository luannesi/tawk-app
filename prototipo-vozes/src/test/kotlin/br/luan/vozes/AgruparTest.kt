package br.luan.vozes

import org.junit.Assert.assertEquals
import org.junit.Test

class AgruparTest {
    private val ana = floatArrayOf(1f, 0f, .1f)
    private val bia = floatArrayOf(0f, 1f, .1f)

    private fun parte(
        voz: FloatArray?,
        vararg falas: Pair<Int, Int>,
    ) = Parte(voz, falas.map { Fala(it.first.toFloat(), it.second.toFloat()) })

    /** No segundo bloco a numeração do motor recomeça, em outra ordem. */
    @Test fun aMesmaPessoaEmBlocosDiferentes() {
        val partes = listOf(parte(ana, 0 to 5), parte(bia, 6 to 9), parte(bia, 180 to 185), parte(ana, 190 to 194))
        assertEquals(listOf(1, 2, 2, 1), Agrupar.juntar(partes, null).map { it.pessoa })
    }

    @Test fun sabendoQuantasSao() {
        val partes = listOf(parte(ana, 0 to 5), parte(bia, 6 to 9), parte(floatArrayOf(.9f, .5f, 0f), 10 to 14))
        assertEquals(
            3,
            Agrupar
                .juntar(partes, 3)
                .map { it.pessoa }
                .toSet()
                .size,
        )
        assertEquals(
            1,
            Agrupar
                .juntar(partes, 1)
                .map { it.pessoa }
                .toSet()
                .size,
        )
    }

    @Test fun falasCurtasESeguidas() {
        val partes =
            listOf(
                parte(ana, 0 to 5, 20 to 25),
                parte(floatArrayOf(.9f, .2f, 0f), 5 to 6),
                parte(null, 40 to 41),
                parte(
                    bia,
                    10 to 15,
                ),
            )
        val falas = Agrupar.juntar(partes, null)
        assertEquals(listOf(0f to 6f, 10f to 15f, 20f to 25f, 40f to 41f), falas.map { it.inicio to it.fim })
        assertEquals(listOf(1, 2, 1, 1), falas.map { it.pessoa })
        assertEquals(emptyList<Fala>(), Agrupar.juntar(emptyList(), 2))
    }
}
