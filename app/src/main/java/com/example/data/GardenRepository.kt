package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GardenPlot
import com.example.model.GrowthStage
import com.example.model.PlantNeed
import com.example.model.PlantType
import com.example.model.defaultStarterPlots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.gardenDataStore: DataStore<Preferences> by preferencesDataStore(name = "kebun_ceria_prefs")

data class SavedGardenData(
    val plots: List<GardenPlot>,
    val harvestCounts: Map<PlantType, Int>,
    val butterfliesFreed: Int,
    val soundEnabled: Boolean
)

interface GardenStorage {
    val gardenDataFlow: Flow<SavedGardenData>
    suspend fun saveGardenState(
        plots: List<GardenPlot>,
        harvestCounts: Map<PlantType, Int>,
        butterfliesFreed: Int,
        soundEnabled: Boolean
    )
    suspend fun saveSoundEnabled(enabled: Boolean)
}

class GardenRepository(private val context: Context) : GardenStorage {

    private object Keys {
        val PLOTS_JSON = stringPreferencesKey("plots_json")
        val HARVEST_JSON = stringPreferencesKey("harvest_json")
        val BUTTERFLIES_FREED = intPreferencesKey("butterflies_freed")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    override val gardenDataFlow: Flow<SavedGardenData> = context.gardenDataStore.data.map { prefs ->
        val plots = decodePlots(prefs[Keys.PLOTS_JSON]) ?: defaultStarterPlots()
        val harvests = decodeHarvests(prefs[Keys.HARVEST_JSON])
        val butterflies = prefs[Keys.BUTTERFLIES_FREED] ?: 0
        val sound = prefs[Keys.SOUND_ENABLED] ?: true
        SavedGardenData(
            plots = plots,
            harvestCounts = harvests,
            butterfliesFreed = butterflies,
            soundEnabled = sound
        )
    }

    override suspend fun saveGardenState(
        plots: List<GardenPlot>,
        harvestCounts: Map<PlantType, Int>,
        butterfliesFreed: Int,
        soundEnabled: Boolean
    ) {
        context.gardenDataStore.edit { prefs ->
            prefs[Keys.PLOTS_JSON] = encodePlots(plots)
            prefs[Keys.HARVEST_JSON] = encodeHarvests(harvestCounts)
            prefs[Keys.BUTTERFLIES_FREED] = butterfliesFreed
            prefs[Keys.SOUND_ENABLED] = soundEnabled
        }
    }

    override suspend fun saveSoundEnabled(enabled: Boolean) {
        context.gardenDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    private fun encodePlots(plots: List<GardenPlot>): String {
        val array = JSONArray()
        plots.forEach { plot ->
            val obj = JSONObject()
            obj.put("index", plot.index)
            obj.put("plantId", plot.plantType?.id ?: "")
            obj.put("stage", plot.stage.step)
            obj.put("need", plot.need.name)
            obj.put("wet", plot.isSoilWet)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodePlots(json: String?): List<GardenPlot>? {
        if (json.isNullOrBlank()) return null
        return runCatching {
            val array = JSONArray(json)
            if (array.length() != 6) return null
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                val plantType = PlantType.fromId(obj.optString("plantId").takeIf { it.isNotEmpty() })
                val stage = if (plantType == null) {
                    GrowthStage.EMPTY
                } else {
                    GrowthStage.fromStep(obj.optInt("stage", 1))
                }
                val need = if (plantType == null) {
                    PlantNeed.NONE
                } else {
                    PlantNeed.fromName(obj.optString("need"))
                }
                GardenPlot(
                    index = obj.optInt("index", i),
                    plantType = plantType,
                    stage = stage,
                    need = need,
                    isSoilWet = obj.optBoolean("wet", false)
                )
            }
        }.getOrNull()
    }

    private fun encodeHarvests(counts: Map<PlantType, Int>): String {
        val obj = JSONObject()
        counts.forEach { (plant, count) ->
            if (count > 0) obj.put(plant.id, count)
        }
        return obj.toString()
    }

    private fun decodeHarvests(json: String?): Map<PlantType, Int> {
        if (json.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(json)
            buildMap {
                PlantType.entries.forEach { plant ->
                    val count = obj.optInt(plant.id, 0)
                    if (count > 0) put(plant, count)
                }
            }
        }.getOrDefault(emptyMap())
    }
}
