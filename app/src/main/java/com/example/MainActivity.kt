package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.AndroidGardenAudioFeedback
import com.example.data.GardenRepository
import com.example.ui.GardenViewModel
import com.example.ui.screens.BasketScreen
import com.example.ui.screens.GardenScreen
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.KebunCeriaTheme
import com.example.ui.theme.LeafDeep
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowLight
import com.example.ui.theme.WarmCard

enum class GardenTab {
    GARDEN,
    BASKET
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KebunCeriaTheme {
                KebunCeriaApp()
            }
        }
    }
}

@Composable
fun KebunCeriaApp() {
    val context = LocalContext.current.applicationContext
    val repository = remember { GardenRepository(context) }
    val audio = remember { AndroidGardenAudioFeedback(context) }
    val viewModel: GardenViewModel = viewModel(
        factory = GardenViewModel.Factory(repository = repository, audio = audio)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(GardenTab.GARDEN) }

    if (currentTab == GardenTab.BASKET) {
        BackHandler {
            currentTab = GardenTab.GARDEN
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = WarmCard,
                        tonalElevation = 4.dp
                    ) {
                        NavigationBarItem(
                            selected = currentTab == GardenTab.GARDEN,
                            onClick = { currentTab = GardenTab.GARDEN },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFlorist,
                                    contentDescription = stringResource(R.string.nav_garden)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_garden),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = LeafDeep,
                                selectedTextColor = LeafDeep,
                                indicatorColor = MeadowLight,
                                unselectedIconColor = BarkBrown.copy(alpha = 0.65f),
                                unselectedTextColor = BarkBrown.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.testTag("nav_tab_garden")
                        )
                        NavigationBarItem(
                            selected = currentTab == GardenTab.BASKET,
                            onClick = { currentTab = GardenTab.BASKET },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (uiState.totalHarvested > 0) {
                                            Badge(containerColor = MeadowGreen, contentColor = Color.White) {
                                                Text(uiState.totalHarvested.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ShoppingBasket,
                                        contentDescription = stringResource(R.string.nav_basket)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_basket),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = LeafDeep,
                                selectedTextColor = LeafDeep,
                                indicatorColor = MeadowLight,
                                unselectedIconColor = BarkBrown.copy(alpha = 0.65f),
                                unselectedTextColor = BarkBrown.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.testTag("nav_tab_basket")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = WarmCard,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NavigationRailItem(
                            selected = currentTab == GardenTab.GARDEN,
                            onClick = { currentTab = GardenTab.GARDEN },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFlorist,
                                    contentDescription = stringResource(R.string.nav_garden)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_garden)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = LeafDeep,
                                selectedTextColor = LeafDeep,
                                indicatorColor = MeadowLight
                            ),
                            modifier = Modifier.testTag("nav_rail_garden")
                        )
                        NavigationRailItem(
                            selected = currentTab == GardenTab.BASKET,
                            onClick = { currentTab = GardenTab.BASKET },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (uiState.totalHarvested > 0) {
                                            Badge(containerColor = MeadowGreen, contentColor = Color.White) {
                                                Text(uiState.totalHarvested.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ShoppingBasket,
                                        contentDescription = stringResource(R.string.nav_basket)
                                    )
                                }
                            },
                            label = { Text(stringResource(R.string.nav_basket)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = LeafDeep,
                                selectedTextColor = LeafDeep,
                                indicatorColor = MeadowLight
                            ),
                            modifier = Modifier.testTag("nav_rail_basket")
                        )
                    }
                }

                when (currentTab) {
                    GardenTab.GARDEN -> GardenScreen(
                        uiState = uiState,
                        onPlotTap = viewModel::onPlotTapped,
                        onNeedBubbleTap = viewModel::onNeedBubbleTapped,
                        onToolSelect = viewModel::onToolSelected,
                        onSeedSelect = viewModel::onSeedSelected,
                        onDismissSeedPicker = viewModel::dismissSeedPicker,
                        onDismissStickerDialog = viewModel::dismissStickerDialog,
                        onSkySunTap = viewModel::onSkySunTapped,
                        onSkyCloudTap = viewModel::onSkyCloudTapped,
                        onToggleSound = viewModel::toggleSound
                    )
                    GardenTab.BASKET -> BasketScreen(
                        uiState = uiState,
                        onResetGarden = {
                            viewModel.resetGardenPlots()
                            currentTab = GardenTab.GARDEN
                        }
                    )
                }
            }
        }
    }
}
