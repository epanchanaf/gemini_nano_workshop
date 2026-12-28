package com.sdkecuador.gemininano.feature.agent.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.genai.agent.AgentEvent
import com.sdkecuador.gemininano.feature.agent.data.AgentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AgentMessage(val text: String, val fromUser: Boolean)
data class AgentUiState(
    val input: String = "",
    val messages: List<AgentMessage> = emptyList(),
    val working: Boolean = false,
    val status: String? = null,
    val error: String? = null
)

@HiltViewModel
class AgentViewModel @Inject constructor(private val repository: AgentRepository) : ViewModel() {
    private val _state = MutableStateFlow(AgentUiState())
    val state = _state.asStateFlow()

    fun onInput(text: String) { _state.update { it.copy(input = text.take(1000)) } }

    fun send() {
        val prompt = state.value.input.trim()
        if (prompt.isEmpty() || state.value.working) return
        _state.update {
            it.copy(input = "", messages = it.messages + AgentMessage(prompt, true), working = true,
                error = null, status = "Preparando agente…")
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.prepare { status -> _state.update { it.copy(status = status) } }
                _state.update { it.copy(status = "Pensando…", messages = it.messages + AgentMessage("", false)) }
                repository.respond(prompt).collect { event ->
                    when (event) {
                        is AgentEvent.TextMessage -> _state.update { current ->
                            val messages = current.messages.toMutableList()
                            val old = messages.last()
                            messages[messages.lastIndex] = old.copy(
                                text = if (event.isPartial) old.text + event.text else event.text.ifBlank { old.text }
                            )
                            current.copy(messages = messages, status = null)
                        }
                        is AgentEvent.FunctionCall -> _state.update {
                            it.copy(status = "Consultando ${event.name}…")
                        }
                        is AgentEvent.FunctionResponse -> _state.update {
                            it.copy(status = "Consulta completada: ${event.name}")
                        }
                        else -> Unit
                    }
                }
                _state.update { it.copy(working = false, status = null) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update { it.copy(working = false, status = null,
                    error = error.localizedMessage ?: "No se pudo ejecutar el agente.") }
            }
        }
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}
