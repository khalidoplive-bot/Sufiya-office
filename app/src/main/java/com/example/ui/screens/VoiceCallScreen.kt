package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AIState

@Composable
fun VoiceCallScreen(
    aiState: AIState,
    isListening: Boolean,
    isSpeaking: Boolean,
    onMuteToggle: () -> Unit,
    onEndCall: () -> Unit,
    onMinimize: () -> Unit
) {
    var muted by remember { mutableStateOf(false) }
    val transition = rememberInfiniteTransition(label = "orb")
    val pulse by transition.animateFloat(
        0.92f, 1.08f,
        infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.settings_pink_blur),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.18f))
        )
        Box(
            Modifier.fillMaxSize().padding(24.dp)
        ) {
        IconButton(onClick = onMinimize, modifier = Modifier.align(Alignment.TopStart)) {
            Icon(Icons.Default.KeyboardArrowDown, "Minimize call", tint = Color.White)
        }

        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("sufiya", color = Color.White, fontSize = 30.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                when {
                    isSpeaking -> "sufiya is speaking..."
                    aiState == AIState.THINKING -> "sufiya is thinking..."
                    muted -> "Microphone muted"
                    isListening -> "I'm listening..."
                    else -> "Your personal AI companion"
                },
                color = Color(0xFFE7CCFF),
                fontSize = 16.sp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Keeps listening if you leave this screen",
                color = Color.LightGray,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(55.dp))

            Box(
                Modifier.size(240.dp).scale(pulse)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFB8F5FF), Color(0xFF548BFF), Color(0xFF7B35D5), Color(0xFF241038))
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.size(140.dp).background(
                        Brush.radialGradient(
                            listOf(Color(0xFFECFCFF), Color(0xFF579DFF), Color(0xFF6840C8))
                        ),
                        CircleShape
                    )
                )
            }

            Spacer(Modifier.height(65.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier.size(62.dp).background(Color.White.copy(alpha = 0.16f), CircleShape)
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minimize call", tint = Color.White)
                }
                FilledIconButton(
                    onClick = onEndCall,
                    modifier = Modifier.size(72.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFE53955))
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = "End call", tint = Color.White)
                }
                IconButton(
                    onClick = { muted = muted.not(); onMuteToggle() },
                    modifier = Modifier.size(62.dp).background(Color.White.copy(alpha = 0.16f), CircleShape)
                ) {
                    Icon(
                        if (muted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = if (muted) "Unmute" else "Mute",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
}
