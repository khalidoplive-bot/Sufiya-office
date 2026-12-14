package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.viewmodel.AppLanguage

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.ChatInputField
import com.example.ui.components.ChatMessageBubble
import com.example.ui.components.SufiyaAvatar
import com.example.ui.components.SufiyaStatusBadge
import com.example.ui.components.GalaxyVideoBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.DarkCarbon
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AppScreen
import com.example.viewmodel.SufiyaUiState

@Composable
fun ChatScreen(
    uiState: SufiyaUiState,
    onInputTextChanged: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onToggleSpeechRecognition: () -> Unit,
    onSpeakMessage: (String, String) -> Unit,
    onStopSpeaking: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToVoice: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    // Permission launcher for RECORD_AUDIO
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onToggleSpeechRecognition()
        } else {
            Toast.makeText(context, "Microphone permission is required for voice chat.", Toast.LENGTH_SHORT).show()
        }
    }

    // Scroll to latest message on update
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("chat_screen_scaffold"),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.settings_pink_blur),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .background(androidx.compose.ui.graphics.Color(0x44301835))
            ) {
            // Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("chat_top_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                onClick = onNavigateToHome,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(androidx.compose.ui.graphics.Color(0x664A2448))
                    .border(1.dp, BorderSubtle, CircleShape)
                    .testTag("home_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Settings Navigation Button
                IconButton(
                    onClick = onNavigateToSettings,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(androidx.compose.ui.graphics.Color(0x664A2448))
                        .border(1.dp, BorderSubtle, CircleShape)
                        .testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Companion Avatar Header
            SufiyaAvatar(
                aiState = uiState.aiState,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val permissionCheck = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    )
                    if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                        if (!uiState.isVoiceSessionActive) {
                            onToggleSpeechRecognition()
                        }
                        onNavigateToVoice()
                    } else {
                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            )
            SufiyaStatusBadge(aiState = uiState.aiState, modifier = Modifier.fillMaxWidth())
            // Suggestion quick chips when chat is young
            if (uiState.messages.size <= 2) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("suggestion_chips_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    val suggestions = when (uiState.currentLanguage) {
                        AppLanguage.HINDI -> listOf(
                            "आज का मौसम कैसा रहेगा?",
                            "मुझे एक अच्छी शायरी सुनाओ",
                            "Infinix GT 30 के फीचर्स बताओ",
                            "कम्प्यूटर साइंस का एक फैक्ट"
                        )
                        AppLanguage.BANGLA -> listOf(
                            "Aaj ka weather kaisa hai?",
                            "Ek zabardast tech tip batao",
                            "Infinix GT 30 gaming performance kaisa hai?",
                            "Mujhe ek motivating thought do"
                        )
                        AppLanguage.ENGLISH -> listOf(
                            "Tell me about Infinix GT 30 specs",
                            "Give me a programming tip",
                            "Explain quantum computing simply",
                            "Recommend a good sci-fi movie"
                        )
                    }

                    items(suggestions) { prompt ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(DarkCarbon)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                                .clickable { onSendMessage(prompt) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("suggestion_chip")
                        ) {
                            Text(
                                text = prompt,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Error notice banner if any
            AnimatedVisibility(visible = uiState.errorMessage != null, enter = fadeIn(), exit = fadeOut()) {
                uiState.errorMessage?.let { error ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("error_notice_card"),
                        colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = error,
                                color = ErrorRed,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            if (!uiState.isVoiceSessionActive) {
                // Text chat is visible only outside voice-call mode.
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("messages_lazy_column"),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
                ) {
                    items(uiState.messages, key = { it.id }) { msg ->
                        ChatMessageBubble(
                            message = msg,
                            onSpeak = onSpeakMessage
                        )
                    }
                }

                // Typed messages stay text-only.
                ChatInputField(
                    inputText = uiState.inputText,
                    onInputChange = onInputTextChanged,
                    onSendMessage = onSendMessage,
                    onMicClick = {
                        val permissionCheck = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        )
                        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                            onToggleSpeechRecognition()
                        } else {
                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    isListening = uiState.isListening,
                    isSpeaking = uiState.isSpeaking,
                    onStopSpeaking = onStopSpeaking
                )
            }
            }
        }
    }
}
