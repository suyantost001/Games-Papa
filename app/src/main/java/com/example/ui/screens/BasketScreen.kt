package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GardenCatalog
import com.example.model.GardenSticker
import com.example.model.GardenUiState
import com.example.model.PlantType
import com.example.ui.components.PlantIconPreview
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.CreamBg
import com.example.ui.theme.LeafDeep
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowLight
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunWarm
import com.example.ui.theme.WarmCard

@Composable
fun BasketScreen(
    uiState: GardenUiState,
    onResetGarden: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF5D8), CreamBg, Color(0xFFEAF8E2))
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Basket Card
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E7)),
                    border = BorderStroke(2.dp, SunGold),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_harvest_basket_1796190524041),
                            contentDescription = "Keranjang Panen Kebun",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(112.dp)
                                .clip(RoundedCornerShape(22.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.basket_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = LeafDeep
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SunGold
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFE65100),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.total_harvested, uiState.totalHarvested),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BarkBrown
                                    )
                                }
                            }
                            if (uiState.butterfliesFreed > 0) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${uiState.butterfliesFreed} kupu-kupu teman kebun",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BarkBrown
                                )
                            }
                        }
                    }
                }
            }

            // Harvested Produce Grid (2-column pairs)
            item {
                Text(
                    text = "Hasil Panenmu",
                    style = MaterialTheme.typography.titleLarge,
                    color = BarkBrown
                )
            }

            if (uiState.totalHarvested == 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = WarmCard,
                        border = BorderStroke(1.5.dp, SoftOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_gardener_bee_1796190524562),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.empty_basket_hint),
                                style = MaterialTheme.typography.bodyLarge,
                                color = BarkBrown
                            )
                        }
                    }
                }
            } else {
                val plantRows = PlantType.entries.chunked(2)
                items(plantRows.size) { rowIndex ->
                    val pair = plantRows[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { plant ->
                            val count = uiState.harvestCounts[plant] ?: 0
                            HarvestPlantCountCard(
                                plantType = plant,
                                count = count,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Sticker Album Section
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = SunWarm,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.stickers_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = BarkBrown
                    )
                }
            }

            val stickerRows = GardenCatalog.stickers.chunked(2)
            items(stickerRows.size) { rowIdx ->
                val pair = stickerRows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { sticker ->
                        val unlocked = sticker.isUnlocked(
                            harvestCounts = uiState.harvestCounts,
                            butterfliesFreed = uiState.butterfliesFreed
                        )
                        StickerAlbumCard(
                            sticker = sticker,
                            unlocked = unlocked,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Gentle Reset Garden Option
            item {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, BerryCoral),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BerryCoral),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("reset_garden_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.reset_garden),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.reset_confirm_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_confirm_body),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetGarden()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen)
                ) {
                    Text(stringResource(R.string.confirm_yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.confirm_no))
                }
            }
        )
    }
}

@Composable
private fun HarvestPlantCountCard(
    plantType: PlantType,
    count: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (count > 0) Color(plantType.badgeColorHex) else Color(0xFFF4EFE4),
        border = BorderStroke(
            width = 2.dp,
            color = if (count > 0) Color(plantType.primaryColorHex) else SoftOutline
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlantIconPreview(
                plantType = plantType,
                modifier = Modifier.size(46.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plantType.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = BarkBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (count > 0) "$count dipanen" else "Belum dipanen",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BarkBrown.copy(alpha = 0.78f)
                )
            }
        }
    }
}

@Composable
private fun StickerAlbumCard(
    sticker: GardenSticker,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (unlocked) MeadowLight else Color(0xFFF2ECE0),
        border = BorderStroke(
            width = 2.dp,
            color = if (unlocked) MeadowGreen else SoftOutline
        ),
        shadowElevation = if (unlocked) 3.dp else 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = if (unlocked) SunGold else Color(0xFFE0D7C5),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (unlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                        contentDescription = if (unlocked) {
                            stringResource(R.string.sticker_unlocked)
                        } else {
                            stringResource(R.string.sticker_locked)
                        },
                        tint = if (unlocked) Color(0xFFE65100) else Color(0xFF7D6E5D),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = sticker.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (unlocked) LeafDeep else BarkBrown.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = sticker.description,
                style = MaterialTheme.typography.bodyMedium,
                color = BarkBrown.copy(alpha = if (unlocked) 0.9f else 0.65f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
