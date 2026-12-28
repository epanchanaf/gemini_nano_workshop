package com.sdkecuador.gemininano.ui.nav

import androidx.annotation.DrawableRes
import com.sdkecuador.gemininano.R

sealed class Feature(
    val route: String,
    val title: String,
    val subtitle: String,
    @param:DrawableRes val iconRes: Int
) {
    object Summarization : Feature(
        "summarization",
        "Resumen",
        "Resume artículos o conversaciones",
        R.drawable.ic_summarize
    )

    object Proofreading : Feature(
        "proofreading",
        "Corrección",
        "Corrige errores en mensajes cortos",
        R.drawable.ic_proofread
    )

    object Rewrite : Feature(
        "rewrite",
        "Reescritura",
        "Cambia el tono o estilo de los mensajes",
        R.drawable.ic_rewrite
    )

    object ImageDescription : Feature(
        "image_description",
        "Descripción de imágenes",
        "Genera texto alternativo para una imagen",
        R.drawable.ic_image
    )

    object Prompt : Feature(
        "prompt",
        "Prompt",
        "Genera contenido de texto con instrucciones",
        R.drawable.ic_ai
    )

    object Agent : Feature(
        "agent",
        "Flujos agénticos",
        "Consulta y ejecuta herramientas locales con Gemini Nano",
        R.drawable.ic_agent
    )

    object Embeddings : Feature(
        "embeddings",
        "Embeddings",
        "Compara textos según su significado",
        R.drawable.ic_embeddings
    )

    object SpeechRecognition : Feature(
        "speech_recognition",
        "Reconocimiento de voz",
        "Transcribe tu voz a texto de forma local",
        R.drawable.ic_speech_recognition
    )

    object TextToSpeech : Feature(
        "text_to_speech",
        "Texto a voz",
        "Escucha voces generadas en el dispositivo",
        R.drawable.ic_text_to_speech
    )

    object SpeechTranslation : Feature(
        "speech_translation",
        "Traducción de voz",
        "Traduce entre inglés y español en vivo",
        R.drawable.ic_speech_translation
    )

    companion object {
        val featureScreens: List<Feature>
            get() = listOf(
                Summarization,
                Proofreading,
                Rewrite,
                ImageDescription,
                Prompt,
                Agent,
                Embeddings,
                SpeechRecognition,
                TextToSpeech,
                SpeechTranslation
            )
    }
}
