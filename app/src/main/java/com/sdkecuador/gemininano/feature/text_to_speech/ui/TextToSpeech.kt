package com.sdkecuador.gemininano.feature.text_to_speech.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sdkecuador.gemininano.ui.components.FeatureTopBar

@Composable
fun TextToSpeechScreen(onBack: () -> Unit, viewModel: TextToSpeechViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { FeatureTopBar("Texto a voz", onBack) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Escucha texto con una voz generada en el dispositivo.")
            OutlinedTextField(
                value = state.text,
                onValueChange = viewModel::setText,
                label = { Text("Texto para leer") },
                supportingText = { Text("${state.text.length}/1000 caracteres") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5
            )
            listOf("es-ES" to "Español", "en-US" to "Inglés").forEach { (tag, label) ->
                FilterChip(
                    selected = state.languageTag == tag,
                    onClick = { viewModel.setLanguage(tag) },
                    label = { Text(label) }
                )
            }
            Button(
                onClick = { if (state.isSpeaking) viewModel.stop() else viewModel.speak() },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (state.isSpeaking) "Detener" else "Escuchar") }
            if (state.status.isNotBlank()) Text(state.status)
            state.error?.let { Text(it) }
        }
    }
}
