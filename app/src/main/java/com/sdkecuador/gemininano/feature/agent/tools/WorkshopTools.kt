package com.sdkecuador.gemininano.feature.agent.tools

import androidx.appfunctions.AppFunctionAccessLevel
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import androidx.appfunctions.ExperimentalAppFunctionsApi
import androidx.appfunctions.metadata.AppFunctionMetadata
import androidx.annotation.RequiresApi

/** Herramienta de solo lectura que demuestra una llamada real desde AgentRunner. */
@AppFunctionServiceEntryPoint(
    serviceName = "WorkshopToolsService",
    appFunctionXmlFileName = "workshop_tools"
)
@RequiresApi(36)
abstract class WorkshopTools : AppFunctionService() {
    /** Consulta las capacidades que ofrece esta aplicación de demostración. */
    @OptIn(ExperimentalAppFunctionsApi::class)
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    @AppFunctionAccessLevel(
        level = AppFunctionMetadata.ACCESS_LEVEL_SELF,
        isCompatEnforcementEnabled = true
    )
    suspend fun list_capabilities(): String =
        "Prompt, flujos agénticos, embeddings, reconocimiento de voz, traducción de voz, " +
            "texto a voz, descripción de imágenes, resumen, corrección y reescritura."
}
