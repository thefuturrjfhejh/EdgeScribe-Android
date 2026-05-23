package com.edgescribe.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edgescribe.app.model.AppUiState
import com.edgescribe.app.runtime.OfficialRuntimeSupport
import java.io.File
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun WhiteboardScreen(
    uiState: AppUiState,
    onMicClick: () -> Unit,
    onClearTranscript: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenModels: () -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    onTranscriptTextChange: (String) -> Unit
) {
    val darkMode = isSystemInDarkTheme()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedWallpaperSheen(darkMode = darkMode)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (darkMode) {
                            listOf(Color.Black.copy(alpha = 0.18f), Color.Black.copy(alpha = 0.05f), Color.Black.copy(alpha = 0.40f))
                        } else {
                            listOf(Color(0xFF0A0E35).copy(alpha = 0.06f), Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.62f))
                        }
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            val modelFileAvailable = uiState.selectedModel
                ?.absolutePath
                ?.let { File(it).exists() }
                ?: false
            TopControls(
                darkMode = darkMode,
                progress = OfficialRuntimeSupport.readinessProgress(
                    permissions = uiState.permissionSnapshot,
                    selectedModel = uiState.selectedModel,
                    modelFileAvailable = modelFileAvailable
                ),
                active = uiState.isRecording || uiState.isProcessing,
                onHistory = onOpenHistory,
                onModels = onOpenModels
            )
            HeroCopy(darkMode = darkMode)
            LiveWhiteboardGlass(
                uiState = uiState,
                darkMode = darkMode,
                focusRequester = focusRequester,
                onMicClick = onMicClick,
                onClearTranscript = onClearTranscript,
                onKeyboard = {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                },
                onTranscriptTextChange = onTranscriptTextChange
            )
            ModelHostGlass(
                uiState = uiState,
                darkMode = darkMode,
                onOpenModels = onOpenModels
            )
            TranslationGlass(
                uiState = uiState,
                darkMode = darkMode,
                onToggleTranslation = onToggleTranslation
            )
            HomeDock(
                darkMode = darkMode,
                onHome = {},
                onHistory = onOpenHistory,
                onModels = onOpenModels
            )
        }
    }
}

@Composable
private fun TopControls(
    darkMode: Boolean,
    progress: Int,
    active: Boolean,
    onHistory: () -> Unit,
    onModels: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        GlassIcon(darkMode = darkMode, onClick = onHistory) {
            Icon(Icons.Rounded.Menu, contentDescription = null, tint = glassText(darkMode), modifier = Modifier.size(30.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.Top) {
            ReadinessOrbit(progress = progress, darkMode = darkMode)
            GlassIcon(darkMode = darkMode, onClick = onModels) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = glassText(darkMode), modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
private fun HeroCopy(darkMode: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        WelcomePill(darkMode = darkMode)
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = glassText(darkMode))) { append("Global\n") }
                withStyle(
                    SpanStyle(
                        brush = Brush.linearGradient(
                            listOf(EdgeCyan, Color(0xFFC9EEFF), EdgeBlue)
                        )
                    )
                ) { append("Speak") }
                withStyle(SpanStyle(color = glassText(darkMode))) { append(" anywhere") }
                withStyle(SpanStyle(color = EdgeCyan)) { append(".") }
            },
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 46.sp,
                lineHeight = 49.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
        Text(
            text = "Cross environment dictation,\npowered by local intelligence.",
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, lineHeight = 26.sp),
            color = if (darkMode) Color(0xFFC1C6DA) else Color(0xFF727891)
        )
    }
}

@Composable
private fun LiveWhiteboardGlass(
    uiState: AppUiState,
    darkMode: Boolean,
    focusRequester: FocusRequester,
    onMicClick: () -> Unit,
    onClearTranscript: () -> Unit,
    onKeyboard: () -> Unit,
    onTranscriptTextChange: (String) -> Unit
) {
    val modelRunnable = uiState.selectedModel?.let { model ->
        File(model.absolutePath).exists() && OfficialRuntimeSupport.canRunInAppDictation(model)
    } ?: false
    GlassPanel(
        darkMode = darkMode,
        modifier = Modifier.fillMaxWidth(),
        radius = 34
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(352.dp)
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = EdgeCyan, modifier = Modifier.size(28.dp))
                        Text("Live Whiteboard", color = cardText(darkMode), style = MaterialTheme.typography.titleLarge)
                    }
                    StatusPill(
                        text = when {
                            uiState.isRecording -> "Listening"
                            uiState.isProcessing -> "Busy"
                            !modelRunnable -> "Setup"
                            else -> "Ready"
                        },
                        darkMode = darkMode,
                        active = uiState.isRecording || uiState.isProcessing
                    )
                }
                StatusLine(
                    text = uiState.statusMessage,
                    darkMode = darkMode,
                    active = uiState.isRecording || uiState.isProcessing
                )
                BasicTextField(
                    value = uiState.transcriptText,
                    onValueChange = onTranscriptTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .focusRequester(focusRequester),
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        color = if (darkMode) Color(0xFFCACEE1) else Color(0xFF787B8E),
                        fontSize = 22.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    decorationBox = { inner ->
                        if (uiState.transcriptText.isBlank()) {
                            Text(
                                text = "Start speaking and your\nwords will appear here...",
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp, lineHeight = 30.sp),
                                color = if (darkMode) Color(0xFF898EA5) else Color(0xFF8A8E9D)
                            )
                        }
                        inner()
                    }
                )
            }
            WaveformField(
                level = uiState.microphoneLevel,
                active = uiState.isRecording || uiState.isProcessing,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 104.dp)
            )
            DictationMic(
                active = uiState.isRecording,
                processing = uiState.isProcessing,
                onClick = onMicClick,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
            GlassMiniButton(
                darkMode = darkMode,
                onClick = onKeyboard,
                modifier = Modifier.align(Alignment.BottomStart)
            ) {
                Icon(Icons.Rounded.Keyboard, contentDescription = null, tint = cardText(darkMode), modifier = Modifier.size(23.dp))
            }
            GlassMiniButton(
                darkMode = darkMode,
                onClick = onClearTranscript,
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = cardText(darkMode), modifier = Modifier.size(25.dp))
            }
        }
    }
}

@Composable
private fun ModelHostGlass(
    uiState: AppUiState,
    darkMode: Boolean,
    onOpenModels: () -> Unit
) {
    val model = uiState.selectedModel
    val modelName = model?.displayName ?: "No local model selected"
    val modelFormat = model?.format?.extension?.removePrefix(".")?.uppercase(Locale.US) ?: "IMPORT"
    val modelPresent = model?.absolutePath?.let { path -> File(path).exists() } ?: false
    val size = model?.absolutePath?.let { path -> File(path).takeIf { it.exists() }?.length()?.toReadableSize() } ?: "Local"

    GlassPanel(
        darkMode = darkMode,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenModels),
        radius = 30
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(darkMode = darkMode) {
                        Icon(Icons.Rounded.Storage, contentDescription = null, tint = EdgeCyan, modifier = Modifier.size(28.dp))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Local Model Host", color = cardText(darkMode), style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(if (model != null) Color(0xFF20B77C) else Color(0xFFFFB545)))
                            Text(
                                text = when {
                                    model == null -> OfficialRuntimeSupport.primaryModelLine(null)
                                    !modelPresent -> "Model file missing"
                                    else -> OfficialRuntimeSupport.primaryModelLine(model)
                                },
                                color = mutedText(darkMode),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                Text(">", color = mutedText(darkMode), fontSize = 28.sp, fontWeight = FontWeight.Light)
            }
            GlassSubPanel(darkMode = darkMode) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(Brush.linearGradient(listOf(EdgeCyan, EdgeBlue, EdgeViolet.copy(alpha = 0.88f)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(33.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = modelName,
                                color = cardText(darkMode),
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            FormatPill(text = modelFormat, darkMode = darkMode)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            TinyMetric(size, darkMode)
                            TinyMetric(if (model?.let { OfficialRuntimeSupport.canRunInAppDictation(it) } == true && modelPresent) "Audio ready" else "Needs runtime", darkMode)
                            TinyMetric("Local", darkMode)
                        }
                        Text(
                            uiState.statusMessage,
                            color = mutedText(darkMode),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusLine(
    text: String,
    darkMode: Boolean,
    active: Boolean
) {
    val accent = if (active) EdgeCyan else if (darkMode) Color(0xFF9BA2C1) else Color(0xFF636B86)
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = text,
            color = if (darkMode) Color(0xFFB5BBD3) else Color(0xFF5B6178),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 18.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TranslationGlass(
    uiState: AppUiState,
    darkMode: Boolean,
    onToggleTranslation: (Boolean) -> Unit
) {
    val enabled = OfficialRuntimeSupport.translationEnabled(uiState.settings)
    GlassPanel(darkMode = darkMode, modifier = Modifier.fillMaxWidth(), radius = 28) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTile(darkMode = darkMode) {
                Icon(Icons.Rounded.Translate, contentDescription = null, tint = EdgeCyan, modifier = Modifier.size(30.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Auto Translation", color = cardText(darkMode), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = if (enabled) "Output: ${uiState.settings.selectedLanguage}" else "Keep original language",
                    color = mutedText(darkMode),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            GlassSubPanel(darkMode = darkMode, radius = 24) {
                Text(
                    text = if (enabled) uiState.settings.selectedLanguage else "Auto",
                    color = cardText(darkMode),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    maxLines = 1
                )
            }
            Switch(checked = enabled, onCheckedChange = onToggleTranslation)
        }
    }
}

@Composable
private fun HomeDock(
    darkMode: Boolean,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onModels: () -> Unit
) {
    GlassPanel(darkMode = darkMode, modifier = Modifier.fillMaxWidth(), radius = 36) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockItem(icon = Icons.Rounded.Home, label = "Home", selected = true, darkMode = darkMode, onClick = onHome)
            DockItem(icon = Icons.Rounded.History, label = "History", selected = false, darkMode = darkMode, onClick = onHistory)
            DockItem(icon = Icons.Rounded.Storage, label = "Models", selected = false, darkMode = darkMode, onClick = onModels)
        }
    }
}

@Composable
private fun DockItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    darkMode: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(min = 82.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(if (selected) EdgeCyan.copy(alpha = if (darkMode) 0.22f else 0.16f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) EdgeCyan else mutedText(darkMode), modifier = Modifier.size(27.dp))
        }
        Text(label, color = if (selected) EdgeCyan else mutedText(darkMode), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun AnimatedWallpaperSheen(darkMode: Boolean) {
    val transition = rememberInfiniteTransition(label = "wallpaper-sheen")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5400), RepeatMode.Reverse),
        label = "phase"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    Color.White.copy(alpha = if (darkMode) 0.045f else 0.085f),
                    EdgeCyan.copy(alpha = if (darkMode) 0.040f else 0.065f),
                    Color.Transparent
                ),
                center = Offset(size.width * (0.78f + phase * 0.05f), size.height * (0.16f + phase * 0.025f)),
                radius = size.width * 0.42f
            ),
            center = Offset(size.width * (0.78f + phase * 0.05f), size.height * (0.16f + phase * 0.025f)),
            radius = size.width * 0.42f
        )
    }
}

@Composable
private fun WelcomePill(darkMode: Boolean) {
    GlassSubPanel(darkMode = darkMode, radius = 22) {
        Row(modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = EdgeCyan, modifier = Modifier.size(16.dp))
            Text("WELCOME", color = glassText(darkMode), style = MaterialTheme.typography.labelLarge)
            Box(Modifier.size(8.dp).clip(CircleShape).background(if (darkMode) EdgeCyan else Color(0xFF6B7280)))
        }
    }
}

@Composable
private fun StatusPill(text: String, darkMode: Boolean, active: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (darkMode) Color(0xFF123027).copy(alpha = 0.72f) else Color(0xFFE9F8F1).copy(alpha = 0.88f))
            .padding(horizontal = 13.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(if (active) Color(0xFF4BE28B) else Color(0xFF1FB77E)))
        Text(
            text,
            color = if (darkMode) Color(0xFFA9EFC7) else Color(0xFF29906A),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
            maxLines = 1
        )
    }
}

@Composable
private fun DictationMic(active: Boolean, processing: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "mic")
    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = if (active || processing) 1.10f else 1.0f,
        animationSpec = infiniteRepeatable(tween(if (active) 1050 else 2500), RepeatMode.Reverse),
        label = "micScale"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.18f,
        targetValue = if (active || processing) 0.42f else 0.22f,
        animationSpec = infiniteRepeatable(tween(if (active) 1050 else 2500), RepeatMode.Reverse),
        label = "micAlpha"
    )
    Box(modifier = modifier.size(144.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(136.dp).scale(scale).blur(10.dp).clip(CircleShape).background(EdgeCyan.copy(alpha = alpha)))
        Box(Modifier.size(110.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)).border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape))
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(EdgeCyan, Color(0xFF4C93FF), EdgeViolet)))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(42.dp))
        }
    }
}

@Composable
private fun WaveformField(level: Float, active: Boolean, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Restart),
        label = "phase"
    )
    Canvas(modifier = modifier.fillMaxWidth().height(95.dp)) {
        val bars = 70
        val gap = 3.5.dp.toPx()
        val barWidth = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(1.5f)
        repeat(bars) { index ->
            val wave = abs(sin(index / 7.5f + phase * PI.toFloat() * 2f))
            val boost = if (active) level * 0.45f else 0f
            val h = size.height * (0.16f + wave * 0.62f + boost)
            val alpha = if (active) 0.20f + wave * 0.50f else 0.08f + wave * 0.22f
            drawRoundRect(
                color = EdgeCyan.copy(alpha = alpha),
                topLeft = Offset(index * (barWidth + gap), (size.height - h) / 2f),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth, barWidth)
            )
        }
    }
}

@Composable
private fun GlassIcon(darkMode: Boolean, onClick: () -> Unit, content: @Composable BoxScope.() -> Unit) {
    GlassPanel(
        darkMode = darkMode,
        modifier = Modifier
            .size(70.dp)
            .clickable(onClick = onClick),
        radius = 22,
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
private fun GlassMiniButton(darkMode: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    GlassPanel(
        darkMode = darkMode,
        modifier = modifier.size(60.dp).clickable(onClick = onClick),
        radius = 19,
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
private fun IconTile(darkMode: Boolean, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .size(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (darkMode) Color(0xFF11263D).copy(alpha = 0.82f) else Color(0xFFE6F7FF).copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
private fun GlassPanel(
    darkMode: Boolean,
    modifier: Modifier = Modifier,
    radius: Int = 28,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(glassBrush(darkMode))
            .border(1.dp, glassBorder(darkMode), shape),
        contentAlignment = contentAlignment
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (darkMode) 0.04f else 0.52f), Color.Transparent)))
        )
        content()
    }
}

@Composable
private fun GlassSubPanel(darkMode: Boolean, modifier: Modifier = Modifier, radius: Int = 20, content: @Composable BoxScope.() -> Unit) {
    val shape = RoundedCornerShape(radius.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (darkMode) Color(0xFF111627).copy(alpha = 0.68f) else Color(0xFFF7F7FF).copy(alpha = 0.80f))
            .border(1.dp, if (darkMode) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.86f), shape),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
private fun FormatPill(text: String, darkMode: Boolean) {
    Box(Modifier.clip(RoundedCornerShape(18.dp)).background(EdgeCyan.copy(alpha = if (darkMode) 0.18f else 0.14f)).padding(horizontal = 10.dp, vertical = 5.dp)) {
        Text(text, color = if (darkMode) EdgeCyan else Color(0xFF096B86), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun TinyMetric(text: String, darkMode: Boolean) {
    Text(text, color = mutedText(darkMode), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp), maxLines = 1)
}

private fun Long.toReadableSize(): String {
    if (this <= 0L) return "0 B"
    val units = listOf("B", "KB", "MB", "GB", "TB")
    val group = (ln(toDouble()) / ln(1024.0)).toInt().coerceIn(0, units.lastIndex)
    return String.format(Locale.US, "%.2f %s", this / 1024.0.pow(group.toDouble()), units[group])
}

private fun glassBrush(darkMode: Boolean): Brush = if (darkMode) {
    Brush.verticalGradient(listOf(Color(0xD00C101F), Color(0xB50A0D18)))
} else {
    Brush.verticalGradient(listOf(Color(0xF7FFFFFF), Color(0xEAF2F3FF)))
}

private fun glassBorder(darkMode: Boolean): Color = if (darkMode) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.86f)

private fun glassText(darkMode: Boolean): Color = edgeText(darkMode)

private fun cardText(darkMode: Boolean): Color = edgePanelText(darkMode)

private fun mutedText(darkMode: Boolean): Color = edgeMutedText(darkMode)
