package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = ChampagneRosePrimary,
    onPrimary = OnChampagneRose,
    primaryContainer = VelvetPlumContainer,
    onPrimaryContainer = OnVelvetPlumContainer,
    secondary = AmberGlowSecondary,
    onSecondary = OnAmberGlow,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = StarlightBlueTertiary,
    onTertiary = OnStarlightBlue,
    tertiaryContainer = StarlightContainer,
    onTertiaryContainer = OnStarlightContainer,
    background = MidnightVelvetBackground,
    onBackground = MoonlitCreamInk,
    surface = DuskPlumSurface,
    onSurface = MoonlitCreamInk,
    surfaceVariant = DuskPlumSurface,
    onSurfaceVariant = MoonlitCreamInk.copy(alpha = 0.78f),
    outline = DuskOutline,
)

private val LightColorScheme = lightColorScheme(
    primary = RosePlumPrimary,
    onPrimary = OnRosePlum,
    primaryContainer = RosePlumContainer,
    onPrimaryContainer = OnRosePlumContainer,
    secondary = BurnishedGoldSecondary,
    onSecondary = OnBurnishedGold,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = DeepIndigoTertiary,
    onTertiary = OnDeepIndigo,
    tertiaryContainer = IndigoContainer,
    onTertiaryContainer = OnIndigoContainer,
    background = ParchmentBackground,
    onBackground = EspressoInk,
    surface = WarmCreamSurface,
    onSurface = EspressoInk,
    surfaceVariant = WarmCreamSurface,
    onSurfaceVariant = EspressoInk.copy(alpha = 0.74f),
    outline = WarmOutline,
)

val DiaryShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun DiaryLockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DiaryShapes,
        content = content,
    )
}
