package com.example.game

import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.random.Random

class GameEngine(
    private val sound: SoundEngine,
    private val onPersist: (SavedGameProgress) -> Unit
) {
    // Viewport in logical pixels (updated dynamically from Canvas size)
    var viewportWidth: Float = 1080f
        private set
    var viewportHeight: Float = 2200f
        private set
    var densityScale: Float = 2.75f
        private set

    // High-frequency mutable world state read directly by Canvas renderer
    var diamonds: Long = 0L
        private set
    var altitude: Double = 0.0
        private set
    var maxAltitude: Double = 0.0
        private set
    var velocity: Double = 0.0
        private set
    var currentRocketId: Int = 0
        private set
    val unlockedRockets: MutableSet<Int> = mutableSetOf(0)
    var magnetLevel: Int = 1
        private set
    var boosterLevel: Int = 1
        private set
    var currentZoneIndex: Int = 0
        private set

    var rocketX: Float = 540f
        private set
    var targetRocketX: Float = 540f
        private set

    var cps: Int = 0
        private set
    var thrustBoost: Float = 0f
        private set
    var cameraShake: Float = 0f
        private set
    var rocketTilt: Float = 0f
        private set
    var rocketSquash: Float = 1f
        private set
    var autoBoostTimer: Float = 0f
        private set
    var wasAirborne: Boolean = false
        private set

    var galaxyAngle: Float = 0f
        private set
    var blackHoleAngle: Float = 0f
        private set
    var portal50kAngle: Float = 0f
        private set
    var portalFlashAlpha: Float = 0f
        private set
    var portalFlashMode: PortalFlashMode = PortalFlashMode.GREEN
        private set
    var elapsedTimeSec: Float = 0f
        private set

    private var passedBlackHoleUp: Boolean = false
    private var passedPortal51kUp: Boolean = false
    private var reachedSkyCitiesUp: Boolean = false

    private var isHangarOpen: Boolean = false
    private var showTapHint: Boolean = true
    private var activeBanner: BannerMessage? = null
    private var bannerExpiresAtMs: Long = 0L
    private var bannerCounter: Long = 0L
    private var saveTimerSec: Float = 0f
    private var hudSyncTimerSec: Float = 0f
    private var starsInitialized: Boolean = false

    private val clickTimestamps = ArrayDeque<Long>()

    // World entity lists
    val stars = mutableListOf<StarEntity>()
    val diamondEntities = mutableListOf<DiamondEntity>()
    val particles = mutableListOf<ParticleEntity>()
    val floatingTexts = mutableListOf<FloatingTextEntity>()
    val bgBodies = mutableListOf<BgBodyEntity>()
    val speedLines = mutableListOf<SpeedLineEntity>()
    val alienShips = mutableListOf<AlienUfoEntity>()
    val dimensionRifts = mutableListOf<DimensionRiftEntity>()
    val nightmareEntities = mutableListOf<NightmareEntity>()
    val monochromeBlocks = mutableListOf<MonochromeBlockEntity>()
    val cloudCities = mutableListOf<CloudCityEntity>()
    val skyRays = List(7) { i ->
        SkyRay(
            xRatio = 0.1f + i * 0.135f,
            width = 45f + (i % 3) * 28f,
            sway = Random.nextFloat() * (2f * PI.toFloat())
        )
    }

    val frameTick = mutableLongStateOf(0L)

    private val _hudState = MutableStateFlow(buildHudState())
    val hudState: StateFlow<HudState> = _hudState.asStateFlow()

    val currentRocket: RocketSpec
        get() = ROCKET_FLEET.getOrElse(currentRocketId) { ROCKET_FLEET.first() }

    val currentZone: CosmicZone
        get() = COSMIC_ZONES.getOrElse(currentZoneIndex) { COSMIC_ZONES.first() }

    fun applySavedProgress(progress: SavedGameProgress) {
        diamonds = progress.diamonds
        maxAltitude = progress.maxAltitude
        currentRocketId = if (progress.currentRocketId in ROCKET_FLEET.indices) progress.currentRocketId else 0
        unlockedRockets.clear()
        unlockedRockets.add(0)
        unlockedRockets.addAll(progress.unlockedRockets.filter { it in ROCKET_FLEET.indices })
        magnetLevel = progress.magnetLevel.coerceAtLeast(1)
        boosterLevel = progress.boosterLevel.coerceAtLeast(1)
        publishHud()
    }

    fun snapshotProgress(): SavedGameProgress = SavedGameProgress(
        diamonds = diamonds,
        maxAltitude = maxAltitude,
        currentRocketId = currentRocketId,
        unlockedRockets = unlockedRockets.toSet(),
        magnetLevel = magnetLevel,
        boosterLevel = boosterLevel
    )

    fun updateViewport(width: Float, height: Float, density: Float) {
        if (width <= 0f || height <= 0f) return
        val prevW = viewportWidth
        val sizeChanged = abs(width - viewportWidth) > 1f || abs(height - viewportHeight) > 1f
        viewportWidth = width
        viewportHeight = height
        densityScale = density.coerceIn(1f, 4f)

        if (!starsInitialized) {
            starsInitialized = true
            rocketX = width * 0.5f
            targetRocketX = width * 0.5f
            stars.clear()
            repeat(125) {
                stars.add(
                    StarEntity(
                        x = Random.nextFloat() * width,
                        y = Random.nextFloat() * height,
                        size = (Random.nextFloat() * 2.2f + 0.5f) * unitScale(),
                        speedMult = Random.nextFloat() * 0.7f + 0.3f,
                        twinkle = Random.nextFloat() * (2f * PI.toFloat())
                    )
                )
            }
        } else if (sizeChanged) {
            val ratio = if (prevW > 0f) rocketX / prevW else 0.5f
            val margin = rocketMarginPx()
            rocketX = (ratio * width).coerceIn(margin, (width - margin).coerceAtLeast(margin))
            targetRocketX = rocketX
        }
    }

    fun unitScale(): Float {
        // Maps CSS pixels cleanly onto Android screen pixels so objects match visual proportion
        return (min(viewportWidth, viewportHeight) / 400f).coerceIn(1.0f, 3.2f)
    }

    private fun rocketMarginPx(): Float {
        val u = unitScale()
        return max(38f * u, 36f * u * currentRocket.scale)
    }

    fun getMagnetCost(): Long = floor(50.0 * 1.85.pow(magnetLevel - 1)).toLong()
    fun getBoosterCost(): Long = floor(75.0 * 1.9.pow(boosterLevel - 1)).toLong()

    fun triggerThrust(touchX: Float? = null, touchY: Float? = null, moveHorizontally: Boolean = false) {
        if (isHangarOpen) return

        val now = System.currentTimeMillis()
        clickTimestamps.addLast(now)
        while (clickTimestamps.isNotEmpty() && now - clickTimestamps.first() > 1000L) {
            clickTimestamps.removeFirst()
        }
        cps = clickTimestamps.size

        val rocket = currentRocket
        val turboMult = 1.0 + (boosterLevel - 1) * 0.45
        val cpsMult = 1.0 + min(cps * 0.16, 2.8)

        if (velocity < 0.0) {
            velocity *= 0.2
        }

        val impulse = rocket.power * 5.2 * turboMult * cpsMult
        velocity = min(velocity + impulse, rocket.maxSpeed * turboMult)
        thrustBoost = 1.0f
        rocketSquash = 0.85f
        cameraShake = min(4f + cps * 0.8f, 16f) * unitScale()

        if (moveHorizontally && touchX != null) {
            val margin = rocketMarginPx()
            targetRocketX = touchX.coerceIn(margin, (viewportWidth - margin).coerceAtLeast(margin))
        }

        sound.playThrust(cps / 8f)
        showTapHint = false

        val u = unitScale()
        val rx = touchX ?: rocketX
        val ry = touchY ?: (viewportHeight * 0.62f)
        particles.add(
            ParticleEntity(
                type = ParticleType.RING,
                x = rx,
                y = ry,
                radius = 8f * u,
                maxRadius = (55f + cps * 3f) * u,
                alpha = 0.75f,
                color = rocket.accentColor
            )
        )

        val rocketY = viewportHeight * 0.60f
        repeat(9) {
            particles.add(
                ParticleEntity(
                    type = ParticleType.SPARK,
                    x = rocketX + (Random.nextFloat() - 0.5f) * 24f * u * rocket.scale,
                    y = rocketY + 45f * u * rocket.scale,
                    vx = (Random.nextFloat() - 0.5f) * 6f * u,
                    vy = (Random.nextFloat() * 8f + 4f) * u,
                    size = (Random.nextFloat() * 4f + 2f) * u,
                    alpha = 1f,
                    color = rocket.flameColors[Random.nextInt(rocket.flameColors.size)]
                )
            )
        }
        publishHud()
    }

    fun onHorizontalDrag(deltaX: Float) {
        if (isHangarOpen) return
        val margin = rocketMarginPx()
        targetRocketX = (targetRocketX + deltaX * 1.18f)
            .coerceIn(margin, (viewportWidth - margin).coerceAtLeast(margin))
    }

    fun openHangar() {
        isHangarOpen = true
        publishHud()
    }

    fun closeHangar() {
        isHangarOpen = false
        publishHud()
    }

    fun toggleSound() {
        sound.enabled = !sound.enabled
        publishHud()
    }

    fun returnToLaunchpad() {
        altitude = 0.0
        velocity = 0.0
        wasAirborne = false
        currentZoneIndex = 0
        passedBlackHoleUp = false
        passedPortal51kUp = false
        reachedSkyCitiesUp = false
        targetRocketX = viewportWidth * 0.5f
        showTapHint = true
        showBanner("ВОЗВРАЩЕНИЕ НА БАЗУ", "Готовы к новому рекордному старту!")
        onPersist(snapshotProgress())
        publishHud()
    }

    fun upgradeMagnet() {
        val cost = getMagnetCost()
        if (diamonds >= cost) {
            diamonds -= cost
            magnetLevel++
            sound.playPurchase()
            onPersist(snapshotProgress())
            publishHud()
        }
    }

    fun upgradeBooster() {
        val cost = getBoosterCost()
        if (diamonds >= cost) {
            diamonds -= cost
            boosterLevel++
            sound.playPurchase()
            onPersist(snapshotProgress())
            publishHud()
        }
    }

    fun selectRocket(rocketId: Int) {
        if (rocketId in ROCKET_FLEET.indices && unlockedRockets.contains(rocketId)) {
            currentRocketId = rocketId
            sound.playPurchase()
            isHangarOpen = false
            onPersist(snapshotProgress())
            publishHud()
        }
    }

    fun buyRocket(rocketId: Int) {
        val spec = ROCKET_FLEET.getOrNull(rocketId) ?: return
        if (diamonds >= spec.cost) {
            diamonds -= spec.cost
            unlockedRockets.add(spec.id)
            currentRocketId = spec.id
            autoBoostTimer = 2.6f
            showTapHint = false
            sound.playPurchase()
            isHangarOpen = false
            showBanner("КУПЛЕНА: ${spec.name.uppercase()}!", "Включён гипер-форсаж!")
            onPersist(snapshotProgress())
            publishHud()
        }
    }

    fun step(dtRaw: Float, nowMs: Long) {
        val dt = dtRaw.coerceIn(0.001f, 0.08f)
        elapsedTimeSec += dt
        val u = unitScale()

        while (clickTimestamps.isNotEmpty() && nowMs - clickTimestamps.first() > 1000L) {
            clickTimestamps.removeFirst()
        }
        cps = clickTimestamps.size

        if (activeBanner != null && nowMs >= bannerExpiresAtMs) {
            activeBanner = null
        }

        val rocket = currentRocket

        // Smooth horizontal movement
        val prevX = rocketX
        rocketX = lerp(rocketX, targetRocketX, min(1f, dt * 13f))
        val vxHoriz = (rocketX - prevX) / dt

        // Auto-boost after buying a new rocket
        if (autoBoostTimer > 0f) {
            autoBoostTimer = max(0f, autoBoostTimer - dt)
            thrustBoost = 1.0f
            velocity = max(velocity, rocket.maxSpeed * 0.72)
        }

        // Vertical flight physics: thrust -> drag -> hover -> descent
        if (altitude > 0.0 || velocity > 0.0) {
            if (velocity > 0.0) {
                val drag = if (cps > 0) 0.985 else 0.935
                velocity *= drag.pow((dt * 60f).toDouble())
                if (cps == 0 && autoBoostTimer <= 0f && velocity < max(0.8, rocket.power * 0.04)) {
                    velocity = -0.15
                }
            } else if (altitude > 0.0) {
                val gravity = max(0.45, altitude * 0.018)
                val maxFall = max(18.0, min(rocket.maxSpeed * 0.35, altitude * 0.35 + 14.0))
                velocity = max(-maxFall, velocity - gravity * dt)
            }
        }

        thrustBoost = max(0f, thrustBoost - dt * 2.4f)
        cameraShake = max(0f, cameraShake - dt * 28f * u)

        val targetTilt = (vxHoriz / (950f * u)).coerceIn(-0.36f, 0.36f)
        rocketTilt = lerp(rocketTilt, targetTilt, min(1f, dt * 12f))
        rocketSquash = lerp(rocketSquash, 1f, min(1f, dt * 10f))

        altitude += velocity * dt
        if (altitude > 0.2) wasAirborne = true
        if (altitude > maxAltitude) maxAltitude = altitude

        // Touchdown on Earth launchpad
        if (altitude <= 0.0) {
            val impact = abs(velocity)
            altitude = 0.0
            passedBlackHoleUp = false
            passedPortal51kUp = false
            reachedSkyCitiesUp = false

            if (wasAirborne && impact > 0.3) {
                wasAirborne = false
                rocketSquash = max(0.74f, 0.92f - min((impact * 0.004).toFloat(), 0.16f))
                cameraShake = min(18f, 4f + (impact * 0.35).toFloat()) * u
                sound.playLanding(impact)
                onPersist(snapshotProgress())

                val groundY = viewportHeight * 0.72f
                repeat(20) { idx ->
                    val dir = if (idx % 2 == 0) 1f else -1f
                    particles.add(
                        ParticleEntity(
                            type = ParticleType.SMOKE,
                            x = rocketX + (Random.nextFloat() - 0.5f) * 30f * u * rocket.scale,
                            y = groundY - 4f * u,
                            vx = dir * (Random.nextFloat() * 5f + 1.5f) * u,
                            vy = -(Random.nextFloat() * 2.2f + 0.3f) * u,
                            size = (Random.nextFloat() * 11f + 6f) * u,
                            alpha = 0.75f,
                            color = Color(0xFFCBD5E1)
                        )
                    )
                }

                showTapHint = true
                showBanner(
                    "УСПЕШНАЯ ПОСАДКА!",
                    "Приземление на скорости ${NumberFormatter.formatNumber(impact)} км/с"
                )
            }
            if (velocity < 0.0) velocity = 0.0
        }

        // Zone transitions & special cosmic milestones
        var newZoneIdx = 0
        for (i in COSMIC_ZONES.lastIndex downTo 0) {
            if (altitude >= COSMIC_ZONES[i].minAlt) {
                newZoneIdx = i
                break
            }
        }
        if (newZoneIdx != currentZoneIndex) {
            val wentUp = newZoneIdx > currentZoneIndex
            currentZoneIndex = newZoneIdx
            if (wentUp) {
                when {
                    altitude >= 10_000_000.0 && !reachedSkyCitiesUp -> {
                        reachedSkyCitiesUp = true
                        portalFlashAlpha = 0.92f
                        portalFlashMode = PortalFlashMode.SKY_CITY
                        cameraShake = 18f * u
                        sound.playSkyCityHarmony()
                        showBanner(
                            "🏙️ 10 МЛН КМ: НЕБЕСНЫЕ ГОРОДА!",
                            "Новая раса на облаках приветливо машет вам рукой!"
                        )
                        spawnCloudCity()
                        spawnCloudCity()
                    }
                    altitude >= 51_000.0 && !passedPortal51kUp -> {
                        passedPortal51kUp = true
                        portalFlashAlpha = 0.98f
                        portalFlashMode = PortalFlashMode.PINK_BW
                        cameraShake = 24f * u
                        sound.playPortalWarp51k()
                        showBanner(
                            "🌀 51 000 КМ: ВХОД В ПОРТАЛ!",
                            "Розово-Чёрно-Белый Мир Монстров и Лысых Гоблинов!"
                        )
                        repeat(3) { spawnNightmareEntity() }
                    }
                    altitude in 50_000.0..50_999.9 -> {
                        sound.playZoneUp()
                        showBanner(
                            "🌀 50 000 КМ: АСТРАЛЬНЫЙ ПОРТАЛ!",
                            "На 51 000 км откроется вход внутрь портала!"
                        )
                    }
                    altitude >= 11_000.0 && !passedBlackHoleUp -> {
                        passedBlackHoleUp = true
                        portalFlashAlpha = 0.95f
                        portalFlashMode = PortalFlashMode.GREEN
                        cameraShake = 22f * u
                        sound.playBlackHoleWarp()
                        showBanner(
                            "🕳️ 11 000 КМ: ВХОД В ЧЁРНУЮ ДЫРУ!",
                            "Вы перенеслись в Зелёное Измерение Пришельцев!"
                        )
                        spawnAlienUFO()
                        spawnAlienUFO()
                    }
                    altitude in 10_000.0..10_999.9 -> {
                        sound.playZoneUp()
                        showBanner(
                            "🌌 10 000 КМ: ГОЛУБАЯ ГАЛАКТИКА!",
                            "Впереди на 11 000 км видна Чёрная Дыра!"
                        )
                    }
                    else -> {
                        sound.playZoneUp()
                        showBanner("НОВАЯ КОСМИЧЕСКАЯ ЗОНА!", COSMIC_ZONES[newZoneIdx].name)
                    }
                }
            } else {
                if (altitude < 10_800.0) passedBlackHoleUp = false
                if (altitude < 50_800.0) passedPortal51kUp = false
                if (altitude < 9_800_000.0) reachedSkyCitiesUp = false
            }
        }

        galaxyAngle += dt * 0.45f
        blackHoleAngle -= dt * 1.9f
        portal50kAngle += dt * 2.2f
        portalFlashAlpha = max(0f, portalFlashAlpha - dt * 1.15f)

        val visualSpeedBase = when {
            velocity > 0.05 -> min(28.0, 3.0 + log10(velocity + 1.0) * 3.2).toFloat()
            velocity < -0.05 && altitude > 0.0 -> -min(22.0, 1.5 + log10(abs(velocity) + 1.0) * 2.8).toFloat()
            else -> 0f
        }
        val frameScale = dt * 60f
        val visualSpeedPx = visualSpeedBase * u * frameScale

        // Spawn entities scaled by frame rate
        val spawnFactor = frameScale.coerceAtMost(2.5f)
        if (abs(velocity) > 1.0 && altitude > 1.0 && Random.nextFloat() < 0.065f * spawnFactor) {
            spawnDiamond()
        }
        if (abs(velocity) > 2.0 && altitude > 2.0 && Random.nextFloat() < 0.025f * spawnFactor) {
            spawnBgObject()
        }
        if (altitude >= 11_000.0 && altitude < 50_000.0) {
            if (alienShips.size < 4 && Random.nextFloat() < 0.025f * spawnFactor) spawnAlienUFO()
            if (dimensionRifts.size < 5 && Random.nextFloat() < 0.03f * spawnFactor) spawnDimensionRift()
        }
        if (altitude >= 51_000.0 && altitude < 10_000_000.0) {
            if (nightmareEntities.size < 5 && Random.nextFloat() < 0.032f * spawnFactor) spawnNightmareEntity()
            if (monochromeBlocks.size < 7 && Random.nextFloat() < 0.04f * spawnFactor) spawnMonochromeBlock()
        }
        if (altitude >= 10_000_000.0) {
            if (cloudCities.size < 3 && Random.nextFloat() < 0.024f * spawnFactor) spawnCloudCity()
        }
        if (abs(visualSpeedBase) > 11f && Random.nextFloat() < 0.45f * spawnFactor) {
            val isFalling = visualSpeedBase < 0f
            speedLines.add(
                SpeedLineEntity(
                    x = Random.nextFloat() * viewportWidth,
                    y = if (isFalling) viewportHeight + 50f * u else -50f * u,
                    len = (Random.nextFloat() * 90f + 50f) * u,
                    speed = visualSpeedBase * 2.4f * u,
                    alpha = Random.nextFloat() * 0.35f + 0.15f
                )
            )
        }

        // Update stars
        for (i in stars.indices) {
            val s = stars[i]
            s.y += visualSpeedPx * s.speedMult * 1.4f
            s.twinkle += dt * 3f
            if (s.y > viewportHeight) {
                s.y = 0f
                s.x = Random.nextFloat() * viewportWidth
            } else if (s.y < 0f) {
                s.y = viewportHeight
                s.x = Random.nextFloat() * viewportWidth
            }
        }

        // Update monochrome blocks
        for (i in monochromeBlocks.lastIndex downTo 0) {
            val mb = monochromeBlocks[i]
            mb.y += visualSpeedPx * 0.85f
            mb.rot += mb.rotSpeed * dt
            if (mb.y > viewportHeight + 100f * u || mb.y < -120f * u || altitude < 50_900.0 || altitude >= 10_000_000.0) {
                monochromeBlocks.removeAt(i)
            }
        }

        // Update dimension rifts
        for (i in dimensionRifts.lastIndex downTo 0) {
            val rift = dimensionRifts[i]
            rift.y += visualSpeedPx * 0.8f
            rift.pulse += dt * 4f
            if (rift.y > viewportHeight + 120f * u || rift.y < -130f * u || altitude < 10_900.0 || altitude >= 50_000.0) {
                dimensionRifts.removeAt(i)
            }
        }

        // Update background emoji objects
        for (i in bgBodies.lastIndex downTo 0) {
            val b = bgBodies[i]
            b.y += visualSpeedPx * b.speedFactor
            if (b.y > viewportHeight + 80f * u || b.y < -100f * u) {
                bgBodies.removeAt(i)
            }
        }

        // Update speed lines
        for (i in speedLines.lastIndex downTo 0) {
            val l = speedLines[i]
            l.y += l.speed * frameScale
            if (l.y > viewportHeight + 120f * u || l.y < -140f * u) {
                speedLines.removeAt(i)
            }
        }

        val rX = rocketX
        val rY = viewportHeight * 0.60f
        val zone = currentZone

        // Update Alien UFOs
        for (i in alienShips.lastIndex downTo 0) {
            val ufo = alienShips[i]
            ufo.x += ufo.vx * dt
            ufo.bobPhase += dt * 3.2f
            val dist = hypot(rX - ufo.x, rY - ufo.y)
            if (!ufo.greeted && dist < 105f * u * rocket.scale) {
                ufo.greeted = true
                val bonus = max(25L, (18.0 * zone.diamondMult * 0.4).roundToLong())
                diamonds += bonus
                sound.playAlienGreet()
                floatingTexts.add(
                    FloatingTextEntity(
                        x = ufo.x,
                        y = ufo.y - 26f * u,
                        text = "👽 Привет! +${NumberFormatter.formatNumber(bonus)} 💎",
                        alpha = 1.3f,
                        color = Color(0xFF4ADE80)
                    )
                )
            }
            if (ufo.x < -130f * u || ufo.x > viewportWidth + 130f * u || altitude < 10_900.0 || altitude >= 50_000.0) {
                alienShips.removeAt(i)
            }
        }

        // Update Nightmare Entities (Bald Goblins, Ghosts, Leviathans)
        for (i in nightmareEntities.lastIndex downTo 0) {
            val ent = nightmareEntities[i]
            ent.y += visualSpeedPx * 0.88f
            ent.x += ent.vx * dt
            ent.phase += dt * 3.6f
            if (ent.x < 55f * u || ent.x > viewportWidth - 55f * u) {
                ent.vx *= -1f
            }
            val dist = hypot(rX - ent.x, rY - ent.y)
            if (!ent.rewarded && dist < 115f * u * rocket.scale) {
                ent.rewarded = true
                val bonus = max(90L, (70.0 * zone.diamondMult * 0.35).roundToLong())
                diamonds += bonus
                sound.playMonsterRoar()
                val label = when (ent.kind) {
                    NightmareKind.GOBLIN -> "👹 Лысый Гоблин!"
                    NightmareKind.GHOST -> "👻 Призрак!"
                    NightmareKind.LEVIATHAN -> "👾 Чудовище!"
                }
                floatingTexts.add(
                    FloatingTextEntity(
                        x = ent.x,
                        y = ent.y - 32f * u,
                        text = "$label +${NumberFormatter.formatNumber(bonus)} 💎",
                        alpha = 1.4f,
                        color = Color(0xFFF472B6)
                    )
                )
            }
            if (ent.y > viewportHeight + 130f * u || ent.y < -150f * u || altitude < 50_900.0 || altitude >= 10_000_000.0) {
                nightmareEntities.removeAt(i)
            }
        }

        // Update Cloud Cities
        for (i in cloudCities.lastIndex downTo 0) {
            val city = cloudCities[i]
            city.y += visualSpeedPx * 0.72f
            city.x += city.vx * dt
            city.bobPhase += dt * 2.1f
            if (city.x < 115f * u || city.x > viewportWidth - 115f * u) {
                city.vx *= -1f
            }
            val dist = hypot(rX - city.x, rY - city.y)
            if (!city.greeted && dist < 155f * u * max(0.85f, rocket.scale * 0.75f)) {
                city.greeted = true
                val bonus = max(500L, (280.0 * zone.diamondMult * 0.35).roundToLong())
                diamonds += bonus
                sound.playSkyCityHarmony()
                floatingTexts.add(
                    FloatingTextEntity(
                        x = city.x,
                        y = city.y - 68f * u,
                        text = "🏙️ Привет с Облаков! +${NumberFormatter.formatNumber(bonus)} 💎",
                        alpha = 1.5f,
                        color = Color(0xFFFEF08A)
                    )
                )
            }
            if (city.y > viewportHeight + 180f * u || city.y < -210f * u || altitude < 9_900_000.0) {
                cloudCities.removeAt(i)
            }
        }

        // Update Diamonds & Magnet attraction
        val magnetRadius = (65f + magnetLevel * 45f) * u * rocket.scale
        val collectRadius = 48f * u * rocket.scale
        for (i in diamondEntities.lastIndex downTo 0) {
            val d = diamondEntities[i]
            d.y += visualSpeedPx * 1.35f + (if (visualSpeedBase >= 0f) 2f else -1f) * u * frameScale
            d.x += d.vx * frameScale
            d.pulse += dt * 5f

            val dx = rX - d.x
            val dy = rY - d.y
            val dist = hypot(dx, dy)

            if (dist < magnetRadius && dist > 0.1f) {
                val pull = (10f + magnetLevel * 3f) * u * frameScale
                d.x += (dx / dist) * pull
                d.y += (dy / dist) * pull
            }

            if (dist < collectRadius) {
                diamonds += d.value
                sound.playDiamond(d.type)
                floatingTexts.add(
                    FloatingTextEntity(
                        x = d.x,
                        y = d.y,
                        text = "+${NumberFormatter.formatNumber(d.value)} 💎",
                        alpha = 1f,
                        color = when (d.type) {
                            DiamondType.GOLD -> Color(0xFFFDE047)
                            DiamondType.RAINBOW -> Color(0xFFF472B6)
                            DiamondType.BLUE -> Color(0xFF7DD3FC)
                        }
                    )
                )
                diamondEntities.removeAt(i)
                continue
            }

            if (d.y > viewportHeight + 80f * u || d.y < -120f * u) {
                diamondEntities.removeAt(i)
            }
        }

        // Update Particles
        for (i in particles.lastIndex downTo 0) {
            val p = particles[i]
            when (p.type) {
                ParticleType.RING -> {
                    p.radius += (p.maxRadius - p.radius) * min(1f, 0.18f * frameScale)
                    p.alpha -= dt * 2.2f
                }
                ParticleType.SPARK -> {
                    p.x += p.vx * frameScale
                    p.y += p.vy * frameScale
                    p.alpha -= dt * 2.5f
                }
                ParticleType.SMOKE -> {
                    p.x += p.vx * frameScale
                    p.y += p.vy * frameScale
                    p.vx *= 0.95f.pow(frameScale)
                    p.size += dt * 18f * u
                    p.alpha -= dt * 1.15f
                }
            }
            if (p.alpha <= 0f) {
                particles.removeAt(i)
            }
        }

        // Update Floating Texts
        for (i in floatingTexts.lastIndex downTo 0) {
            val ft = floatingTexts[i]
            ft.y -= 55f * u * dt
            ft.alpha -= dt * 1.2f
            if (ft.alpha <= 0f) {
                floatingTexts.removeAt(i)
            }
        }

        // Periodic auto-save every 5 seconds
        saveTimerSec += dt
        if (saveTimerSec >= 5f) {
            saveTimerSec = 0f
            onPersist(snapshotProgress())
        }

        // Update HUD StateFlow smoothly (~20Hz is plenty for crisp readable counters)
        hudSyncTimerSec += dt
        if (hudSyncTimerSec >= 0.05f) {
            hudSyncTimerSec = 0f
            publishHud()
        }

        // Trigger Canvas redraw
        frameTick.longValue = frameTick.longValue + 1L
    }

    private fun spawnDiamond() {
        val u = unitScale()
        val zone = currentZone
        val roll = Random.nextFloat()
        val (type, baseVal, size) = when {
            roll > 0.92f -> Triple(DiamondType.RAINBOW, 15.0, 22f)
            roll > 0.72f -> Triple(DiamondType.GOLD, 5.0, 18f)
            else -> Triple(DiamondType.BLUE, 1.0, 15f)
        }
        val turboBonus = 1.0 + (boosterLevel - 1) * 0.25
        val value = max(1L, (baseVal * zone.diamondMult * turboBonus).roundToLong())
        val isFalling = velocity < -0.5
        val margin = 40f * u
        val span = (viewportWidth - margin * 2f).coerceAtLeast(40f)
        diamondEntities.add(
            DiamondEntity(
                x = Random.nextFloat() * span + margin,
                y = if (isFalling) viewportHeight + 40f * u else -40f * u,
                vx = (Random.nextFloat() - 0.5f) * 1.4f * u,
                size = size * u,
                type = type,
                value = value,
                pulse = Random.nextFloat() * PI.toFloat()
            )
        )
    }

    private fun spawnBgObject() {
        val u = unitScale()
        val zone = currentZone
        val emoji = zone.objects[Random.nextInt(zone.objects.size)]
        val isFalling = velocity < -0.5
        bgBodies.add(
            BgBodyEntity(
                x = Random.nextFloat() * viewportWidth,
                y = if (isFalling) viewportHeight + 60f * u else -60f * u,
                emoji = emoji,
                size = (Random.nextFloat() * 28f + 22f) * u,
                speedFactor = Random.nextFloat() * 0.4f + 0.35f
            )
        )
    }

    private fun spawnAlienUFO() {
        val u = unitScale()
        val fromLeft = Random.nextBoolean()
        alienShips.add(
            AlienUfoEntity(
                x = if (fromLeft) -70f * u else viewportWidth + 70f * u,
                y = Random.nextFloat() * (viewportHeight * 0.55f) + viewportHeight * 0.14f,
                vx = (if (fromLeft) 1f else -1f) * (Random.nextFloat() * 75f + 55f) * u,
                bobPhase = Random.nextFloat() * (2f * PI.toFloat()),
                scale = Random.nextFloat() * 0.35f + 0.85f,
                greeted = false,
                alienColor = if (Random.nextBoolean()) Color(0xFF4ADE80) else Color(0xFFA3E635)
            )
        )
    }

    private fun spawnDimensionRift() {
        val u = unitScale()
        val isFalling = velocity < -0.5
        val margin = 50f * u
        val span = (viewportWidth - margin * 2f).coerceAtLeast(40f)
        dimensionRifts.add(
            DimensionRiftEntity(
                x = Random.nextFloat() * span + margin,
                y = if (isFalling) viewportHeight + 90f * u else -90f * u,
                rx = (Random.nextFloat() * 35f + 28f) * u,
                ry = (Random.nextFloat() * 14f + 10f) * u,
                angle = (Random.nextFloat() - 0.5f) * 0.8f,
                pulse = Random.nextFloat() * (2f * PI.toFloat())
            )
        )
    }

    private fun spawnNightmareEntity() {
        val u = unitScale()
        val roll = Random.nextFloat()
        val kind = when {
            roll < 0.58f -> NightmareKind.GOBLIN
            roll < 0.84f -> NightmareKind.GHOST
            else -> NightmareKind.LEVIATHAN
        }
        val fromLeft = Random.nextBoolean()
        val isFalling = velocity < -0.5
        val margin = 55f * u
        val span = (viewportWidth - margin * 2f).coerceAtLeast(40f)
        nightmareEntities.add(
            NightmareEntity(
                kind = kind,
                x = Random.nextFloat() * span + margin,
                y = if (isFalling) viewportHeight + 90f * u else -90f * u,
                vx = (if (fromLeft) 1f else -1f) * (Random.nextFloat() * 48f + 22f) * u,
                phase = Random.nextFloat() * (2f * PI.toFloat()),
                scale = Random.nextFloat() * 0.35f + 0.88f,
                rewarded = false
            )
        )
    }

    private fun spawnMonochromeBlock() {
        val u = unitScale()
        val isFalling = velocity < -0.5
        monochromeBlocks.add(
            MonochromeBlockEntity(
                x = Random.nextFloat() * viewportWidth,
                y = if (isFalling) viewportHeight + 70f * u else -70f * u,
                size = (Random.nextFloat() * 24f + 14f) * u,
                rot = Random.nextFloat() * (2f * PI.toFloat()),
                rotSpeed = (Random.nextFloat() - 0.5f) * 2.2f,
                styleType = Random.nextInt(3)
            )
        )
    }

    private fun spawnCloudCity() {
        val u = unitScale()
        val isFalling = velocity < -0.5
        val cityScale = (viewportWidth / (520f * u)).coerceIn(0.72f, 1.15f) * (0.85f + Random.nextFloat() * 0.25f)
        val buildings = listOf(
            CloudBuilding(-56f, 22f, 64f, Color(0xFFE0F2FE), "spire", Color(0xFFFDE047)),
            CloudBuilding(-30f, 28f, 92f, Color(0xFFBAE6FD), "dome", Color(0xFFFFFFFF)),
            CloudBuilding(2f, 32f, 112f, Color(0xFFF0F9FF), "needle", Color(0xFFFEF08A)),
            CloudBuilding(38f, 24f, 74f, Color(0xFF7DD3FC), "flat", Color(0xFFFFFFFF))
        )
        val citizens = listOf(
            CloudCitizen(-68f, -6f, Random.nextFloat() * 6.28f, Color(0xFF38BDF8)),
            CloudCitizen(-14f, -8f, Random.nextFloat() * 6.28f, Color(0xFFF59E0B)),
            CloudCitizen(22f, -8f, Random.nextFloat() * 6.28f, Color(0xFFA855F7)),
            CloudCitizen(66f, -6f, Random.nextFloat() * 6.28f, Color(0xFF10B981))
        )
        val margin = 110f * u
        val span = (viewportWidth - margin * 2f).coerceAtLeast(80f)
        cloudCities.add(
            CloudCityEntity(
                x = Random.nextFloat() * span + margin,
                y = if (isFalling) viewportHeight + 130f * u else -140f * u,
                vx = (Random.nextFloat() - 0.5f) * 24f * u,
                scale = cityScale,
                bobPhase = Random.nextFloat() * (2f * PI.toFloat()),
                buildings = buildings,
                citizens = citizens,
                greeted = false
            )
        )
    }

    private fun showBanner(sub: String, title: String) {
        bannerCounter++
        activeBanner = BannerMessage(id = bannerCounter, sub = sub, title = title)
        bannerExpiresAtMs = System.currentTimeMillis() + 3000L
    }

    private fun buildHudState(): HudState {
        val zone = currentZone
        val progress = if (zone.maxAlt.isInfinite() || zone.maxAlt <= zone.minAlt) {
            1f
        } else {
            ((altitude - zone.minAlt) / (zone.maxAlt - zone.minAlt)).toFloat().coerceIn(0f, 1f)
        }
        val mCost = getMagnetCost()
        val bCost = getBoosterCost()
        val canBuy = diamonds >= mCost ||
            diamonds >= bCost ||
            ROCKET_FLEET.any { !unlockedRockets.contains(it.id) && diamonds >= it.cost }

        return HudState(
            diamonds = diamonds,
            altitude = altitude,
            maxAltitude = maxAltitude,
            velocity = velocity,
            cps = cps,
            zoneName = zone.name,
            zoneProgress = progress,
            currentRocket = currentRocket,
            unlockedRockets = unlockedRockets.toSet(),
            magnetLevel = magnetLevel,
            boosterLevel = boosterLevel,
            magnetCost = mCost,
            boosterCost = bCost,
            canBuyAnything = canBuy,
            showReturnBtn = altitude > 5.0,
            showTapHint = showTapHint,
            soundEnabled = sound.enabled,
            isHangarOpen = isHangarOpen,
            banner = activeBanner
        )
    }

    private fun publishHud() {
        _hudState.value = buildHudState()
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
