package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.GardenAudioFeedback
import com.example.data.GardenStorage
import com.example.model.GardenCatalog
import com.example.model.GardenPlot
import com.example.model.GardenSticker
import com.example.model.GardenTool
import com.example.model.GardenUiState
import com.example.model.GrowthStage
import com.example.model.PlantNeed
import com.example.model.PlantType
import com.example.model.PlotEffect
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class GardenViewModel(
    private val repository: GardenStorage,
    private val audio: GardenAudioFeedback,
    private val random: Random = Random.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow(GardenUiState())
    val uiState: StateFlow<GardenUiState> = _uiState.asStateFlow()

    private var bannerClearJob: Job? = null
    private var hintClearJob: Job? = null
    private var skyWeatherJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = repository.gardenDataFlow.first()
            _uiState.update {
                it.copy(
                    plots = saved.plots,
                    harvestCounts = saved.harvestCounts,
                    butterfliesFreed = saved.butterfliesFreed,
                    soundEnabled = saved.soundEnabled
                )
            }
        }
    }

    fun onToolSelected(tool: GardenTool) {
        _uiState.update { state ->
            if (tool == GardenTool.SEED) {
                val firstEmpty = state.plots.firstOrNull { it.stage == GrowthStage.EMPTY }?.index
                state.copy(
                    selectedTool = tool,
                    highlightedToolHint = null,
                    activeSeedPickerPlotIndex = firstEmpty,
                    celebrationMessage = if (firstEmpty == null) {
                        "Semua pot sudah terisi! Rawat dan panen dulu ya."
                    } else {
                        state.celebrationMessage
                    }
                )
            } else {
                state.copy(
                    selectedTool = tool,
                    highlightedToolHint = null
                )
            }
        }
    }

    fun onPlotTapped(index: Int) {
        val current = _uiState.value
        val plot = current.plots.getOrNull(index) ?: return

        when {
            plot.stage == GrowthStage.EMPTY -> {
                _uiState.update { it.copy(activeSeedPickerPlotIndex = index, highlightedToolHint = null) }
            }

            plot.stage == GrowthStage.RIPE -> {
                harvestPlot(index)
            }

            plot.need == PlantNeed.SHOO_BUG -> {
                shooBug(index)
            }

            else -> {
                applySelectedToolToGrowingPlot(index, plot)
            }
        }
    }

    fun onNeedBubbleTapped(index: Int) {
        val plot = _uiState.value.plots.getOrNull(index) ?: return
        when (plot.need) {
            PlantNeed.WATER -> {
                _uiState.update { it.copy(selectedTool = GardenTool.WATER, highlightedToolHint = null) }
                applyCareAction(index, GardenTool.WATER)
            }
            PlantNeed.SUN -> {
                _uiState.update { it.copy(selectedTool = GardenTool.SUN, highlightedToolHint = null) }
                applyCareAction(index, GardenTool.SUN)
            }
            PlantNeed.COMPOST -> {
                _uiState.update { it.copy(selectedTool = GardenTool.COMPOST, highlightedToolHint = null) }
                applyCareAction(index, GardenTool.COMPOST)
            }
            PlantNeed.SHOO_BUG -> shooBug(index)
            PlantNeed.NONE -> {
                if (plot.stage == GrowthStage.RIPE) harvestPlot(index)
            }
        }
    }

    fun onSeedSelected(plantType: PlantType) {
        val state = _uiState.value
        val targetIndex = state.activeSeedPickerPlotIndex
            ?: state.plots.firstOrNull { it.stage == GrowthStage.EMPTY }?.index
            ?: return

        val updatedPlots = state.plots.map { plot ->
            if (plot.index == targetIndex) {
                plot.copy(
                    plantType = plantType,
                    stage = GrowthStage.SEEDLING,
                    need = PlantNeed.WATER,
                    isSoilWet = false,
                    effectCounter = plot.effectCounter + 1,
                    lastEffect = PlotEffect.PLANTED
                )
            } else {
                plot
            }
        }

        _uiState.update {
            it.copy(
                plots = updatedPlots,
                activeSeedPickerPlotIndex = null,
                selectedTool = GardenTool.WATER,
                highlightedToolHint = null
            )
        }
        audio.playPlant(state.soundEnabled)
        showMessage("Hore! Bibit ${plantType.displayName} ditanam! Sekarang siram air ya.")
        persistState()
    }

    fun dismissSeedPicker() {
        _uiState.update { it.copy(activeSeedPickerPlotIndex = null) }
    }

    fun dismissStickerDialog() {
        _uiState.update { it.copy(newlyUnlockedSticker = null) }
    }

    fun onSkySunTapped() {
        val state = _uiState.value
        var helpedAny = false
        val updatedPlots = state.plots.map { plot ->
            if (plot.need == PlantNeed.SUN) {
                helpedAny = true
                advancePlotGrowth(plot, PlotEffect.SUNLIT, makeWet = false)
            } else {
                plot
            }
        }
        audio.playSun(state.soundEnabled)
        _uiState.update {
            it.copy(
                plots = updatedPlots,
                skySunActive = true,
                highlightedToolHint = null
            )
        }
        showMessage(
            if (helpedAny) "Sinar matahari hangat membuat tanaman senang!"
            else "Matahari bersinar cerah di kebun!"
        )
        skyWeatherJob?.cancel()
        skyWeatherJob = viewModelScope.launch {
            delay(1400)
            _uiState.update { it.copy(skySunActive = false) }
        }
        if (helpedAny) persistState()
    }

    fun onSkyCloudTapped() {
        val state = _uiState.value
        var wateredAny = false
        val updatedPlots = state.plots.map { plot ->
            if (plot.need == PlantNeed.WATER) {
                wateredAny = true
                advancePlotGrowth(plot, PlotEffect.WATERED, makeWet = true)
            } else {
                plot
            }
        }
        audio.playWater(state.soundEnabled)
        _uiState.update {
            it.copy(
                plots = updatedPlots,
                skyRainActive = true,
                highlightedToolHint = null
            )
        }
        showMessage(
            if (wateredAny) "Hujan rintik menyiram semua tanaman yang haus!"
            else "Awan sejuk lewat di atas kebun!"
        )
        skyWeatherJob?.cancel()
        skyWeatherJob = viewModelScope.launch {
            delay(1500)
            _uiState.update { it.copy(skyRainActive = false) }
        }
        if (wateredAny) persistState()
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        _uiState.update { it.copy(soundEnabled = next) }
        if (next) audio.playPlant(true)
        viewModelScope.launch {
            repository.saveSoundEnabled(next)
        }
    }

    fun resetGardenPlots() {
        val emptyPlots = List(6) { index -> GardenPlot(index = index) }
        _uiState.update {
            it.copy(
                plots = emptyPlots,
                activeSeedPickerPlotIndex = null,
                highlightedToolHint = null,
                celebrationMessage = "Kebun sudah rapi! Ayo tanam bibit baru!"
            )
        }
        persistState()
    }

    private fun applySelectedToolToGrowingPlot(index: Int, plot: GardenPlot) {
        val tool = _uiState.value.selectedTool
        val requiredTool = when (plot.need) {
            PlantNeed.WATER -> GardenTool.WATER
            PlantNeed.SUN -> GardenTool.SUN
            PlantNeed.COMPOST -> GardenTool.COMPOST
            PlantNeed.SHOO_BUG, PlantNeed.NONE -> null
        }

        if (requiredTool != null && tool == requiredTool) {
            applyCareAction(index, tool)
        } else if (requiredTool != null) {
            audio.playHint(_uiState.value.soundEnabled)
            val hintText = when (requiredTool) {
                GardenTool.WATER -> "Tanaman haus! Ketuk tombol Siram."
                GardenTool.SUN -> "Tanaman butuh cahaya! Ketuk tombol Matahari."
                GardenTool.COMPOST -> "Beri nutrisi yuk! Ketuk tombol Pupuk."
                GardenTool.SEED -> "Pilih bibit dulu!"
            }
            _uiState.update { it.copy(highlightedToolHint = requiredTool) }
            showMessage(hintText)
            hintClearJob?.cancel()
            hintClearJob = viewModelScope.launch {
                delay(2400)
                _uiState.update { it.copy(highlightedToolHint = null) }
            }
        }
    }

    private fun applyCareAction(index: Int, tool: GardenTool) {
        val state = _uiState.value
        val plot = state.plots.getOrNull(index) ?: return
        val plantName = plot.plantType?.displayName ?: "Tanaman"

        val effect = when (tool) {
            GardenTool.WATER -> PlotEffect.WATERED
            GardenTool.SUN -> PlotEffect.SUNLIT
            GardenTool.COMPOST -> PlotEffect.FERTILIZED
            GardenTool.SEED -> PlotEffect.PLANTED
        }

        val updatedPlots = state.plots.map { item ->
            if (item.index == index) {
                advancePlotGrowth(
                    plot = item,
                    effect = effect,
                    makeWet = tool == GardenTool.WATER || item.isSoilWet
                )
            } else {
                item
            }
        }

        when (tool) {
            GardenTool.WATER -> audio.playWater(state.soundEnabled)
            GardenTool.SUN -> audio.playSun(state.soundEnabled)
            GardenTool.COMPOST -> audio.playCompost(state.soundEnabled)
            GardenTool.SEED -> Unit
        }

        val updatedPlot = updatedPlots[index]
        val message = if (updatedPlot.stage == GrowthStage.RIPE) {
            "Wah! $plantName sudah siap dipanen! Ketuk untuk memanen!"
        } else {
            when (tool) {
                GardenTool.WATER -> "$plantName segar setelah disiram!"
                GardenTool.SUN -> "$plantName makin tinggi kena sinar matahari!"
                GardenTool.COMPOST -> "$plantName jadi makin subur!"
                GardenTool.SEED -> ""
            }
        }

        _uiState.update {
            it.copy(
                plots = updatedPlots,
                highlightedToolHint = null
            )
        }
        showMessage(message)
        persistState()
    }

    private fun shooBug(index: Int) {
        val state = _uiState.value
        val oldUnlocked = unlockedStickerIds(state.harvestCounts, state.butterfliesFreed)
        val nextButterflies = state.butterfliesFreed + 1

        val updatedPlots = state.plots.map { plot ->
            if (plot.index == index) {
                advancePlotGrowth(plot, PlotEffect.BUG_SHOOED, makeWet = plot.isSoilWet)
            } else {
                plot
            }
        }

        val newlyUnlocked = findNewlyUnlockedSticker(
            oldUnlocked = oldUnlocked,
            harvestCounts = state.harvestCounts,
            butterfliesFreed = nextButterflies
        )

        audio.playShooBug(state.soundEnabled)
        _uiState.update {
            it.copy(
                plots = updatedPlots,
                butterfliesFreed = nextButterflies,
                newlyUnlockedSticker = newlyUnlocked ?: it.newlyUnlockedSticker
            )
        }
        showMessage("Wah! Ulat kecil berubah jadi kupu-kupu cantik!")
        persistState()
    }

    private fun harvestPlot(index: Int) {
        val state = _uiState.value
        val plot = state.plots.getOrNull(index) ?: return
        val plant = plot.plantType ?: return

        val oldUnlocked = unlockedStickerIds(state.harvestCounts, state.butterfliesFreed)
        val nextHarvests = state.harvestCounts.toMutableMap().apply {
            put(plant, (get(plant) ?: 0) + 1)
        }

        val updatedPlots = state.plots.map { item ->
            if (item.index == index) {
                GardenPlot(
                    index = item.index,
                    plantType = null,
                    stage = GrowthStage.EMPTY,
                    need = PlantNeed.NONE,
                    isSoilWet = false,
                    effectCounter = item.effectCounter + 1,
                    lastEffect = PlotEffect.HARVESTED
                )
            } else {
                item
            }
        }

        val newlyUnlocked = findNewlyUnlockedSticker(
            oldUnlocked = oldUnlocked,
            harvestCounts = nextHarvests,
            butterfliesFreed = state.butterfliesFreed
        )

        audio.playHarvest(plant.displayName, state.soundEnabled)
        _uiState.update {
            it.copy(
                plots = updatedPlots,
                harvestCounts = nextHarvests,
                highlightedToolHint = null,
                newlyUnlockedSticker = newlyUnlocked ?: it.newlyUnlockedSticker
            )
        }
        showMessage("Hore! Kamu memanen ${plant.displayName}! (${plant.funFact})")
        persistState()
    }

    private fun advancePlotGrowth(
        plot: GardenPlot,
        effect: PlotEffect,
        makeWet: Boolean
    ): GardenPlot {
        val nextStage = when (plot.stage) {
            GrowthStage.EMPTY -> GrowthStage.SEEDLING
            GrowthStage.SEEDLING -> GrowthStage.GROWING
            GrowthStage.GROWING -> GrowthStage.BLOOMING
            GrowthStage.BLOOMING -> GrowthStage.RIPE
            GrowthStage.RIPE -> GrowthStage.RIPE
        }

        val nextNeed = when (nextStage) {
            GrowthStage.EMPTY, GrowthStage.RIPE -> PlantNeed.NONE
            GrowthStage.SEEDLING -> PlantNeed.WATER
            GrowthStage.GROWING -> {
                if (random.nextFloat() < 0.28f) PlantNeed.SHOO_BUG else PlantNeed.SUN
            }
            GrowthStage.BLOOMING -> {
                if (random.nextBoolean()) PlantNeed.COMPOST else PlantNeed.WATER
            }
        }

        return plot.copy(
            stage = nextStage,
            need = nextNeed,
            isSoilWet = makeWet,
            effectCounter = plot.effectCounter + 1,
            lastEffect = effect
        )
    }

    private fun unlockedStickerIds(
        harvestCounts: Map<PlantType, Int>,
        butterfliesFreed: Int
    ): Set<String> = GardenCatalog.stickers
        .filter { it.isUnlocked(harvestCounts, butterfliesFreed) }
        .map { it.id }
        .toSet()

    private fun findNewlyUnlockedSticker(
        oldUnlocked: Set<String>,
        harvestCounts: Map<PlantType, Int>,
        butterfliesFreed: Int
    ): GardenSticker? = GardenCatalog.stickers.firstOrNull { sticker ->
        sticker.id !in oldUnlocked && sticker.isUnlocked(harvestCounts, butterfliesFreed)
    }

    private fun showMessage(message: String) {
        if (message.isBlank()) return
        _uiState.update { it.copy(celebrationMessage = message) }
        bannerClearJob?.cancel()
        bannerClearJob = viewModelScope.launch {
            delay(3600)
            _uiState.update { it.copy(celebrationMessage = null) }
        }
    }

    private fun persistState() {
        val snapshot = _uiState.value
        viewModelScope.launch {
            repository.saveGardenState(
                plots = snapshot.plots,
                harvestCounts = snapshot.harvestCounts,
                butterfliesFreed = snapshot.butterfliesFreed,
                soundEnabled = snapshot.soundEnabled
            )
        }
    }

    override fun onCleared() {
        audio.release()
        super.onCleared()
    }

    class Factory(
        private val repository: GardenStorage,
        private val audio: GardenAudioFeedback
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GardenViewModel(repository, audio) as T
        }
    }
}
