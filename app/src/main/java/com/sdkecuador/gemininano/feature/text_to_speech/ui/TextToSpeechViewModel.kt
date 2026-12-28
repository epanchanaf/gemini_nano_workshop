package com.sdkecuador.gemininano.feature.text_to_speech.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sdkecuador.gemininano.feature.text_to_speech.data.TextToSpeechRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TextToSpeechState(
    val text: String = "Hola, esta voz se genera directamente en mi dispositivo.",
    val languageTag: String = "es-ES",
    val isSpeaking: Boolean = false,
    val status: String = "",
    val error: String? = null
)

@HiltViewModel
class TextToSpeechViewModel @Inject constructor(
    private val repository: TextToSpeechRepository
) : ViewModel() {
    private val _state = MutableStateFlow(TextToSpeechState())
    val state = _state.asStateFlow()
    private var speechJob: Job? = null

    fun setText(value: String) = _state.update { it.copy(text = value.take(1000)) }

    fun setLanguage(tag: String) = _state.update { it.copy(languageTag = tag) }

    fun speak() {
        if (state.value.isSpeaking) return
        val text = state.value.text.trim()
        if (text.isEmpty()) {
            _state.update { it.copy(error = "Escribe un texto para escucharlo.") }
            return
        }
        _state.update { it.copy(isSpeaking = true, status = "Preparando voz…", error = null) }
        speechJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.speak(text, Locale.forLanguageTag(state.value.languageTag)).collect { message ->
                    _state.update { it.copy(status = message) }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update { it.copy(status = "", error = error.message ?: "No se pudo generar la voz.") }
            } finally {
                _state.update { it.copy(isSpeaking = false) }
            }
        }
    }

    fun stop() {
        repository.stop()
        speechJob?.cancel()
        _state.update { it.copy(isSpeaking = false, status = "Reproducción detenida") }
    }

    override fun onCleared() {
        repository.stop()
        speechJob?.cancel()
        repository.close()
        super.onCleared()
    }
}
