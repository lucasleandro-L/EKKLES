package com.example.ekkles.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode { CLARO, ESCURO, AMOLED }

enum class AppAccent(val label: String, val color: Color) {
    INDIGO("Índigo EKKLES", Color(0xFF4F46E5)),
    ESMERALDA("Esmeralda", Color(0xFF10B981)),
    AMBAR("Âmbar", Color(0xFFF59E0B)),
    ROXO("Roxo", Color(0xFF8B5CF6)),
    AZUL("Azul Royal", Color(0xFF2563EB))
}

@Composable
fun EKKLESTheme(
    themeMode: AppThemeMode = AppThemeMode.ESCURO,
    accent: AppAccent = AppAccent.INDIGO,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.CLARO -> lightColorScheme(
            primary = accent.color,
            onPrimary = Color.White,
            background = Color(0xFFF8FAFC),
            surface = Color.White,
            surfaceVariant = Color(0xFFF1F5F9),
            onBackground = Color(0xFF0F172A),
            onSurface = Color(0xFF0F172A),
            onSurfaceVariant = Color(0xFF64748B),
            outline = Color(0xFFE2E8F0)
        )
        AppThemeMode.ESCURO -> darkColorScheme(
            primary = accent.color,
            onPrimary = Color.White,
            background = Color(0xFF0F172A),
            surface = Color(0xFF1E293B),
            surfaceVariant = Color(0xFF334155),
            onBackground = Color(0xFFF8FAFC),
            onSurface = Color(0xFFF8FAFC),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF334155)
        )
        AppThemeMode.AMOLED -> darkColorScheme(
            primary = accent.color,
            onPrimary = Color.White,
            background = Color(0xFF000000),
            surface = Color(0xFF0D0D0D),
            surfaceVariant = Color(0xFF1A1A1A),
            onBackground = Color(0xFFFFFFFF),
            onSurface = Color(0xFFFFFFFF),
            onSurfaceVariant = Color(0xFFA1A1AA),
            outline = Color(0xFF262626)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}