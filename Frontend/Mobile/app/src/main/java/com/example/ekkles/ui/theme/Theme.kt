package com.example.ekkles.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode(val label: String) {
    CLARO("Claro"),
    ESCURO("Escuro"),
    AMOLED("AMOLED")
}

enum class AppAccent(val label: String, val colorLight: Color, val colorDark: Color) {
    PRETO_PB("Preto P&B", Color(0xFF111111), Color(0xFFF4F4F5)),
    OLIVA("Verde Oliva", Color(0xFF3F4E2C), Color(0xFFA3B88C)),
    AZUL("Azul", Color(0xFF1D4ED8), Color(0xFF60A5FA)),
    ROXO("Roxo", Color(0xFF6D28D9), Color(0xFFA78BFA)),
    LARANJA("Laranja", Color(0xFFC2410C), Color(0xFFFB923C)),
    VINHO("Vinho", Color(0xFF881337), Color(0xFFF43F5E)),
    PETROLEO("Verde Petróleo", Color(0xFF115E59), Color(0xFF2DD4BF))
}

@Composable
fun EkklesTheme(
    themeMode: AppThemeMode = AppThemeMode.CLARO,
    accent: AppAccent = AppAccent.PRETO_PB,
    content: @Composable () -> Unit
) {
    val isDark = themeMode != AppThemeMode.CLARO
    val primaryColor = if (isDark) accent.colorDark else accent.colorLight
    val onPrimaryColor = if (isDark) Color(0xFF0A0A0A) else Color.White

    val colorScheme = when (themeMode) {
        AppThemeMode.CLARO -> lightColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            background = Color(0xFFFFFFFF),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFF4F4F5),
            onBackground = Color(0xFF111111),
            onSurface = Color(0xFF111111),
            onSurfaceVariant = Color(0xFF6B7280),
            outlineVariant = Color(0xFFE5E7EB),
            error = Color(0xFFDC2626),
            errorContainer = Color(0xFFFEF2F2),
            onErrorContainer = Color(0xFFB91C1C)
        )
        AppThemeMode.ESCURO -> darkColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            background = Color(0xFF121214),
            surface = Color(0xFF18181B),
            surfaceVariant = Color(0xFF27272A),
            onBackground = Color(0xFFF4F4F5),
            onSurface = Color(0xFFF4F4F5),
            onSurfaceVariant = Color(0xFFA1A1AA),
            outlineVariant = Color(0xFF2E2E32),
            error = Color(0xFFF87171),
            errorContainer = Color(0xFF450A0A),
            onErrorContainer = Color(0xFFFCA5A5)
        )
        AppThemeMode.AMOLED -> darkColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            background = Color(0xFF000000),
            surface = Color(0xFF09090B),
            surfaceVariant = Color(0xFF18181B),
            onBackground = Color(0xFFFFFFFF),
            onSurface = Color(0xFFFFFFFF),
            onSurfaceVariant = Color(0xFF9CA3AF),
            outlineVariant = Color(0xFF27272A),
            error = Color(0xFFF87171),
            errorContainer = Color(0xFF450A0A),
            onErrorContainer = Color(0xFFFCA5A5)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}