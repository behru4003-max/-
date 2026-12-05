package com.example.game

import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.floor

data class CosmicZone(
    val name: String,
    val minAlt: Double,
    val maxAlt: Double,
    val skyTop: Color,
    val skyBottom: Color,
    val starAlpha: Float,
    val diamondMult: Int,
    val objects: List<String>
)

data class RocketSpec(
    val id: Int,
    val name: String,
    val tag: String,
    val desc: String,
    val cost: Long,
    val power: Double,
    val maxSpeed: Double,
    val scale: Float,
    val bodyColor: Color,
    val accentColor: Color,
    val flameColors: List<Color>,
    val boosters: Int,
    val icon: String,
    val isUltimate: Boolean = false
)

enum class DiamondType { BLUE, GOLD, RAINBOW }
enum class ParticleType { RING, SPARK, SMOKE }
enum class NightmareKind { GOBLIN, GHOST, LEVIATHAN }
enum class PortalFlashMode { GREEN, PINK_BW, SKY_CITY }

data class StarEntity(
    var x: Float,
    var y: Float,
    val size: Float,
    val speedMult: Float,
    var twinkle: Float
)

data class DiamondEntity(
    var x: Float,
    var y: Float,
    val vx: Float,
    val size: Float,
    val type: DiamondType,
    val value: Long,
    var pulse: Float
)

data class ParticleEntity(
    val type: ParticleType,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var radius: Float = 0f,
    val maxRadius: Float = 0f,
    var size: Float = 0f,
    var alpha: Float = 1f,
    val color: Color
)

data class FloatingTextEntity(
    var x: Float,
    var y: Float,
    val text: String,
    var alpha: Float,
    val color: Color
)

data class BgBodyEntity(
    val x: Float,
    var y: Float,
    val emoji: String,
    val size: Float,
    val speedFactor: Float
)

data class SpeedLineEntity(
    val x: Float,
    var y: Float,
    val len: Float,
    val speed: Float,
    val alpha: Float
)

data class AlienUfoEntity(
    var x: Float,
    val y: Float,
    val vx: Float,
    var bobPhase: Float,
    val scale: Float,
    var greeted: Boolean,
    val alienColor: Color
)

data class DimensionRiftEntity(
    val x: Float,
    var y: Float,
    val rx: Float,
    val ry: Float,
    val angle: Float,
    var pulse: Float
)

data class NightmareEntity(
    val kind: NightmareKind,
    var x: Float,
    var y: Float,
    var vx: Float,
    var phase: Float,
    val scale: Float,
    var rewarded: Boolean
)

data class MonochromeBlockEntity(
    val x: Float,
    var y: Float,
    val size: Float,
    var rot: Float,
    val rotSpeed: Float,
    val styleType: Int
)

data class CloudBuilding(
    val dx: Float,
    val w: Float,
    val h: Float,
    val color: Color,
    val roof: String,
    val winColor: Color
)

data class CloudCitizen(
    val dx: Float,
    val dy: Float,
    val phase: Float,
    val robe: Color
)

data class CloudCityEntity(
    var x: Float,
    var y: Float,
    var vx: Float,
    val scale: Float,
    var bobPhase: Float,
    val buildings: List<CloudBuilding>,
    val citizens: List<CloudCitizen>,
    var greeted: Boolean
)

data class SkyRay(
    val xRatio: Float,
    val width: Float,
    val sway: Float
)

data class BannerMessage(
    val id: Long,
    val sub: String,
    val title: String
)

data class SavedGameProgress(
    val diamonds: Long = 0L,
    val maxAltitude: Double = 0.0,
    val currentRocketId: Int = 0,
    val unlockedRockets: Set<Int> = setOf(0),
    val magnetLevel: Int = 1,
    val boosterLevel: Int = 1
)

data class HudState(
    val diamonds: Long = 0L,
    val altitude: Double = 0.0,
    val maxAltitude: Double = 0.0,
    val velocity: Double = 0.0,
    val cps: Int = 0,
    val zoneName: String = COSMIC_ZONES.first().name,
    val zoneProgress: Float = 0f,
    val currentRocket: RocketSpec = ROCKET_FLEET.first(),
    val unlockedRockets: Set<Int> = setOf(0),
    val magnetLevel: Int = 1,
    val boosterLevel: Int = 1,
    val magnetCost: Long = 50L,
    val boosterCost: Long = 75L,
    val canBuyAnything: Boolean = false,
    val showReturnBtn: Boolean = false,
    val showTapHint: Boolean = true,
    val soundEnabled: Boolean = true,
    val isHangarOpen: Boolean = false,
    val banner: BannerMessage? = null
)

val COSMIC_ZONES = listOf(
    CosmicZone(
        name = "Земля и Стратосфера",
        minAlt = 0.0,
        maxAlt = 500.0,
        skyTop = Color(0xFF0C4A6E),
        skyBottom = Color(0xFF38BDF8),
        starAlpha = 0.15f,
        diamondMult = 1,
        objects = listOf("☁️", "🎈", "🛰️", "🦅")
    ),
    CosmicZone(
        name = "Открытый Космос",
        minAlt = 500.0,
        maxAlt = 3500.0,
        skyTop = Color(0xFF020617),
        skyBottom = Color(0xFF0F172A),
        starAlpha = 0.85f,
        diamondMult = 2,
        objects = listOf("🛰️", "☄️", "🌑", "✨")
    ),
    CosmicZone(
        name = "Солнечная Система и Млечный Путь",
        minAlt = 3500.0,
        maxAlt = 10000.0,
        skyTop = Color(0xFF090D16),
        skyBottom = Color(0xFF1E1B4B),
        starAlpha = 0.95f,
        diamondMult = 5,
        objects = listOf("🪐", "☀️", "☄️", "🌟")
    ),
    CosmicZone(
        name = "Голубая Галактика (10 000+ км)",
        minAlt = 10000.0,
        maxAlt = 11000.0,
        skyTop = Color(0xFF021536),
        skyBottom = Color(0xFF0369A1),
        starAlpha = 1.0f,
        diamondMult = 15,
        objects = listOf("🌌", "💠", "✨", "💫")
    ),
    CosmicZone(
        name = "Зелёное Измерение Пришельцев",
        minAlt = 11000.0,
        maxAlt = 50000.0,
        skyTop = Color(0xFF022C22),
        skyBottom = Color(0xFF15803D),
        starAlpha = 1.0f,
        diamondMult = 45,
        objects = listOf("👽", "🛸", "🦠", "❇️")
    ),
    CosmicZone(
        name = "Астральный Портал (50 000 км)",
        minAlt = 50000.0,
        maxAlt = 51000.0,
        skyTop = Color(0xFF09090B),
        skyBottom = Color(0xFF831843),
        starAlpha = 1.0f,
        diamondMult = 110,
        objects = listOf("🌀", "🔮", "✨", "👁️")
    ),
    CosmicZone(
        name = "Розово-Чёрно-Белый Мир Монстров",
        minAlt = 51000.0,
        maxAlt = 10_000_000.0,
        skyTop = Color(0xFF050505),
        skyBottom = Color(0xFFBE185D),
        starAlpha = 1.0f,
        diamondMult = 260,
        objects = listOf("👻", "👹", "💀", "🩷")
    ),
    CosmicZone(
        name = "Небесные Города на Облаках (10+ млн км)",
        minAlt = 10_000_000.0,
        maxAlt = 1_000_000_000.0,
        skyTop = Color(0xFF0369A1),
        skyBottom = Color(0xFFBAE6FD),
        starAlpha = 0.45f,
        diamondMult = 1800,
        objects = listOf("☁️", "🏙️", "🕊️", "✨")
    ),
    CosmicZone(
        name = "Мегагалактика и Бесконечность",
        minAlt = 1_000_000_000.0,
        maxAlt = Double.POSITIVE_INFINITY,
        skyTop = Color(0xFF000000),
        skyBottom = Color(0xFFDB2777),
        starAlpha = 1.0f,
        diamondMult = 6500,
        objects = listOf("👑", "💎", "🏙️", "🌌")
    )
)

val ROCKET_FLEET = listOf(
    RocketSpec(
        id = 0,
        name = "Малютка",
        tag = "Самая маленькая",
        desc = "Компактная ракета. Быстрыми нажатиями уверенно уходит на орбиту!",
        cost = 0L,
        power = 3.8,
        maxSpeed = 500.0,
        scale = 0.72f,
        bodyColor = Color(0xFFF8FAFC),
        accentColor = Color(0xFFEF4444),
        flameColors = listOf(Color(0xFFF97316), Color(0xFFFACC15)),
        boosters = 0,
        icon = "🚀"
    ),
    RocketSpec(
        id = 1,
        name = "Стрела",
        tag = "Лёгкий перехватчик",
        desc = "Обтекаемый синий корпус для быстрого выхода к поясу планет.",
        cost = 50L,
        power = 12.0,
        maxSpeed = 1400.0,
        scale = 0.9f,
        bodyColor = Color(0xFF38BDF8),
        accentColor = Color(0xFF0284C7),
        flameColors = listOf(Color(0xFF38BDF8), Color(0xFFE0F2FE)),
        boosters = 0,
        icon = "🛸"
    ),
    RocketSpec(
        id = 2,
        name = "Титан-X",
        tag = "Тяжёлый ускоритель",
        desc = "Мощные боковые ускорители легко доносят до Голубой Галактики (10 000 км) и Чёрной Дыры!",
        cost = 200L,
        power = 40.0,
        maxSpeed = 3800.0,
        scale = 1.12f,
        bodyColor = Color(0xFFFB923C),
        accentColor = Color(0xFFEA580C),
        flameColors = listOf(Color(0xFFFB923C), Color(0xFFFEF08A)),
        boosters = 2,
        icon = "🛰️"
    ),
    RocketSpec(
        id = 3,
        name = "Галактический Крейсер",
        tag = "Фиолетовый звездолёт",
        desc = "Плазменный двигатель для исследования Зелёного Измерения Пришельцев и Портала 50 000 км.",
        cost = 750L,
        power = 140.0,
        maxSpeed = 14000.0,
        scale = 1.34f,
        bodyColor = Color(0xFFA855F7),
        accentColor = Color(0xFF581C87),
        flameColors = listOf(Color(0xFFE879F9), Color(0xFFF5D0FE)),
        boosters = 2,
        icon = "☄️"
    ),
    RocketSpec(
        id = 4,
        name = "Покоритель Мегагалактики",
        tag = "Сверхтяжёлый дредноут",
        desc = "Четыре реактора прорываются сквозь Портал 51 000 км к миру гоблинов и приближают Небесные Города!",
        cost = 2500L,
        power = 950.0,
        maxSpeed = 120000.0,
        scale = 1.58f,
        bodyColor = Color(0xFF22D3EE),
        accentColor = Color(0xFFEAB308),
        flameColors = listOf(Color(0xFF38BDF8), Color(0xFFFEF08A)),
        boosters = 4,
        icon = "🔥"
    ),
    RocketSpec(
        id = 5,
        name = "Абсолют Бесконечности",
        tag = "Самая большая и сильная",
        desc = "Гигантский золотой космический ковчег. Легко доносит до Небесных Городов на Облаках (10 млн км) и выше!",
        cost = 10000L,
        power = 18500.0,
        maxSpeed = 2_400_000.0,
        scale = 1.85f,
        bodyColor = Color(0xFFFBBF24),
        accentColor = Color(0xFFFFFFFF),
        flameColors = listOf(Color(0xFFF472B6), Color(0xFF38BDF8), Color(0xFFFEF08A)),
        boosters = 4,
        icon = "👑",
        isUltimate = true
    )
)

object NumberFormatter {
    private val ruLocale = Locale("ru", "RU")

    fun formatNumber(num: Double): String {
        if (!num.isFinite() || num.isNaN()) return "0"
        return when {
            num < 1_000.0 -> floor(num).toLong().toString()
            num < 1e6 -> String.format(Locale.US, "%.1f тыс.", num / 1e3)
            num < 1e9 -> String.format(Locale.US, "%.2f млн", num / 1e6)
            num < 1e12 -> String.format(Locale.US, "%.2f млрд", num / 1e9)
            num < 1e15 -> String.format(Locale.US, "%.2f трлн", num / 1e12)
            else -> String.format(Locale.US, "%.2e", num)
        }
    }

    fun formatNumber(num: Long): String = formatNumber(num.toDouble())

    fun formatAltitude(altKm: Double): String {
        if (!altKm.isFinite() || altKm.isNaN() || altKm <= 0.0) return "0 м"
        if (altKm < 1.0) {
            return "${floor(altKm * 1000.0).toLong()} м"
        }
        if (altKm < 1_000_000.0) {
            val formatted = NumberFormat.getIntegerInstance(ruLocale).format(floor(altKm).toLong())
            return "$formatted км"
        }
        if (altKm < 9.461e12) {
            return "${formatNumber(altKm)} км"
        }
        val lightYears = altKm / 9.461e12
        if (lightYears < 3.26156e6) {
            return "${formatNumber(lightYears)} св. лет"
        }
        val megaparsecs = lightYears / 3.26156e6
        return "${formatNumber(megaparsecs)} Мпк"
    }

    fun formatPower(power: Double): String {
        return if (power % 1.0 == 0.0) {
            formatNumber(power)
        } else {
            String.format(Locale.US, "%.1f", power)
        }
    }
}
