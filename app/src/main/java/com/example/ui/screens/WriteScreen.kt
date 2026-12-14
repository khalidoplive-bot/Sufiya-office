package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.NeonCyan

@Composable
fun WriteScreen(
    onNavigateBack: () -> Unit,
    onGenerate: (String, String, (String) -> Unit) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val tasks = listOf(
        "AI Writer", "Email / Message", "Summarize",
        "Translate", "Grammar Fix", "Ideas", "Social Content", "Code"
    )
    var selectedTask by remember { mutableStateOf("AI Writer") }
    var prompt by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    BackHandler { onNavigateBack() }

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
            .background(Color(0x44301835))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = NeonCyan)
            }
            Column {
                Text("SUFIYA WRITE", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Your AI writing studio", color = NeonCyan, fontSize = 12.sp)
            }
        }

        Text("Choose a writing tool", color = Color.White, fontWeight = FontWeight.SemiBold)
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            tasks.chunked(2).forEach { rowTasks ->
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    rowTasks.forEach { task ->
                        val chosen = task == selectedTask
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (chosen) Color(0x3338DFFF) else Color(0x18101820)
                                )
                                .border(
                                    1.dp,
                                    if (chosen) NeonCyan else CyberMagenta.copy(alpha = 0.45f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedTask = task }
                                .padding(horizontal = 8.dp, vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(task, color = if (chosen) NeonCyan else Color.White, fontSize = 12.sp)
                        }
                    }
                    if (rowTasks.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("What should Sufiya write?") },
            placeholder = { Text("Describe your topic, paste text, or explain your task...") },
            minLines = 4,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = CyberMagenta.copy(alpha = 0.65f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = NeonCyan,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = NeonCyan
            )
        )

        Button(
            onClick = {
                if (prompt.isNotBlank() && !loading) {
                    loading = true
                    result = ""
                    onGenerate(prompt.trim(), selectedTask) {
                        result = it
                        loading = false
                    }
                }
            },
            enabled = prompt.isNotBlank() && !loading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF153747)),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = NeonCyan,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(10.dp))
                Text("Writing...", color = Color.White)
            } else {
                Icon(Icons.Default.Edit, null, tint = NeonCyan)
                Spacer(Modifier.width(8.dp))
                Text("Generate with AI", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        if (result.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(Color(0x222A8DFF), Color(0x22FF2A9D))))
                    .border(1.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Your result", color = NeonCyan, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = {
                        clipboardManager.setText(AnnotatedString(result))
                    }) {
                        Icon(Icons.Default.ContentCopy, "Copy result", tint = NeonCyan)
                    }
                }
                Text(result, color = Color.White, fontSize = 14.sp)
                Text(
                    "Select and copy the text above if needed.",
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        }
    }
}
