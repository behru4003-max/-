package com.example.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.game.GameEngine
import com.example.game.ParticleType
import com.example.game.PortalFlashMode
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private const val RAD_TO_DEG = (180.0 / PI).toFloat()

fun createEmojiPaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textAlign = Paint.Align.CENTER
}

fun createFloatingTextPaint(typeface: Typeface?): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textAlign = Paint.Align.CENTER
    isFakeBoldText = true
    if (typeface != null) {
        this.typeface = typeface
    }
}

fun DrawScope.renderCosmicWorld(
    engine: GameEngine,
    emojiPaint: Paint,
    floatingTextPaint: Paint
) {
    val width = size.width
    val height = size.height
    if (width <= 0f || height <= 0f) return

    val u = engine.unitScale()
    val timeSec = engine.elapsedTimeSec
    val shakeX = if (engine.cameraShake > 0.2f) (Random.nextFloat() - 0.5f) * engine.cameraShake else 0f
    val shakeY = if (engine.cameraShake > 0.2f) (Random.nextFloat() - 0.5f) * engine.cameraShake else 0f

    translate(shakeX, shakeY) {
        // 1. Sky vertical gradient
        val zone = engine.currentZone
        drawRect(
            brush = Brush.verticalGradient(
                0f to zone.skyTop,
                1f to zone.skyBottom,
                startY = 0f,
                endY = height
            ),
            topLeft = Offset(-24f * u, -24f * u),
            size = Size(width + 48f * u, height + 48f * u)
        )

        // 2. Sky light rays in Cloud Cities zone (10M - 1B km)
        if (engine.altitude >= 10_000_000.0 && engine.altitude < 1_000_000_000.0) {
            engine.skyRays.forEach { ray ->
                val rx = width * ray.xRatio + sin(timeSec * 0.7f + ray.sway) * 28f * u
                val rw = ray.width * u
                val rayPath = Path().apply {
                    moveTo(rx - rw * 0.4f, 0f)
                    lineTo(rx + rw * 0.4f, 0f)
                    lineTo(rx + rw * 1.35f, height)
                    lineTo(rx - rw * 0.85f, height)
                    close()
                }
                drawPath(
                    path = rayPath,
                    brush = Brush.linearGradient(
                        0.0f to Color(0x3DFEF9C3),
                        0.6f to Color(0x17E0F2FE),
                        1.0f to Color.Transparent,
                        start = Offset(rx, 0f),
                        end = Offset(rx + 40f * u, height)
                    )
                )
            }
        }

        // 3. Twinkling parallax stars
        engine.stars.forEach { s ->
            val alpha = (zone.starAlpha * (0.5f + 0.5f * sin(s.twinkle))).coerceIn(0f, 1f)
            val starColor = when {
                engine.altitude >= 10_000_000.0 && engine.altitude < 1_000_000_000.0 -> {
                    if (s.speedMult > 0.65f) Color(0xFFFEF08A).copy(alpha = alpha)
                    else Color.White.copy(alpha = alpha)
                }
                engine.altitude >= 51_000.0 -> {
                    if (s.speedMult > 0.6f) Color(0xFFF472B6).copy(alpha = alpha)
                    else Color.White.copy(alpha = alpha)
                }
                engine.altitude >= 11_000.0 -> {
                    if (s.speedMult > 0.65f) Color(0xFF6EE7B7).copy(alpha = alpha)
                    else Color(0xFFFDE047).copy(alpha = alpha * 0.9f)
                }
                else -> Color.White.copy(alpha = alpha)
            }
            drawCircle(color = starColor, radius = s.size, center = Offset(s.x, s.y))
        }

        // 4. 10,000 km: Blue Galaxy
        if (engine.altitude in 9_200.0..11_050.0) {
            val p10 = min(1.0, (engine.altitude - 9_200.0) / 800.0).toFloat()
            val fade10 = if (engine.altitude > 10_500.0) max(0.0, 1.0 - (engine.altitude - 10_500.0) / 550.0).toFloat() else 1f
            drawBlueGalaxy(
                cx = width * 0.5f,
                cy = height * 0.28f + (1f - p10) * 140f * u,
                radius = min(width, height) * (0.28f + p10 * 0.14f),
                angleRad = engine.galaxyAngle,
                alpha = p10 * fade10
            )
        }

        // 5. 11,000 km: Black Hole
        if (engine.altitude in 10_400.0..11_250.0) {
            val p11 = min(1.0, (engine.altitude - 10_400.0) / 600.0).toFloat()
            val fade11 = if (engine.altitude > 11_000.0) max(0.0, 1.0 - (engine.altitude - 11_000.0) / 250.0).toFloat() else 1f
            drawBlackHole(
                cx = width * 0.5f,
                cy = height * 0.34f + (1f - p11) * 90f * u,
                radius = min(width, height) * (0.14f + p11 * 0.16f),
                angleRad = engine.blackHoleAngle,
                alpha = p11 * fade11,
                u = u
            )
        }

        // 6. 50,000 km: Astral Portal
        if (engine.altitude in 49_200.0..51_250.0) {
            val p50 = min(1.0, (engine.altitude - 49_200.0) / 800.0).toFloat()
            val fade51 = if (engine.altitude > 51_000.0) max(0.0, 1.0 - (engine.altitude - 51_000.0) / 250.0).toFloat() else 1f
            drawPortal50k(
                cx = width * 0.5f,
                cy = height * 0.32f + (1f - p50) * 110f * u,
                radius = min(width, height) * (0.18f + p50 * 0.18f),
                angleRad = engine.portal50kAngle,
                alpha = p50 * fade51,
                u = u
            )
        }

        // 7. Monochrome & Pink Geometric Shards (51,000 - 10,000,000 km)
        engine.monochromeBlocks.forEach { mb ->
            translate(mb.x, mb.y) {
                rotate(mb.rot * RAD_TO_DEG, pivot = Offset.Zero) {
                    val half = mb.size * 0.5f
                    when (mb.styleType) {
                        0 -> drawRect(
                            color = Color(0x8CFFFFFF),
                            topLeft = Offset(-half, -half),
                            size = Size(mb.size, mb.size),
                            style = Stroke(2f * u)
                        )
                        1 -> {
                            drawRect(
                                color = Color(0xBF09090B),
                                topLeft = Offset(-half, -half),
                                size = Size(mb.size, mb.size)
                            )
                            drawRect(
                                color = Color(0xBFF472B6),
                                topLeft = Offset(-half, -half),
                                size = Size(mb.size, mb.size),
                                style = Stroke(2f * u)
                            )
                        }
                        else -> drawCircle(
                            color = Color(0x40EC4899),
                            radius = half,
                            center = Offset.Zero
                        )
                    }
                }
            }
        }

        // 8. Green Dimension Rifts (11,000 - 50,000 km)
        engine.dimensionRifts.forEach { rift ->
            translate(rift.x, rift.y) {
                rotate(rift.angle * RAD_TO_DEG, pivot = Offset.Zero) {
                    val scaleP = 1f + sin(rift.pulse) * 0.12f
                    scale(scaleP, scaleP, pivot = Offset.Zero) {
                        drawOval(
                            brush = Brush.radialGradient(
                                0f to Color(0xBFBBF7D0),
                                0.5f to Color(0x5910B981),
                                1f to Color.Transparent,
                                center = Offset.Zero,
                                radius = rift.rx
                            ),
                            topLeft = Offset(-rift.rx, -rift.ry),
                            size = Size(rift.rx * 2f, rift.ry * 2f)
                        )
                        drawOval(
                            color = Color(0xB36EE7B7),
                            topLeft = Offset(-rift.rx, -rift.ry),
                            size = Size(rift.rx * 2f, rift.ry * 2f),
                            style = Stroke(1.5f * u)
                        )
                    }
                }
            }
        }

        // 9. Background cosmic emoji objects
        if (engine.bgBodies.isNotEmpty()) {
            drawIntoCanvas { canvas ->
                val native = canvas.nativeCanvas
                engine.bgBodies.forEach { b ->
                    emojiPaint.textSize = b.size
                    emojiPaint.alpha = 140
                    native.drawText(b.emoji, b.x, b.y + b.size * 0.35f, emojiPaint)
                }
            }
        }

        // 10. Hyper-speed lines
        engine.speedLines.forEach { l ->
            val lineColor = when {
                engine.altitude >= 51_000.0 -> Color(0xFFF472B6).copy(alpha = l.alpha)
                engine.altitude >= 11_000.0 -> Color(0xFF6EE7B7).copy(alpha = l.alpha)
                else -> Color(0xFFBAE6FD).copy(alpha = l.alpha)
            }
            val endY = l.y + if (l.speed >= 0f) l.len else -l.len
            drawLine(
                color = lineColor,
                start = Offset(l.x, l.y),
                end = Offset(l.x, endY),
                strokeWidth = 2f * u
            )
        }

        // 11. Earth Launchpad (< 15 km)
        if (engine.altitude < 15.0) {
            val groundY = height * 0.72f + (engine.altitude * 45.0).toFloat() * u
            drawRect(
                color = Color(0xFF065F46),
                topLeft = Offset(0f, groundY),
                size = Size(width, max(0f, height - groundY + 100f * u))
            )
            drawRect(
                color = Color(0xFF10B981),
                topLeft = Offset(0f, groundY),
                size = Size(width, 12f * u)
            )
            drawRect(
                color = Color(0xFF334155),
                topLeft = Offset(width * 0.5f - 70f * u, groundY - 8f * u),
                size = Size(140f * u, 14f * u)
            )
            drawRect(
                color = Color(0xFFF59E0B),
                topLeft = Offset(width * 0.5f - 60f * u, groundY - 8f * u),
                size = Size(20f * u, 6f * u)
            )
            drawRect(
                color = Color(0xFFF59E0B),
                topLeft = Offset(width * 0.5f + 40f * u, groundY - 8f * u),
                size = Size(20f * u, 6f * u)
            )
        }

        val rocketX = engine.rocketX
        val rocketY = height * 0.60f

        // 12. Alien UFOs (11k - 50k km)
        engine.alienShips.forEach { ufo ->
            drawAlienUfo(ufo, timeSec, u)
        }

        // 13. Nightmare Entities: Bald Goblins, Ghosts, Leviathans (51k - 10M km)
        engine.nightmareEntities.forEach { ent ->
            drawNightmareEntity(ent, timeSec, rocketX, rocketY, u)
        }

        // 14. Modern Cloud Cities & Waving Citizens (10M+ km)
        engine.cloudCities.forEach { city ->
            drawCloudCity(city, timeSec, rocketX, rocketY, u)
        }

        // 15. Collectible Diamonds
        engine.diamondEntities.forEach { d ->
            drawDiamondEntity(d, u)
        }

        // 16. Player Rocket
        val flamePower = max(engine.thrustBoost, if (engine.velocity > 0.2) 0.35f else 0f)
        drawPlayerRocket(
            x = rocketX,
            y = rocketY,
            rocket = engine.currentRocket,
            flameIntensity = flamePower,
            tiltRad = engine.rocketTilt,
            squash = engine.rocketSquash,
            u = u
        )

        // 17. Particles (tap rings, sparks, landing smoke)
        engine.particles.forEach { p ->
            val a = p.alpha.coerceIn(0f, 1f)
            when (p.type) {
                ParticleType.RING -> drawCircle(
                    color = p.color.copy(alpha = a),
                    radius = p.radius,
                    center = Offset(p.x, p.y),
                    style = Stroke(3f * u)
                )
                ParticleType.SPARK, ParticleType.SMOKE -> drawCircle(
                    color = p.color.copy(alpha = a),
                    radius = p.size,
                    center = Offset(p.x, p.y)
                )
            }
        }

        // 18. Floating bonus texts
        if (engine.floatingTexts.isNotEmpty()) {
            drawIntoCanvas { canvas ->
                val native = canvas.nativeCanvas
                floatingTextPaint.textSize = 16f * u
                engine.floatingTexts.forEach { ft ->
                    val a = ft.alpha.coerceIn(0f, 1f)
                    floatingTextPaint.color = ft.color.copy(alpha = a).toArgb()
                    floatingTextPaint.setShadowLayer(4f * u, 0f, 2f * u, android.graphics.Color.argb((180 * a).toInt(), 0, 0, 0))
                    native.drawText(ft.text, ft.x, ft.y, floatingTextPaint)
                }
            }
        }

        // 19. Dimension transition warp flash
        if (engine.portalFlashAlpha > 0.01f) {
            val fa = engine.portalFlashAlpha.coerceIn(0f, 1f)
            val maxDim = max(width, height) * 0.8f
            val flashBrush = when (engine.portalFlashMode) {
                PortalFlashMode.SKY_CITY -> Brush.radialGradient(
                    0f to Color.White.copy(alpha = fa),
                    0.5f to Color(0xFFFEF08A).copy(alpha = fa * 0.9f),
                    1f to Color(0xFF38BDF8).copy(alpha = fa * 0.75f),
                    center = Offset(width * 0.5f, height * 0.5f),
                    radius = maxDim
                )
                PortalFlashMode.PINK_BW -> Brush.radialGradient(
                    0f to Color.White.copy(alpha = fa),
                    0.5f to Color(0xFFF472B6).copy(alpha = fa * 0.9f),
                    1f to Color(0xFF09090B).copy(alpha = fa * 0.8f),
                    center = Offset(width * 0.5f, height * 0.5f),
                    radius = maxDim
                )
                PortalFlashMode.GREEN -> Brush.radialGradient(
                    0f to Color.White.copy(alpha = fa),
                    0.5f to Color(0xFF34D399).copy(alpha = fa * 0.85f),
                    1f to Color(0xFF7E22CE).copy(alpha = fa * 0.6f),
                    center = Offset(width * 0.5f, height * 0.5f),
                    radius = maxDim
                )
            }
            drawRect(brush = flashBrush, topLeft = Offset.Zero, size = Size(width, height))
        }
    }
}
