package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.DarkCarbon
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextTertiary

@Composable
fun ChatInputField(
    inputText: String,
    onInputChange: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onMicClick: () -> Unit,
    isListening: Boolean,
    isSpeaking: Boolean,
    onStopSpeaking: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("chat_input_dock"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Text Input Pill
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(DarkCarbon)
                .border(
                    width = 1.dp,
                    color = if (isListening) NeonCyan else BorderSubtle,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (inputText.isEmpty() && !isListening) {
                Text(
                    text = "Message Sufiya…",
                    color = TextTertiary,
                    fontSize = 14.5.sp
                )
            } else if (isListening) {
                Text(
                    text = "Listening… speak now",
                    color = NeonCyan,
                    fontSize = 14.5.sp
                )
            }

            BasicTextField(
                value = inputText,
                onValueChange = onInputChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 100.dp)
                    .testTag("chat_text_input"),
                textStyle = TextStyle(
                    color = TextPrimary,
                    fontSize = 14.5.sp
                ),
                cursorBrush = SolidColor(NeonCyan),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputText.isNotBlank()) {
                            onSendMessage(inputText)
                        }
                    }
                )
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // If speaking, show a stop voice button
        AnimatedVisibility(visible = isSpeaking, enter = fadeIn(), exit = fadeOut()) {
            IconButton(
                onClick = onStopSpeaking,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CyberMagenta.copy(alpha = 0.2f))
                    .border(1.dp, CyberMagenta, CircleShape)
                    .testTag("stop_speaking_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = "Stop speaking",
                    tint = CyberMagenta,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Microphone Button
        IconButton(
            onClick = onMicClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (isListening) NeonCyan else ElevatedSurface)
                .border(
                    width = 1.dp,
                    color = if (isListening) NeonCyan else BorderSubtle,
                    shape = CircleShape
                )
                .testTag("microphone_button")
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = if (isListening) "Stop voice input" else "Voice input",
                tint = if (isListening) DeepObsidian else NeonCyan,
                modifier = Modifier.size(22.dp)
            )
        }

        // Send Button (active when input has text)
        if (inputText.isNotBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { onSendMessage(inputText) },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(NeonCyan)
                    .testTag("send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send message",
                    tint = DeepObsidian,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
