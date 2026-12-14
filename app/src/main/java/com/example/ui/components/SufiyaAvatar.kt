package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberSpark
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.DarkCarbon
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AIState
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SufiyaAvatar(
    aiState: AIState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_pulse")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (aiState) {
                    AIState.LISTENING -> 800
                    AIState.THINKING -> 600
                    AIState.SPEAKING -> 450
                    else -> 2200
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (aiState) {
                    AIState.THINKING -> 2000
                    AIState.SPEAKING -> 3500
                    else -> 12000
                },
                easing = LinearEasing
            )
        ),
        label = "orbital_rotation"
    )

    val ballRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing)
        ),
        label = "blue_ball_rotation"
    )

    val primaryRingColor = when (aiState) {
        AIState.LISTENING -> NeonCyan
        AIState.THINKING -> AmberSpark
        AIState.SPEAKING -> CyberMagenta
        AIState.ERROR -> Color(0xFFFF4B6E)
        AIState.IDLE -> NeonCyan
    }

    val secondaryRingColor = when (aiState) {
        AIState.LISTENING -> CyberMagenta
        AIState.THINKING -> NeonCyan
        AIState.SPEAKING -> AmberSpark
        AIState.ERROR -> Color(0xFFFF8A9E)
        AIState.IDLE -> CyberMagenta
    }

    Column(
        modifier = modifier
            .testTag("sufiya_avatar_widget")
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(112.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.sufiya_orb),
                contentDescription = "Sufiya AI avatar",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .size(92.dp)
                    .rotate(ballRotation)
            )


        }
    }
}


@Composable
fun SufiyaStatusBadge(
    aiState: AIState,
    modifier: Modifier = Modifier
) {
    val primaryRingColor = when (aiState) {
        AIState.LISTENING -> NeonCyan
        AIState.THINKING -> AmberSpark
        AIState.SPEAKING -> CyberMagenta
        AIState.ERROR -> Color(0xFFFF4B6E)
        AIState.IDLE -> NeonCyan
    }
    Spacer(modifier = Modifier.height(14.dp))
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .background(
                    color = primaryRingColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = primaryRingColor.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            val (icon, label) = when (aiState) {
                AIState.LISTENING -> Pair(Icons.Default.Mic, "Listening to you…")
                AIState.THINKING -> Pair(Icons.Default.Psychology, "Sufiya is thinking…")
                AIState.SPEAKING -> Pair(Icons.Default.GraphicEq, "Speaking…")
                AIState.ERROR -> Pair(Icons.Default.AutoAwesome, "Connection Notice")
                AIState.IDLE -> Pair(Icons.Default.AutoAwesome, "Sufiya AI • Ready")
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = primaryRingColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )
        }
    }
}
