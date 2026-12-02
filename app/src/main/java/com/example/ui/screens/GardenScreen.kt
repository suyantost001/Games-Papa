package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.GardenPlot
import com.example.model.GardenSticker
import com.example.model.GardenTool
import com.example.model.GardenUiState
import com.example.model.GrowthStage
import com.example.model.PlantNeed
import com.example.model.PlantType
import com.example.ui.components.PlantIconPreview
import com.example.ui.components.PlantStageCanvas
import com.example.ui.components.PlotEffectParticles
import com.example.ui.components.drawButterfly
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.LeafDeep
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunWarm
import com.example.ui.theme.TulipPurple
import com.example.ui.theme.WarmCard
import com.example.ui.theme.WaterBlue
import kotlin.math.sin

@Composable
fun GardenScreen(
    uiState: GardenUiState,
    onPlotTap: (Int) -> Unit,
    onNeedBubbleTap: (Int) -> Unit,
    onToolSelect: (GardenTool) -> Unit,
    onSeedSelect: (PlantType) -> Unit,
    onDismissSeedPicker: () -> Unit,
    onDismissStickerDialog: () -> Unit,
    onSkySunTap: () -> Unit,
    onSkyCloudTap: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val infiniteTransition = rememberInfiniteTransition(label = "garden_ambient")
    val swayBase by infiniteTransition.animateFloat(
        initialValue = -3.2f,
        targetValue = 3.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )
    val bugWiggle by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bug_wiggle"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val butterflyPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "butterfly_flight"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SkyLight, Color(0xFFE7F9DC), Color(0xFFBDF0A8))
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Scenic Panorama Header with interactive Sun & Cloud
            GardenSkyHeader(
                totalHarvested = uiState.totalHarvested,
                soundEnabled = uiState.soundEnabled,
                skySunActive = uiState.skySunActive,
                skyRainActive = uiState.skyRainActive,
                onSunTap = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSkySunTap()
                },
                onCloudTap = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSkyCloudTap()
                },
                onToggleSound = onToggleSound
            )

            // Main garden body
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .padding(horizontal = 12.dp)
            ) {
                val columns = if (maxWidth >= 580.dp) 3 else 2

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Guidance / Celebration Bee Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = uiState.celebrationMessage != null,
                            enter = slideInVertically { -it } + fadeIn(),
                            exit = slideOutVertically { -it } + fadeOut()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = WarmCard,
                                border = BorderStroke(2.dp, SunGold),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("celebration_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_gardener_bee_1796190524562),
                                        contentDescription = "Lebah Penjaga Kebun",
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = uiState.celebrationMessage.orEmpty(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BarkBrown,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (uiState.celebrationMessage == null) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xCCFFFFFF),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_gardener_bee_1796190524562),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.garden_greeting) + " Ketuk pot untuk menanam atau merawat.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = BarkBrown,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 6-Plot Garden Grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.plots, key = { it.index }) { plot ->
                            val phaseSign = if (plot.index % 2 == 0) 1f else -1f
                            GardenPlotCard(
                                plot = plot,
                                swayDegrees = swayBase * phaseSign,
                                bugWiggle = bugWiggle,
                                pulseScale = pulseScale,
                                onPlotTap = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPlotTap(plot.index)
                                },
                                onNeedBubbleTap = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onNeedBubbleTap(plot.index)
                                }
                            )
                        }
                    }

                    // Big Kid-Friendly Tool Dock
                    GardenToolDock(
                        selectedTool = uiState.selectedTool,
                        highlightedHint = uiState.highlightedToolHint,
                        pulseScale = pulseScale,
                        onSelect = { tool ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToolSelect(tool)
                        },
                        modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
                    )
                }

                // Ambient Butterflies flying gently if any flowers are blooming/ripe or freed
                if (uiState.butterfliesFreed > 0 ||
                    uiState.plots.any { it.stage.step >= GrowthStage.BLOOMING.step }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val bx = size.width * (0.15f + butterflyPhase * 0.70f)
                        val by = size.height * (0.22f + sin(butterflyPhase * 12f) * 0.06f)
                        drawButterfly(
                            center = Offset(bx, by),
                            sizeUnit = 10.dp.toPx(),
                            wingFlap = 0.7f + 0.3f * sin(butterflyPhase * 32f),
                            alpha = 0.9f
                        )
                    }
                }
            }
        }

        // Big Visual Seed Picker Modal
        if (uiState.activeSeedPickerPlotIndex != null) {
            SeedPickerDialog(
                onSelectSeed = { plant ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSeedSelect(plant)
                },
                onDismiss = onDismissSeedPicker
            )
        }

        // Sticker Unlocked Celebration Dialog
        val unlocked = uiState.newlyUnlockedSticker
        if (unlocked != null) {
            StickerUnlockedDialog(
                sticker = unlocked,
                onDismiss = onDismissStickerDialog
            )
        }
    }
}

@Composable
private fun GardenSkyHeader(
    totalHarvested: Int,
    soundEnabled: Boolean,
    skySunActive: Boolean,
    skyRainActive: Boolean,
    onSunTap: () -> Unit,
    onCloudTap: () -> Unit,
    onToggleSound: () -> Unit
) {
    val sunRotation by animateFloatAsState(
        targetValue = if (skySunActive) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "sun_spin"
    )
    val cloudScale by animateFloatAsState(
        targetValue = if (skyRainActive) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cloud_bounce"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_garden_panorama_1796190524753),
            contentDescription = "Pemandangan Kebun Pagi",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Subtle gradient overlay for crisp top controls
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x55FFFFFF), Color.Transparent, Color(0x33BDF0A8))
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Interactive Sun & Cloud Sky Toys
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onSunTap,
                    shape = CircleShape,
                    color = SunGold,
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.dp, Color.White),
                    modifier = Modifier
                        .size(48.dp)
                        .rotate(sunRotation)
                        .testTag("sky_sun_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = "Sinar Matahari Kebun",
                            tint = Color(0xFFE65100),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Surface(
                    onClick = onCloudTap,
                    shape = CircleShape,
                    color = if (skyRainActive) WaterBlue else Color.White,
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.dp, SkyBlue),
                    modifier = Modifier
                        .size(48.dp)
                        .scale(cloudScale)
                        .testTag("sky_cloud_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Cloud,
                            contentDescription = "Awan Hujan Kebun",
                            tint = if (skyRainActive) Color.White else SkyBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // App Title Pill
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xEAFFFDF5),
                shadowElevation = 3.dp,
                border = BorderStroke(2.dp, MeadowGreen)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFlorist,
                        contentDescription = null,
                        tint = MeadowGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = LeafDeep
                    )
                }
            }

            // Harvest Counter + Sound Toggle
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SunGold,
                    border = BorderStroke(2.dp, Color.White),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Jumlah Panen",
                            tint = Color(0xFFE65100),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = totalHarvested.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = BarkBrown
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xEAFFFFFF),
                    shadowElevation = 3.dp
                ) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = if (soundEnabled) {
                                stringResource(R.string.sound_on)
                            } else {
                                stringResource(R.string.sound_off)
                            },
                            tint = if (soundEnabled) LeafDeep else Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GardenPlotCard(
    plot: GardenPlot,
    swayDegrees: Float,
    bugWiggle: Float,
    pulseScale: Float,
    onPlotTap: () -> Unit,
    onNeedBubbleTap: () -> Unit
) {
    val isRipe = plot.stage == GrowthStage.RIPE
    val cardScale by animateFloatAsState(
        targetValue = if (isRipe) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "plot_scale"
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isRipe) Color(0xFFFFF7D1) else Color(0xFFEFFFF0)
        ),
        border = BorderStroke(
            width = if (isRipe) 3.dp else 2.dp,
            color = if (isRipe) SunGold else Color(0xFFA7DF98)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isRipe) 6.dp else 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .scale(cardScale)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onPlotTap)
            .testTag("garden_plot_${plot.index}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFD6F5CE))
                    )
                )
                .padding(8.dp)
        ) {
            // Plant + Pot Artwork
            PlantStageCanvas(
                plantType = plot.plantType,
                stage = plot.stage,
                isSoilWet = plot.isSoilWet,
                hasBug = plot.need == PlantNeed.SHOO_BUG,
                swayDegrees = swayDegrees,
                bugWiggle = bugWiggle,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 18.dp, bottom = 14.dp)
            )

            // Particle Burst Overlay
            PlotEffectParticles(
                effect = plot.lastEffect,
                triggerKey = plot.effectCounter,
                modifier = Modifier.fillMaxSize()
            )

            // Top Floating Need Bubble / Ripe Harvest Callout / Empty Plus
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
            ) {
                when {
                    plot.stage == GrowthStage.EMPTY -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MeadowGreen,
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.tap_to_plant),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = stringResource(R.string.tap_to_plant),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    plot.stage == GrowthStage.RIPE -> {
                        Surface(
                            onClick = onNeedBubbleTap,
                            shape = RoundedCornerShape(18.dp),
                            color = SunGold,
                            border = BorderStroke(2.dp, Color.White),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .scale(pulseScale)
                                .testTag("plot_need_bubble_${plot.index}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = stringResource(R.string.ready_harvest),
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.ready_harvest),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BarkBrown
                                )
                            }
                        }
                    }

                    plot.need != PlantNeed.NONE -> {
                        val (bgColor, iconColor, icon) = when (plot.need) {
                            PlantNeed.WATER -> Triple(WaterBlue, Color.White, Icons.Rounded.WaterDrop)
                            PlantNeed.SUN -> Triple(SunWarm, Color.White, Icons.Rounded.WbSunny)
                            PlantNeed.COMPOST -> Triple(MeadowGreen, Color.White, Icons.Rounded.AutoAwesome)
                            PlantNeed.SHOO_BUG -> Triple(BerryCoral, Color.White, Icons.Rounded.BugReport)
                            PlantNeed.NONE -> Triple(Color.White, BarkBrown, Icons.Rounded.Star)
                        }
                        Surface(
                            onClick = onNeedBubbleTap,
                            shape = RoundedCornerShape(18.dp),
                            color = bgColor,
                            border = BorderStroke(2.dp, Color.White),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .scale(pulseScale)
                                .testTag("plot_need_bubble_${plot.index}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = plot.need.label,
                                    tint = iconColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = plot.need.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = iconColor
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Plant Name Pill
            val plant = plot.plantType
            if (plant != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xD9FFFFFF),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Text(
                        text = plant.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = BarkBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GardenToolDock(
    selectedTool: GardenTool,
    highlightedHint: GardenTool?,
    pulseScale: Float,
    onSelect: (GardenTool) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = WarmCard,
        border = BorderStroke(2.dp, Color(0xFFE6D6B8)),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolButton(
                tool = GardenTool.SEED,
                icon = Icons.Rounded.Eco,
                accentColor = MeadowGreen,
                selected = selectedTool == GardenTool.SEED,
                highlighted = highlightedHint == GardenTool.SEED,
                pulseScale = pulseScale,
                onClick = { onSelect(GardenTool.SEED) },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            ToolButton(
                tool = GardenTool.WATER,
                icon = Icons.Rounded.WaterDrop,
                accentColor = WaterBlue,
                selected = selectedTool == GardenTool.WATER,
                highlighted = highlightedHint == GardenTool.WATER,
                pulseScale = pulseScale,
                onClick = { onSelect(GardenTool.WATER) },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            ToolButton(
                tool = GardenTool.SUN,
                icon = Icons.Rounded.WbSunny,
                accentColor = SunWarm,
                selected = selectedTool == GardenTool.SUN,
                highlighted = highlightedHint == GardenTool.SUN,
                pulseScale = pulseScale,
                onClick = { onSelect(GardenTool.SUN) },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            ToolButton(
                tool = GardenTool.COMPOST,
                icon = Icons.Rounded.AutoAwesome,
                accentColor = TulipPurple,
                selected = selectedTool == GardenTool.COMPOST,
                highlighted = highlightedHint == GardenTool.COMPOST,
                pulseScale = pulseScale,
                onClick = { onSelect(GardenTool.COMPOST) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ToolButton(
    tool: GardenTool,
    icon: ImageVector,
    accentColor: Color,
    selected: Boolean,
    highlighted: Boolean,
    pulseScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tool_scale"
    )
    val effectiveScale = if (highlighted) pulseScale * 1.04f else scale

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) accentColor else Color.White,
        border = BorderStroke(
            width = if (highlighted) 3.dp else 2.dp,
            color = if (highlighted) SunGold else if (selected) Color.White else accentColor.copy(alpha = 0.45f)
        ),
        shadowElevation = if (selected || highlighted) 4.dp else 1.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(64.dp)
            .scale(effectiveScale)
            .testTag("tool_${tool.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tool.label,
                tint = if (selected) Color.White else accentColor,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tool.label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else BarkBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SeedPickerDialog(
    onSelectSeed: (PlantType) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = WarmCard,
            border = BorderStroke(3.dp, MeadowGreen),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.seed_picker_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = LeafDeep
                        )
                        Text(
                            text = stringResource(R.string.seed_picker_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = BarkBrown
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_seed_picker")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = BarkBrown
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(PlantType.entries) { plant ->
                        Surface(
                            onClick = { onSelectSeed(plant) },
                            shape = RoundedCornerShape(22.dp),
                            color = Color(plant.badgeColorHex),
                            border = BorderStroke(2.dp, Color(plant.primaryColorHex)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .testTag("seed_option_${plant.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                PlantIconPreview(
                                    plantType = plant,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = plant.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BarkBrown,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StickerUnlockedDialog(
    sticker: GardenSticker,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(
            visible = true,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()
        ) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = WarmCard,
                border = BorderStroke(4.dp, SunGold),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
                    .testTag("sticker_unlocked_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MeadowLight,
                        border = BorderStroke(3.dp, SunGold),
                        modifier = Modifier.size(96.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_gardener_bee_1796190524562),
                            contentDescription = "Stiker Baru Didapat",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Stiker Baru!",
                        style = MaterialTheme.typography.labelLarge,
                        color = SunWarm
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = sticker.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = LeafDeep,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = sticker.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = BarkBrown,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("sticker_dialog_ok")
                    ) {
                        Icon(imageVector = Icons.Rounded.Star, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hore! Lanjut Main",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}
