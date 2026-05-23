package com.edgescribe.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.edgescribe.app.model.AppUiState

@Composable
fun OnboardingScreen(
    uiState: AppUiState,
    onCompleteOnboarding: () -> Unit,
    onOpenOverlayPermission: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit
) {
    val darkMode = isSystemInDarkTheme()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "EDGESCRIBE",
            style = MaterialTheme.typography.labelLarge,
            color = if (darkMode) EdgeCyan else Color(0xFF096B86)
        )
        Text(
            text = "Build the island first.",
            style = MaterialTheme.typography.headlineLarge,
            color = edgeText(darkMode)
        )
        Text(
            text = "Import a .task or .litertlm model, enable the floating island, and grant accessibility only if you want paste-into-any-app behavior.",
            style = MaterialTheme.typography.bodyLarge,
            color = edgeMutedText(darkMode)
        )

        PermissionCard(
            title = "Microphone",
            body = if (uiState.permissionSnapshot.microphoneGranted) "Ready for local capture." else "Needed for whiteboard recording.",
            ready = uiState.permissionSnapshot.microphoneGranted,
            actionLabel = "Requested when you tap the mic",
            darkMode = darkMode
        ) {
            Icon(Icons.Rounded.Mic, contentDescription = null, tint = EdgeCyan)
        }

        PermissionCard(
            title = "Floating Island",
            body = if (uiState.permissionSnapshot.overlayGranted) "Overlay permission is enabled." else "Needed for the translucent corner bubble.",
            ready = uiState.permissionSnapshot.overlayGranted,
            actionLabel = "Open Overlay Settings",
            onAction = onOpenOverlayPermission,
            darkMode = darkMode
        ) {
            Icon(Icons.Rounded.Widgets, contentDescription = null, tint = EdgeCyan)
        }

        PermissionCard(
            title = "Accessibility",
            body = if (uiState.permissionSnapshot.accessibilityGranted) "Paste-into-any-app is available." else "Optional, but needed for system-wide text injection and volume key trigger.",
            ready = uiState.permissionSnapshot.accessibilityGranted,
            actionLabel = "Open Accessibility Settings",
            onAction = onOpenAccessibilitySettings,
            darkMode = darkMode
        ) {
            Icon(Icons.Rounded.Security, contentDescription = null, tint = EdgeCyan)
        }

        Button(
            onClick = onCompleteOnboarding,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = EdgeCyan, contentColor = EdgeInk)
        ) {
            Text("Continue to Whiteboard")
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    body: String,
    ready: Boolean,
    actionLabel: String,
    darkMode: Boolean,
    onAction: (() -> Unit)? = null,
    icon: @Composable () -> Unit
) {
    EdgeGlassPanel(darkMode = darkMode, modifier = Modifier.fillMaxWidth(), radius = 26) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EdgeIconTile(darkMode = darkMode) { icon() }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(title, color = edgePanelText(darkMode), style = MaterialTheme.typography.titleLarge)
                    Text(body, color = edgeMutedText(darkMode), style = MaterialTheme.typography.bodyLarge)
                }
                Icon(
                    imageVector = if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = if (ready) EdgeEmerald else edgeMutedText(darkMode)
                )
            }
            if (onAction != null) {
                TextButton(onClick = onAction) {
                    Text(actionLabel, color = EdgeCyan)
                }
            } else {
                Text(text = actionLabel, color = edgeMutedText(darkMode))
            }
        }
    }
}
