package com.sdkecuador.gemininano.feature.speech_translation.data

import com.sdkecuador.gemininano.data.genai.repository.*
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.speechtranslation.SpeechTranslation
import com.google.mlkit.genai.speechtranslation.SpeechTranslatorRequest
import com.google.mlkit.genai.speechtranslation.SpeechTranslatorResponse
import com.google.mlkit.genai.speechtranslation.TranslationAudio
import com.google.mlkit.genai.speechtranslation.SpeechTranslatorOptions
import dagger.hilt.android.scopes.ViewModelScoped
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive

sealed interface TranslationUpdate {
    data class Status(val message: String) : TranslationUpdate
    data class Text(val locale: Locale, val value: String) : TranslationUpdate
}

/** Entrega audio PCM mono de 16 kHz a la API de traducción local. */
@ViewModelScoped
class SpeechTranslationRepository @Inject constructor() {
    @Volatile private var recorder: AudioRecord? = null

    fun translate(source: Locale, target: Locale): Flow<TranslationUpdate> = flow {
        val translator = SpeechTranslation.getClient(SpeechTranslatorOptions.Builder(source, target).build())
        try {
            when (translator.checkStatus()) {
                FeatureStatus.AVAILABLE -> Unit
                FeatureStatus.DOWNLOADABLE -> {
                    emit(TranslationUpdate.Status("Descargando modelo de traducción…"))
                    translator.download().toModelDownloadProgress().collect { }
                    check(translator.checkStatus() == FeatureStatus.AVAILABLE) {
                        "El modelo de traducción aún no está listo."
                    }
                }
                else -> error("La traducción de voz no está disponible en este dispositivo.")
            }

            val minBuffer = AudioRecord.getMinBufferSize(16_000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            check(minBuffer > 0) { "No se pudo configurar el micrófono." }
            val audioRecord = AudioRecord.Builder()
                .setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
                .setAudioFormat(
                    AudioFormat.Builder().setSampleRate(16_000)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_IN_MONO).build()
                )
                .setBufferSizeInBytes(maxOf(minBuffer, 6_400))
                .build()
            check(audioRecord.state == AudioRecord.STATE_INITIALIZED) {
                audioRecord.release()
                "No se pudo abrir el micrófono."
            }
            recorder = audioRecord
            try {
                audioRecord.startRecording()
                emit(TranslationUpdate.Status("Escuchando y traduciendo…"))
                val audio = flow {
                    val buffer = ByteArray(3_200)
                    while (currentCoroutineContext().isActive) {
                        val count = audioRecord.read(buffer, 0, buffer.size)
                        if (count <= 0) break
                        emit(TranslationAudio(source, buffer.copyOf(count)))
                    }
                }
                val request = SpeechTranslatorRequest.Builder(audio).build()
                translator.startTranslation(request).collect { response ->
                    when (response) {
                        is SpeechTranslatorResponse.Text -> {
                            emit(TranslationUpdate.Text(response.locale, response.translatedText))
                        }
                        is SpeechTranslatorResponse.ErrorResponse -> throw response.e
                        SpeechTranslatorResponse.CompletedResponse -> Unit
                        is SpeechTranslatorResponse.Audio -> Unit
                    }
                }
            } finally {
                recorder = null
                if (audioRecord.recordingState == AudioRecord.RECORDSTATE_RECORDING) audioRecord.stop()
                audioRecord.release()
            }
        } finally {
            translator.close()
        }
    }

    fun stop(): Boolean {
        val active = recorder ?: return false
        if (active.recordingState == AudioRecord.RECORDSTATE_RECORDING) active.stop()
        return true
    }
}
