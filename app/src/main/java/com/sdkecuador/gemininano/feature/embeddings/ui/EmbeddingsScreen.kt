package com.sdkecuador.gemininano.feature.embeddings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sdkecuador.gemininano.ui.components.FeatureTopBar

private const val FIRST_EXAMPLE = "El gato duerme tranquilamente sobre el sofá."
private const val SECOND_EXAMPLE = "Un felino descansa en el sillón."

@Composable
fun EmbeddingsScreen(onBack: () -> Unit, viewModel: EmbeddingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { FeatureTopBar("Embeddings", onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Compara el significado de dos textos con vectores generados en el dispositivo.")
            OutlinedTextField(state.first, viewModel::onFirst, label = { Text("Primer texto") },
                modifier = Modifier.fillMaxWidth(), minLines = 3, enabled = !state.working)
            TextButton(onClick = { viewModel.onFirst(FIRST_EXAMPLE) },
                modifier = Modifier.align(Alignment.End), enabled = !state.working) {
                Text("Usar ejemplo para el primer texto")
            }
            OutlinedTextField(state.second, viewModel::onSecond, label = { Text("Segundo texto") },
                modifier = Modifier.fillMaxWidth(), minLines = 3, enabled = !state.working)
            TextButton(onClick = { viewModel.onSecond(SECOND_EXAMPLE) },
                modifier = Modifier.align(Alignment.End), enabled = !state.working) {
                Text("Usar ejemplo para el segundo texto")
            }
            Button(onClick = viewModel::compare,
                enabled = !state.working && state.first.isNotBlank() && state.second.isNotBlank()) {
                Text("Comparar")
            }
            state.status?.let { Text(it) }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            state.result?.let { result ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Similitud coseno: ${"%.3f".format(result.score)}",
                            style = MaterialTheme.typography.titleLarge)
                        Text("Valores cercanos a 1 indican mayor similitud semántica.")
                        Text("Dimensiones: ${result.dimension}", style = MaterialTheme.typography.bodySmall)
                        Text("Modelo: ${result.modelSignature}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
