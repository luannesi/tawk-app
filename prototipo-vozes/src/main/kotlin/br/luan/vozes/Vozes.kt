package br.luan.vozes

import android.content.res.AssetManager
import com.k2fsa.sherpa.onnx.FastClusteringConfig
import com.k2fsa.sherpa.onnx.OfflineSpeakerDiarization
import com.k2fsa.sherpa.onnx.OfflineSpeakerDiarizationConfig
import com.k2fsa.sherpa.onnx.OfflineSpeakerSegmentationModelConfig
import com.k2fsa.sherpa.onnx.OfflineSpeakerSegmentationPyannoteModelConfig
import com.k2fsa.sherpa.onnx.SpeakerEmbeddingExtractor
import com.k2fsa.sherpa.onnx.SpeakerEmbeddingExtractorConfig
import java.io.File

/** Separa as vozes no próprio celular: acha onde há fala, tira a "impressão" de cada voz e agrupa as parecidas. */
class Vozes(
    pacote: AssetManager,
    linhas: Int,
) : AutoCloseable {
    private val impressao = SpeakerEmbeddingExtractorConfig("voz.onnx", linhas, false, "cpu")
    private val separador =
        OfflineSpeakerDiarization(
            pacote,
            OfflineSpeakerDiarizationConfig(
                segmentation =
                    OfflineSpeakerSegmentationModelConfig(
                        pyannote = OfflineSpeakerSegmentationPyannoteModelConfig("fala.onnx"),
                        numThreads = linhas,
                    ),
                embedding = impressao,
                clustering = FastClusteringConfig(numClusters = -1, threshold = 0.6f),
                minDurationOn = 0.3f,
                minDurationOff = 0.5f,
            ),
        )
    private val extrator = SpeakerEmbeddingExtractor(pacote, impressao)

    /** [avanco] recebe de 0 a 1. */
    fun separar(
        audio: File,
        avanco: (Float) -> Unit,
    ): List<Parte> {
        val total = Som.segundos(audio)
        val partes = mutableListOf<Parte>()
        var de = 0f
        while (total - de > 1f) {
            val amostras = Som.ler(audio, de, de + BLOCO)
            separador
                .process(amostras)
                .groupBy { it.speaker }
                .values
                .forEach { falas ->
                    val voz = impressao(amostras, falas.map { it.start to it.end })
                    partes += Parte(voz, falas.map { Fala(it.start + de, it.end + de) })
                }
            de += BLOCO
            avanco((de / total).coerceAtMost(1f))
        }
        return partes
    }

    /** Das falas mais longas, até 20 segundos: são as que melhor mostram a voz. */
    private fun impressao(
        amostras: FloatArray,
        falas: List<Pair<Float, Float>>,
    ): FloatArray? {
        val limite = 20 * TAXA
        val pedacos = mutableListOf<FloatArray>()
        var soma = 0
        for ((i, f) in falas.sortedByDescending { it.second - it.first }) {
            if (soma >= limite) break
            val a = (i * TAXA).toInt().coerceIn(0, amostras.size)
            val b = (f * TAXA).toInt().coerceIn(a, minOf(amostras.size, a + limite - soma))
            pedacos += amostras.copyOfRange(a, b)
            soma += b - a
        }
        if (soma < TAXA / 2) return null
        val tudo = FloatArray(soma)
        var em = 0
        for (p in pedacos) {
            p.copyInto(tudo, em)
            em += p.size
        }
        val s = extrator.createStream()
        try {
            s.acceptWaveform(tudo, TAXA)
            s.inputFinished()
            val v = extrator.compute(s)
            // Cada parte pesa pelo tempo de fala, não pelo volume da impressão.
            val norma = kotlin.math.sqrt(v.map { it * it }.sum())
            return if (norma == 0f) null else FloatArray(v.size) { v[it] / norma }
        } finally {
            s.release()
        }
    }

    override fun close() {
        separador.release()
        extrator.release()
    }

    private companion object {
        /** Três minutos por vez: a memória não cresce com a duração da reunião. */
        const val BLOCO = 180f
    }
}
