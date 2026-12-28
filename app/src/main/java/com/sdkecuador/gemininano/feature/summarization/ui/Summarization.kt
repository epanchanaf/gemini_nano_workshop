package com.sdkecuador.gemininano.feature.summarization.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sdkecuador.gemininano.ui.components.FeatureTopBar
import com.sdkecuador.gemininano.ui.components.GenerationStatus
import com.sdkecuador.gemininano.ui.components.InputLimitInfo
import com.sdkecuador.gemininano.data.genai.model.AiInputLimits
import com.sdkecuador.gemininano.data.genai.model.estimatedTokenCount

internal val summaryExampleText = """
    A neighborhood library began a small lending program for tools after residents said they
    could not justify buying equipment for occasional repairs. Volunteers collected donated
    drills, ladders, and garden supplies, then inspected each item before adding it to a simple
    catalog. Members could borrow tools for one week and attend short safety lessons on Saturday
    mornings. The program started with twenty tools and a single cabinet near the front desk,
    but demand grew quickly during the first month. Families used the equipment to repair
    bicycles, build shelves, and improve shared outdoor spaces. Staff recorded each loan so they
    could see which items were useful and which needed maintenance.

    The library partnered with a nearby school to create a community garden beside the building.
    Students planned raised beds and measured sunlight throughout the day. Older residents shared
    advice about seasonal planting while local businesses donated soil and seeds. By spring the
    garden produced lettuce, herbs, and tomatoes. Volunteers distributed part of the harvest
    through a food pantry and used the rest in cooking workshops. The project gave students
    practical experience with measurements, budgeting, and teamwork. It also brought people who
    had never visited the library into its reading rooms.

    There were challenges as the project expanded. Some tools came back late, and the garden
    needed watering during school holidays. The library responded by adding reminder messages
    and inviting residents to sign up for short watering shifts. A small grant paid for
    replacement parts and weather-resistant storage. Staff also posted clear instructions in
    several languages so new volunteers could participate without needing a long introduction.
    After six months, the library surveyed participants and learned that most valued the chance
    to meet neighbors as much as the equipment itself.

    The organizers decided to keep the program modest while improving reliability. They
    scheduled routine inspections for popular tools and created a public calendar for garden
    tasks. They also reserved a few spaces in every workshop for people who had never attended
    before. By focusing on practical support and shared responsibility, the library turned a
    simple lending idea into a lasting community project.
""".trimIndent()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummarizationScreen(
    onBack: () -> Unit,
    viewModel: SummarizationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    if (state.summary.isNotBlank()) {
        ModalBottomSheet(
            onDismissRequest = viewModel::clearSummary,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Resumen", style = MaterialTheme.typography.headlineSmall)
                Text(state.summary, style = MaterialTheme.typography.bodyLarge)
                Button(
                    onClick = viewModel::clearSummary,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Cerrar")
                }
            }
        }
    }

    SummarizationContent(
        state = state,
        onInputChange = viewModel::onInputChange,
        onLoadExample = { viewModel.onInputChange(summaryExampleText) },
        onSummarize = viewModel::summarize,
        onBack = onBack
    )
}

@Composable
private fun SummarizationContent(
    state: SummarizationState,
    onInputChange: (String) -> Unit,
    onLoadExample: () -> Unit,
    onSummarize: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(topBar = { FeatureTopBar("Resumen de texto", onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Escribe o pega un artículo en inglés de al menos 400 caracteres y hasta 4 000 tokens estimados:",
                style = MaterialTheme.typography.bodyLarge
            )

            OutlinedTextField(
                value = state.input,
                onValueChange = { candidate ->
                    if (candidate.estimatedTokenCount() <= AiInputLimits.MAX_SUMMARY_TOKENS) {
                        onInputChange(candidate)
                    }
                },
                placeholder = { Text("Pega o escribe el artículo aquí...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                enabled = !state.isLoading && !state.isDownloadingModel,
                isError = state.errorMessage != null,
                trailingIcon = if (state.input.isNotBlank() && !state.isLoading) {
                    {
                        IconButton(onClick = { onInputChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar texto")
                        }
                    }
                } else {
                    null
                }
            )

            InputLimitInfo(
                currentEstimatedTokens = state.input.estimatedTokenCount(),
                maximumTokens = AiInputLimits.MAX_SUMMARY_TOKENS,
                description = "ML Kit requiere al menos 400 caracteres"
            )

            GenerationStatus(
                isLoading = state.isLoading,
                errorMessage = state.errorMessage,
                downloadProgress = state.downloadProgress.takeIf { state.isDownloadingModel }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onLoadExample,
                    enabled = !state.isLoading && !state.isDownloadingModel
                ) {
                    Text("Cargar ejemplo")
                }
                Button(
                    onClick = onSummarize,
                    enabled = state.input.trim().length >= AiInputLimits.MIN_SUMMARY_CHARACTERS &&
                        !state.isLoading &&
                        !state.isDownloadingModel
                ) {
                    Text(state.actionButtonLabel)
                }
            }
        }
    }
}
