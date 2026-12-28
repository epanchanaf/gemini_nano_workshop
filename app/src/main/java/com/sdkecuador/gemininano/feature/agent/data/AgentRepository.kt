package com.sdkecuador.gemininano.feature.agent.data

import android.content.Context
import android.os.Build
import com.google.mlkit.genai.agent.Agent
import com.google.mlkit.genai.agent.AgentEvent
import com.google.mlkit.genai.agent.AgentRunner
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Content
import com.sdkecuador.gemininano.feature.agent.tools.WorkshopToolsService
import com.sdkecuador.gemininano.data.genai.client.GenAiClientFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect

@ViewModelScoped
class AgentRepository @Inject constructor(
    @ApplicationContext context: Context,
    clientFactory: GenAiClientFactory
) : AutoCloseable {
    private val model = clientFactory.createGenerativeModel()
    private val runner = AgentRunner(
        context,
        Agent.builder()
            .setName("Asistente del taller")
            .setInstructions(
                "Responde en español. Usa la herramienta list_capabilities cuando te pregunten " +
                    "qué capacidades tiene esta aplicación. No inventes acciones ni datos."
            )
            .apply {
                if (Build.VERSION.SDK_INT >= 36) {
                    addAppFunctionIds(WorkshopToolsService.FUNCTION_ID_LIST_CAPABILITIES)
                }
            }
            .setMaxTurns(4)
            .build()
    )
    private val session = runner.getOrCreateSession("workshop_agent")

    suspend fun prepare(onStatus: (String) -> Unit) {
        when (model.checkStatus()) {
            FeatureStatus.AVAILABLE -> Unit
            FeatureStatus.DOWNLOADABLE -> {
                onStatus("Descargando modelo de Gemini Nano…")
                model.download().collect()
                check(model.checkStatus() == FeatureStatus.AVAILABLE) {
                    "El modelo todavía no está disponible."
                }
            }
            else -> error("El agente no está disponible en este dispositivo.")
        }
    }

    fun respond(text: String): Flow<AgentEvent> =
        session.runAsync(Content.builder().text(text).build())

    override fun close() {
        session.close()
        runner.close()
        model.close()
    }
}
