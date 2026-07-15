package com.sentinel.shield.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Cyan500 = Color(0xFF00BCD4)
val Cyan400 = Color(0xFF26C6DA)
val Cyan700 = Color(0xFF0097A7)
val Blue500 = Color(0xFF3F51B5)
val Blue600 = Color(0xFF303F9F)
val Purple500 = Color(0xFF9C27B0)
val Purple600 = Color(0xFF7B1FA2)
val Pink500 = Color(0xFFE91E63)
val Red500 = Color(0xFFF44336)
val Red700 = Color(0xFFD32F2F)
val Green500 = Color(0xFF4CAF50)
val Green700 = Color(0xFF388E3C)
val Orange500 = Color(0xFFFF9800)
val Yellow500 = Color(0xFFFFEB3B)

val DarkBg = Color(0xFF0D0D1A)
val DarkSurface = Color(0xFF1A1A2E)
val DarkCard = Color(0xFF16213E)
val DarkNav = Color(0xFF0F0F1F)

private val DarkColorScheme = darkColorScheme(
    primary = Cyan500,
    secondary = Purple500,
    tertiary = Blue500,
    background = DarkBg,
    surface = DarkSurface,
    surfaceVariant = DarkCard,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFFE0E0E0),
    onSurface = Color(0xFFE0E0E0),
    error = Red500,
    onError = Color.White,
    outline = Color(0xFF2A2A3E)
)

@Composable
fun SentinelShieldTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography(),
        content = content
    )
}
