package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardValue
import com.example.model.ElementColor
import com.example.model.UnoCard
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.ElectricGold
import com.example.ui.theme.FireRed
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.InkLight
import com.example.ui.theme.PokeballRed
import com.example.ui.theme.StadiumDeep
import com.example.ui.theme.WaterBlue
import com.example.ui.theme.WildBorderGold
import com.example.ui.theme.WildObsidian

@Composable
fun ElementalEmblem(
    element: ElementColor,
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    Canvas(modifier = modifier) {
        when (element) {
            ElementColor.FIRE -> drawFlameIcon(tint)
            ElementColor.WATER -> drawWaterDropIcon(tint)
            ElementColor.GRASS -> drawLeafIcon(tint)
            ElementColor.ELECTRIC -> drawLightningIcon(tint)
            ElementColor.WILD -> drawCaptureOrbEmblem()
        }
    }
}

private fun DrawScope.drawFlameIcon(tint: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.52f, h * 0.06f)
        cubicTo(w * 0.78f, h * 0.30f, w * 0.90f, h * 0.55f, w * 0.78f, h * 0.80f)
        cubicTo(w * 0.68f, h * 0.96f, w * 0.32f, h * 0.96f, w * 0.20f, h * 0.78f)
        cubicTo(w * 0.08f, h * 0.58f, w * 0.24f, h * 0.34f, w * 0.36f, h * 0.25f)
        cubicTo(w * 0.34f, h * 0.40f, w * 0.44f, h * 0.44f, w * 0.46f, h * 0.28f)
        close()
    }
    drawPath(path, color = tint)
    val inner = Path().apply {
        moveTo(w * 0.50f, h * 0.46f)
        cubicTo(w * 0.65f, h * 0.58f, w * 0.66f, h * 0.78f, w * 0.50f, h * 0.84f)
        cubicTo(w * 0.34f, h * 0.78f, w * 0.36f, h * 0.58f, w * 0.50f, h * 0.46f)
        close()
    }
    drawPath(inner, color = Color(0xFFFFD54F))
}

private fun DrawScope.drawWaterDropIcon(tint: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.50f, h * 0.08f)
        cubicTo(w * 0.76f, h * 0.38f, w * 0.88f, h * 0.62f, w * 0.76f, h * 0.82f)
        cubicTo(w * 0.66f, h * 0.95f, w * 0.34f, h * 0.95f, w * 0.24f, h * 0.82f)
        cubicTo(w * 0.12f, h * 0.62f, w * 0.24f, h * 0.38f, w * 0.50f, h * 0.08f)
        close()
    }
    drawPath(path, color = tint)
    drawArc(
        color = Color.White.copy(alpha = 0.55f),
        startAngle = 120f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(w * 0.30f, h * 0.45f),
        size = Size(w * 0.40f, h * 0.38f),
        style = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawLeafIcon(tint: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.84f, h * 0.14f)
        cubicTo(w * 0.38f, h * 0.14f, w * 0.14f, h * 0.42f, w * 0.22f, h * 0.78f)
        cubicTo(w * 0.58f, h * 0.88f, w * 0.86f, h * 0.62f, w * 0.84f, h * 0.14f)
        close()
    }
    drawPath(path, color = tint)
    drawLine(
        color = Color(0xFF1B5E20),
        start = Offset(w * 0.18f, h * 0.84f),
        end = Offset(w * 0.68f, h * 0.30f),
        strokeWidth = w * 0.09f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawLightningIcon(tint: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.58f, h * 0.06f)
        lineTo(w * 0.22f, h * 0.54f)
        lineTo(w * 0.48f, h * 0.54f)
        lineTo(w * 0.36f, h * 0.94f)
        lineTo(w * 0.78f, h * 0.44f)
        lineTo(w * 0.52f, h * 0.44f)
        close()
    }
    drawPath(path, color = tint)
}

private fun DrawScope.drawCaptureOrbEmblem() {
    val r = size.minDimension / 2f
    val c = Offset(size.width / 2f, size.height / 2f)
    // 4 elemental quadrants around center orb
    drawArc(FireRed, -180f, 90f, true, Offset.Zero, size)
    drawArc(WaterBlue, -90f, 90f, true, Offset.Zero, size)
    drawArc(ElectricGold, 0f, 90f, true, Offset.Zero, size)
    drawArc(GrassGreen, 90f, 90f, true, Offset.Zero, size)

    // Center divider band & button
    drawLine(
        color = StadiumDeep,
        start = Offset(0f, c.y),
        end = Offset(size.width, c.y),
        strokeWidth = r * 0.24f
    )
    drawCircle(color = StadiumDeep, radius = r * 0.38f, center = c)
    drawCircle(color = Color.White, radius = r * 0.24f, center = c)
}

private val CardGradients: Map<ElementColor, Brush> = mapOf(
    ElementColor.FIRE to Brush.linearGradient(listOf(ElementColor.FIRE.lightColor, ElementColor.FIRE.primaryColor, ElementColor.FIRE.darkColor)),
    ElementColor.WATER to Brush.linearGradient(listOf(ElementColor.WATER.lightColor, ElementColor.WATER.primaryColor, ElementColor.WATER.darkColor)),
    ElementColor.GRASS to Brush.linearGradient(listOf(ElementColor.GRASS.lightColor, ElementColor.GRASS.primaryColor, ElementColor.GRASS.darkColor)),
    ElementColor.ELECTRIC to Brush.linearGradient(listOf(ElementColor.ELECTRIC.lightColor, ElementColor.ELECTRIC.primaryColor, ElementColor.ELECTRIC.darkColor)),
    ElementColor.WILD to Brush.linearGradient(listOf(WildObsidian, Color(0xFF2D3654), WildObsidian))
)

@Composable
fun MonUnoCardView(
    card: UnoCard,
    isPlayable: Boolean,
    isHighlighted: Boolean = false,
    cardWidth: Dp = 84.dp,
    cardHeight: Dp = 122.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val liftTargetPx = with(LocalDensity.current) {
        if (isHighlighted || isPlayable) (-8).dp.toPx() else 0f
    }
    val liftPx by animateFloatAsState(
        targetValue = liftTargetPx,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 480f),
        label = "card_lift"
    )

    val bgBrush = CardGradients.getValue(card.color)

    val borderColor = when {
        isHighlighted -> ChampionGold
        isPlayable -> Color.White
        card.color == ElementColor.WILD -> WildBorderGold
        else -> Color.White.copy(alpha = 0.65f)
    }

    val borderWidth = if (isHighlighted || isPlayable) 2.5.dp else 1.5.dp
    val cardAlpha = if (onClick != null && !isPlayable) 0.56f else 1f

    Surface(
        modifier = modifier
            .graphicsLayer {
                translationY = liftPx
                alpha = cardAlpha
            }
            .width(cardWidth)
            .height(cardHeight)
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .testTag("card_${card.id}"),
        shape = RoundedCornerShape(14.dp),
        shadowElevation = if (isPlayable) 4.dp else 1.dp,
        border = BorderStroke(borderWidth, borderColor),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
                .padding(6.dp)
        ) {
            // Subtle inner stadium frame
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.30f),
                        shape = RoundedCornerShape(10.dp)
                    )
            )

            // Top-left symbol + mini emblem
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = 5.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = card.value.symbol,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                ElementalEmblem(
                    element = card.color,
                    modifier = Modifier.size(11.dp)
                )
            }

            // Center elemental medallion & big rank/action
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(cardWidth * 0.68f)
                    .background(
                        color = Color.Black.copy(alpha = 0.22f),
                        shape = CircleShape
                    )
                    .border(
                        width = 1.5.dp,
                        color = Color.White.copy(alpha = 0.45f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (card.value.isAction) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        ElementalEmblem(
                            element = card.color,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = card.value.symbol,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        ElementalEmblem(
                            element = card.color,
                            modifier = Modifier
                                .size(38.dp)
                                .alpha(0.35f)
                        )
                        Text(
                            text = card.value.symbol,
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Bottom card move label
            Text(
                text = if (card.value.isAction) card.value.labelEs.uppercase() else card.color.labelEs.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 8.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 3.dp)
            )
        }
    }
}

@Composable
fun MonUnoCardBack(
    remainingCount: Int,
    highlightDraw: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(82.dp)
            .height(118.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("draw_deck_button"),
        shape = RoundedCornerShape(14.dp),
        shadowElevation = if (highlightDraw) 12.dp else 6.dp,
        border = BorderStroke(
            width = if (highlightDraw) 2.5.dp else 1.5.dp,
            color = if (highlightDraw) ChampionGold else Color.White.copy(alpha = 0.7f)
        ),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1F2B4D), Color(0xFF0F172A))
                    )
                )
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            // Capture orb card-back design
            Canvas(modifier = Modifier.size(52.dp)) {
                val r = size.minDimension / 2f
                val c = Offset(size.width / 2f, size.height / 2f)
                drawArc(
                    color = PokeballRed,
                    startAngle = -180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset.Zero,
                    size = size
                )
                drawArc(
                    color = Color(0xFFF1F5F9),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset.Zero,
                    size = size
                )
                drawLine(
                    color = StadiumDeep,
                    start = Offset(0f, c.y),
                    end = Offset(size.width, c.y),
                    strokeWidth = r * 0.24f
                )
                drawCircle(color = StadiumDeep, radius = r * 0.36f, center = c)
                drawCircle(color = ChampionGold, radius = r * 0.20f, center = c)
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$remainingCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampionGold,
                    fontSize = 11.sp
                )
            }
        }
    }
}
