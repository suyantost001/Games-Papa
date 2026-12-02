package com.example

import com.example.audio.NoOpGardenAudioFeedback
import com.example.data.GardenStorage
import com.example.data.SavedGardenData
import com.example.model.GardenPlot
import com.example.model.GardenTool
import com.example.model.GrowthStage
import com.example.model.PlantNeed
import com.example.model.PlantType
import com.example.model.defaultStarterPlots
import com.example.ui.GardenViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

private class FakeGardenStorage : GardenStorage {
    private val state = MutableStateFlow(
        SavedGardenData(
            plots = defaultStarterPlots(),
            harvestCounts = emptyMap(),
            butterfliesFreed = 0,
            soundEnabled = true
        )
    )
    override val gardenDataFlow: Flow<SavedGardenData> = state

    override suspend fun saveGardenState(
        plots: List<GardenPlot>,
        harvestCounts: Map<PlantType, Int>,
        butterfliesFreed: Int,
        soundEnabled: Boolean
    ) {
        state.value = SavedGardenData(plots, harvestCounts, butterfliesFreed, soundEnabled)
    }

    override suspend fun saveSoundEnabled(enabled: Boolean) {
        state.value = state.value.copy(soundEnabled = enabled)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `plant seed water care and harvest unlocks first sticker`() = runTest(testDispatcher) {
        val storage = FakeGardenStorage()
        val viewModel = GardenViewModel(
            repository = storage,
            audio = NoOpGardenAudioFeedback,
            random = Random(42)
        )
        advanceUntilIdle()

        viewModel.onPlotTapped(2)
        assertEquals(2, viewModel.uiState.value.activeSeedPickerPlotIndex)

        viewModel.onSeedSelected(PlantType.WATERMELON)
        val planted = viewModel.uiState.value.plots[2]
        assertEquals(PlantType.WATERMELON, planted.plantType)
        assertEquals(GrowthStage.SEEDLING, planted.stage)
        assertEquals(PlantNeed.WATER, planted.need)
        assertNull(viewModel.uiState.value.activeSeedPickerPlotIndex)

        var guard = 0
        while (viewModel.uiState.value.plots[2].stage != GrowthStage.RIPE && guard < 10) {
            viewModel.onNeedBubbleTapped(2)
            guard++
        }
        assertEquals(GrowthStage.RIPE, viewModel.uiState.value.plots[2].stage)

        viewModel.onPlotTapped(2)
        assertEquals(GrowthStage.EMPTY, viewModel.uiState.value.plots[2].stage)
        assertEquals(1, viewModel.uiState.value.harvestCounts[PlantType.WATERMELON])
        assertNotNull(viewModel.uiState.value.newlyUnlockedSticker)
        assertEquals("first_harvest", viewModel.uiState.value.newlyUnlockedSticker?.id)
    }

    @Test
    fun `tapping wrong tool shows hint for matching tool`() = runTest(testDispatcher) {
        val storage = FakeGardenStorage()
        val viewModel = GardenViewModel(
            repository = storage,
            audio = NoOpGardenAudioFeedback,
            random = Random(7)
        )
        advanceUntilIdle()

        viewModel.onToolSelected(GardenTool.SUN)
        viewModel.onPlotTapped(0)

        assertEquals(GardenTool.WATER, viewModel.uiState.value.highlightedToolHint)
        assertEquals(GrowthStage.SEEDLING, viewModel.uiState.value.plots[0].stage)
    }

    @Test
    fun `sky cloud waters thirsty plants and sky sun warms sunlit plants`() = runTest(testDispatcher) {
        val storage = FakeGardenStorage()
        val viewModel = GardenViewModel(
            repository = storage,
            audio = NoOpGardenAudioFeedback,
            random = Random(1)
        )
        advanceUntilIdle()

        // Plot 0 starter needs WATER; Plot 1 starter needs SUN
        viewModel.onSkyCloudTapped()
        assertEquals(GrowthStage.GROWING, viewModel.uiState.value.plots[0].stage)

        viewModel.onSkySunTapped()
        assertEquals(GrowthStage.BLOOMING, viewModel.uiState.value.plots[1].stage)
    }
}
