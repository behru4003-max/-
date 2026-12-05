package com.example.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.game.AlienUfoEntity
import com.example.game.CloudCityEntity
import com.example.game.DiamondEntity
import com.example.game.DiamondType
import com.example.game.NightmareEntity
import com.example.game.NightmareKind
import com.example.game.RocketSpec
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

private const val RAD_TO_DEG = (180.0 / PI).toFloat()

fun DrawScope.drawBlueGalaxy(cx: Float, cy: Float, radius: Float, angleRad: Float, alpha: Float) {
    val a = alpha.coerceIn(0f, 1f)
    if (a <= 0.01f) return
    translate(cx, cy) {
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFFE0F2FE).copy(alpha = 0.95f * a),
                0.25f to Color(0xFF38BDF8).copy(alpha = 0.65f * a),
                0.60f to Color(0xFF0284C7).copy(alpha = 0.25f * a),
                1.0f to Color.Transparent,
                center = Offset.Zero,
                radius = radius * 1.45f
            ),
            radius = radius * 1.45f,
            center = Offset.Zero
        )

        rotate(angleRad * RAD_TO_DEG, pivot = Offset.Zero) {
            val arms = 4
            for (arm in 0 until arms) {
                rotate(arm * 90f, pivot = Offset.Zero) {
                    for (i in 0 until 40) {
                        val t = i / 40f
                        val spiralAngle = t * PI.toFloat() * 2.1f
                        val dist = t * radius
                        val px = cos(spiralAngle) * dist
                        val py = sin(spiralAngle) * dist * 0.72f
                        val dotSize = ((1f - t * 0.65f) * 7f + 1.5f) * (radius / 140f).coerceAtLeast(0.7f)
                        val dotColor = if (i % 2 == 0) {
                            Color(0xFF7DD3FC).copy(alpha = 0.78f * (1f - t * 0.7f) * a)
                        } else {
                            Color(0xFFF0F9FF).copy(alpha = 0.85f * (1f - t * 0.7f) * a)
                        }
                        drawCircle(color = dotColor, radius = dotSize, center = Offset(px, py))
                    }
                }
            }
        }

        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color.White.copy(alpha = a),
                0.5f to Color(0xFF7DD3FC).copy(alpha = a),
                1.0f to Color.Transparent,
                center = Offset.Zero,
                radius = radius * 0.28f
            ),
            radius = radius * 0.28f,
            center = Offset.Zero
        )
    }
}

fun DrawScope.drawBlackHole(cx: Float, cy: Float, radius: Float, angleRad: Float, alpha: Float, u: Float) {
    val a = alpha.coerceIn(0f, 1f)
    if (a <= 0.01f) return
    translate(cx, cy) {
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color.Black.copy(alpha = a),
                0.32f to Color(0xFFA855F7).copy(alpha = 0.85f * a),
                0.55f to Color(0xFF10B981).copy(alpha = 0.55f * a),
                0.80f to Color(0xFF38BDF8).copy(alpha = 0.22f * a),
                1.0f to Color.Transparent,
                center = Offset.Zero,
                radius = radius * 2.1f
            ),
            radius = radius * 2.1f,
            center = Offset.Zero
        )

        rotate(angleRad * RAD_TO_DEG, pivot = Offset.Zero) {
            val ringColors = listOf(
                Color(0xFFF472B6).copy(alpha = 0.80f * a),
                Color(0xFF34D399).copy(alpha = 0.85f * a),
                Color(0xFF7DD3FC).copy(alpha = 0.75f * a)
            )
            for (r in 0..2) {
                rotate(r * 20f, pivot = Offset.Zero) {
                    val rx = radius * (1.55f - r * 0.22f)
                    val ry = radius * (0.52f - r * 0.08f)
                    drawOval(
                        color = ringColors[r],
                        topLeft = Offset(-rx, -ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = (5f - r) * u)
                    )
                }
            }
        }

        drawCircle(color = Color.Black.copy(alpha = a), radius = radius * 0.56f, center = Offset.Zero)
        drawCircle(
            color = Color(0xFF6EE7B7).copy(alpha = a),
            radius = radius * 0.58f,
            center = Offset.Zero,
            style = Stroke(width = 2.5f * u)
        )
    }
}

fun DrawScope.drawPortal50k(cx: Float, cy: Float, radius: Float, angleRad: Float, alpha: Float, u: Float) {
    val a = alpha.coerceIn(0f, 1f)
    if (a <= 0.01f) return
    translate(cx, cy) {
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color.White.copy(alpha = 0.98f * a),
                0.28f to Color(0xFFF472B6).copy(alpha = 0.90f * a),
                0.58f to Color(0xFFDB2777).copy(alpha = 0.45f * a),
                1.0f to Color.Transparent,
                center = Offset.Zero,
                radius = radius * 1.85f
            ),
            radius = radius * 1.85f,
            center = Offset.Zero
        )

        rotate(angleRad * RAD_TO_DEG, pivot = Offset.Zero) {
            val ringCount = 7
            for (i in ringCount downTo 1) {
                val r = radius * i / ringCount
                drawCircle(
                    color = (if (i % 2 == 0) Color(0xFF09090B) else Color.White).copy(alpha = a),
                    radius = r,
                    center = Offset.Zero
                )
                drawArc(
                    color = Color(0xFFF472B6).copy(alpha = a),
                    startAngle = i * 51.5f,
                    sweepAngle = 153f,
                    useCenter = false,
                    topLeft = Offset(-r, -r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 2.5f * u)
                )
            }
        }

        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color.White.copy(alpha = a),
                0.55f to Color(0xFFEC4899).copy(alpha = a),
                1.0f to Color.Transparent,
                center = Offset.Zero,
                radius = radius * 0.28f
            ),
            radius = radius * 0.28f,
            center = Offset.Zero
        )
    }
}

fun DrawScope.drawAlienUfo(ufo: AlienUfoEntity, timeSec: Float, u: Float) {
    val bobY = sin(ufo.bobPhase) * 9f * u
    val s = ufo.scale * u
    translate(ufo.x, ufo.y + bobY) {
        scale(s, s, pivot = Offset.Zero) {
            // Tractor beam
            val beam = Path().apply {
                moveTo(-16f, 10f)
                lineTo(16f, 10f)
                lineTo(34f, 68f)
                lineTo(-34f, 68f)
                close()
            }
            drawPath(
                path = beam,
                brush = Brush.verticalGradient(
                    0f to Color(0x614ADE80),
                    1f to Color.Transparent,
                    startY = 10f,
                    endY = 68f
                )
            )

            // Glass dome
            drawArc(
                color = Color(0x59BBF7D0),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(-20f, -26f),
                size = Size(40f, 40f)
            )
            drawArc(
                color = Color(0xD986EFAC),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(-20f, -26f),
                size = Size(40f, 40f),
                style = Stroke(width = 2f)
            )

            // Alien head
            drawOval(
                color = ufo.alienColor,
                topLeft = Offset(-8f, -21f),
                size = Size(16f, 20f)
            )

            // Alien eyes
            rotate(-14f, pivot = Offset(-3.2f, -11f)) {
                drawOval(color = Color(0xFF020617), topLeft = Offset(-5.5f, -14.6f), size = Size(4.6f, 7.2f))
            }
            rotate(14f, pivot = Offset(3.2f, -11f)) {
                drawOval(color = Color(0xFF020617), topLeft = Offset(0.9f, -14.6f), size = Size(4.6f, 7.2f))
            }
            drawCircle(color = Color.White, radius = 0.9f, center = Offset(-3.8f, -12.3f))
            drawCircle(color = Color.White, radius = 0.9f, center = Offset(2.6f, -12.3f))

            // Waving arm
            val waveDeg = sin(timeSec * 8f + ufo.bobPhase) * 26f
            translate(9f, -6f) {
                rotate(waveDeg, pivot = Offset.Zero) {
                    drawLine(
                        color = ufo.alienColor,
                        start = Offset.Zero,
                        end = Offset(7f, -8f),
                        strokeWidth = 2.5f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Saucer hull
            drawOval(
                brush = Brush.horizontalGradient(
                    0f to Color(0xFF065F46),
                    0.5f to Color(0xFF34D399),
                    1f to Color(0xFF065F46),
                    startX = -38f,
                    endX = 38f
                ),
                topLeft = Offset(-38f, -9f),
                size = Size(76f, 22f)
            )

            // Blinking lights
            val lightXs = floatArrayOf(-24f, -12f, 0f, 12f, 24f)
            for (idx in lightXs.indices) {
                val active = (floor(timeSec * 6f + idx).toInt() % 2) == 0
                drawCircle(
                    color = if (active) Color(0xFFFEF08A) else Color(0xFF22C55E),
                    radius = 2.8f,
                    center = Offset(lightXs[idx], 3f)
                )
            }
        }
    }
}

fun DrawScope.drawNightmareEntity(
    ent: NightmareEntity,
    timeSec: Float,
    rocketX: Float,
    rocketY: Float,
    u: Float
) {
    val wobbleX = sin(ent.phase) * 8f * u
    val wobbleY = cos(ent.phase * 1.3f) * 6f * u
    val s = ent.scale * u
    val isAggro = hypot(rocketX - ent.x, rocketY - ent.y) < 185f * u

    translate(ent.x + wobbleX, ent.y + wobbleY) {
        scale(s, s, pivot = Offset.Zero) {
            when (ent.kind) {
                NightmareKind.GOBLIN -> {
                    // Pink horror aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to Color(0x73F472B6),
                            1f to Color.Transparent,
                            center = Offset.Zero,
                            radius = 56f
                        ),
                        radius = 56f,
                        center = Offset.Zero
                    )

                    // Pointy goblin ears
                    val leftEar = Path().apply {
                        moveTo(-24f, -4f); lineTo(-48f, -18f); lineTo(-26f, 10f); close()
                    }
                    val rightEar = Path().apply {
                        moveTo(24f, -4f); lineTo(48f, -18f); lineTo(26f, 10f); close()
                    }
                    drawPath(leftEar, color = Color(0xFFD4D4D8))
                    drawPath(leftEar, color = Color(0xFF09090B), style = Stroke(2.5f))
                    drawPath(rightEar, color = Color(0xFFD4D4D8))
                    drawPath(rightEar, color = Color(0xFF09090B), style = Stroke(2.5f))

                    // Big round bald head
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to Color.White,
                            0.55f to Color(0xFFA1A1AA),
                            1f to Color(0xFF27272A),
                            center = Offset(-9f, -12f),
                            radius = 32f
                        ),
                        radius = 29f,
                        center = Offset.Zero
                    )
                    drawCircle(
                        color = Color(0xFFF472B6),
                        radius = 29f,
                        center = Offset.Zero,
                        style = Stroke(2.5f)
                    )

                    // Shiny bald highlight
                    rotate(-20f, pivot = Offset(-8f, -17f)) {
                        drawOval(
                            color = Color(0xA6FFFFFF),
                            topLeft = Offset(-17f, -21.5f),
                            size = Size(18f, 9f)
                        )
                    }

                    // Wrinkle + forehead scar
                    val wrinkle = Path().apply {
                        moveTo(-10f, -13f)
                        quadraticTo(0f, -10f, 10f, -13f)
                    }
                    drawPath(wrinkle, color = Color(0xFF18181B), style = Stroke(1.8f))
                    drawLine(Color(0xFF18181B), Offset(7f, -22f), Offset(13f, -15f), strokeWidth = 1.8f)

                    // Furrowed brows
                    drawLine(Color.Black, Offset(-17f, -8f), Offset(-4f, -3f), strokeWidth = 3.2f)
                    drawLine(Color.Black, Offset(17f, -8f), Offset(4f, -3f), strokeWidth = 3.2f)

                    // Glowing red eyes
                    val eyeColor = if (isAggro) Color(0xFFFF0055) else Color(0xFFF43F5E)
                    rotate(11f, pivot = Offset(-10f, -1f)) {
                        drawOval(eyeColor, Offset(-15.5f, -5f), Size(11f, 8f))
                    }
                    rotate(-11f, pivot = Offset(10f, -1f)) {
                        drawOval(eyeColor, Offset(4.5f, -5f), Size(11f, 8f))
                    }
                    drawCircle(Color.Black, radius = 1.8f, center = Offset(-10f, -1f))
                    drawCircle(Color.Black, radius = 1.8f, center = Offset(10f, -1f))

                    // Nose
                    val nose = Path().apply {
                        moveTo(0f, 0f); lineTo(-3f, 7f); lineTo(3f, 7f)
                    }
                    drawPath(nose, color = Color(0xFF18181B), style = Stroke(2f))

                    // Fanged mouth
                    val mouthH = if (isAggro) 8.5f else 6f
                    drawOval(Color(0xFF09090B), Offset(-15f, 16f - mouthH), Size(30f, mouthH * 2f))
                    val upperFangs = floatArrayOf(-9f, -3f, 3f, 9f)
                    for (tx in upperFangs) {
                        val fang = Path().apply {
                            moveTo(tx - 2.2f, 11f); lineTo(tx, 16f); lineTo(tx + 2.2f, 11f); close()
                        }
                        drawPath(fang, color = Color.White)
                    }
                    val lowerFangs = floatArrayOf(-6f, 6f)
                    for (bx in lowerFangs) {
                        val fang = Path().apply {
                            moveTo(bx - 2f, 21f); lineTo(bx, 16.5f); lineTo(bx + 2f, 21f); close()
                        }
                        drawPath(fang, color = Color.White)
                    }

                    // Claws
                    val clawWave = sin(timeSec * 7f + ent.phase) * 5f
                    for (side in intArrayOf(-1, 1)) {
                        val tipY = 25f + clawWave * side
                        drawLine(Color(0xFFE4E4E7), Offset(side * 25f, 16f), Offset(side * 37f, tipY), strokeWidth = 2.5f)
                        drawLine(Color(0xFFE4E4E7), Offset(side * 37f, tipY), Offset(side * 42f, 21f + clawWave * side), strokeWidth = 2.5f)
                        drawLine(Color(0xFFE4E4E7), Offset(side * 37f, tipY), Offset(side * 41f, 29f + clawWave * side), strokeWidth = 2.5f)
                    }
                }

                NightmareKind.GHOST -> {
                    val ghostAlpha = (0.72f + 0.2f * sin(timeSec * 5f + ent.phase)).coerceIn(0.3f, 1f)
                    val wave = sin(timeSec * 8f + ent.phase) * 5f
                    val ghostPath = Path().apply {
                        moveTo(-22f, -10f)
                        cubicTo(-22f, -34f, 22f, -34f, 22f, -10f)
                        lineTo(22f, 26f)
                        quadraticTo(11f, 18f + wave, 0f, 28f)
                        quadraticTo(-11f, 18f - wave, -22f, 26f)
                        close()
                    }
                    drawPath(
                        path = ghostPath,
                        brush = Brush.verticalGradient(
                            0f to Color.White.copy(alpha = ghostAlpha),
                            0.65f to Color(0xFFF9A8D4).copy(alpha = ghostAlpha),
                            1f to Color.Transparent,
                            startY = -34f,
                            endY = 36f
                        )
                    )
                    val dark = Color(0xFF09090B).copy(alpha = ghostAlpha)
                    drawOval(dark, Offset(-12.2f, -15.5f), Size(8.4f, 11f))
                    drawOval(dark, Offset(3.8f, -15.5f), Size(8.4f, 11f))
                    drawOval(dark, Offset(-5f, -5f), Size(10f, 14f))
                }

                NightmareKind.LEVIATHAN -> {
                    for (t in -2..2) {
                        val wag = sin(timeSec * 6f + t + ent.phase) * 10f
                        val tentacle = Path().apply {
                            moveTo(t * 9f, 14f)
                            quadraticTo(t * 14f + wag, 32f, t * 18f - wag, 46f)
                        }
                        drawPath(tentacle, color = Color(0xFFF472B6), style = Stroke(3.5f, cap = StrokeCap.Round))
                    }
                    val body = Path().apply {
                        moveTo(-28f, 0f)
                        cubicTo(-28f, -34f, 28f, -34f, 28f, 0f)
                        lineTo(26f, 16f)
                        lineTo(-26f, 16f)
                        close()
                    }
                    drawPath(body, color = Color(0xFF09090B))
                    drawPath(body, color = Color.White, style = Stroke(2.5f))
                    val eyeXs = floatArrayOf(-12f, 0f, 12f)
                    for (idx in eyeXs.indices) {
                        val isCenter = idx == 1
                        drawCircle(
                            color = if (isCenter) Color.White else Color(0xFFEC4899),
                            radius = if (isCenter) 5.5f else 4f,
                            center = Offset(eyeXs[idx], -4f - if (isCenter) 4f else 0f)
                        )
                    }
                }
            }
        }
    }
}

fun DrawScope.drawCloudCity(
    city: CloudCityEntity,
    timeSec: Float,
    rocketX: Float,
    rocketY: Float,
    u: Float
) {
    val bobY = sin(city.bobPhase) * 6f * u
    val s = city.scale * u
    val isClose = hypot(rocketX - city.x, rocketY - city.y) < 240f * u

    translate(city.x, city.y + bobY) {
        scale(s, s, pivot = Offset.Zero) {
            // Radiant heavenly city aura
            drawCircle(
                brush = Brush.radialGradient(
                    0f to Color(0x8CFEF9C3),
                    0.55f to Color(0x407DD3FC),
                    1f to Color.Transparent,
                    center = Offset(0f, -20f),
                    radius = 145f
                ),
                radius = 145f,
                center = Offset(0f, -20f)
            )

            // 1. Modern skyscrapers
            city.buildings.forEachIndexed { idx, b ->
                val bx = b.dx - b.w * 0.5f
                val by = -b.h
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        0f to Color.White,
                        0.5f to b.color,
                        1f to Color(0xFF0284C7),
                        startX = bx,
                        endX = bx + b.w
                    ),
                    topLeft = Offset(bx, by),
                    size = Size(b.w, b.h),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xE6FFFFFF),
                    topLeft = Offset(bx, by),
                    size = Size(b.w, b.h),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(1.5f)
                )

                when (b.roof) {
                    "spire", "needle" -> {
                        val tipH = if (b.roof == "needle") 24f else 15f
                        drawLine(Color(0xFFFEF08A), Offset(b.dx, by), Offset(b.dx, by - tipH), strokeWidth = 2.2f)
                        drawCircle(Color(0xFFFEF08A), radius = 2.5f, center = Offset(b.dx, by - tipH))
                    }
                    "dome" -> {
                        val r = b.w * 0.42f
                        drawArc(
                            color = Color(0xD9FEF08A),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(b.dx - r, by - r),
                            size = Size(r * 2f, r * 2f)
                        )
                    }
                }

                // Twinkling windows
                val rows = ((b.h - 14f) / 10f).toInt().coerceAtLeast(1)
                val cols = if (b.w > 26f) 3 else 2
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val wx = bx + 5f + c * ((b.w - 10f) / max(1, cols - 1))
                        val wy = by + 8f + r * 10f
                        val winAlpha = (0.72f + 0.25f * sin(timeSec * 3f + r + idx)).coerceIn(0.2f, 1f)
                        drawRect(
                            color = b.winColor.copy(alpha = winAlpha),
                            topLeft = Offset(wx - 1.5f, wy),
                            size = Size(3f, 5f)
                        )
                    }
                }
            }

            // Golden skybridge
            val bridge = Path().apply {
                moveTo(-30f, -48f)
                quadraticTo(-14f, -42f, 2f, -52f)
            }
            drawPath(bridge, color = Color(0xD9FEF08A), style = Stroke(2.5f))

            // Golden terrace deck
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    0f to Color(0x66FFFFFF),
                    0.5f to Color(0xFFFEF08A),
                    1f to Color(0x66FFFFFF),
                    startX = -82f,
                    endX = 82f
                ),
                topLeft = Offset(-82f, -5f),
                size = Size(164f, 7f),
                cornerRadius = CornerRadius(3.5f, 3.5f)
            )

            // 2. Waving citizens of the new sky race
            city.citizens.forEach { person ->
                val hop = if (isClose) abs(sin(timeSec * 7f + person.phase)) * 4f else 0f
                translate(person.dx, person.dy - hop) {
                    val robe = Path().apply {
                        moveTo(0f, -14f); lineTo(6f, 2f); lineTo(-6f, 2f); close()
                    }
                    drawPath(robe, color = person.robe)
                    drawCircle(Color.White, radius = 4.2f, center = Offset(0f, -18f))
                    drawOval(
                        color = Color(0xFFFDE047),
                        topLeft = Offset(-4.8f, -25f),
                        size = Size(9.6f, 3f),
                        style = Stroke(1.4f)
                    )
                    // Left arm
                    drawLine(Color.White, Offset(-3f, -12f), Offset(-7f, -5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                    // Waving right arm
                    val waveSpeed = if (isClose) 14f else 7.5f
                    val waveDeg = (-0.9f + sin(timeSec * waveSpeed + person.phase) * 0.65f) * RAD_TO_DEG
                    translate(3f, -12f) {
                        rotate(waveDeg, pivot = Offset.Zero) {
                            drawLine(Color.White, Offset.Zero, Offset(0f, -10f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                        }
                    }
                }
            }

            // 3. Fluffy cloud base under the city
            val puffXs = floatArrayOf(-68f, -38f, 0f, 40f, 70f)
            val puffYs = floatArrayOf(12f, 10f, 12f, 10f, 12f)
            val puffRs = floatArrayOf(24f, 30f, 34f, 30f, 23f)
            for (i in puffXs.indices) {
                drawCircle(
                    color = Color(0xE0BAE6FD),
                    radius = puffRs[i],
                    center = Offset(puffXs[i], puffYs[i] + 6f)
                )
            }
            for (i in puffXs.indices) {
                drawCircle(
                    color = Color.White,
                    radius = puffRs[i] * 0.94f,
                    center = Offset(puffXs[i], puffYs[i])
                )
            }
        }
    }
}

fun DrawScope.drawPlayerRocket(
    x: Float,
    y: Float,
    rocket: RocketSpec,
    flameIntensity: Float,
    tiltRad: Float,
    squash: Float,
    u: Float
) {
    val jitterX = if (flameIntensity > 0.1f) (Random.nextFloat() - 0.5f) * 3f * flameIntensity * u else 0f
    translate(x + jitterX, y) {
        rotate(tiltRad * RAD_TO_DEG, pivot = Offset.Zero) {
            val sx = rocket.scale * (2f - squash) * u
            val sy = rocket.scale * squash * u
            scale(sx, sy, pivot = Offset.Zero) {
                // Ultimate golden-pink cosmic aura
                if (rocket.isUltimate) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to Color(0x61FBBF24),
                            0.6f to Color(0x26EC4899),
                            1f to Color.Transparent,
                            center = Offset.Zero,
                            radius = 85f
                        ),
                        radius = 85f,
                        center = Offset.Zero
                    )
                }

                // Exhaust flames
                if (flameIntensity > 0.05f) {
                    val flameLen = 35f + flameIntensity * 75f + Random.nextFloat() * 20f
                    val flameWidth = 14f + flameIntensity * 8f
                    val flameBrush = Brush.verticalGradient(
                        0.0f to Color.White,
                        0.3f to rocket.flameColors.first(),
                        0.8f to (rocket.flameColors.getOrNull(1) ?: Color(0xFFEF4444)),
                        1.0f to Color.Transparent,
                        startY = 35f,
                        endY = 35f + flameLen
                    )
                    val mainFlame = Path().apply {
                        moveTo(-flameWidth, 35f)
                        quadraticTo(0f, 35f + flameLen * 1.2f, flameWidth, 35f)
                        close()
                    }
                    drawPath(mainFlame, brush = flameBrush)

                    if (rocket.boosters >= 2) {
                        for (bx in floatArrayOf(-26f, 26f)) {
                            val sideFlame = Path().apply {
                                moveTo(bx - 7f, 32f)
                                quadraticTo(bx, 32f + flameLen * 0.75f, bx + 7f, 32f)
                                close()
                            }
                            drawPath(sideFlame, brush = flameBrush)
                        }
                    }
                }

                // Stabilizer fins
                val leftFin = Path().apply {
                    moveTo(-18f, 10f); lineTo(-34f, 38f); lineTo(-16f, 34f); close()
                }
                val rightFin = Path().apply {
                    moveTo(18f, 10f); lineTo(34f, 38f); lineTo(16f, 34f); close()
                }
                drawPath(leftFin, color = rocket.accentColor)
                drawPath(rightFin, color = rocket.accentColor)

                // Side boosters
                if (rocket.boosters >= 2) {
                    for (bx in floatArrayOf(-25f, 25f)) {
                        drawRoundRect(
                            color = Color(0xFFCBD5E1),
                            topLeft = Offset(bx - 6f, -5f),
                            size = Size(12f, 38f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        val cone = Path().apply {
                            moveTo(bx - 6f, -5f); lineTo(bx, -16f); lineTo(bx + 6f, -5f); close()
                        }
                        drawPath(cone, color = rocket.accentColor)
                    }
                }
                if (rocket.boosters >= 4) {
                    for (bx in floatArrayOf(-38f, 38f)) {
                        drawRoundRect(
                            color = Color(0xFF94A3B8),
                            topLeft = Offset(bx - 5f, 5f),
                            size = Size(10f, 30f),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                    }
                }

                // Engine nozzle
                val nozzle = Path().apply {
                    moveTo(-12f, 30f); lineTo(-16f, 40f); lineTo(16f, 40f); lineTo(12f, 30f); close()
                }
                drawPath(nozzle, color = Color(0xFF334155))

                // Metallic fuselage
                val body = Path().apply {
                    moveTo(0f, -52f)
                    cubicTo(22f, -25f, 22f, 10f, 18f, 32f)
                    lineTo(-18f, 32f)
                    cubicTo(-22f, 10f, -22f, -25f, 0f, -52f)
                    close()
                }
                drawPath(
                    path = body,
                    brush = Brush.horizontalGradient(
                        0f to rocket.bodyColor,
                        0.5f to Color.White,
                        1f to rocket.bodyColor,
                        startX = -20f,
                        endX = 20f
                    )
                )

                // Nose cone
                val nose = Path().apply {
                    moveTo(0f, -52f)
                    cubicTo(10f, -38f, 13f, -30f, 14f, -26f)
                    lineTo(-14f, -26f)
                    cubicTo(-13f, -30f, -10f, -38f, 0f, -52f)
                    close()
                }
                drawPath(nose, color = rocket.accentColor)

                // Porthole window
                drawCircle(Color(0xFF0F172A), radius = 10f, center = Offset(0f, -6f))
                drawCircle(Color(0xFF38BDF8), radius = 7.5f, center = Offset(0f, -6f))
                drawCircle(Color(0xBFFFFFFF), radius = 2.5f, center = Offset(-2.5f, -8.5f))
            }
        }
    }
}

fun DrawScope.drawDiamondEntity(d: DiamondEntity, u: Float) {
    val s = d.size + sin(d.pulse) * 2f * u
    val color = when (d.type) {
        DiamondType.RAINBOW -> Color(0xFFF43F5E)
        DiamondType.GOLD -> Color(0xFFEAB308)
        DiamondType.BLUE -> Color(0xFF0EA5E9)
    }
    translate(d.x, d.y) {
        val outer = Path().apply {
            moveTo(0f, -s)
            lineTo(s * 0.85f, 0f)
            lineTo(0f, s)
            lineTo(-s * 0.85f, 0f)
            close()
        }
        drawPath(outer, color = color)

        val inner = Path().apply {
            moveTo(0f, -s * 0.65f)
            lineTo(s * 0.45f, 0f)
            lineTo(0f, s * 0.25f)
            lineTo(-s * 0.45f, 0f)
            close()
        }
        drawPath(inner, color = Color(0x99FFFFFF))
    }
}
