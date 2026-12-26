package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DownloadRecord
import com.example.data.WallpaperItem
import com.example.ui.theme.AmoledLiveBadge
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlatinumStroke
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.example.ui.theme.amoledCard
import java.util.Calendar
import java.util.concurrent.TimeUnit

@Composable
fun AdminSecurityStatusStrip(
    publishedCount: Int,
    draftCount: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .amoledCard(cornerRadius = 16.dp, elevated = false, accented = true)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        AmoledLiveBadge(label = "REALTIME", dotColor = EmeraldVerified)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = SilverText, modifier = Modifier.size(14.dp))
                Text("RULES LOCKED", style = MaterialTheme.typography.labelSmall, color = SilverText)
            }
            Text(
                text = "$publishedCount PUB · $draftCount DRF",
                style = MaterialTheme.typography.labelSmall,
                color = MutedZinc,
            )
        }
    }
}

@Composable
fun AdminDownloadTrendChart(
    downloads: List<DownloadRecord>,
    modifier: Modifier = Modifier,
) {
    val nowMs = System.currentTimeMillis()
    val dayBuckets = IntArray(7)
    downloads.forEach { record ->
        val tsMs = record.createdAt?.toDate()?.time ?: return@forEach
        val diffDays = TimeUnit.MILLISECONDS.toDays((nowMs - tsMs).coerceAtLeast(0L)).toInt()
        if (diffDays in 0..6) {
            dayBuckets[6 - diffDays] += 1
        }
    }
    val maxVal = (dayBuckets.maxOrNull() ?: 0).coerceAtLeast(1)
    val dayLabels = rememberDayLabels()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .amoledCard(cornerRadius = 18.dp, elevated = false)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "7-Day Download Activity",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                )
                Text(
                    text = if (downloads.isEmpty()) "Awaiting first live downloads" else "${dayBuckets.sum()} actions in the last 7 days",
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverText,
                )
            }
            Icon(
                imageVector = Icons.Outlined.Speed,
                contentDescription = null,
                tint = SilverText,
                modifier = Modifier.size(18.dp),
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp),
        ) {
            val w = size.width
            val h = size.height
            val padTop = 14f
            val padBottom = 14f
            val chartH = (h - padTop - padBottom).coerceAtLeast(1f)
            val stepX = if (dayBuckets.size > 1) w / (dayBuckets.size - 1) else w

            // Subtle baseline grid lines
            for (i in 0..2) {
                val y = padTop + (chartH / 2f) * i
                drawLine(
                    color = PlatinumStroke.copy(alpha = 0.7f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f,
                )
            }

            val points = dayBuckets.mapIndexed { idx, value ->
                val x = idx * stepX
                val ratio = value.toFloat() / maxVal.toFloat()
                val y = padTop + chartH * (1f - ratio)
                Offset(x, y)
            }

            if (points.size >= 2) {
                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, padTop + chartH)
                    lineTo(points.first().x, padTop + chartH)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                        startY = padTop,
                        endY = padTop + chartH,
                    ),
                )

                drawPath(
                    path = linePath,
                    color = PureWhite,
                    style = Stroke(width = 3f, cap = StrokeCap.Round),
                )
            }

            points.forEach { pt ->
                drawCircle(color = ObsidianSurface, radius = 6f, center = pt)
                drawCircle(color = PureWhite, radius = 4f, center = pt)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            dayLabels.forEachIndexed { index, label ->
                Text(
                    text = if (index == 6) "TODAY" else label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index == 6) PureWhite else MutedZinc,
                )
            }
        }
    }
}

@Composable
fun AdminCategoryBreakdownCard(
    wallpapers: List<WallpaperItem>,
    modifier: Modifier = Modifier,
) {
    val grouped = wallpapers
        .groupBy { it.categoryName.ifBlank { "Uncategorized" } }
        .map { (name, items) -> name to items.size }
        .sortedByDescending { it.second }
        .take(5)
    val maxCount = (grouped.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .amoledCard(cornerRadius = 18.dp, elevated = false)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Catalog by Category",
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
            )
            Text(
                text = "${wallpapers.size} TOTAL",
                style = MaterialTheme.typography.labelSmall,
                color = SilverText,
            )
        }

        if (grouped.isEmpty()) {
            Text(
                text = "Publish wallpapers to populate live category analytics.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedZinc,
            )
        } else {
            grouped.forEach { (categoryName, count) ->
                val targetFraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0.06f, 1f)
                val fraction by animateFloatAsState(
                    targetValue = targetFraction,
                    animationSpec = tween(600, easing = FastOutSlowInEasing),
                    label = "cat_bar_$categoryName",
                )
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = categoryName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.labelMedium,
                            color = SilverText,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(CarbonSurface),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SilverText, PureWhite)
                                    )
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTopPerformingCard(
    wallpapers: List<WallpaperItem>,
    modifier: Modifier = Modifier,
) {
    val top = wallpapers
        .sortedByDescending { it.viewsCount + (it.downloadsCount * 2L) }
        .take(3)

    if (top.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .amoledCard(cornerRadius = 18.dp, elevated = false)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Top Performing Drops",
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
        )
        top.forEachIndexed { idx, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (idx == 0) PureWhite else CarbonSurface,
                    ) {
                        Text(
                            text = "#${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (idx == 0) Color.Black else SilverText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.categoryName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedZinc,
                        )
                    }
                }
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "${item.viewsCount}V · ${item.downloadsCount}D",
                    style = MaterialTheme.typography.labelMedium,
                    color = SilverText,
                )
            }
        }
    }
}

private fun rememberDayLabels(): List<String> {
    val letters = arrayOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
    val cal = Calendar.getInstance()
    val result = mutableListOf<String>()
    for (daysBack in 6 downTo 0) {
        val c = cal.clone() as Calendar
        c.add(Calendar.DAY_OF_YEAR, -daysBack)
        result.add(letters[c.get(Calendar.DAY_OF_WEEK) - 1])
    }
    return result
}
