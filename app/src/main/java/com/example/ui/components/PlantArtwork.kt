package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.example.model.GrowthStage
import com.example.model.PlantType
import com.example.model.PlotEffect
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.LeafDeep
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SoilDry
import com.example.ui.theme.SoilWet
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunWarm
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaDark
import com.example.ui.theme.TulipPurple
import com.example.ui.theme.WaterBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PlantStageCanvas(
    plantType: PlantType?,
    stage: GrowthStage,
    isSoilWet: Boolean,
    hasBug: Boolean,
    swayDegrees: Float,
    bugWiggle: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val potTopY = h * 0.67f
        val potBottomY = h * 0.96f
        val centerX = w * 0.5f

        // Soft ground shadow under pot
        drawOval(
            color = Color(0x283E2A1E),
            topLeft = Offset(w * 0.16f, h * 0.90f),
            size = Size(w * 0.68f, h * 0.08f)
        )

        // Draw plant behind pot rim if planted
        if (plantType != null && stage != GrowthStage.EMPTY) {
            rotate(degrees = swayDegrees, pivot = Offset(centerX, potTopY + h * 0.02f)) {
                drawPlantForStage(
                    plantType = plantType,
                    stage = stage,
                    centerX = centerX,
                    soilY = potTopY + h * 0.02f,
                    w = w,
                    h = h
                )
            }
        }

        // Draw rich soil mound
        val soilColor = if (isSoilWet) SoilWet else SoilDry
        drawOval(
            color = soilColor,
            topLeft = Offset(w * 0.17f, potTopY - h * 0.055f),
            size = Size(w * 0.66f, h * 0.12f)
        )
        if (isSoilWet) {
            drawOval(
                color = Color(0x4029B6F6),
                topLeft = Offset(w * 0.25f, potTopY - h * 0.03f),
                size = Size(w * 0.50f, h * 0.05f)
            )
        }

        // Empty soil dimple
        if (stage == GrowthStage.EMPTY) {
            drawOval(
                color = Color(0x443E2A1E),
                topLeft = Offset(centerX - w * 0.11f, potTopY - h * 0.025f),
                size = Size(w * 0.22f, h * 0.055f)
            )
        }

        // Terracotta pot body
        val potPath = Path().apply {
            moveTo(w * 0.20f, potTopY + h * 0.04f)
            lineTo(w * 0.80f, potTopY + h * 0.04f)
            lineTo(w * 0.72f, potBottomY)
            lineTo(w * 0.28f, potBottomY)
            close()
        }
        drawPath(path = potPath, color = Terracotta)

        // Pot shadow stripe on right
        val potShade = Path().apply {
            moveTo(w * 0.63f, potTopY + h * 0.04f)
            lineTo(w * 0.80f, potTopY + h * 0.04f)
            lineTo(w * 0.72f, potBottomY)
            lineTo(w * 0.59f, potBottomY)
            close()
        }
        drawPath(path = potShade, color = Color(0x33A84D28))

        // Terracotta pot rim
        drawRoundRect(
            color = Terracotta,
            topLeft = Offset(w * 0.15f, potTopY - h * 0.01f),
            size = Size(w * 0.70f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            color = Color(0x40FFFFFF),
            topLeft = Offset(w * 0.19f, potTopY + h * 0.004f),
            size = Size(w * 0.34f, h * 0.02f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        drawRoundRect(
            color = TerracottaDark,
            topLeft = Offset(w * 0.15f, potTopY - h * 0.01f),
            size = Size(w * 0.70f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            style = Stroke(width = w * 0.015f)
        )

        // Cheeky caterpillar overlay if plot needs bug shooing
        if (hasBug) {
            drawCaterpillar(
                center = Offset(w * 0.68f, h * 0.44f + bugWiggle * h * 0.015f),
                unit = w * 0.045f,
                wiggle = bugWiggle
            )
        }
    }
}

@Composable
fun PlantIconPreview(
    plantType: PlantType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRipeSpecimen(
            plantType = plantType,
            center = Offset(w * 0.5f, h * 0.52f),
            radius = minOf(w, h) * 0.34f,
            withSmile = true
        )
    }
}

@Composable
fun PlotEffectParticles(
    effect: PlotEffect,
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(1f) }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0 && effect != PlotEffect.NONE) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing)
            )
        }
    }

    if (triggerKey == 0 || effect == PlotEffect.NONE || progress.value >= 0.99f) return

    Canvas(modifier = modifier) {
        val p = progress.value
        val alpha = (1f - p).coerceIn(0f, 1f)
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.42f

        when (effect) {
            PlotEffect.WATERED -> {
                for (i in 0 until 7) {
                    val angle = -PI / 2.0 + (i - 3) * 0.32
                    val dist = p * w * 0.36f
                    val dx = cx + (cos(angle) * dist * 0.9).toFloat()
                    val dy = h * 0.14f + p * h * 0.48f + (i % 2) * h * 0.06f
                    drawCircle(
                        color = WaterBlue.copy(alpha = alpha),
                        radius = w * 0.032f,
                        center = Offset(dx, dy)
                    )
                }
            }
            PlotEffect.SUNLIT -> {
                drawCircle(
                    color = SunGold.copy(alpha = alpha * 0.45f),
                    radius = w * (0.18f + p * 0.30f),
                    center = Offset(cx, cy)
                )
                for (i in 0 until 8) {
                    val angle = i * (PI / 4.0) + p * 0.4
                    val r1 = w * (0.14f + p * 0.10f)
                    val r2 = w * (0.28f + p * 0.20f)
                    drawLine(
                        color = SunWarm.copy(alpha = alpha),
                        start = Offset(cx + (cos(angle) * r1).toFloat(), cy + (sin(angle) * r1).toFloat()),
                        end = Offset(cx + (cos(angle) * r2).toFloat(), cy + (sin(angle) * r2).toFloat()),
                        strokeWidth = w * 0.028f,
                        cap = StrokeCap.Round
                    )
                }
            }
            PlotEffect.FERTILIZED, PlotEffect.PLANTED -> {
                val colors = listOf(MeadowGreen, SunGold, Color(0xFF81C784), SunWarm)
                for (i in 0 until 8) {
                    val angle = i * (PI / 4.0)
                    val dist = p * w * 0.34f
                    val sx = cx + (cos(angle) * dist).toFloat()
                    val sy = cy + (sin(angle) * dist * 0.8f).toFloat() - p * h * 0.10f
                    drawStar(
                        center = Offset(sx, sy),
                        outerRadius = w * 0.042f,
                        color = colors[i % colors.size].copy(alpha = alpha)
                    )
                }
            }
            PlotEffect.BUG_SHOOED -> {
                val bx = cx + p * w * 0.28f
                val by = cy - p * h * 0.34f
                drawButterfly(
                    center = Offset(bx, by),
                    sizeUnit = w * 0.08f,
                    wingFlap = sin(p * 18f) * 0.25f + 0.85f,
                    alpha = alpha
                )
            }
            PlotEffect.HARVESTED -> {
                val confettiColors = listOf(SunGold, BerryCoral, WaterBlue, MeadowGreen, TulipPurple)
                for (i in 0 until 12) {
                    val angle = i * (PI / 6.0)
                    val dist = p * w * 0.44f
                    val px = cx + (cos(angle) * dist).toFloat()
                    val py = cy + (sin(angle) * dist).toFloat() - p * h * 0.12f
                    drawStar(
                        center = Offset(px, py),
                        outerRadius = w * 0.045f,
                        color = confettiColors[i % confettiColors.size].copy(alpha = alpha)
                    )
                }
            }
            PlotEffect.NONE -> Unit
        }
    }
}

private fun DrawScope.drawPlantForStage(
    plantType: PlantType,
    stage: GrowthStage,
    centerX: Float,
    soilY: Float,
    w: Float,
    h: Float
) {
    val stemStroke = w * 0.055f
    when (stage) {
        GrowthStage.EMPTY -> Unit
        GrowthStage.SEEDLING -> {
            // Tiny green sprout with 2 round leaves
            drawLine(
                color = MeadowGreen,
                start = Offset(centerX, soilY),
                end = Offset(centerX, soilY - h * 0.17f),
                strokeWidth = stemStroke * 0.75f,
                cap = StrokeCap.Round
            )
            drawLeaf(
                base = Offset(centerX, soilY - h * 0.14f),
                angleDeg = -40f,
                length = w * 0.13f,
                color = Color(0xFF7AD65E)
            )
            drawLeaf(
                base = Offset(centerX, soilY - h * 0.14f),
                angleDeg = 40f,
                length = w * 0.13f,
                color = MeadowGreen
            )
        }
        GrowthStage.GROWING -> {
            // Taller stem with 4 lush leaves
            val topY = soilY - h * 0.32f
            drawLine(
                color = LeafDeep,
                start = Offset(centerX, soilY),
                end = Offset(centerX, topY),
                strokeWidth = stemStroke * 0.85f,
                cap = StrokeCap.Round
            )
            drawLeaf(Offset(centerX, soilY - h * 0.12f), -52f, w * 0.17f, MeadowGreen)
            drawLeaf(Offset(centerX, soilY - h * 0.15f), 52f, w * 0.17f, Color(0xFF69CA56))
            drawLeaf(Offset(centerX, topY + h * 0.04f), -35f, w * 0.15f, Color(0xFF7AD65E))
            drawLeaf(Offset(centerX, topY + h * 0.04f), 35f, w * 0.15f, MeadowGreen)
        }
        GrowthStage.BLOOMING -> {
            // Full foliage + colorful flower bud
            val topY = soilY - h * 0.40f
            drawLine(
                color = LeafDeep,
                start = Offset(centerX, soilY),
                end = Offset(centerX, topY),
                strokeWidth = stemStroke,
                cap = StrokeCap.Round
            )
            drawLeaf(Offset(centerX, soilY - h * 0.14f), -55f, w * 0.19f, MeadowGreen)
            drawLeaf(Offset(centerX, soilY - h * 0.17f), 55f, w * 0.19f, Color(0xFF69CA56))
            drawLeaf(Offset(centerX, soilY - h * 0.27f), -42f, w * 0.16f, Color(0xFF7AD65E))
            drawLeaf(Offset(centerX, soilY - h * 0.28f), 42f, w * 0.16f, MeadowGreen)

            val budColor = when (plantType) {
                PlantType.SUNFLOWER -> SunGold
                PlantType.STRAWBERRY -> Color.White
                PlantType.CARROT -> Color(0xFFFF9E40)
                PlantType.TULIP -> TulipPurple
                PlantType.WATERMELON -> Color(0xFFFFEB3B)
                PlantType.TOMATO -> Color(0xFFFFF176)
            }
            drawCircle(
                color = budColor,
                radius = w * 0.095f,
                center = Offset(centerX, topY - w * 0.03f)
            )
            drawCircle(
                color = SunWarm,
                radius = w * 0.038f,
                center = Offset(centerX, topY - w * 0.03f)
            )
        }
        GrowthStage.RIPE -> {
            // Stem + leaves + big adorable smiling fruit/flower
            val topY = soilY - h * 0.40f
            if (plantType != PlantType.CARROT && plantType != PlantType.WATERMELON) {
                drawLine(
                    color = LeafDeep,
                    start = Offset(centerX, soilY),
                    end = Offset(centerX, topY + h * 0.04f),
                    strokeWidth = stemStroke,
                    cap = StrokeCap.Round
                )
            }
            drawLeaf(Offset(centerX, soilY - h * 0.12f), -56f, w * 0.21f, MeadowGreen)
            drawLeaf(Offset(centerX, soilY - h * 0.14f), 56f, w * 0.21f, Color(0xFF69CA56))
            if (plantType != PlantType.CARROT) {
                drawLeaf(Offset(centerX, soilY - h * 0.24f), -44f, w * 0.16f, Color(0xFF7AD65E))
                drawLeaf(Offset(centerX, soilY - h * 0.24f), 44f, w * 0.16f, MeadowGreen)
            }

            val specimenCenter = when (plantType) {
                PlantType.CARROT -> Offset(centerX, soilY - h * 0.14f)
                PlantType.WATERMELON -> Offset(centerX, soilY - h * 0.13f)
                else -> Offset(centerX, topY - h * 0.04f)
            }
            drawRipeSpecimen(
                plantType = plantType,
                center = specimenCenter,
                radius = w * 0.20f,
                withSmile = true
            )
        }
    }
}

private fun DrawScope.drawRipeSpecimen(
    plantType: PlantType,
    center: Offset,
    radius: Float,
    withSmile: Boolean
) {
    when (plantType) {
        PlantType.SUNFLOWER -> {
            val petalCount = 12
            for (i in 0 until petalCount) {
                val angle = i * (360f / petalCount)
                rotate(degrees = angle, pivot = center) {
                    drawOval(
                        color = if (i % 2 == 0) SunGold else SunWarm,
                        topLeft = Offset(center.x - radius * 0.24f, center.y - radius * 1.15f),
                        size = Size(radius * 0.48f, radius * 0.65f)
                    )
                }
            }
            drawCircle(color = Color(0xFF7D4E2D), radius = radius * 0.66f, center = center)
            drawCircle(color = Color(0xFF9C663F), radius = radius * 0.56f, center = center)
            if (withSmile) drawCuteFace(center, radius * 0.45f, Color.White)
        }
        PlantType.STRAWBERRY -> {
            // Plump heart-shaped berry
            val path = Path().apply {
                moveTo(center.x, center.y + radius * 0.95f)
                cubicTo(
                    center.x - radius * 1.05f, center.y + radius * 0.45f,
                    center.x - radius * 1.05f, center.y - radius * 0.65f,
                    center.x, center.y - radius * 0.52f
                )
                cubicTo(
                    center.x + radius * 1.05f, center.y - radius * 0.65f,
                    center.x + radius * 1.05f, center.y + radius * 0.45f,
                    center.x, center.y + radius * 0.95f
                )
                close()
            }
            drawPath(path, color = BerryCoral)
            // Berry calyx crown
            drawLeaf(Offset(center.x, center.y - radius * 0.52f), -65f, radius * 0.55f, MeadowGreen)
            drawLeaf(Offset(center.x, center.y - radius * 0.52f), 0f, radius * 0.48f, LeafDeep)
            drawLeaf(Offset(center.x, center.y - radius * 0.52f), 65f, radius * 0.55f, MeadowGreen)
            // Tiny seeds
            val seedOffsets = listOf(
                Offset(-0.42f, -0.05f), Offset(0.42f, -0.05f),
                Offset(-0.28f, 0.35f), Offset(0.28f, 0.35f), Offset(0f, 0.55f)
            )
            seedOffsets.forEach { off ->
                drawCircle(
                    color = SunGold,
                    radius = radius * 0.055f,
                    center = Offset(center.x + off.x * radius, center.y + off.y * radius)
                )
            }
            if (withSmile) drawCuteFace(Offset(center.x, center.y + radius * 0.08f), radius * 0.42f, BarkBrown)
        }
        PlantType.CARROT -> {
            // Fluffy green leaves at top
            drawLeaf(Offset(center.x, center.y - radius * 0.45f), -36f, radius * 0.95f, MeadowGreen)
            drawLeaf(Offset(center.x, center.y - radius * 0.45f), 0f, radius * 1.05f, Color(0xFF69CA56))
            drawLeaf(Offset(center.x, center.y - radius * 0.45f), 36f, radius * 0.95f, LeafDeep)
            // Tapered bright orange carrot body
            val carrotPath = Path().apply {
                moveTo(center.x - radius * 0.68f, center.y - radius * 0.45f)
                quadraticTo(
                    center.x, center.y - radius * 0.72f,
                    center.x + radius * 0.68f, center.y - radius * 0.45f
                )
                lineTo(center.x + radius * 0.16f, center.y + radius * 0.92f)
                quadraticTo(
                    center.x, center.y + radius * 1.05f,
                    center.x - radius * 0.16f, center.y + radius * 0.92f
                )
                close()
            }
            drawPath(carrotPath, color = Color(0xFFFF7A22))
            drawLine(
                color = Color(0xFFE65100),
                start = Offset(center.x - radius * 0.35f, center.y - radius * 0.15f),
                end = Offset(center.x - radius * 0.10f, center.y - radius * 0.15f),
                strokeWidth = radius * 0.07f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE65100),
                start = Offset(center.x + radius * 0.15f, center.y + radius * 0.35f),
                end = Offset(center.x + radius * 0.32f, center.y + radius * 0.35f),
                strokeWidth = radius * 0.07f,
                cap = StrokeCap.Round
            )
            if (withSmile) drawCuteFace(Offset(center.x, center.y - radius * 0.05f), radius * 0.38f, BarkBrown)
        }
        PlantType.TULIP -> {
            // Side petals + center cup petal
            drawOval(
                color = Color(0xFF8C45E8),
                topLeft = Offset(center.x - radius * 0.85f, center.y - radius * 0.75f),
                size = Size(radius * 0.90f, radius * 1.45f)
            )
            drawOval(
                color = Color(0xFF8C45E8),
                topLeft = Offset(center.x - radius * 0.05f, center.y - radius * 0.75f),
                size = Size(radius * 0.90f, radius * 1.45f)
            )
            drawOval(
                color = TulipPurple,
                topLeft = Offset(center.x - radius * 0.56f, center.y - radius * 0.95f),
                size = Size(radius * 1.12f, radius * 1.65f)
            )
            drawOval(
                color = Color(0x35FFFFFF),
                topLeft = Offset(center.x - radius * 0.32f, center.y - radius * 0.65f),
                size = Size(radius * 0.25f, radius * 0.65f)
            )
            if (withSmile) drawCuteFace(Offset(center.x, center.y + radius * 0.05f), radius * 0.40f, Color.White)
        }
        PlantType.WATERMELON -> {
            // Plump striped watermelon
            drawCircle(color = Color(0xFF2E9E44), radius = radius * 0.92f, center = center)
            // Stripes
            for (s in listOf(-0.45f, 0f, 0.45f)) {
                drawArc(
                    color = Color(0xFF196127),
                    startAngle = -60f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * (0.38f - s * 0.2f), center.y - radius * 0.82f),
                    size = Size(radius * 0.76f, radius * 1.64f),
                    style = Stroke(width = radius * 0.14f, cap = StrokeCap.Round)
                )
            }
            // Cute vine curl at top
            drawArc(
                color = LeafDeep,
                startAngle = 180f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.20f, center.y - radius * 1.25f),
                size = Size(radius * 0.42f, radius * 0.42f),
                style = Stroke(width = radius * 0.10f, cap = StrokeCap.Round)
            )
            if (withSmile) drawCuteFace(Offset(center.x, center.y + radius * 0.06f), radius * 0.44f, Color.White)
        }
        PlantType.TOMATO -> {
            // Cluster of 3 glossy red cherry tomatoes
            val centers = listOf(
                Offset(center.x - radius * 0.46f, center.y + radius * 0.18f),
                Offset(center.x + radius * 0.46f, center.y + radius * 0.18f),
                Offset(center.x, center.y - radius * 0.22f)
            )
            centers.forEachIndexed { idx, c ->
                val r = if (idx == 2) radius * 0.56f else radius * 0.46f
                drawCircle(color = Color(0xFFE53935), radius = r, center = c)
                drawCircle(
                    color = Color(0x55FFFFFF),
                    radius = r * 0.22f,
                    center = Offset(c.x - r * 0.30f, c.y - r * 0.30f)
                )
                drawLeaf(Offset(c.x, c.y - r * 0.85f), -45f, r * 0.45f, LeafDeep)
                drawLeaf(Offset(c.x, c.y - r * 0.85f), 45f, r * 0.45f, MeadowGreen)
            }
            if (withSmile) drawCuteFace(Offset(center.x, center.y - radius * 0.18f), radius * 0.32f, Color.White)
        }
    }
}

private fun DrawScope.drawCuteFace(center: Offset, scaleRadius: Float, eyeColor: Color) {
    val eyeOffsetX = scaleRadius * 0.48f
    val eyeY = center.y - scaleRadius * 0.12f
    drawCircle(color = eyeColor, radius = scaleRadius * 0.15f, center = Offset(center.x - eyeOffsetX, eyeY))
    drawCircle(color = eyeColor, radius = scaleRadius * 0.15f, center = Offset(center.x + eyeOffsetX, eyeY))
    // Rosy cheeks
    drawCircle(
        color = Color(0x66FF80AB),
        radius = scaleRadius * 0.17f,
        center = Offset(center.x - eyeOffsetX * 1.4f, eyeY + scaleRadius * 0.28f)
    )
    drawCircle(
        color = Color(0x66FF80AB),
        radius = scaleRadius * 0.17f,
        center = Offset(center.x + eyeOffsetX * 1.4f, eyeY + scaleRadius * 0.28f)
    )
    // Smile arc
    drawArc(
        color = eyeColor,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(center.x - scaleRadius * 0.34f, center.y - scaleRadius * 0.05f),
        size = Size(scaleRadius * 0.68f, scaleRadius * 0.48f),
        style = Stroke(width = scaleRadius * 0.13f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawLeaf(
    base: Offset,
    angleDeg: Float,
    length: Float,
    color: Color
) {
    rotate(degrees = angleDeg, pivot = base) {
        val path = Path().apply {
            moveTo(base.x, base.y)
            quadraticTo(
                base.x - length * 0.42f, base.y - length * 0.55f,
                base.x, base.y - length
            )
            quadraticTo(
                base.x + length * 0.42f, base.y - length * 0.55f,
                base.x, base.y
            )
            close()
        }
        drawPath(path, color = color)
    }
}

private fun DrawScope.drawCaterpillar(
    center: Offset,
    unit: Float,
    wiggle: Float
) {
    val segs = listOf(
        Offset(center.x + unit * 1.6f, center.y + unit * 0.2f * wiggle),
        Offset(center.x + unit * 0.8f, center.y - unit * 0.25f * wiggle),
        Offset(center.x, center.y + unit * 0.15f * wiggle),
        Offset(center.x - unit * 0.85f, center.y - unit * 0.1f)
    )
    segs.forEachIndexed { idx, pos ->
        val r = if (idx == 3) unit * 0.85f else unit * 0.72f
        drawCircle(
            color = if (idx % 2 == 0) Color(0xFF8BC34A) else Color(0xFF689F38),
            radius = r,
            center = pos
        )
    }
    // Cute eyes on head (index 3)
    val head = segs[3]
    drawCircle(Color.White, radius = unit * 0.24f, center = Offset(head.x - unit * 0.25f, head.y - unit * 0.15f))
    drawCircle(BarkBrown, radius = unit * 0.12f, center = Offset(head.x - unit * 0.25f, head.y - unit * 0.15f))
    // Antennae
    drawLine(
        color = LeafDeep,
        start = Offset(head.x - unit * 0.2f, head.y - unit * 0.7f),
        end = Offset(head.x - unit * 0.45f, head.y - unit * 1.3f),
        strokeWidth = unit * 0.14f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = LeafDeep,
        start = Offset(head.x + unit * 0.2f, head.y - unit * 0.7f),
        end = Offset(head.x + unit * 0.35f, head.y - unit * 1.3f),
        strokeWidth = unit * 0.14f,
        cap = StrokeCap.Round
    )
}

fun DrawScope.drawStar(
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val innerRadius = outerRadius * 0.45f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = -PI / 2.0 + i * (PI / 5.0)
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

fun DrawScope.drawButterfly(
    center: Offset,
    sizeUnit: Float,
    wingFlap: Float,
    alpha: Float = 1f
) {
    scale(scaleX = wingFlap, scaleY = 1f, pivot = center) {
        drawOval(
            color = Color(0xFFFF80AB).copy(alpha = alpha),
            topLeft = Offset(center.x - sizeUnit * 1.6f, center.y - sizeUnit * 1.2f),
            size = Size(sizeUnit * 1.5f, sizeUnit * 1.3f)
        )
        drawOval(
            color = Color(0xFFFF80AB).copy(alpha = alpha),
            topLeft = Offset(center.x + sizeUnit * 0.1f, center.y - sizeUnit * 1.2f),
            size = Size(sizeUnit * 1.5f, sizeUnit * 1.3f)
        )
        drawOval(
            color = SunGold.copy(alpha = alpha),
            topLeft = Offset(center.x - sizeUnit * 1.2f, center.y - sizeUnit * 0.1f),
            size = Size(sizeUnit * 1.1f, sizeUnit * 1.1f)
        )
        drawOval(
            color = SunGold.copy(alpha = alpha),
            topLeft = Offset(center.x + sizeUnit * 0.1f, center.y - sizeUnit * 0.1f),
            size = Size(sizeUnit * 1.1f, sizeUnit * 1.1f)
        )
    }
    drawRoundRect(
        color = BarkBrown.copy(alpha = alpha),
        topLeft = Offset(center.x - sizeUnit * 0.18f, center.y - sizeUnit * 0.9f),
        size = Size(sizeUnit * 0.36f, sizeUnit * 1.8f),
        cornerRadius = CornerRadius(sizeUnit * 0.18f, sizeUnit * 0.18f)
    )
}
