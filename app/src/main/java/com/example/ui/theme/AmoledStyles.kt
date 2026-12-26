package com.example.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object AmoledSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val screenHorizontal = 16.dp
    val touchTargetMin = 48.dp
}

object AmoledGradients {
    val hairlineBorder = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.28f),
            Color.White.copy(alpha = 0.10f),
            NeonCyan.copy(alpha = 0.18f),
        )
    )

    val subtlePlatinumBorder = Brush.linearGradient(
        colors = listOf(
            GlassBorderTop,
            GlassBorderMid,
            GlassBorderBottom,
        )
    )

    val glassSurfaceFill = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.12f),
            Color(0xFF141622).copy(alpha = 0.72f),
            Color(0xFF0A0B12).copy(alpha = 0.84f),
        )
    )

    val glassCardBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.42f),
            CyberViolet.copy(alpha = 0.28f),
            NeonCyan.copy(alpha = 0.34f),
        )
    )

    val obsidianCardSurface = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF131520).copy(alpha = 0.88f),
            ObsidianSurface.copy(alpha = 0.94f),
        )
    )

    val elevatedCardSurface = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1D1F2E).copy(alpha = 0.90f),
            CarbonSurface.copy(alpha = 0.94f),
        )
    )

    val heroRadialGlow = Brush.radialGradient(
        colors = listOf(
            CyberViolet.copy(alpha = 0.24f),
            Color(0xFF0A0B14),
            AmoledBlack,
        )
    )

    val cardBottomScrim = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            AmoledBlack.copy(alpha = 0.65f),
            AmoledBlack.copy(alpha = 0.94f),
        )
    )

    // Vibrant button gradients
    val primaryAurora = Brush.horizontalGradient(
        colors = listOf(NeonCyan, ElectricBlue, CyberViolet)
    )

    val rewardGoldMagenta = Brush.horizontalGradient(
        colors = listOf(SolarAmber, VividMagenta, CyberViolet)
    )

    val emeraldCyan = Brush.horizontalGradient(
        colors = listOf(NeonEmerald, NeonCyan)
    )

    val cyberSunset = Brush.horizontalGradient(
        colors = listOf(VividMagenta, CyberViolet, ElectricBlue)
    )

    val navActiveGlow = Brush.horizontalGradient(
        colors = listOf(NeonCyan, CyberViolet)
    )
}

fun Modifier.amoledCard(
    cornerRadius: Dp = 18.dp,
    elevated: Boolean = false,
    accented: Boolean = false,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            brush = if (elevated) AmoledGradients.elevatedCardSurface else AmoledGradients.obsidianCardSurface,
            shape = shape,
        )
        .border(
            width = 0.9.dp,
            brush = if (accented) AmoledGradients.glassCardBorder else AmoledGradients.hairlineBorder,
            shape = shape,
        )
}

fun Modifier.frostedGlassCard(
    cornerRadius: Dp = 20.dp,
    highlightColor: Color = NeonCyan,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.14f),
                    Color(0xFF131624).copy(alpha = 0.72f),
                    highlightColor.copy(alpha = 0.08f),
                )
            ),
            shape = shape,
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.45f),
                    highlightColor.copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.12f),
                )
            ),
            shape = shape,
        )
}

/**
 * Ambient aurora glow background drawn behind scrollable screens on pure AMOLED black.
 */
fun Modifier.auroraBackdrop(): Modifier = this.drawBehind {
    drawRect(AmoledBlack)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(CyberViolet.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(size.width * 0.18f, size.height * 0.08f),
            radius = size.maxDimension * 0.48f,
        ),
        center = Offset(size.width * 0.18f, size.height * 0.08f),
        radius = size.maxDimension * 0.48f,
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(NeonCyan.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(size.width * 0.88f, size.height * 0.26f),
            radius = size.maxDimension * 0.42f,
        ),
        center = Offset(size.width * 0.88f, size.height * 0.26f),
        radius = size.maxDimension * 0.42f,
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(VividMagenta.copy(alpha = 0.13f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.85f),
            radius = size.maxDimension * 0.45f,
        ),
        center = Offset(size.width * 0.5f, size.height * 0.85f),
        radius = size.maxDimension * 0.45f,
    )
}

/**
 * Colorful glass-gloss gradient button with crisp specular highlight border and 48.dp+ touch target.
 */
@Composable
fun AuroraGradientButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    brush: Brush = AmoledGradients.primaryAurora,
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveBrush = if (enabled) {
        brush
    } else {
        Brush.horizontalGradient(listOf(CarbonSurface, GraphiteElevated))
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(effectiveBrush, shape)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (enabled) 0.55f else 0.12f),
                        Color.White.copy(alpha = if (enabled) 0.12f else 0.04f),
                    )
                ),
                shape = shape,
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle top glass sheen reflection
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (enabled) 0.22f else 0f),
                            Color.Transparent,
                            Color.Black.copy(alpha = if (enabled) 0.16f else 0f),
                        )
                    )
                ),
        )
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content,
        )
    }
}

@Composable
fun AmoledLiveBadge(
    label: String = "LIVE SYNC",
    dotColor: Color = EmeraldVerified,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = DeepGlassFill,
        border = BorderStroke(0.75.dp, dotColor.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(pulseAlpha)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
            )
        }
    }
}

@Composable
fun AmoledShimmerBar(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "shimmer_sweep")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_shift",
    )
    val brush = Brush.horizontalGradient(
        colors = listOf(
            CyberViolet.copy(alpha = 0.18f),
            NeonCyan.copy(alpha = 0.35f + 0.35f * shift),
            VividMagenta.copy(alpha = 0.18f),
        ),
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(brush),
    )
}
