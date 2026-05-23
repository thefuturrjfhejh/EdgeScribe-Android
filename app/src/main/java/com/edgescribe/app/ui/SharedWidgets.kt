package com.edgescribe.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edgescribe.app.R
import com.edgescribe.app.model.AppTab

val EdgeCyan = Color(0xFF73E3FF)
val EdgeBlue = Color(0xFF8EBCFF)
val EdgeInk = Color(0xFF07101F)
val EdgeViolet = Color(0xFF9A86FF)
val EdgeEmerald = Color(0xFF38E3A2)

@Composable
fun EdgeWallpaperBackdrop(
    modifier: Modifier = Modifier,
    darkMode: Boolean = isSystemInDarkTheme()
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.edgescribe_wallpaper),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (darkMode) {
                            listOf(
                                Color.Black.copy(alpha = 0.10f),
                                Color(0xFF020713).copy(alpha = 0.04f),
                                Color.Black.copy(alpha = 0.42f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color(0xFFEAF7FF).copy(alpha = 0.42f),
                                Color.White.copy(alpha = 0.72f)
                            )
                        }
                    )
                )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = if (darkMode) {
                            listOf(Color.Transparent, Color(0xFF020714).copy(alpha = 0.58f))
                        } else {
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.48f))
                        },
                        center = Offset(0.06f, 0.92f),
                        radius = 1200f
                    )
                )
        )
    }
}

@Composable
fun EdgeGlassPanel(
    modifier: Modifier = Modifier,
    darkMode: Boolean = isSystemInDarkTheme(),
    radius: Int = 28,
    contentAlignment: Alignment = Alignment.TopStart,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius.dp)
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .then(clickModifier)
            .clip(shape)
            .background(edgeGlassBrush(darkMode))
            .border(1.dp, edgeGlassBorder(darkMode), shape),
        contentAlignment = contentAlignment
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (darkMode) 0.08f else 0.66f),
                            Color.White.copy(alpha = if (darkMode) 0.02f else 0.20f),
                            Color.Transparent
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun EdgeGlassSubPanel(
    modifier: Modifier = Modifier,
    darkMode: Boolean = isSystemInDarkTheme(),
    radius: Int = 20,
    onClick: (() -> Unit)? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius.dp)
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .then(clickModifier)
            .clip(shape)
            .background(if (darkMode) Color(0xB40E1728) else Color(0xDDF8FBFF))
            .border(1.dp, if (darkMode) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.92f), shape),
        contentAlignment = contentAlignment,
        content = content
    )
}

@Composable
fun EdgeIconTile(
    modifier: Modifier = Modifier,
    darkMode: Boolean = isSystemInDarkTheme(),
    selected: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = if (selected) {
                        listOf(EdgeCyan.copy(alpha = 0.58f), EdgeBlue.copy(alpha = 0.38f), EdgeViolet.copy(alpha = 0.22f))
                    } else if (darkMode) {
                        listOf(Color.White.copy(alpha = 0.11f), Color(0xFF12203B).copy(alpha = 0.78f))
                    } else {
                        listOf(Color.White.copy(alpha = 0.92f), Color(0xFFE7F5FF).copy(alpha = 0.82f))
                    }
                )
            )
            .border(1.dp, if (darkMode) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.94f), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun EdgeTopGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkMode: Boolean = isSystemInDarkTheme(),
    content: @Composable BoxScope.() -> Unit
) {
    EdgeGlassPanel(
        modifier = modifier.size(68.dp),
        darkMode = darkMode,
        radius = 22,
        contentAlignment = Alignment.Center,
        onClick = onClick,
        content = content
    )
}

@Composable
fun ReadinessOrbit(
    progress: Int,
    modifier: Modifier = Modifier,
    darkMode: Boolean = isSystemInDarkTheme()
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0, 100) / 100f,
        animationSpec = tween(900),
        label = "readinessProgress"
    )
    Box(modifier = modifier.size(108.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 5.dp.toPx()
            val gapSweep = 68f
            val start = -218f
            val availableSweep = 360f - gapSweep
            drawArc(
                color = if (darkMode) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.56f),
                startAngle = start,
                sweepAngle = availableSweep,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(
                        EdgeCyan,
                        EdgeBlue,
                        EdgeViolet.copy(alpha = 0.72f),
                        EdgeCyan
                    )
                ),
                startAngle = start,
                sweepAngle = availableSweep * animatedProgress,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "$progress%",
                color = edgeText(darkMode),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            )
            Text(
                "Setup",
                color = edgeMutedText(darkMode),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 14.sp)
            )
        }
    }
}

@Composable
fun EdgeBottomBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    darkMode: Boolean = isSystemInDarkTheme()
) {
    EdgeGlassPanel(
        modifier = modifier.fillMaxWidth(),
        darkMode = darkMode,
        radius = 34
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EdgeDockItem(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = currentTab == AppTab.WHITEBOARD,
                darkMode = darkMode,
                onClick = { onSelectTab(AppTab.WHITEBOARD) }
            )
            EdgeDockItem(
                icon = Icons.Rounded.History,
                label = "History",
                selected = currentTab == AppTab.HISTORY,
                darkMode = darkMode,
                onClick = { onSelectTab(AppTab.HISTORY) }
            )
            EdgeDockItem(
                icon = Icons.Rounded.Memory,
                label = "Models",
                selected = currentTab == AppTab.SETTINGS,
                darkMode = darkMode,
                onClick = { onSelectTab(AppTab.SETTINGS) }
            )
        }
    }
}

@Composable
private fun EdgeDockItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    darkMode: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .size(width = 88.dp, height = 62.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 58.dp, height = 34.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (selected) {
                        Brush.linearGradient(listOf(EdgeCyan.copy(alpha = 0.28f), EdgeViolet.copy(alpha = 0.20f)))
                    } else {
                        Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) EdgeCyan else edgeMutedText(darkMode),
                modifier = Modifier.size(27.dp)
            )
        }
        Text(
            label,
            color = if (selected) EdgeCyan else edgeMutedText(darkMode),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
        )
    }
}

fun edgeText(darkMode: Boolean): Color = if (darkMode) Color(0xFFF6FAFF) else Color(0xFF172033)

fun edgeMutedText(darkMode: Boolean): Color = if (darkMode) Color(0xFFB8C2D8) else Color(0xFF667085)

fun edgePanelText(darkMode: Boolean): Color = if (darkMode) Color(0xFFF0F6FF) else Color(0xFF101828)

private fun edgeGlassBrush(darkMode: Boolean): Brush = if (darkMode) {
    Brush.linearGradient(
        listOf(
            Color(0xCC101A2D),
            Color(0xAA07101F),
            Color(0xA20A1430)
        )
    )
} else {
    Brush.linearGradient(
        listOf(
            Color(0xEFFFFFFF),
            Color(0xDDECF8FF),
            Color(0xCCE7F1FF)
        )
    )
}

private fun edgeGlassBorder(darkMode: Boolean): Color {
    return if (darkMode) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.94f)
}
