package com.edgescribe.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.edgescribe.app.model.AppTab
import com.edgescribe.app.model.AppUiState
import com.edgescribe.app.model.IslandSize

@Composable
fun EdgeScribeApp(
    uiState: AppUiState,
    onCompleteOnboarding: () -> Unit,
    onSelectTab: (AppTab) -> Unit,
    onMicClick: () -> Unit,
    onClearTranscript: () -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    onTranscriptTextChange: (String) -> Unit,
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
    onOpenAccessibilitySettings: () -> Unit,
    onSelectHistoryEntry: (String) -> Unit
) {
    val darkMode = isSystemInDarkTheme()

    if (!uiState.settings.onboardingCompleted) {
        Box(modifier = Modifier.fillMaxSize()) {
            EdgeWallpaperBackdrop(darkMode = darkMode)
            OnboardingScreen(
                uiState = uiState,
                onCompleteOnboarding = onCompleteOnboarding,
                onOpenOverlayPermission = onOpenOverlayPermission,
                onOpenAccessibilitySettings = onOpenAccessibilitySettings
            )
        }
        return
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        EdgeWallpaperBackdrop(darkMode = darkMode)

        when (uiState.tab) {
            AppTab.WHITEBOARD -> WhiteboardScreen(
                uiState = uiState,
                onMicClick = onMicClick,
                onClearTranscript = onClearTranscript,
                onOpenHistory = { onSelectTab(AppTab.HISTORY) },
                onOpenModels = { onSelectTab(AppTab.SETTINGS) },
                onToggleTranslation = onToggleTranslation,
                onTranscriptTextChange = onTranscriptTextChange
            )

            AppTab.HISTORY -> HistoryScreen(
                uiState = uiState,
                onSelectHistoryEntry = onSelectHistoryEntry
            )

            AppTab.SETTINGS -> SettingsScreen(
                uiState = uiState,
                onToggleOverlay = onToggleOverlay,
                onTogglePolish = onTogglePolish,
                onOverlayOpacityChange = onOverlayOpacityChange,
                onIslandSizeChange = onIslandSizeChange,
                onAccessibilityShortcutChange = onAccessibilityShortcutChange,
                onLanguageSelected = onLanguageSelected,
                onImportModel = onImportModel,
                onSelectModel = onSelectModel,
                onDeleteModel = onDeleteModel,
                onOpenOverlayPermission = onOpenOverlayPermission,
                onOpenAccessibilitySettings = onOpenAccessibilitySettings
            )
        }

        if (uiState.tab != AppTab.WHITEBOARD) {
            EdgeBottomBar(
                currentTab = uiState.tab,
                onSelectTab = onSelectTab,
                darkMode = darkMode,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            )
        }
    }
}
