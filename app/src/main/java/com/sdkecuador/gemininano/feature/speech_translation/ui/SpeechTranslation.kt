package com.sdkecuador.gemininano.feature.speech_translation.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sdkecuador.gemininano.ui.components.FeatureTopBar

@Composable
fun SpeechTranslationScreen(onBack: () -> Unit, viewModel: SpeechTranslationViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.start() else viewModel.showPermissionError()
    }
    Scaffold(topBar = { FeatureTopBar("Traducción de voz", onBack) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Traduce voz en vivo en el dispositivo. Requiere un equipo compatible con Gemini Nano V4.")
            Text("${state.sourceTag} → ${state.targetTag}")
            OutlinedButton(onClick = viewModel::reverseLanguages, enabled = !state.isListening) {
                Text("Invertir idiomas")
            }
            Button(
                enabled = !state.isStopping,
                onClick = {
                    if (state.isListening) viewModel.stop()
                    else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
                        viewModel.start()
                    else permission.launch(Manifest.permission.RECORD_AUDIO)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (state.isStopping) "Finalizando…" else if (state.isListening) "Detener" else "Iniciar traducción") }
            Text(state.status)
            TranslationTextPanel(
                title = "Texto escuchado",
                languageTag = state.sourceTag,
                text = state.heardText.ifBlank {
                    if (state.isListening) {
                    "Escuchando en ${state.sourceTag}…"
                    } else {
                    "El texto reconocido aparecerá aquí…"
                    }
                },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
            TranslationTextPanel(
                title = "Traducción",
                languageTag = state.targetTag,
                text = state.translatedText.ifBlank { "La traducción aparecerá aquí…" },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            state.error?.let { Text(it) }
        }
    }
}

@Composable
private fun TranslationTextPanel(
    title: String,
    languageTag: String,
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(languageTag, style = MaterialTheme.typography.labelMedium)
            Text(text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
