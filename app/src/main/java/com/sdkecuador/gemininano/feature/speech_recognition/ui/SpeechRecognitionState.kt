package com.sdkecuador.gemininano.feature.speech_recognition.ui

data class SpeechRecognitionState(
    val transcript: String = "",
    val wordTimings: String = "",
    val isPreparing: Boolean = false,
    val isListening: Boolean = false,
    val errorMessage: String? = null
)
