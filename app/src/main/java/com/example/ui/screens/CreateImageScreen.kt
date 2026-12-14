package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.NeonCyan
import com.example.viewmodel.SufiyaUiState
import java.io.ByteArrayOutputStream

@Composable
fun CreateImageScreen(
    uiState: SufiyaUiState,
    onGenerateImage: (String, String?, String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var prompt by remember { mutableStateOf("") }
    var sourceImageBase64 by remember { mutableStateOf<String?>(null) }
    var sourceMimeType by remember { mutableStateOf("image/jpeg") }
    var sourcePreview by remember { mutableStateOf<Uri?>(null) }
    var sourceError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val original = BitmapFactory.decodeStream(stream)
                        ?: throw IllegalArgumentException("Could not read this image.")
                    val scaled = if (original.width > 1536 || original.height > 1536) {
                        val ratio = minOf(1536f / original.width, 1536f / original.height)
                        android.graphics.Bitmap.createScaledBitmap(
                            original,
                            (original.width * ratio).toInt().coerceAtLeast(1),
                            (original.height * ratio).toInt().coerceAtLeast(1),
                            true
                        )
                    } else original
                    val output = ByteArrayOutputStream()
                    scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, output)
                    sourceImageBase64 = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
                    sourceMimeType = "image/jpeg"
                    sourcePreview = uri
                    sourceError = null
                    if (scaled !== original) scaled.recycle()
                    original.recycle()
                } ?: throw IllegalArgumentException("Unable to open selected photo.")
            } catch (e: Exception) {
                sourceError = e.localizedMessage ?: "Unable to read selected photo."
                sourceImageBase64 = null
                sourcePreview = null
            }
        }
    }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "Create Image",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            "Turn your imagination into art",
            color = NeonCyan,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 18.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0x443A164C), Color(0x222A8DFF), Color(0x33100820))
                    )
                )
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.linearGradient(listOf(CyberMagenta, NeonCyan.copy(alpha = 0.8f)))
                    ),
                    RoundedCornerShape(24.dp)
                )
                .padding(16.dp)
        ) {
            Text("Describe your image", color = Color.White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("A futuristic neon city at sunset...", color = Color.LightGray) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    cursorColor = NeonCyan
                )
            )

            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = { photoPicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.8f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (sourceImageBase64 == null) "Upload photo to edit (optional)" else "Change selected photo")
            }

            sourcePreview?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = "Photo selected for editing",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            sourceError?.let {
                Text(it, color = CyberMagenta, fontSize = 12.sp)
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    onGenerateImage(prompt.trim(), sourceImageBase64, sourceMimeType)
                },
                enabled = prompt.isNotBlank() && !uiState.isGeneratingImage,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = DeepObsidian
                )
            ) {
                if (uiState.isGeneratingImage) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = DeepObsidian,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Creating your image...")
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (sourceImageBase64 == null) "Generate Image" else "Edit Image",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        uiState.imageErrorMessage?.let { error ->
            Text(
                error,
                color = CyberMagenta,
                modifier = Modifier.padding(top = 14.dp)
            )
        }

        uiState.generatedImageBase64?.let { base64 ->
            val imageBytes = remember(base64) {
                try {
                    Base64.decode(base64, Base64.DEFAULT)
                } catch (_: IllegalArgumentException) {
                    null
                }
            }
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = NeonCyan)
                Spacer(Modifier.width(8.dp))
                Text("Your creation", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {
                    if (prompt.isNotBlank()) {
                        onGenerateImage(prompt.trim(), sourceImageBase64, sourceMimeType)
                    }
                }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Regenerate", tint = NeonCyan)
                }
            }
            if (imageBytes != null) {
                AsyncImage(
                    model = imageBytes,
                    contentDescription = "Generated image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, NeonCyan.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                )
            } else {
                Text("The returned image could not be displayed.", color = CyberMagenta)
            }
        }
        Spacer(Modifier.height(28.dp))
    }
    }
}
