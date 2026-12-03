package com.example.ui.wallpapers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun WallpaperBackground(
    wallpaper: DiaryWallpaper,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val c1 = wallpaper.colors[0]
        val c2 = wallpaper.colors[1]
        val c3 = wallpaper.colors[2]
        val rng = Random(wallpaper.seed)

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(c1, c2, c1.copy(alpha = 0.92f)),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            )
        )

        when (wallpaper.pattern) {
            WallpaperPattern.AURORA_RIBBONS -> drawAurora(c2, c3, rng)
            WallpaperPattern.STARFIELD -> drawStarfield(c3, rng)
            WallpaperPattern.BOTANICAL_LEAVES -> drawBotanical(c2, c3, rng)
            WallpaperPattern.OCEAN_WAVES -> drawWaves(c2, c3, rng)
            WallpaperPattern.ART_DECO -> drawArtDeco(c3, rng)
            WallpaperPattern.CYBER_GRID -> drawCyberGrid(c3)
            WallpaperPattern.BOKEH_ORBS -> drawBokeh(c2, c3, rng)
            WallpaperPattern.WATERCOLOR_BLOBS -> drawWatercolor(c2, c3, rng)
            WallpaperPattern.RAIN_STREAKS -> drawRain(c3, rng)
            WallpaperPattern.TERRAZZO -> drawTerrazzo(c2, c3, rng)
            WallpaperPattern.ORIGAMI_FACETS -> drawOrigami(c2, c3, rng)
            WallpaperPattern.MARBLE_VEINS -> drawMarble(c3, rng)
            WallpaperPattern.HONEYCOMB -> drawHoneycomb(c3)
            WallpaperPattern.SUNBURST -> drawSunburst(c3, rng)
            WallpaperPattern.MOUNTAIN_LAYERS -> drawMountains(c1, c2, c3, rng)
            WallpaperPattern.CHERRY_PETALS -> drawPetals(c3, rng)
        }
    }
}

private fun DrawScope.drawAurora(c2: Color, c3: Color, rng: Random) {
    for (i in 0 until 4) {
        val yBase = size.height * (0.22f + i * 0.18f)
        val path = Path().apply {
            moveTo(-40f, yBase)
            cubicTo(
                size.width * 0.3f, yBase - size.height * (0.12f + rng.nextFloat() * 0.08f),
                size.width * 0.7f, yBase + size.height * (0.12f + rng.nextFloat() * 0.08f),
                size.width + 40f, yBase - size.height * 0.05f,
            )
            lineTo(size.width + 40f, yBase + size.height * 0.25f)
            lineTo(-40f, yBase + size.height * 0.25f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    (if (i % 2 == 0) c3 else c2).copy(alpha = 0.24f),
                    Color.Transparent,
                ),
            ),
        )
    }
}

private fun DrawScope.drawStarfield(accent: Color, rng: Random) {
    for (i in 0 until 55) {
        val x = rng.nextFloat() * size.width
        val y = rng.nextFloat() * size.height
        val r = (1.5f + rng.nextFloat() * 3.8f) * (size.minDimension / 400f).coerceAtLeast(0.6f)
        val alpha = 0.22f + rng.nextFloat() * 0.65f
        drawCircle(color = accent.copy(alpha = alpha), radius = r, center = Offset(x, y))
        if (i % 9 == 0) {
            drawLine(
                color = accent.copy(alpha = alpha * 0.8f),
                start = Offset(x - r * 3f, y),
                end = Offset(x + r * 3f, y),
                strokeWidth = 1.4f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = accent.copy(alpha = alpha * 0.8f),
                start = Offset(x, y - r * 3f),
                end = Offset(x, y + r * 3f),
                strokeWidth = 1.4f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun DrawScope.drawBotanical(c2: Color, c3: Color, rng: Random) {
    for (i in 0 until 14) {
        val cx = rng.nextFloat() * size.width
        val cy = rng.nextFloat() * size.height
        val rx = size.minDimension * (0.06f + rng.nextFloat() * 0.08f)
        val ry = rx * 0.48f
        val path = Path().apply {
            moveTo(cx - rx, cy)
            quadraticTo(cx, cy - ry * 1.4f, cx + rx, cy)
            quadraticTo(cx, cy + ry * 1.4f, cx - rx, cy)
            close()
        }
        drawPath(path, color = (if (i % 2 == 0) c3 else c2).copy(alpha = 0.28f))
    }
}

private fun DrawScope.drawWaves(c2: Color, c3: Color, rng: Random) {
    for (layer in 0 until 6) {
        val yStart = size.height * (0.18f + layer * 0.14f)
        val amp = size.height * (0.03f + rng.nextFloat() * 0.025f)
        val path = Path().apply {
            moveTo(0f, yStart)
            var x = 0f
            val step = size.width / 6f
            var up = layer % 2 == 0
            while (x < size.width) {
                val nextX = x + step
                val ctrlY = if (up) yStart - amp else yStart + amp
                quadraticTo(x + step / 2f, ctrlY, nextX, yStart)
                x = nextX
                up = !up
            }
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(
            path = path,
            color = (if (layer % 2 == 0) c3 else c2).copy(alpha = 0.16f + layer * 0.03f),
        )
    }
}

private fun DrawScope.drawArtDeco(accent: Color, rng: Random) {
    val step = size.minDimension * 0.24f
    val stroke = Stroke(width = (size.minDimension * 0.006f).coerceAtLeast(1.2f))
    var y = 0f
    var row = 0
    while (y < size.height + step) {
        var x = if (row % 2 == 0) 0f else -step / 2f
        while (x < size.width + step) {
            for (ring in 1..3) {
                drawCircle(
                    color = accent.copy(alpha = 0.12f + ring * 0.06f),
                    radius = step * 0.22f * ring,
                    center = Offset(x, y),
                    style = stroke,
                )
            }
            x += step
        }
        y += step * 0.72f
        row++
    }
    if (rng.nextBoolean()) {
        drawRect(color = accent.copy(alpha = 0.08f), style = stroke, topLeft = Offset(16f, 16f), size = Size(size.width - 32f, size.height - 32f))
    }
}

private fun DrawScope.drawCyberGrid(accent: Color) {
    val horizon = size.height * 0.48f
    drawLine(accent.copy(alpha = 0.55f), Offset(0f, horizon), Offset(size.width, horizon), strokeWidth = 2.5f)
    val cols = 10
    for (i in -cols..cols) {
        val topX = size.width / 2f + i * (size.width / 24f)
        val botX = size.width / 2f + i * (size.width / 5f)
        drawLine(accent.copy(alpha = 0.24f), Offset(topX, horizon), Offset(botX, size.height), strokeWidth = 1.5f)
    }
    for (r in 1..7) {
        val t = (r / 7f) * (r / 7f)
        val y = horizon + t * (size.height - horizon)
        drawLine(accent.copy(alpha = 0.22f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.4f)
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.45f), Color.Transparent),
            center = Offset(size.width * 0.5f, horizon * 0.68f),
            radius = size.minDimension * 0.32f,
        ),
        radius = size.minDimension * 0.32f,
        center = Offset(size.width * 0.5f, horizon * 0.68f),
    )
}

private fun DrawScope.drawBokeh(c2: Color, c3: Color, rng: Random) {
    for (i in 0 until 22) {
        val cx = rng.nextFloat() * size.width
        val cy = rng.nextFloat() * size.height
        val r = size.minDimension * (0.05f + rng.nextFloat() * 0.14f)
        val col = if (i % 2 == 0) c3 else c2
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(col.copy(alpha = 0.34f), col.copy(alpha = 0.04f)),
                center = Offset(cx, cy),
                radius = r,
            ),
            radius = r,
            center = Offset(cx, cy),
        )
    }
}

private fun DrawScope.drawWatercolor(c2: Color, c3: Color, rng: Random) {
    for (i in 0 until 8) {
        val cx = rng.nextFloat() * size.width
        val cy = rng.nextFloat() * size.height
        val r = size.minDimension * (0.22f + rng.nextFloat() * 0.26f)
        val col = if (i % 2 == 0) c3 else c2
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(col.copy(alpha = 0.32f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r,
            ),
            radius = r,
            center = Offset(cx, cy),
        )
    }
}

private fun DrawScope.drawRain(accent: Color, rng: Random) {
    for (i in 0 until 48) {
        val x = rng.nextFloat() * size.width
        val y = rng.nextFloat() * size.height
        val len = size.height * (0.05f + rng.nextFloat() * 0.09f)
        drawLine(
            color = accent.copy(alpha = 0.18f + rng.nextFloat() * 0.25f),
            start = Offset(x, y),
            end = Offset(x - len * 0.22f, y + len),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawTerrazzo(c2: Color, c3: Color, rng: Random) {
    for (i in 0 until 32) {
        val cx = rng.nextFloat() * size.width
        val cy = rng.nextFloat() * size.height
        val rad = size.minDimension * (0.022f + rng.nextFloat() * 0.04f)
        val path = Path().apply {
            val sides = 3 + rng.nextInt(3)
            for (s in 0 until sides) {
                val angle = (s * 2 * PI / sides + rng.nextFloat() * 0.5).toFloat()
                val px = cx + cos(angle) * rad
                val py = cy + sin(angle) * rad
                if (s == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(path, color = (if (i % 2 == 0) c3 else c2).copy(alpha = 0.45f))
    }
}

private fun DrawScope.drawOrigami(c2: Color, c3: Color, rng: Random) {
    val cols = 4
    val rows = 6
    val cw = size.width / cols
    val ch = size.height / rows
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val x0 = c * cw
            val y0 = r * ch
            val p1 = Path().apply {
                moveTo(x0, y0)
                lineTo(x0 + cw, y0)
                lineTo(x0 + cw * rng.nextFloat(), y0 + ch)
                close()
            }
            val col = if ((r + c) % 2 == 0) c3 else c2
            drawPath(p1, color = col.copy(alpha = 0.14f + rng.nextFloat() * 0.14f))
        }
    }
}

private fun DrawScope.drawMarble(accent: Color, rng: Random) {
    for (i in 0 until 7) {
        val startY = rng.nextFloat() * size.height
        val path = Path().apply {
            moveTo(0f, startY)
            cubicTo(
                size.width * 0.35f, startY + (rng.nextFloat() - 0.5f) * size.height * 0.45f,
                size.width * 0.65f, startY + (rng.nextFloat() - 0.5f) * size.height * 0.45f,
                size.width, rng.nextFloat() * size.height,
            )
        }
        drawPath(
            path = path,
            color = accent.copy(alpha = 0.25f + (i % 3) * 0.1f),
            style = Stroke(width = (1.5f + rng.nextFloat() * 2.5f)),
        )
    }
}

private fun DrawScope.drawHoneycomb(accent: Color) {
    val r = size.minDimension * 0.095f
    val dx = r * 1.5f
    val dy = r * 1.732f
    val stroke = Stroke(width = 1.6f)
    var col = 0
    var x = 0f
    while (x < size.width + r) {
        var y = if (col % 2 == 0) 0f else dy / 2f
        while (y < size.height + r) {
            val hex = Path().apply {
                for (k in 0 until 6) {
                    val a = (k * PI / 3.0).toFloat()
                    val px = x + r * 0.9f * cos(a)
                    val py = y + r * 0.9f * sin(a)
                    if (k == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(hex, color = accent.copy(alpha = 0.22f), style = stroke)
            y += dy
        }
        x += dx
        col++
    }
}

private fun DrawScope.drawSunburst(accent: Color, rng: Random) {
    val center = Offset(size.width * (0.35f + rng.nextFloat() * 0.3f), size.height * 0.28f)
    val radius = size.maxDimension * 1.1f
    val rays = 14
    for (i in 0 until rays) {
        val a1 = (i * 2 * PI / rays).toFloat()
        val a2 = ((i + 0.45f) * 2 * PI / rays).toFloat()
        val path = Path().apply {
            moveTo(center.x, center.y)
            lineTo(center.x + radius * cos(a1), center.y + radius * sin(a1))
            lineTo(center.x + radius * cos(a2), center.y + radius * sin(a2))
            close()
        }
        drawPath(path, color = accent.copy(alpha = 0.14f))
    }
}

private fun DrawScope.drawMountains(c1: Color, c2: Color, c3: Color, rng: Random) {
    for (layer in 0 until 4) {
        val baseY = size.height * (0.45f + layer * 0.12f)
        val peak = size.height * (0.14f - layer * 0.02f)
        val path = Path().apply {
            moveTo(0f, size.height)
            lineTo(0f, baseY)
            val peaks = 3 + layer
            val seg = size.width / peaks
            for (p in 0 until peaks) {
                val midX = p * seg + seg * (0.35f + rng.nextFloat() * 0.3f)
                val endX = (p + 1) * seg
                lineTo(midX, baseY - peak * (0.5f + rng.nextFloat() * 0.6f))
                lineTo(endX, baseY + (rng.nextFloat() - 0.5f) * 24f)
            }
            lineTo(size.width, size.height)
            close()
        }
        val color = when (layer) {
            0 -> c3.copy(alpha = 0.28f)
            1 -> c2.copy(alpha = 0.45f)
            2 -> c1.copy(alpha = 0.55f)
            else -> c2.copy(alpha = 0.7f)
        }
        drawPath(path, color = color)
    }
}

private fun DrawScope.drawPetals(accent: Color, rng: Random) {
    for (i in 0 until 26) {
        val cx = rng.nextFloat() * size.width
        val cy = rng.nextFloat() * size.height
        val w = size.minDimension * (0.03f + rng.nextFloat() * 0.03f)
        val h = w * 0.55f
        val path = Path().apply {
            moveTo(cx - w, cy)
            quadraticTo(cx, cy - h, cx + w, cy)
            quadraticTo(cx, cy + h, cx - w, cy)
            close()
        }
        drawPath(path, color = accent.copy(alpha = 0.35f + rng.nextFloat() * 0.35f))
    }
}
