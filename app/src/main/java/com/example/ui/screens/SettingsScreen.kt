package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.AmberSpark
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.DarkCarbon
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.viewmodel.AppLanguage
import com.example.viewmodel.SufiyaUiState

@Composable
fun SettingsScreen(
    uiState: SufiyaUiState,
    onLanguageSelected: (AppLanguage) -> Unit,
    onPersonaToneSelected: (String) -> Unit,
    onToggleAutoSpeak: () -> Unit,
    onClearHistory: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onSelectVoice: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    // Hardware back handler
    BackHandler {
        onNavigateBack()
    }

    var showClearConfirmDialog by remember { mutableStateOf(false) }
    val isApiKeyPresent = BuildConfig.GEMINI_API_KEY.isNotBlank() && BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY"

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = {
                Text(
                    text = "Clear All Messages?",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will erase your full conversation history with Sufiya stored on your Infinix GT 30. This cannot be undone.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    modifier = Modifier.testTag("confirm_clear_button")
                ) {
                    Text("Clear All", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showClearConfirmDialog = false }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkCarbon,
            shape = RoundedCornerShape(16.dp)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.settings_pink_blur),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("settings_screen_scaffold"),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(ElevatedSurface)
                        .border(1.dp, BorderSubtle, CircleShape)
                        .testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "Sufiya Settings",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Customize persona, voice & languages",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Section 1: Language Preference
            SettingsSectionHeader(title = "CONVERSATION LANGUAGE", icon = Icons.Default.Language)

            val languages = listOf(
                Triple(AppLanguage.BANGLA, "বাংলা (Bangla)", "Bangla language"),
                Triple(AppLanguage.HINDI, "हिंदी (Hindi)", "Natural conversational Hindi in Devanagari script"),
                Triple(AppLanguage.ENGLISH, "English", "Clear and expressive global English")
            )

            languages.forEach { (lang, title, desc) ->
                val isSelected = uiState.currentLanguage == lang
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable { onLanguageSelected(lang) }
                        .testTag("settings_lang_${lang.name.lowercase()}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0x66FF5FA2) else Color(0x55301835)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) NeonCyan else BorderSubtle
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                color = if (isSelected) NeonCyan else TextPrimary,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = desc,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = NeonCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 2: Persona Tone
            SettingsSectionHeader(title = "SUFIYA PERSONA TONE", icon = Icons.Default.Psychology)

            val personaTones = listOf(
                Pair("FRIENDLY", "Warm & Supportive (Default)"),
                Pair("PLAYFUL", "Playful, Witty & Teasing"),
                Pair("CYBERPUNK", "Cyberpunk & Infinix GT Gaming Vibe"),
                Pair("PROFESSIONAL", "Crisp & Professional")
            )

            personaTones.forEach { (toneKey, toneLabel) ->
                val isSelected = uiState.personaTone == toneKey
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable { onPersonaToneSelected(toneKey) }
                        .testTag("persona_tone_${toneKey.lowercase()}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0x66FF5FA2) else Color(0x55301835)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) CyberMagenta else BorderSubtle
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = toneLabel,
                            color = if (isSelected) CyberMagenta else TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = CyberMagenta,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 3: Voice Options
            SettingsSectionHeader(title = "VOICE INTERACTION", icon = Icons.Default.RecordVoiceOver)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x55301835)),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-speak Sufiya's replies",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Automatically read out responses using Text-to-Speech",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    Switch(
                        checked = uiState.isAutoSpeakEnabled,
                        onCheckedChange = { onToggleAutoSpeak() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeonCyan,
                            checkedTrackColor = ElevatedSurface,
                            uncheckedThumbColor = TextTertiary,
                            uncheckedTrackColor = DarkCarbon
                        ),
                        modifier = Modifier.testTag("auto_speak_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.availableVoices.isNotEmpty()) {
                var showVoiceChoices by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x55301835)),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Choose Sufiya voice",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showVoiceChoices = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.selectedVoiceName.ifBlank { "Select installed voice" },
                                color = NeonCyan
                            )
                        }
                        if (showVoiceChoices) {
                            AlertDialog(
                                onDismissRequest = { showVoiceChoices = false },
                                title = { Text("Select voice") },
                                text = {
                                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                        uiState.availableVoices.forEach { voiceName ->
                                            OutlinedButton(
                                                onClick = {
                                                    onSelectVoice(voiceName)
                                                    showVoiceChoices = false
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(voiceName)
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    Button(onClick = { showVoiceChoices = false }) {
                                        Text("Close")
                                    }
                                }
                            )
                        }
                    }
                }
            }

            
                
                // Name + Speed Setting
                val ctx = LocalContext.current
                var myName by remember { mutableStateOf("") }
                var mySpeed by remember { mutableStateOf(1.0f) }
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0x55301835)), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "TERI PEHCHAN", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = myName, onValueChange = { myName = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Tera naam likh") })
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { com.example.data.SufiyaBrain.saveName(ctx, myName) }, modifier = Modifier.fillMaxWidth()) { Text("Naam Yaad Rakho") }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "BOLNE KI SPEED: " + mySpeed.toString() + "x", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf(0.7f, 1.0f, 1.3f, 1.6f).forEach { s ->
                                Button(onClick = { mySpeed = s; com.example.data.SufiyaBrain.saveSpeed(ctx, s); com.example.data.voice.EdgeTtsService.speed = s.toString(); com.example.data.SufiyaBrain.saveSpeedStr(ctx, s.toString()) }, modifier = Modifier.weight(1f).padding(2.dp), colors = ButtonDefaults.buttonColors(containerColor = if (mySpeed == s) NeonCyan else Color(0xFF2A1A3A))) { Text(text = s.toString() + "x", fontSize = 11.sp) }
                            }
                        }
                    }
                }
                // Emotion Setting
                var selectedEmotion by remember { mutableStateOf(com.example.data.voice.EdgeTtsService.emotion) }
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0x55301835)), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "VOICE EMOTION", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        val emotions = listOf("soft","happy","excited","sad","angry","cute")
                        emotions.chunked(3).forEach { row ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                row.forEach { e ->
                                    Button(onClick = { selectedEmotion = e; com.example.data.voice.EdgeTtsService.emotion = e; com.example.data.SufiyaBrain.saveEmotion(ctx, e) }, modifier = Modifier.weight(1f).padding(2.dp), colors = ButtonDefaults.buttonColors(containerColor = if (selectedEmotion == e) NeonCyan else Color(0xFF2A1A3A))) { Text(text = e, fontSize = 11.sp) }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
                // Section 4: Gemini API Configuration
            SettingsSectionHeader(title = "GEMINI INTELLIGENCE", icon = Icons.Default.Key)
            var customApiKey by remember { mutableStateOf("") }
            val uriHandler = LocalUriHandler.current

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x55301835)),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isApiKeyPresent) NeonCyan else AmberSpark)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isApiKeyPresent) "Default Gemini key configured" else "Add your Gemini API key",
                            color = if (isApiKeyPresent) NeonCyan else AmberSpark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Enter your own key to use your Gemini quota. The key is stored in this app on this device.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customApiKey,
                        onValueChange = { customApiKey = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Gemini API key") },
                        placeholder = { Text("Paste key here") },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = Color(0xFFFF80C0),
                            unfocusedBorderColor = Color(0x99FF80C0),
                            focusedLabelColor = Color(0xFFFFB3DA),
                            cursorColor = NeonCyan
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onSaveApiKey(customApiKey.trim())
                            customApiKey = ""
                        },
                        enabled = customApiKey.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xB84D1748),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Save API Key", color = Color.White)
                    }

                    Text(
                        text = "Leave the field empty to keep the saved key unchanged.",
                        color = TextTertiary,
                        fontSize = 11.sp
                    )

                    Text(
                        text = "Create a new Gemini API key ↗",
                        color = NeonCyan,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable {
                                uriHandler.openUri("https://aistudio.google.com/app/apikey")
                            }
                            .padding(vertical = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            // Section 5: Device & Storage Management
            SettingsSectionHeader(title = "GEMINI INTELLIGENCE", icon = Icons.Default.Key)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x55301835)),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isApiKeyPresent) NeonCyan else AmberSpark)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isApiKeyPresent) "Gemini API Connected" else "API Key Pending",
                            color = if (isApiKeyPresent) NeonCyan else AmberSpark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isApiKeyPresent) {
                            "Powered by gemini-2.0-flash with secure server-injected credentials."
                        } else {
                            "To enable live Gemini answers, configure your GEMINI_API_KEY in the Secrets panel in AI Studio. The app automatically picks it up."
                        },
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 5: Device & Storage Management
            SettingsSectionHeader(title = "DEVICE & STORAGE", icon = Icons.Default.PhoneAndroid)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x55301835)),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Target Device: Infinix GT 30",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Android 16 • Room Database: ${uiState.messages.size} messages cached",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { showClearConfirmDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clear_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear Conversation History")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NeonCyan,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            color = NeonCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}
