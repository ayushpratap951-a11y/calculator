package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CalculationHistoryEntity
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPillButton
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LuminousGlassText
import com.example.ui.theme.LocalGlassColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    history: List<CalculationHistoryEntity>,
    onBack: () -> Unit,
    onSelectEntry: (CalculationHistoryEntity) -> Unit,
    onCopyResult: (String) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onClearAll: () -> Unit
) {
    val colors = LocalGlassColors.current
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            GlassTopBar(
                title = stringResource(R.string.screen_history),
                onBack = onBack,
                trailingActions = {
                    if (history.isNotEmpty()) {
                        GlassIconButton(
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_clear_history),
                            onClick = { showClearConfirmDialog = true },
                            testTagName = "history_top_clear_button",
                            accentColor = colors.dangerPrimary
                        )
                    }
                }
            )

            if (history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassPanel(
                        cornerRadius = 28.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_empty_state")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = colors.neonPrimary,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            LuminousGlassText(
                                text = stringResource(R.string.empty_history_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.empty_history_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("history_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = history, key = { it.id }) { entry ->
                        HistoryGlassCard(
                            entry = entry,
                            onSelect = { onSelectEntry(entry) },
                            onCopy = { onCopyResult(entry.result) },
                            onDelete = { onDeleteEntry(entry.id) }
                        )
                    }
                }

                // Bottom full-width Clear History glass CTA button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    GlassPillButton(
                        text = stringResource(R.string.action_clear_history),
                        leadingIcon = Icons.Rounded.DeleteSweep,
                        onClick = { showClearConfirmDialog = true },
                        testTagName = "history_clear_all_button",
                        accentColor = colors.dangerPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    )
                }
            }
        }
    }

    if (showClearConfirmDialog) {
        GlassDialog(onDismissRequest = { showClearConfirmDialog = false }) {
            LuminousGlassText(
                text = stringResource(R.string.dialog_clear_history_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.dialog_clear_history_message),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GlassPillButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = { showClearConfirmDialog = false },
                    testTagName = "dialog_cancel_clear",
                    modifier = Modifier.weight(1f)
                )
                GlassPillButton(
                    text = stringResource(R.string.action_clear),
                    onClick = {
                        showClearConfirmDialog = false
                        onClearAll()
                    },
                    testTagName = "dialog_confirm_clear",
                    isAccent = true,
                    accentColor = colors.dangerPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HistoryGlassCard(
    entry: CalculationHistoryEntity,
    onSelect: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalGlassColors.current
    val timeLabel = remember(entry.timestamp) {
        SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()).format(Date(entry.timestamp))
    }

    GlassPanel(
        cornerRadius = 20.dp,
        borderWidth = 1.25.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_item_${entry.id}")
            .clickable(onClick = onSelect)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = entry.formattedExpression,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LuminousGlassText(
                        text = "= ${entry.result}",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        color = colors.neonPrimary,
                        glowColor = colors.neonPrimary
                    )
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            GlassIconButton(
                icon = Icons.Rounded.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_result),
                onClick = onCopy,
                testTagName = "history_copy_${entry.id}",
                accentColor = colors.neonPrimary,
                size = 40.dp
            )
            Spacer(modifier = Modifier.width(6.dp))
            GlassIconButton(
                icon = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(R.string.cd_delete_entry),
                onClick = onDelete,
                testTagName = "history_delete_${entry.id}",
                accentColor = colors.dangerPrimary,
                size = 40.dp
            )
        }
    }
}
