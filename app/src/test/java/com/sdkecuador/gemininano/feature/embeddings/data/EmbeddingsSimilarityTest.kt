package com.sdkecuador.gemininano.feature.embeddings.data

import org.junit.Assert.assertEquals
import org.junit.Test

class EmbeddingsSimilarityTest {
    @Test fun cosineHandlesDirectionAndMagnitude() {
        val x = floatArrayOf(1f, 2f)
        assertEquals(1.0, cosineSimilarity(x, floatArrayOf(3f, 6f)), 1e-9)
        assertEquals(0.0, cosineSimilarity(x, floatArrayOf(-2f, 1f)), 1e-9)
        assertEquals(-1.0, cosineSimilarity(x, floatArrayOf(-1f, -2f)), 1e-9)
    }
}
