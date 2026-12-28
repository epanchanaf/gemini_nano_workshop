package com.sdkecuador.gemininano.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sdkecuador.gemininano.feature.home.ui.HomeScreen
import com.sdkecuador.gemininano.feature.prompt.ui.ChatScreen
import com.sdkecuador.gemininano.feature.image_description.ui.ImageDescScreen
import com.sdkecuador.gemininano.feature.proofreading.ui.ProofReadingScreen
import com.sdkecuador.gemininano.feature.rewriting.ui.RewriteScreen
import com.sdkecuador.gemininano.feature.summarization.ui.SummarizationScreen
import com.sdkecuador.gemininano.feature.speech_recognition.ui.SpeechRecognitionScreen
import com.sdkecuador.gemininano.feature.text_to_speech.ui.TextToSpeechScreen
import com.sdkecuador.gemininano.feature.speech_translation.ui.SpeechTranslationScreen
import com.sdkecuador.gemininano.feature.agent.ui.AgentScreen
import com.sdkecuador.gemininano.feature.embeddings.ui.EmbeddingsScreen
import com.sdkecuador.gemininano.feature.info.ui.DeviceInfoScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onNavigate = { feature -> navController.navigate(feature.route) },
                onOpenInfo = { navController.navigate("info") }
            )
        }

        composable("info") { DeviceInfoScreen(onBack = { navController.navigateUp() }) }

        composable(Feature.Summarization.route) {
            SummarizationScreen(onBack = { navController.navigateUp() })
        }

        composable(Feature.Proofreading.route) {
            ProofReadingScreen(onBack = { navController.navigateUp() })
        }

        composable(Feature.Rewrite.route) {
            RewriteScreen(onBack = { navController.navigateUp() })
        }

        composable(Feature.ImageDescription.route) {
            ImageDescScreen(onBack = { navController.navigateUp() })
        }

        composable(Feature.Prompt.route) {
            ChatScreen(onBack = { navController.navigateUp() })
        }

        composable(Feature.Agent.route) {
            AgentScreen(onBack = { navController.navigateUp() })
        }

        composable(Feature.Embeddings.route) {
            EmbeddingsScreen(onBack = { navController.navigateUp() })
        }

        composable(Feature.SpeechRecognition.route) {
            SpeechRecognitionScreen(onBack = { navController.navigateUp() })
        }

        composable(Feature.TextToSpeech.route) {
            TextToSpeechScreen(onBack = { navController.navigateUp() })
        }

        composable(Feature.SpeechTranslation.route) {
            SpeechTranslationScreen(onBack = { navController.navigateUp() })
        }

    }
}
