package com.sdkecuador.gemininano.feature.info.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sdkecuador.gemininano.ui.components.FeatureTopBar

@Composable
fun DeviceInfoScreen(onBack: () -> Unit, viewModel: ModelStatusViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { FeatureTopBar("Información", onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Estado del dispositivo", style = MaterialTheme.typography.titleLarge)
                        Text("Versión de la app: ${state.appVersion.ifBlank { "consultando…" }}")
                        Text("Android AI Core: ${state.aiCoreVersion.ifBlank { "consultando…" }}")
                        Button(onClick = viewModel::refresh, enabled = !state.isLoading) {
                            Text("Actualizar")
                        }
                    }
                }
            }
            if (state.isLoading) item { Text("Comprobando modelos instalados…") }
            state.errorMessage?.let { error ->
                item { Text(error, color = MaterialTheme.colorScheme.error) }
            }
            items(state.runtimes) { runtime ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(runtime.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            runtime.status,
                            color = if (runtime.isReady) Color(0xFF1B7F3A) else MaterialTheme.colorScheme.error
                        )
                        Text(runtime.detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
