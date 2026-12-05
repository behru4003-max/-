package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.ROCKET_FLEET
import com.example.game.SavedGameProgress
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.gameProgressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rocket_megagalaxy_v4"
)

class GameProgressRepository(private val context: Context) {
    private object Keys {
        val DIAMONDS = longPreferencesKey("diamonds")
        val MAX_ALTITUDE = doublePreferencesKey("max_altitude")
        val CURRENT_ROCKET_ID = intPreferencesKey("current_rocket_id")
        val UNLOCKED_ROCKETS = stringPreferencesKey("unlocked_rockets")
        val MAGNET_LEVEL = intPreferencesKey("magnet_level")
        val BOOSTER_LEVEL = intPreferencesKey("booster_level")
    }

    suspend fun load(): SavedGameProgress {
        return try {
            context.gameProgressDataStore.data.map { prefs ->
                val diamonds = (prefs[Keys.DIAMONDS] ?: 0L).coerceAtLeast(0L)
                val maxAltitude = (prefs[Keys.MAX_ALTITUDE] ?: 0.0).coerceAtLeast(0.0)
                val rawRocketId = prefs[Keys.CURRENT_ROCKET_ID] ?: 0
                val validRocketId = if (rawRocketId in ROCKET_FLEET.indices) rawRocketId else 0
                val rawUnlocked = prefs[Keys.UNLOCKED_ROCKETS] ?: "0"
                val unlocked = rawUnlocked.split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .filter { it in ROCKET_FLEET.indices }
                    .toMutableSet()
                unlocked.add(0)
                val magnetLevel = (prefs[Keys.MAGNET_LEVEL] ?: 1).coerceAtLeast(1)
                val boosterLevel = (prefs[Keys.BOOSTER_LEVEL] ?: 1).coerceAtLeast(1)
                SavedGameProgress(
                    diamonds = diamonds,
                    maxAltitude = maxAltitude,
                    currentRocketId = validRocketId,
                    unlockedRockets = unlocked,
                    magnetLevel = magnetLevel,
                    boosterLevel = boosterLevel
                )
            }.first()
        } catch (_: Throwable) {
            SavedGameProgress()
        }
    }

    suspend fun save(progress: SavedGameProgress) {
        try {
            context.gameProgressDataStore.edit { prefs ->
                prefs[Keys.DIAMONDS] = progress.diamonds.coerceAtLeast(0L)
                prefs[Keys.MAX_ALTITUDE] = progress.maxAltitude.coerceAtLeast(0.0)
                prefs[Keys.CURRENT_ROCKET_ID] = progress.currentRocketId
                prefs[Keys.UNLOCKED_ROCKETS] = progress.unlockedRockets.sorted().joinToString(",")
                prefs[Keys.MAGNET_LEVEL] = progress.magnetLevel.coerceAtLeast(1)
                prefs[Keys.BOOSTER_LEVEL] = progress.boosterLevel.coerceAtLeast(1)
            }
        } catch (_: Throwable) {
            // Ignore storage write errors gracefully
        }
    }
}
