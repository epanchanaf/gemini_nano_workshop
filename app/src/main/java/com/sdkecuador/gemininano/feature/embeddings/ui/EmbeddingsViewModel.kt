package com.sdkecuador.gemininano.feature.embeddings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sdkecuador.gemininano.feature.embeddings.data.EmbeddingsRepository
import com.sdkecuador.gemininano.feature.embeddings.data.SimilarityResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EmbeddingsUiState(
    val first: String = "",
    val second: String = "",
    val working: Boolean = false,
    val status: String? = null,
    val result: SimilarityResult? = null,
    val error: String? = null
)

@HiltViewModel
class EmbeddingsViewModel @Inject constructor(
    private val repository: EmbeddingsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(EmbeddingsUiState())
    val state = _state.asStateFlow()

    fun onFirst(text: String) { _state.update { it.copy(first = text.take(1000), result = null) } }
    fun onSecond(text: String) { _state.update { it.copy(second = text.take(1000), result = null) } }

    fun compare() {
        val input = state.value
        if (input.working || input.first.isBlank() || input.second.isBlank()) return
        _state.update { it.copy(working = true, result = null, error = null, status = "Comprobando modelo…") }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result = repository.compare(input.first, input.second) { message ->
                    _state.update { it.copy(status = message) }
                }
                _state.update { it.copy(working = false, status = null, result = result) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update { it.copy(working = false, status = null,
                    error = error.localizedMessage ?: "No se pudo comparar los textos.") }
            }
        }
    }
}
