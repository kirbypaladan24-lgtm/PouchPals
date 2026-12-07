package com.example.expensetracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun ExpenseTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    paletteId: String = "dark_artistic",
    content: @Composable () -> Unit
) {
    val colorScheme = when (paletteId) {
        "dark_cyberpunk" -> darkColorScheme(
            primary = Color(0xFF10B981), // Emerald
            onPrimary = Color.Black,
            primaryContainer = Color(0xFF064E3B),
            onPrimaryContainer = Color(0xFF34D399),
            secondary = Color(0xFF34D399),
            background = Color(0xFF0F172A),
            surface = Color(0xFF1E293B),
            surfaceVariant = Color(0xFF334155),
            onSurface = Color(0xFFF1F5F9),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF334155)
        )
        "dark_midnight" -> darkColorScheme(
            primary = Color(0xFFF43F5E), // Coral / Rose
            onPrimary = Color.White,
            primaryContainer = Color(0xFF4C0519),
            onPrimaryContainer = Color(0xFFFB7185),
            secondary = Color(0xFFFB7185),
            background = Color(0xFF18181B),
            surface = Color(0xFF27272A),
            surfaceVariant = Color(0xFF3F3F46),
            onSurface = Color(0xFFFAFAFA),
            onSurfaceVariant = Color(0xFFA1A1AA),
            outline = Color(0xFF3F3F46)
        )
        "light_pastel" -> lightColorScheme(
            primary = Color(0xFF059669), // Emerald
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD1FAE5),
            onPrimaryContainer = Color(0xFF065F46),
            secondary = Color(0xFF10B981),
            background = Color(0xFFF8FAFC),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFF1F5F9),
            onSurface = Color(0xFF0F172A),
            onSurfaceVariant = Color(0xFF64748B),
            outline = Color(0xFFCBD5E1)
        )
        "light_rose" -> lightColorScheme(
            primary = Color(0xFFE11D48), // Rose
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFE4E6),
            onPrimaryContainer = Color(0xFF9F1239),
            secondary = Color(0xFFFB7185),
            background = Color(0xFFFFF1F2),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFFFE4E6),
            onSurface = Color(0xFF1C1917),
            onSurfaceVariant = Color(0xFF78716C),
            outline = Color(0xFFFEE2E2)
        )
        "light_minimal" -> lightColorScheme(
            primary = Color(0xFF2563EB), // Blue
            onPrimary = Color.White,
            primaryContainer = Color(0xFFDBEAFE),
            onPrimaryContainer = Color(0xFF1E40AF),
            secondary = Color(0xFF3B82F6),
            background = Color(0xFFF8FAFC),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFF1F5F9),
            onSurface = Color(0xFF0F172A),
            onSurfaceVariant = Color(0xFF64748B),
            outline = Color(0xFFCBD5E1)
        )
        else -> { // dark_artistic (default)
            if (darkTheme) {
                darkColorScheme(
                    primary = WarmCoral,
                    onPrimary = Color.White,
                    primaryContainer = Color(0xFF3D202A),
                    onPrimaryContainer = WarmCoral,
                    secondary = ElectricTeal,
                    background = DarkBackground,
                    surface = DarkSurface,
                    surfaceVariant = DarkSurfaceVariant,
                    onSurface = Color(0xFFF3F4F6),
                    onSurfaceVariant = Color(0xFF9CA3AF),
                    outline = DarkGlassBorder
                )
            } else {
                lightColorScheme(
                    primary = WarmCoral,
                    onPrimary = Color.White,
                    primaryContainer = Color(0xFFFFECEB),
                    onPrimaryContainer = Color(0xFF991B1B),
                    secondary = ElectricTeal,
                    background = LightBackground,
                    surface = LightSurface,
                    surfaceVariant = LightSurfaceVariant,
                    onSurface = Color(0xFF1F2937),
                    onSurfaceVariant = Color(0xFF6B7280),
                    outline = LightBorder
                )
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
