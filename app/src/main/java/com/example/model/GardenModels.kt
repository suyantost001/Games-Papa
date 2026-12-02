package com.example.model

enum class PlantType(
    val id: String,
    val displayName: String,
    val funFact: String,
    val primaryColorHex: Long,
    val badgeColorHex: Long
) {
    SUNFLOWER(
        id = "sunflower",
        displayName = "Bunga Matahari",
        funFact = "Selalu menghadap cahaya matahari!",
        primaryColorHex = 0xFFFFC107,
        badgeColorHex = 0xFFFFF3C4
    ),
    STRAWBERRY(
        id = "strawberry",
        displayName = "Stroberi",
        funFact = "Merah manis penuh vitamin!",
        primaryColorHex = 0xFFFF4F64,
        badgeColorHex = 0xFFFFE0E4
    ),
    CARROT(
        id = "carrot",
        displayName = "Wortel",
        funFact = "Baik untuk mata yang sehat!",
        primaryColorHex = 0xFFFF7A22,
        badgeColorHex = 0xFFFFE9D6
    ),
    TULIP(
        id = "tulip",
        displayName = "Bunga Tulip",
        funFact = "Kelopak indahnya mekar di pagi hari!",
        primaryColorHex = 0xFFA45DFF,
        badgeColorHex = 0xFFF1E3FF
    ),
    WATERMELON(
        id = "watermelon",
        displayName = "Semangka",
        funFact = "Segar dan banyak airnya!",
        primaryColorHex = 0xFF39B54A,
        badgeColorHex = 0xFFDCF7DF
    ),
    TOMATO(
        id = "tomato",
        displayName = "Tomat Ceri",
        funFact = "Bulat mungil dan berkilau!",
        primaryColorHex = 0xFFE53935,
        badgeColorHex = 0xFFFFE1DF
    );

    companion object {
        fun fromId(id: String?): PlantType? = entries.firstOrNull { it.id == id }
    }
}

enum class GrowthStage(val step: Int, val label: String) {
    EMPTY(0, "Kosong"),
    SEEDLING(1, "Tunas Kecil"),
    GROWING(2, "Tumbuh Daun"),
    BLOOMING(3, "Hampir Siap"),
    RIPE(4, "Siap Panen!");

    companion object {
        fun fromStep(step: Int): GrowthStage = entries.firstOrNull { it.step == step } ?: EMPTY
    }
}

enum class PlantNeed(val label: String) {
    NONE(""),
    WATER("Haus!"),
    SUN("Butuh Sinar!"),
    COMPOST("Butuh Pupuk!"),
    SHOO_BUG("Ada Ulat!");

    companion object {
        fun fromName(name: String?): PlantNeed =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class GardenTool(val label: String) {
    SEED("Bibit"),
    WATER("Siram"),
    SUN("Matahari"),
    COMPOST("Pupuk")
}

enum class PlotEffect {
    NONE,
    PLANTED,
    WATERED,
    SUNLIT,
    FERTILIZED,
    BUG_SHOOED,
    HARVESTED
}

data class GardenPlot(
    val index: Int,
    val plantType: PlantType? = null,
    val stage: GrowthStage = GrowthStage.EMPTY,
    val need: PlantNeed = PlantNeed.NONE,
    val isSoilWet: Boolean = false,
    val effectCounter: Int = 0,
    val lastEffect: PlotEffect = PlotEffect.NONE
)

data class GardenSticker(
    val id: String,
    val title: String,
    val description: String,
    val requiredTotalHarvests: Int = 0,
    val specificPlant: PlantType? = null,
    val requiredSpecificCount: Int = 0,
    val requiredButterflies: Int = 0
) {
    fun isUnlocked(
        harvestCounts: Map<PlantType, Int>,
        butterfliesFreed: Int
    ): Boolean {
        val total = harvestCounts.values.sum()
        if (requiredTotalHarvests > 0 && total < requiredTotalHarvests) return false
        if (specificPlant != null && (harvestCounts[specificPlant] ?: 0) < requiredSpecificCount) {
            return false
        }
        if (requiredButterflies > 0 && butterfliesFreed < requiredButterflies) return false
        return true
    }
}

object GardenCatalog {
    val stickers: List<GardenSticker> = listOf(
        GardenSticker(
            id = "first_harvest",
            title = "Petani Cilik",
            description = "Panen tanaman pertamamu!",
            requiredTotalHarvests = 1
        ),
        GardenSticker(
            id = "sunflower_pal",
            title = "Sahabat Matahari",
            description = "Panen 2 Bunga Matahari",
            specificPlant = PlantType.SUNFLOWER,
            requiredSpecificCount = 2
        ),
        GardenSticker(
            id = "strawberry_sweet",
            title = "Pecinta Stroberi",
            description = "Panen 2 Stroberi manis",
            specificPlant = PlantType.STRAWBERRY,
            requiredSpecificCount = 2
        ),
        GardenSticker(
            id = "butterfly_friend",
            title = "Teman Kupu-Kupu",
            description = "Ubah 1 ulat menjadi kupu-kupu",
            requiredButterflies = 1
        ),
        GardenSticker(
            id = "watermelon_champ",
            title = "Jagoan Semangka",
            description = "Panen 2 Semangka segar",
            specificPlant = PlantType.WATERMELON,
            requiredSpecificCount = 2
        ),
        GardenSticker(
            id = "rainbow_garden",
            title = "Kebun Pelangi",
            description = "Panen 10 tanaman di kebun!",
            requiredTotalHarvests = 10
        )
    )
}

data class GardenUiState(
    val plots: List<GardenPlot> = defaultStarterPlots(),
    val selectedTool: GardenTool = GardenTool.WATER,
    val highlightedToolHint: GardenTool? = null,
    val harvestCounts: Map<PlantType, Int> = emptyMap(),
    val butterfliesFreed: Int = 0,
    val soundEnabled: Boolean = true,
    val activeSeedPickerPlotIndex: Int? = null,
    val celebrationMessage: String? = null,
    val newlyUnlockedSticker: GardenSticker? = null,
    val skySunActive: Boolean = false,
    val skyRainActive: Boolean = false
) {
    val totalHarvested: Int
        get() = harvestCounts.values.sum()
}

fun defaultStarterPlots(): List<GardenPlot> = listOf(
    GardenPlot(
        index = 0,
        plantType = PlantType.SUNFLOWER,
        stage = GrowthStage.SEEDLING,
        need = PlantNeed.WATER,
        isSoilWet = false
    ),
    GardenPlot(
        index = 1,
        plantType = PlantType.STRAWBERRY,
        stage = GrowthStage.GROWING,
        need = PlantNeed.SUN,
        isSoilWet = true
    ),
    GardenPlot(index = 2),
    GardenPlot(index = 3),
    GardenPlot(index = 4),
    GardenPlot(index = 5)
)
