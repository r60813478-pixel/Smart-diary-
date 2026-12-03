package com.example.ui.emojis

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CustomEmojiEntity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class EmojiBaseShape(val label: String) {
    BLOB("Dream Blob"),
    STAR("Starlet"),
    CLOUD("Fluff Cloud"),
    HEART("Gem Heart"),
    CAT("Moon Kitty"),
    GHOST("Cozy Ghost"),
    BOBA("Astral Cup"),
    CRYSTAL("Prism Gem"),
}

enum class EmojiExpression(val label: String) {
    SPARKLE("Sparkle Eyes"),
    SLEEPY("Sleepy Zzz"),
    WINK("Playful Wink"),
    HEART_EYES("Heart Eyes"),
    SHADES("Cool Shades"),
    DIZZY("Swirl Dizzy"),
    SMILE("Sweet Smile"),
    SURPRISED("Whoa!"),
}

enum class EmojiAccessory(val label: String) {
    NONE("Pure"),
    HALO("Golden Halo"),
    CROWN("Royal Crown"),
    HEADPHONES("Lo-Fi Beats"),
    WINGS("Angel Wings"),
    ORBIT("Planet Ring"),
    SPROUT("Leaf Sprout"),
    HORNS("Tiny Horns"),
}

enum class EmojiPalette(val label: String, val primary: Color, val secondary: Color, val glow: Color) {
    COSMIC("Cosmic", Color(0xFF7C4DFF), Color(0xFFE040FB), Color(0xFFB388FF)),
    SUNSET("Sunset", Color(0xFFFF7043), Color(0xFFFFCA28), Color(0xFFFFAB91)),
    MINT("Mint Soda", Color(0xFF26A69A), Color(0xFF80CBC4), Color(0xFFA7FFEB)),
    GOLD("Gold Foil", Color(0xFFE6B87D), Color(0xFFFFE082), Color(0xFFFFF8E1)),
    NEON("Cyber Neon", Color(0xFF00E5FF), Color(0xFFFF4081), Color(0xFF84FFFF)),
    SAKURA("Sakura", Color(0xFFF06292), Color(0xFFF8BBD0), Color(0xFFFFEBEE)),
    OCEAN("Ocean", Color(0xFF29B6F6), Color(0xFF81D4FA), Color(0xFFE1F5FE)),
    EMBER("Ember", Color(0xFFEF5350), Color(0xFFFFB74D), Color(0xFFFFCCBC)),
}

data class UncreatedEmoji(
    val id: String,
    val name: String,
    val shape: EmojiBaseShape,
    val expression: EmojiExpression,
    val accessory: EmojiAccessory,
    val palette: EmojiPalette,
) {
    val token: String get() = "[e:$id]"
}

object UncreatedEmojiCatalog {
    val builtInEmojis: List<UncreatedEmoji> = listOf(
        UncreatedEmoji("astral_boba", "Astral Boba", EmojiBaseShape.BOBA, EmojiExpression.SPARKLE, EmojiAccessory.ORBIT, EmojiPalette.COSMIC),
        UncreatedEmoji("raincloud_cat", "Raincloud Kitty", EmojiBaseShape.CLOUD, EmojiExpression.SLEEPY, EmojiAccessory.SPROUT, EmojiPalette.OCEAN),
        UncreatedEmoji("prism_heart", "Crystal Heartbeat", EmojiBaseShape.HEART, EmojiExpression.HEART_EYES, EmojiAccessory.HALO, EmojiPalette.SAKURA),
        UncreatedEmoji("neon_moth", "Neon Moth", EmojiBaseShape.STAR, EmojiExpression.SPARKLE, EmojiAccessory.WINGS, EmojiPalette.NEON),
        UncreatedEmoji("toast_ghost", "Toast Ghost", EmojiBaseShape.GHOST, EmojiExpression.SURPRISED, EmojiAccessory.CROWN, EmojiPalette.GOLD),
        UncreatedEmoji("star_axolotl", "Starry Axolotl", EmojiBaseShape.BLOB, EmojiExpression.SMILE, EmojiAccessory.WINGS, EmojiPalette.SAKURA),
        UncreatedEmoji("cloudy_beats", "Cloudy Lo-Fi", EmojiBaseShape.CLOUD, EmojiExpression.SMILE, EmojiAccessory.HEADPHONES, EmojiPalette.COSMIC),
        UncreatedEmoji("matcha_frog", "Matcha Cup", EmojiBaseShape.BOBA, EmojiExpression.WINK, EmojiAccessory.SPROUT, EmojiPalette.MINT),
        UncreatedEmoji("bubble_planet", "Bubble Planet", EmojiBaseShape.BLOB, EmojiExpression.WINK, EmojiAccessory.ORBIT, EmojiPalette.SAKURA),
        UncreatedEmoji("solar_sunny", "Solar Star", EmojiBaseShape.STAR, EmojiExpression.SHADES, EmojiAccessory.HALO, EmojiPalette.SUNSET),
        UncreatedEmoji("lantern_kitty", "Spirit Kitty", EmojiBaseShape.CAT, EmojiExpression.SPARKLE, EmojiAccessory.HALO, EmojiPalette.EMBER),
        UncreatedEmoji("crystal_gem", "Prism Gem", EmojiBaseShape.CRYSTAL, EmojiExpression.DIZZY, EmojiAccessory.ORBIT, EmojiPalette.NEON),
        UncreatedEmoji("velvet_ghost", "Velvet Boo", EmojiBaseShape.GHOST, EmojiExpression.SLEEPY, EmojiAccessory.HEADPHONES, EmojiPalette.COSMIC),
        UncreatedEmoji("royal_kitty", "Royal Kitty", EmojiBaseShape.CAT, EmojiExpression.HEART_EYES, EmojiAccessory.CROWN, EmojiPalette.GOLD),
        UncreatedEmoji("mint_star", "Mint Spark", EmojiBaseShape.STAR, EmojiExpression.SMILE, EmojiAccessory.SPROUT, EmojiPalette.MINT),
        UncreatedEmoji("cyber_heart", "Cyber Heart", EmojiBaseShape.HEART, EmojiExpression.SHADES, EmojiAccessory.HORNS, EmojiPalette.NEON),
        UncreatedEmoji("ember_blob", "Cozy Ember", EmojiBaseShape.BLOB, EmojiExpression.SLEEPY, EmojiAccessory.HORNS, EmojiPalette.EMBER),
        UncreatedEmoji("angel_cloud", "Angel Cloud", EmojiBaseShape.CLOUD, EmojiExpression.SPARKLE, EmojiAccessory.WINGS, EmojiPalette.GOLD),
        UncreatedEmoji("boba_beats", "Boba Beats", EmojiBaseShape.BOBA, EmojiExpression.SHADES, EmojiAccessory.HEADPHONES, EmojiPalette.SUNSET),
        UncreatedEmoji("ocean_crystal", "Tide Crystal", EmojiBaseShape.CRYSTAL, EmojiExpression.SMILE, EmojiAccessory.WINGS, EmojiPalette.OCEAN),
        UncreatedEmoji("cosmic_kitty", "Cosmic Kitty", EmojiBaseShape.CAT, EmojiExpression.DIZZY, EmojiAccessory.ORBIT, EmojiPalette.COSMIC),
        UncreatedEmoji("dizzy_star", "Dizzy Comet", EmojiBaseShape.STAR, EmojiExpression.DIZZY, EmojiAccessory.ORBIT, EmojiPalette.SUNSET),
        UncreatedEmoji("sprout_ghost", "Sprout Ghost", EmojiBaseShape.GHOST, EmojiExpression.SMILE, EmojiAccessory.SPROUT, EmojiPalette.MINT),
        UncreatedEmoji("crown_gem", "Royal Prism", EmojiBaseShape.CRYSTAL, EmojiExpression.SPARKLE, EmojiAccessory.CROWN, EmojiPalette.SAKURA),
    )

    val classicEmojiGroups: List<Pair<String, List<String>>> = listOf(
        "Feelings" to listOf("😊", "🥹", "🥰", "😌", "😴", "🤩", "😎", "🥳", "😭", "😤", "🤔", "🫠", "🫶", "✨"),
        "Hearts" to listOf("💖", "💗", "💓", "💞", "💘", "💝", "💜", "🩵", "🤍", "🖤", "❤️‍🔥", "💐", "🌸", "🦋"),
        "Nature" to listOf("🌙", "⭐", "🌟", "🌈", "☁️", "🌧️", "❄️", "🔥", "🌊", "🌿", "🌻", "🍄", "🍂", "🪐"),
        "Treats" to listOf("🧋", "🍵", "☕", "🥐", "🍓", "🍑", "🍰", "🧁", "🍪", "🍫", "🍯", "🍒", "🍋", "🥑"),
        "Diary" to listOf("📖", "🔐", "🗝️", "🖋️", "💌", "🎧", "🎨", "📷", "🕯️", "💤", "🎵", "🪩", "🎁", "🏡"),
    )

    fun findBuiltIn(id: String): UncreatedEmoji? = builtInEmojis.firstOrNull { it.id == id }
}

fun CustomEmojiEntity.toUncreatedEmoji(): UncreatedEmoji {
    return UncreatedEmoji(
        id = "c_$id",
        name = name,
        shape = EmojiBaseShape.entries.firstOrNull { it.name == baseShape } ?: EmojiBaseShape.BLOB,
        expression = EmojiExpression.entries.firstOrNull { it.name == expression } ?: EmojiExpression.SPARKLE,
        accessory = EmojiAccessory.entries.firstOrNull { it.name == accessory } ?: EmojiAccessory.HALO,
        palette = EmojiPalette.entries.firstOrNull { it.name == palette } ?: EmojiPalette.COSMIC,
    )
}

@Composable
fun UncreatedEmojiView(
    emoji: UncreatedEmoji,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawUncreatedEmoji(emoji)
        }
    }
}

private fun DrawScope.drawUncreatedEmoji(emoji: UncreatedEmoji) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = size.minDimension * 0.36f
    val p = emoji.palette

    // Soft aura behind
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(p.glow.copy(alpha = 0.45f), Color.Transparent),
            center = Offset(cx, cy),
            radius = r * 1.45f,
        ),
        radius = r * 1.45f,
        center = Offset(cx, cy),
    )

    // Back accessories (Wings / Orbit back)
    if (emoji.accessory == EmojiAccessory.WINGS) {
        val leftWing = Path().apply {
            moveTo(cx - r * 0.7f, cy)
            cubicTo(cx - r * 1.45f, cy - r * 0.7f, cx - r * 1.45f, cy + r * 0.3f, cx - r * 0.75f, cy + r * 0.45f)
            close()
        }
        val rightWing = Path().apply {
            moveTo(cx + r * 0.7f, cy)
            cubicTo(cx + r * 1.45f, cy - r * 0.7f, cx + r * 1.45f, cy + r * 0.3f, cx + r * 0.75f, cy + r * 0.45f)
            close()
        }
        drawPath(leftWing, Color.White.copy(alpha = 0.9f))
        drawPath(rightWing, Color.White.copy(alpha = 0.9f))
    }

    // Base Shape
    val bodyBrush = Brush.linearGradient(
        colors = listOf(p.secondary, p.primary),
        start = Offset(cx - r, cy - r),
        end = Offset(cx + r, cy + r),
    )

    when (emoji.shape) {
        EmojiBaseShape.BLOB -> {
            drawCircle(brush = bodyBrush, radius = r, center = Offset(cx, cy))
        }
        EmojiBaseShape.STAR -> {
            val star = Path().apply {
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) r * 1.15f else r * 0.56f
                    val angle = (i * PI / 5.0 - PI / 2.0).toFloat()
                    val px = cx + rad * cos(angle)
                    val py = cy + rad * sin(angle)
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(star, brush = bodyBrush)
        }
        EmojiBaseShape.CLOUD -> {
            drawCircle(brush = bodyBrush, radius = r * 0.62f, center = Offset(cx - r * 0.45f, cy + r * 0.12f))
            drawCircle(brush = bodyBrush, radius = r * 0.62f, center = Offset(cx + r * 0.45f, cy + r * 0.12f))
            drawCircle(brush = bodyBrush, radius = r * 0.78f, center = Offset(cx, cy - r * 0.15f))
            drawRoundRect(
                brush = bodyBrush,
                topLeft = Offset(cx - r * 0.85f, cy),
                size = Size(r * 1.7f, r * 0.75f),
                cornerRadius = CornerRadius(r * 0.35f, r * 0.35f),
            )
        }
        EmojiBaseShape.HEART -> {
            val heart = Path().apply {
                moveTo(cx, cy + r * 0.92f)
                cubicTo(cx - r * 1.3f, cy + r * 0.1f, cx - r * 0.95f, cy - r * 1.05f, cx, cy - r * 0.35f)
                cubicTo(cx + r * 0.95f, cy - r * 1.05f, cx + r * 1.3f, cy + r * 0.1f, cx, cy + r * 0.92f)
                close()
            }
            drawPath(heart, brush = bodyBrush)
        }
        EmojiBaseShape.CAT -> {
            val leftEar = Path().apply {
                moveTo(cx - r * 0.75f, cy - r * 0.35f)
                lineTo(cx - r * 0.85f, cy - r * 1.05f)
                lineTo(cx - r * 0.2f, cy - r * 0.75f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(cx + r * 0.75f, cy - r * 0.35f)
                lineTo(cx + r * 0.85f, cy - r * 1.05f)
                lineTo(cx + r * 0.2f, cy - r * 0.75f)
                close()
            }
            drawPath(leftEar, p.primary)
            drawPath(rightEar, p.primary)
            drawCircle(brush = bodyBrush, radius = r * 0.92f, center = Offset(cx, cy + r * 0.06f))
        }
        EmojiBaseShape.GHOST -> {
            val ghost = Path().apply {
                moveTo(cx - r * 0.8f, cy + r * 0.85f)
                lineTo(cx - r * 0.8f, cy - r * 0.15f)
                cubicTo(cx - r * 0.8f, cy - r * 1.05f, cx + r * 0.8f, cy - r * 1.05f, cx + r * 0.8f, cy - r * 0.15f)
                lineTo(cx + r * 0.8f, cy + r * 0.85f)
                lineTo(cx + r * 0.4f, cy + r * 0.55f)
                lineTo(cx, cy + r * 0.88f)
                lineTo(cx - r * 0.4f, cy + r * 0.55f)
                close()
            }
            drawPath(ghost, brush = bodyBrush)
        }
        EmojiBaseShape.BOBA -> {
            // Straw
            drawLine(
                color = Color.White,
                start = Offset(cx + r * 0.2f, cy - r * 0.5f),
                end = Offset(cx + r * 0.48f, cy - r * 1.25f),
                strokeWidth = (r * 0.18f).coerceAtLeast(2f),
                cap = StrokeCap.Round,
            )
            val cup = Path().apply {
                moveTo(cx - r * 0.72f, cy - r * 0.55f)
                lineTo(cx + r * 0.72f, cy - r * 0.55f)
                lineTo(cx + r * 0.52f, cy + r * 0.9f)
                lineTo(cx - r * 0.52f, cy + r * 0.9f)
                close()
            }
            drawPath(cup, brush = bodyBrush)
            // Boba pearls
            drawCircle(Color(0xFF2D1B2E), r * 0.12f, Offset(cx - r * 0.26f, cy + r * 0.66f))
            drawCircle(Color(0xFF2D1B2E), r * 0.12f, Offset(cx, cy + r * 0.72f))
            drawCircle(Color(0xFF2D1B2E), r * 0.12f, Offset(cx + r * 0.26f, cy + r * 0.66f))
        }
        EmojiBaseShape.CRYSTAL -> {
            val gem = Path().apply {
                moveTo(cx, cy - r * 1.05f)
                lineTo(cx + r * 0.82f, cy - r * 0.22f)
                lineTo(cx + r * 0.52f, cy + r * 0.92f)
                lineTo(cx - r * 0.52f, cy + r * 0.92f)
                lineTo(cx - r * 0.82f, cy - r * 0.22f)
                close()
            }
            drawPath(gem, brush = bodyBrush)
            drawLine(Color.White.copy(alpha = 0.4f), Offset(cx, cy - r * 1.05f), Offset(cx, cy + r * 0.92f), strokeWidth = 1.2f)
        }
    }

    // Face / Expression
    val ink = Color(0xFF1F1624)
    val eyeY = cy - r * 0.08f
    val eyeX = r * 0.34f
    val strokeW = (r * 0.11f).coerceAtLeast(1.5f)

    when (emoji.expression) {
        EmojiExpression.SPARKLE -> {
            drawCircle(ink, r * 0.14f, Offset(cx - eyeX, eyeY))
            drawCircle(ink, r * 0.14f, Offset(cx + eyeX, eyeY))
            drawCircle(Color.White, r * 0.055f, Offset(cx - eyeX - r * 0.04f, eyeY - r * 0.04f))
            drawCircle(Color.White, r * 0.055f, Offset(cx + eyeX - r * 0.04f, eyeY - r * 0.04f))
            drawArc(ink, 15f, 150f, false, Offset(cx - r * 0.22f, cy + r * 0.1f), Size(r * 0.44f, r * 0.28f), style = Stroke(strokeW, cap = StrokeCap.Round))
        }
        EmojiExpression.SLEEPY -> {
            drawArc(ink, 0f, 180f, false, Offset(cx - eyeX - r * 0.15f, eyeY - r * 0.05f), Size(r * 0.3f, r * 0.16f), style = Stroke(strokeW, cap = StrokeCap.Round))
            drawArc(ink, 0f, 180f, false, Offset(cx + eyeX - r * 0.15f, eyeY - r * 0.05f), Size(r * 0.3f, r * 0.16f), style = Stroke(strokeW, cap = StrokeCap.Round))
            drawCircle(ink, r * 0.09f, Offset(cx, cy + r * 0.25f))
        }
        EmojiExpression.WINK -> {
            drawCircle(ink, r * 0.13f, Offset(cx - eyeX, eyeY))
            drawArc(ink, 180f, 180f, false, Offset(cx + eyeX - r * 0.16f, eyeY - r * 0.06f), Size(r * 0.32f, r * 0.18f), style = Stroke(strokeW, cap = StrokeCap.Round))
            drawArc(ink, 15f, 150f, false, Offset(cx - r * 0.2f, cy + r * 0.08f), Size(r * 0.4f, r * 0.28f), style = Stroke(strokeW, cap = StrokeCap.Round))
        }
        EmojiExpression.HEART_EYES -> {
            drawCircle(Color(0xFFFF1744), r * 0.15f, Offset(cx - eyeX, eyeY))
            drawCircle(Color(0xFFFF1744), r * 0.15f, Offset(cx + eyeX, eyeY))
            drawArc(ink, 15f, 150f, false, Offset(cx - r * 0.2f, cy + r * 0.1f), Size(r * 0.4f, r * 0.28f), style = Stroke(strokeW, cap = StrokeCap.Round))
        }
        EmojiExpression.SHADES -> {
            drawRoundRect(ink, Offset(cx - eyeX - r * 0.2f, eyeY - r * 0.14f), Size(r * 0.42f, r * 0.28f), CornerRadius(r * 0.08f))
            drawRoundRect(ink, Offset(cx + eyeX - r * 0.22f, eyeY - r * 0.14f), Size(r * 0.42f, r * 0.28f), CornerRadius(r * 0.08f))
            drawLine(ink, Offset(cx - r * 0.12f, eyeY - r * 0.02f), Offset(cx + r * 0.12f, eyeY - r * 0.02f), strokeWidth = strokeW)
            drawArc(ink, 20f, 140f, false, Offset(cx - r * 0.18f, cy + r * 0.14f), Size(r * 0.36f, r * 0.22f), style = Stroke(strokeW, cap = StrokeCap.Round))
        }
        EmojiExpression.DIZZY -> {
            drawCircle(ink, r * 0.16f, Offset(cx - eyeX, eyeY), style = Stroke(strokeW))
            drawCircle(ink, r * 0.16f, Offset(cx + eyeX, eyeY), style = Stroke(strokeW))
            drawLine(ink, Offset(cx - r * 0.18f, cy + r * 0.26f), Offset(cx + r * 0.18f, cy + r * 0.22f), strokeWidth = strokeW, cap = StrokeCap.Round)
        }
        EmojiExpression.SMILE -> {
            drawCircle(ink, r * 0.11f, Offset(cx - eyeX, eyeY))
            drawCircle(ink, r * 0.11f, Offset(cx + eyeX, eyeY))
            drawCircle(Color(0xFFFF80AB).copy(alpha = 0.65f), r * 0.12f, Offset(cx - eyeX - r * 0.1f, eyeY + r * 0.18f))
            drawCircle(Color(0xFFFF80AB).copy(alpha = 0.65f), r * 0.12f, Offset(cx + eyeX + r * 0.1f, eyeY + r * 0.18f))
            drawArc(ink, 10f, 160f, false, Offset(cx - r * 0.22f, cy + r * 0.1f), Size(r * 0.44f, r * 0.28f), style = Stroke(strokeW, cap = StrokeCap.Round))
        }
        EmojiExpression.SURPRISED -> {
            drawCircle(ink, r * 0.12f, Offset(cx - eyeX, eyeY - r * 0.04f))
            drawCircle(ink, r * 0.12f, Offset(cx + eyeX, eyeY - r * 0.04f))
            drawCircle(ink, r * 0.15f, Offset(cx, cy + r * 0.25f))
        }
    }

    // Front Accessories
    when (emoji.accessory) {
        EmojiAccessory.HALO -> {
            drawOval(
                color = Color(0xFFFFD54F),
                topLeft = Offset(cx - r * 0.55f, cy - r * 1.25f),
                size = Size(r * 1.1f, r * 0.34f),
                style = Stroke(width = (r * 0.12f).coerceAtLeast(1.8f)),
            )
        }
        EmojiAccessory.CROWN -> {
            val crown = Path().apply {
                moveTo(cx - r * 0.45f, cy - r * 0.78f)
                lineTo(cx - r * 0.52f, cy - r * 1.22f)
                lineTo(cx - r * 0.18f, cy - r * 0.98f)
                lineTo(cx, cy - r * 1.3f)
                lineTo(cx + r * 0.18f, cy - r * 0.98f)
                lineTo(cx + r * 0.52f, cy - r * 1.22f)
                lineTo(cx + r * 0.45f, cy - r * 0.78f)
                close()
            }
            drawPath(crown, Color(0xFFFFD54F))
        }
        EmojiAccessory.HEADPHONES -> {
            drawArc(
                color = Color(0xFF2D223B),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.95f, cy - r * 1.05f),
                size = Size(r * 1.9f, r * 1.3f),
                style = Stroke(width = (r * 0.16f).coerceAtLeast(2f), cap = StrokeCap.Round),
            )
            drawRoundRect(Color(0xFFFF4081), Offset(cx - r * 1.12f, cy - r * 0.22f), Size(r * 0.28f, r * 0.55f), CornerRadius(r * 0.12f))
            drawRoundRect(Color(0xFFFF4081), Offset(cx + r * 0.84f, cy - r * 0.22f), Size(r * 0.28f, r * 0.55f), CornerRadius(r * 0.12f))
        }
        EmojiAccessory.ORBIT -> {
            drawArc(
                color = Color(0xFFFFE082).copy(alpha = 0.88f),
                startAngle = -15f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(cx - r * 1.32f, cy - r * 0.25f),
                size = Size(r * 2.64f, r * 0.75f),
                style = Stroke(width = (r * 0.12f).coerceAtLeast(1.8f), cap = StrokeCap.Round),
            )
        }
        EmojiAccessory.SPROUT -> {
            drawLine(Color(0xFF4CAF50), Offset(cx, cy - r * 0.82f), Offset(cx, cy - r * 1.25f), strokeWidth = (r * 0.12f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
            drawOval(Color(0xFF66BB6A), Offset(cx, cy - r * 1.35f), Size(r * 0.45f, r * 0.25f))
        }
        EmojiAccessory.HORNS -> {
            val leftHorn = Path().apply {
                moveTo(cx - r * 0.55f, cy - r * 0.75f)
                lineTo(cx - r * 0.78f, cy - r * 1.22f)
                lineTo(cx - r * 0.25f, cy - r * 0.88f)
                close()
            }
            val rightHorn = Path().apply {
                moveTo(cx + r * 0.55f, cy - r * 0.75f)
                lineTo(cx + r * 0.78f, cy - r * 1.22f)
                lineTo(cx + r * 0.25f, cy - r * 0.88f)
                close()
            }
            drawPath(leftHorn, Color(0xFFFF5252))
            drawPath(rightHorn, Color(0xFFFF5252))
        }
        EmojiAccessory.NONE, EmojiAccessory.WINGS -> Unit
    }
}

private val EMOJI_TOKEN_REGEX = Regex("""\[(e|c):([a-zA-Z0-9_]+)]""")

@Composable
fun RichEmojiText(
    text: String,
    customEmojis: List<CustomEmojiEntity>,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    emojiSizeSp: Float = 22f,
) {
    val customLookup = remember(customEmojis) {
        customEmojis.associate { it.id.toString() to it.toUncreatedEmoji() }
    }

    val parsed = remember(text, customLookup, emojiSizeSp) {
        val inlineMap = mutableMapOf<String, InlineTextContent>()
        val annotated = buildAnnotatedString {
            var lastIndex = 0
            for (match in EMOJI_TOKEN_REGEX.findAll(text)) {
                if (match.range.first > lastIndex) {
                    append(text.substring(lastIndex, match.range.first))
                }
                val kind = match.groupValues[1]
                val key = match.groupValues[2]
                val resolved = if (kind == "e") {
                    UncreatedEmojiCatalog.findBuiltIn(key)
                } else {
                    customLookup[key]
                }
                if (resolved != null) {
                    val inlineId = "${kind}_$key"
                    appendInlineContent(inlineId, "[${resolved.name}]")
                    if (!inlineMap.containsKey(inlineId)) {
                        inlineMap[inlineId] = InlineTextContent(
                            Placeholder(
                                width = emojiSizeSp.sp,
                                height = emojiSizeSp.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
                            ),
                        ) {
                            UncreatedEmojiView(
                                emoji = resolved,
                                size = emojiSizeSp.dp,
                            )
                        }
                    }
                } else {
                    append(match.value)
                }
                lastIndex = match.range.last + 1
            }
            if (lastIndex < text.length) {
                append(text.substring(lastIndex))
            }
        }
        annotated to inlineMap
    }

    Text(
        text = parsed.first,
        inlineContent = parsed.second,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = overflow,
    )
}
