package com.sdkecuador.gemininano.feature.embeddings.data

import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.embedding.Content
import com.google.mlkit.genai.embedding.EmbeddingGeneration
import com.google.mlkit.genai.embedding.EmbeddingRequest
import com.google.mlkit.genai.embedding.TaskConfig
import com.google.mlkit.genai.embedding.TextPart
import javax.inject.Inject
import kotlinx.coroutines.flow.collect
import kotlin.math.sqrt

data class SimilarityResult(val score: Double, val dimension: Int, val modelSignature: String)

class EmbeddingsRepository @Inject constructor() {
    suspend fun compare(first: String, second: String, onStatus: (String) -> Unit): SimilarityResult {
        require(first.isNotBlank() && second.isNotBlank()) { "Escribe dos textos para compararlos." }
        val models = EmbeddingGeneration.getEmbeddingModels()
        val model = models.firstOrNull() ?: error(
            "No hay modelos de embeddings disponibles. Comprueba que tu cuenta esté inscrita en " +
                "AICore Developer Preview y actualiza Android AICore (Beta) y Private Compute Services."
        )
        models.drop(1).forEach { it.close() }
        try {
            when (model.checkStatus()) {
                FeatureStatus.AVAILABLE -> Unit
                FeatureStatus.DOWNLOADABLE -> {
                    onStatus("Descargando modelo de embeddings…")
                    model.download().collect()
                    check(model.checkStatus() == FeatureStatus.AVAILABLE) {
                        "El modelo de embeddings todavía no está listo."
                    }
                }
                else -> error("Los embeddings no están disponibles en este dispositivo.")
            }
            onStatus("Generando vectores…")
            fun request(text: String) = EmbeddingRequest(
                Content(listOf(TextPart(text.trim()))),
                TaskConfig.SemanticSimilarity()
            )
            val a = model.generateEmbedding(request(first)).embedding.vector
            val b = model.generateEmbedding(request(second)).embedding.vector
            return SimilarityResult(cosineSimilarity(a, b), a.size, model.getModelSignature())
        } finally {
            model.close()
        }
    }
}

internal fun cosineSimilarity(a: FloatArray, b: FloatArray): Double {
    require(a.isNotEmpty() && a.size == b.size) { "Los vectores no son comparables." }
    var product = 0.0
    var aSquared = 0.0
    var bSquared = 0.0
    for (i in a.indices) {
        product += a[i].toDouble() * b[i]
        aSquared += a[i].toDouble() * a[i]
        bSquared += b[i].toDouble() * b[i]
    }
    return if (aSquared == 0.0 || bSquared == 0.0) 0.0
        else (product / (sqrt(aSquared) * sqrt(bSquared))).coerceIn(-1.0, 1.0)
}
