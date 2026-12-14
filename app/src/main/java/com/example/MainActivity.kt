package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CreateImageScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VoiceCallScreen
import com.example.ui.screens.WriteScreen
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.SufiyaTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.SufiyaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SufiyaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepObsidian
                ) {
                    SufiyaApp()
                }
            }
        }
    }
}

@Composable
fun SufiyaApp(viewModel: SufiyaViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Crossfade(targetState = uiState.currentScreen, label = "screen_transition") { screen ->
        when (screen) {
            AppScreen.HOME -> {
                HomeScreen(
                    aiState = uiState.aiState,
                    onNavigateToChat = { viewModel.navigateTo(AppScreen.CHAT) },
                    onNavigateToSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                    onNavigateToImage = { viewModel.navigateTo(AppScreen.IMAGE) },
                    onNavigateToWrite = { viewModel.navigateTo(AppScreen.WRITE) },
                        onNavigateToVoice = { viewModel.toggleSpeechRecognition(); viewModel.navigateTo(AppScreen.VOICE) }
                )
            }
            AppScreen.WRITE -> {
                WriteScreen(
                    onNavigateBack = { viewModel.navigateTo(AppScreen.HOME) },
                    onGenerate = { prompt, task, callback ->
                        viewModel.generateWriting(prompt, task, callback)
                    }
                )
            }
            AppScreen.IMAGE -> {
                CreateImageScreen(
                    uiState = uiState,
                    onGenerateImage = viewModel::createOrEditImage,
                    onNavigateBack = { viewModel.navigateTo(AppScreen.HOME) }
                )
            }
            AppScreen.CHAT -> {
                ChatScreen(
                    uiState = uiState,
                    onInputTextChanged = viewModel::onInputTextChanged,
                    onSendMessage = viewModel::sendMessage,
                    onToggleSpeechRecognition = viewModel::toggleSpeechRecognition,
                    onSpeakMessage = viewModel::speakMessage,
                    onStopSpeaking = viewModel::stopSpeaking,
                    onNavigateToSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                    onNavigateToHome = { viewModel.navigateTo(AppScreen.HOME) },
                    onNavigateToVoice = { viewModel.navigateTo(AppScreen.VOICE) }
                )
            }
            AppScreen.VOICE -> {
                VoiceCallScreen(
                    aiState = uiState.aiState,
                    isListening = uiState.isListening,
                    isSpeaking = uiState.isSpeaking,
                    onMuteToggle = viewModel::toggleVoiceMute,
                    onEndCall = {
                        viewModel.endVoiceSession()
                        viewModel.navigateTo(AppScreen.CHAT)
                    },
                    onMinimize = { viewModel.navigateTo(AppScreen.CHAT) }
                )
            }
            AppScreen.SETTINGS -> {
                SettingsScreen(
                    uiState = uiState,
                    onLanguageSelected = viewModel::setLanguage,
                    onPersonaToneSelected = viewModel::setPersonaTone,
                    onToggleAutoSpeak = viewModel::toggleAutoSpeak,
                    onClearHistory = viewModel::clearHistory,
                    onSaveApiKey = viewModel::saveApiKey,
                    onSelectVoice = viewModel::selectVoice,
                    onNavigateBack = { viewModel.navigateTo(AppScreen.HOME) }
                )
            }
        }
    }
}
