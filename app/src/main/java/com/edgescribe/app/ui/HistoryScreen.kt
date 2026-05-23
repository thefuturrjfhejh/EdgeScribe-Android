package com.edgescribe.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.edgescribe.app.model.AppUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    uiState: AppUiState,
    onSelectHistoryEntry: (String) -> Unit
) {
    val darkMode = isSystemInDarkTheme()
    val formatter = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(top = 22.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "HISTORY",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (darkMode) EdgeCyan else androidx.compose.ui.graphics.Color(0xFF096B86)
                )
                Text(
                    text = "Saved transcripts",
                    style = MaterialTheme.typography.headlineLarge,
                    color = edgeText(darkMode)
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
            if (uiState.history.isEmpty()) {
                item {
                    EdgeGlassPanel(darkMode = darkMode, modifier = Modifier.fillMaxWidth(), radius = 28) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EdgeIconTile(darkMode = darkMode) {
                                Icon(Icons.Rounded.History, contentDescription = null, tint = EdgeCyan)
                            }
                            Text(
                                text = "Nothing saved yet. When the first transcript lands, it will appear here.",
                                color = edgeMutedText(darkMode),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
            items(uiState.history, key = { it.id }) { item ->
                EdgeGlassPanel(
                    darkMode = darkMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectHistoryEntry(item.id) },
                    radius = 26
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Notes, contentDescription = null, tint = EdgeCyan)
                                Text(item.modelName, color = edgePanelText(darkMode), style = MaterialTheme.typography.titleLarge)
                            }
                            Text(formatter.format(Date(item.createdAt)), color = edgeMutedText(darkMode))
                        }
                        Text(
                            item.text,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyLarge,
                            color = edgePanelText(darkMode)
                        )
                    }
                }
            }
        }
    }
}
