package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DarkCarbon
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AppLanguage

@Composable
fun LanguageSwitcher(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val languages = listOf(
        Pair(AppLanguage.ENGLISH, "English"),
        Pair(AppLanguage.HINDI, "हिंदी"),
        Pair(AppLanguage.BANGLA, "Bangla")
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(DarkCarbon)
            .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
            .padding(3.dp)
            .testTag("language_switcher"),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        languages.forEach { (lang, label) ->
            val isSelected = selectedLanguage == lang
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) NeonCyan else Color.Transparent,
                label = "lang_bg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) DeepObsidian else TextSecondary,
                label = "lang_text"
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .clickable { onLanguageSelected(lang) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("lang_option_${lang.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = textColor,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}
