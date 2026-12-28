package com.sdkecuador.gemininano.feature.text_to_speech.data

import com.sdkecuador.gemininano.data.genai.repository.*
import android.media.AudioAttributes
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.texttospeech.SpeechSynthesis
import com.google.mlkit.genai.texttospeech.SpeechSynthesizerRequest
import com.google.mlkit.genai.texttospeech.SpeechSynthesizerResponse
import com.google.mlkit.genai.texttospeech.SpeechSynthesizerOptions
import dagger.hilt.android.scopes.ViewModelScoped
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeoutOrNull

/** La síntesis y la reproducción se hacen en el dispositivo por el cliente de ML Kit. */
@ViewModelScoped
class TextToSpeechRepository @Inject constructor() : AutoCloseable {
    private val synthesizer = SpeechSynthesis.getClient(
        SpeechSynthesizerOptions.Builder(Locale.forLanguageTag("es-ES")).build()
    )

    fun speak(text: String, locale: Locale): Flow<String> = flow {
        require(text.isNotBlank() && text.length <= 1000) { "Escribe entre 1 y 1000 caracteres." }
        val voice = synthesizer.getSupportedVoices(locale).firstOrNull()
            ?: error("No hay voces de ML Kit disponibles para ${locale.toLanguageTag()} en este dispositivo.")
        when (synthesizer.checkStatus(voice)) {
            FeatureStatus.AVAILABLE -> Unit
            FeatureStatus.DOWNLOADABLE -> {
                emit("Descargando la voz…")
                synthesizer.download(voice).toModelDownloadProgress().collect { }
                check(synthesizer.checkStatus(voice) == FeatureStatus.AVAILABLE) {
                    "La voz aún no está disponible. Inténtalo de nuevo."
                }
            }
            FeatureStatus.DOWNLOADING -> {
                emit("La voz se está descargando; esperando a que termine…")
                val ready = withTimeoutOrNull(600_000L) {
                    var status = synthesizer.checkStatus(voice)
                    while (status == FeatureStatus.DOWNLOADING) {
                        delay(2_000)
                        status = synthesizer.checkStatus(voice)
                    }
                    status == FeatureStatus.AVAILABLE
                } ?: false
                check(ready) { "La descarga de la voz no terminó. Inténtalo de nuevo." }
            }
            else -> error("La síntesis de voz no está disponible en este dispositivo.")
        }
        emit("Reproduciendo con ${voice.name}…")
        val request = SpeechSynthesizerRequest(
            input = SpeechSynthesizerRequest.Input.Text(text.trim(), voice),
            audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
            queueMode = SpeechSynthesizerRequest.QueueMode.QUEUE_ADD
        )
        synthesizer.synthesize(request).collect { response ->
            when (response) {
                is SpeechSynthesizerResponse.Error -> error("La síntesis se interrumpió (${response.errorCode}).")
                is SpeechSynthesizerResponse.StatusUpdate ->
                    if (response.status == SpeechSynthesizerResponse.Status.DONE) emit("Reproducción terminada")
                is SpeechSynthesizerResponse.AudioAvailable -> Unit
            }
        }
    }

    fun stop() = synthesizer.stop()

    override fun close() = synthesizer.close()
}
