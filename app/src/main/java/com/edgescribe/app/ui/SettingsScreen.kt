package com.edgescribe.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.edgescribe.app.model.AppUiState
import com.edgescribe.app.model.ImportedModel
import com.edgescribe.app.model.IslandSize
import com.edgescribe.app.model.SupportedLanguages
import com.edgescribe.app.runtime.OfficialRuntimeSupport
import java.io.File
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

@Composable
fun SettingsScreen(
    uiState: AppUiState,
    onToggleOverlay: (Boolean) -> Unit,
    onTogglePolish: (Boolean) -> Unit,
    onOverlayOpacityChange: (Float) -> Unit,
    onIslandSizeChange: (IslandSize) -> Unit,
    onAccessibilityShortcutChange: (Boolean) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onImportModel: () -> Unit,
    onSelectModel: (String) -> Unit,
    onDeleteModel: (String) -> Unit,
    onOpenOverlayPermission: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit
) {
    val darkMode = isSystemInDarkTheme()
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(top = 22.dp, bottom = 112.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "MODELS",
                style = MaterialTheme.typography.labelLarge,
                color = if (darkMode) EdgeCyan else Color(0xFF096B86)
            )
            Text(
                text = "Local Runtime\nand Shortcuts",
                style = MaterialTheme.typography.headlineLarge,
                color = edgeText(darkMode)
            )

            SettingSwitchCard(
                title = "Floating Island",
                body = "Keep the translucent overlay available above other apps.",
                checked = uiState.settings.overlayEnabled,
                onCheckedChange = onToggleOverlay,
                darkMode = darkMode
            ) {
                Icon(Icons.Rounded.Widgets, contentDescription = null, tint = EdgeCyan)
            }

            SettingSwitchCard(
                title = "Local Polish",
                body = "Apply light whiteboard cleanup after model output lands.",
                checked = uiState.settings.polishText,
                onCheckedChange = onTogglePolish,
                darkMode = darkMode
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = EdgeCyan)
            }

            SettingSwitchCard(
                title = "Volume-down trigger",
                body = "Launch dictation quickly using accessibility or hardware interaction.",
                checked = uiState.settings.accessibilityShortcutEnabled,
                onCheckedChange = onAccessibilityShortcutChange,
                darkMode = darkMode
            ) {
                Icon(Icons.Rounded.VolumeDown, contentDescription = null, tint = EdgeCyan)
            }

            IslandControlsCard(
                uiState = uiState,
                darkMode = darkMode,
                onOverlayOpacityChange = onOverlayOpacityChange,
                onIslandSizeChange = onIslandSizeChange
            )

            LanguageCard(
                uiState = uiState,
                darkMode = darkMode,
                onLanguageSelected = onLanguageSelected
            )

            PermissionsCard(
                uiState = uiState,
                darkMode = darkMode,
                onOpenOverlayPermission = onOpenOverlayPermission,
                onOpenAccessibilitySettings = onOpenAccessibilitySettings
            )

            ModelLibraryCard(
                uiState = uiState,
                darkMode = darkMode,
                onImportModel = onImportModel,
                onSelectModel = onSelectModel,
                onDeleteModel = onDeleteModel
            )
        }
    }
}

@Composable
private fun SettingSwitchCard(
    title: String,
    body: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    darkMode: Boolean,
    icon: @Composable BoxScope.() -> Unit
) {
    EdgeGlassPanel(darkMode = darkMode, modifier = Modifier.fillMaxWidth(), radius = 32) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EdgeIconTile(darkMode = darkMode, content = icon)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(title, color = edgePanelText(darkMode), style = MaterialTheme.typography.titleLarge)
                Text(body, color = edgeMutedText(darkMode), style = MaterialTheme.typography.bodyLarge)
            }
            EdgeSwitch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun IslandControlsCard(
    uiState: AppUiState,
    darkMode: Boolean,
    onOverlayOpacityChange: (Float) -> Unit,
    onIslandSizeChange: (IslandSize) -> Unit
) {
    EdgeGlassPanel(darkMode = darkMode, modifier = Modifier.fillMaxWidth(), radius = 30) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                EdgeIconTile(darkMode = darkMode) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = EdgeCyan)
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Island Shape", color = edgePanelText(darkMode), style = MaterialTheme.typography.titleLarge)
                    Text("Size and glass strength apply to the live floater.", color = edgeMutedText(darkMode), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                IslandSize.entries.forEach { size ->
                    FilterChip(
                        selected = uiState.settings.islandSize == size,
                        onClick = { onIslandSizeChange(size) },
                        label = { Text(size.label) }
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Transparency", color = edgePanelText(darkMode), style = MaterialTheme.typography.bodyMedium)
                    Text("${(uiState.settings.overlayOpacity * 100).toInt()}%", color = edgeMutedText(darkMode), style = MaterialTheme.typography.bodyMedium)
                }
                Slider(
                    value = uiState.settings.overlayOpacity,
                    onValueChange = onOverlayOpacityChange,
                    valueRange = 0.35f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = EdgeCyan,
                        activeTrackColor = EdgeCyan,
                        inactiveTrackColor = edgeMutedText(darkMode).copy(alpha = 0.24f)
                    )
                )
            }
        }
    }
}

@Composable
private fun LanguageCard(
    uiState: AppUiState,
    darkMode: Boolean,
    onLanguageSelected: (String) -> Unit
) {
    EdgeGlassPanel(darkMode = darkMode, modifier = Modifier.fillMaxWidth(), radius = 30) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = EdgeCyan, modifier = Modifier.size(33.dp))
                Text("Output language", color = edgePanelText(darkMode), style = MaterialTheme.typography.titleLarge)
            }
            BoxWithConstraints {
                val chunkSize = if (maxWidth < 360.dp) 2 else 3
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SupportedLanguages.take(6).chunked(chunkSize).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            row.forEach { language ->
                                FilterChip(
                                    selected = uiState.settings.selectedLanguage == language,
                                    onClick = { onLanguageSelected(language) },
                                    label = { Text(language, maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(chunkSize - row.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionsCard(
    uiState: AppUiState,
    darkMode: Boolean,
    onOpenOverlayPermission: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit
) {
    EdgeGlassPanel(darkMode = darkMode, modifier = Modifier.fillMaxWidth(), radius = 30) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Accessibility, contentDescription = null, tint = EdgeCyan, modifier = Modifier.size(33.dp))
                Text("Permissions", color = edgePanelText(darkMode), style = MaterialTheme.typography.titleLarge)
            }
            PermissionAction(
                title = "Open overlay settings",
                ready = uiState.permissionSnapshot.overlayGranted,
                darkMode = darkMode,
                onClick = onOpenOverlayPermission
            )
            PermissionAction(
                title = "Open accessibility settings",
                ready = uiState.permissionSnapshot.accessibilityGranted,
                darkMode = darkMode,
                onClick = onOpenAccessibilitySettings
            )
        }
    }
}

@Composable
private fun PermissionAction(
    title: String,
    ready: Boolean,
    darkMode: Boolean,
    onClick: () -> Unit
) {
    EdgeGlassSubPanel(darkMode = darkMode, radius = 22, onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.OpenInNew,
                contentDescription = null,
                tint = if (ready) EdgeEmerald else EdgeCyan,
                modifier = Modifier.size(24.dp)
            )
            Text(title, modifier = Modifier.weight(1f), color = edgePanelText(darkMode), style = MaterialTheme.typography.bodyLarge)
            Text(">", color = edgeMutedText(darkMode), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun ModelLibraryCard(
    uiState: AppUiState,
    darkMode: Boolean,
    onImportModel: () -> Unit,
    onSelectModel: (String) -> Unit,
    onDeleteModel: (String) -> Unit
) {
    EdgeGlassPanel(darkMode = darkMode, modifier = Modifier.fillMaxWidth(), radius = 30) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = EdgeCyan, modifier = Modifier.size(34.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Model Library", color = edgePanelText(darkMode), style = MaterialTheme.typography.titleLarge)
                        Text("Official path first: .task and .litertlm bundles.", color = edgeMutedText(darkMode), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                EdgeGlassSubPanel(darkMode = darkMode, radius = 20, onClick = onImportModel) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = EdgeCyan, modifier = Modifier.size(18.dp))
                        Text("Import", color = edgePanelText(darkMode), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (uiState.models.isEmpty()) {
                Text("No model packages imported yet.", color = edgeMutedText(darkMode), style = MaterialTheme.typography.bodyLarge)
            } else {
                uiState.models.forEach { model ->
                    ModelRow(
                        model = model,
                        selected = uiState.selectedModel?.id == model.id,
                        darkMode = darkMode,
                        onClick = { onSelectModel(model.id) },
                        onDelete = { onDeleteModel(model.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModelRow(
    model: ImportedModel,
    selected: Boolean,
    darkMode: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val file = File(model.absolutePath)
    val present = file.exists()
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = androidx.compose.material3.CardDefaults.outlinedCardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                selected -> EdgeCyan.copy(alpha = 0.86f)
                darkMode -> Color.White.copy(alpha = 0.12f)
                else -> Color(0xFFB8CADF).copy(alpha = 0.72f)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EdgeIconTile(darkMode = darkMode, selected = selected) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = if (selected) Color.White else EdgeCyan)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        model.displayName,
                        color = edgePanelText(darkMode),
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        if (model.isOfficialPath) "Official" else "Secondary",
                        color = if (model.isOfficialPath) EdgeEmerald else edgeMutedText(darkMode),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Text(
                    buildString {
                        append(model.format.extension)
                        append(" - ")
                        append(model.runtimeFamily.label)
                        append(" - ")
                        append(if (present) file.length().toReadableSize() else "file missing")
                    },
                    color = edgeMutedText(darkMode),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    if (present) {
                        OfficialRuntimeSupport.primaryModelLine(model)
                    } else {
                        "Model file missing. Re-import the package."
                    },
                    color = if (OfficialRuntimeSupport.canRunInAppDictation(model) && present) EdgeEmerald else edgeMutedText(darkMode),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete model",
                    tint = if (darkMode) Color(0xFFFFB4AB) else Color(0xFFB42318)
                )
            }
        }
    }
}

@Composable
private fun EdgeSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = EdgeCyan,
            checkedBorderColor = EdgeCyan.copy(alpha = 0.55f),
            uncheckedThumbColor = Color(0xFFCAD5E7),
            uncheckedTrackColor = Color(0xFF1B2638).copy(alpha = 0.55f),
            uncheckedBorderColor = Color.White.copy(alpha = 0.20f)
        )
    )
}

private fun Long.toReadableSize(): String {
    if (this <= 0L) return "0 B"
    val units = listOf("B", "KB", "MB", "GB", "TB")
    val group = (ln(toDouble()) / ln(1024.0)).toInt().coerceIn(0, units.lastIndex)
    return String.format(Locale.US, "%.2f %s", this / 1024.0.pow(group.toDouble()), units[group])
}
