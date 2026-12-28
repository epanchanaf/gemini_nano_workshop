package com.sdkecuador.gemininano.feature.speech_translation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sdkecuador.gemininano.feature.speech_translation.data.SpeechTranslationRepository
import com.sdkecuador.gemininano.feature.speech_translation.data.TranslationUpdate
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

data class SpeechTranslationState(
    val sourceTag: String = "en-US",
    val targetTag: String = "es-ES",
    val isListening: Boolean = false,
    val isStopping: Boolean = false,
    val status: String = "",
    val heardText: String = "",
    val translatedText: String = "",
    val error: String? = null
)

@HiltViewModel
class SpeechTranslationViewModel @Inject constructor(
    private val repository: SpeechTranslationRepository
) : ViewModel() {
    private val _state = MutableStateFlow(SpeechTranslationState())
    val state = _state.asStateFlow()
    private var translationJob: Job? = null

    fun reverseLanguages() {
        if (state.value.isListening) return
        _state.update {
            it.copy(
                sourceTag = it.targetTag,
                targetTag = it.sourceTag,
                heardText = "",
                translatedText = ""
            )
        }
    }

    fun start() {
        if (state.value.isListening) return
        val source = Locale.forLanguageTag(state.value.sourceTag)
        val target = Locale.forLanguageTag(state.value.targetTag)
        _state.update {
            it.copy(
                isListening = true,
                isStopping = false,
                status = "Preparando…",
                heardText = "",
                translatedText = "",
                error = null
            )
        }
        translationJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.translate(source, target).collect { update ->
                    when (update) {
                        is TranslationUpdate.Status -> _state.update { it.copy(status = update.message) }
                        is TranslationUpdate.Text -> _state.update { current ->
                            when (update.locale.language) {
                                source.language -> current.copy(heardText = update.value)
                                target.language -> current.copy(translatedText = update.value)
                                else -> current.copy(translatedText = update.value)
                            }
                        }
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update { it.copy(error = error.message ?: "No se pudo traducir la voz.") }
            } finally {
                _state.update {
                    it.copy(
                        isListening = false,
                        isStopping = false,
                        status = if (it.error == null && it.status != "Dictado detenido")
                            "Traducción finalizada" else it.status
                    )
                }
            }
        }
    }

    fun stop() {
        if (repository.stop()) {
            _state.update { it.copy(isStopping = true, status = "Finalizando traducción…") }
        } else {
            translationJob?.cancel()
            _state.update { it.copy(isListening = false, status = "Dictado detenido") }
        }
    }

    fun showPermissionError() = _state.update { it.copy(error = "Se necesita permiso para usar el micrófono.") }

    override fun onCleared() {
        repository.stop()
        translationJob?.cancel()
        super.onCleared()
    }
}
