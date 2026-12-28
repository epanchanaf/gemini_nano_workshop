package com.sdkecuador.gemininano.feature.agent.ui

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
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
fun AgentScreen(onBack: () -> Unit, viewModel: AgentViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { FeatureTopBar("Flujos agénticos", onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (Build.VERSION.SDK_INT >= 36) {
                "Prueba: «¿Qué funciones tiene esta app?». El agente puede consultar una herramienta local."
            } else {
                "Conversación local con Gemini Nano. Las herramientas requieren Android 16 o posterior."
            },
                style = MaterialTheme.typography.bodySmall)
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.messages) { message ->
                    Card(Modifier.fillMaxWidth()) {
                        Text("${if (message.fromUser) "Tú" else "Agente"}: ${message.text}",
                            Modifier.padding(12.dp))
                    }
                }
            }
            state.status?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(state.input, viewModel::onInput, modifier = Modifier.weight(1f),
                    label = { Text("Tu pregunta") }, maxLines = 3, enabled = !state.working)
                Button(onClick = viewModel::send,
                    enabled = !state.working && state.input.isNotBlank()) { Text("Enviar") }
            }
        }
    }
}
