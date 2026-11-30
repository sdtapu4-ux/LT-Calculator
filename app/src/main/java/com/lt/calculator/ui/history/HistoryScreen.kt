package com.lt.calculator.ui.history

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.lt.calculator.data.local.db.CalculationHistoryEntity
import com.lt.calculator.presentation.CalculatorViewModel
import com.lt.calculator.ui.theme.JetBrainsMonoFamily
import com.lt.calculator.ui.theme.LiquidGlassPanel
import com.lt.calculator.ui.theme.LocalLtColors
import com.lt.calculator.ui.theme.LtChipSelector
import com.lt.calculator.ui.theme.LtOutlinedInput
import com.lt.calculator.ui.theme.ModeScreenScaffold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    viewModel: CalculatorViewModel,
    onSelectExpression: (String) -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalLtColors.current
    val context = LocalContext.current
    val allEntries by viewModel.allHistory.collectAsStateWithLifecycle()
    val savedEntries by viewModel.savedHistory.collectAsStateWithLifecycle()

    var tabIndex by remember { mutableIntStateOf(0) } // 0 = All, 1 = Saved
    var search by remember { mutableStateOf("") }

    val sourceList = if (tabIndex == 0) allEntries else savedEntries
    val filtered = remember(sourceList, search) {
        if (search.isBlank()) sourceList
        else sourceList.filter {
            it.expression.contains(search, ignoreCase = true) ||
                it.result.contains(search, ignoreCase = true)
        }
    }

    val dateFormatter = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

    ModeScreenScaffold(
        title = "History & Saved",
        subtitle = "${allEntries.size} calculations • ${savedEntries.size} bookmarked",
        onBack = onBack,
        scrollable = false,
        trailingAction = {
            if (allEntries.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearHistory(includeSaved = tabIndex == 1) },
                    modifier = Modifier.testTag("clear_history_button")
                ) {
                    Icon(
                        Icons.Outlined.DeleteSweep,
                        contentDescription = stringResource(R.string.cd_clear_history),
                        tint = colors.dangerAccent
                    )
                }
            }
        }
    ) {
        LtChipSelector(
            options = listOf("All History (${allEntries.size})", "Saved (${savedEntries.size})"),
            selectedIndex = tabIndex,
            onSelect = { tabIndex = it }
        )

        LtOutlinedInput(
            value = search,
            onValueChange = { search = it },
            label = "Filter expressions or results",
            modifier = Modifier.fillMaxWidth()
        )

        if (filtered.isEmpty()) {
            LiquidGlassPanel(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Outlined.History,
                        contentDescription = null,
                        tint = colors.accentCyan.copy(alpha = 0.7f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (tabIndex == 1) "No Saved Calculations" else "No History Yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Evaluate expressions or bookmark key results to revisit them anytime offline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { entry ->
                    HistoryCard(
                        entry = entry,
                        formattedDate = dateFormatter.format(Date(entry.timestamp)),
                        onUse = { onSelectExpression(entry.expression) },
                        onToggleSave = { viewModel.toggleHistorySaved(entry) },
                        onCopy = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("LT Calc Result", entry.result))
                        },
                        onDelete = { viewModel.deleteHistoryEntry(entry.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryCard(
    entry: CalculationHistoryEntity,
    formattedDate: String,
    onUse: () -> Unit,
    onToggleSave: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalLtColors.current
    LiquidGlassPanel(
        cornerRadius = 16.dp,
        glowAccent = if (entry.isSaved) colors.accentPurple else colors.accentCyan,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onUse)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${entry.modeName} • ${entry.angleUnit} • $formattedDate",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleSave, modifier = Modifier.size(34.dp)) {
                        Icon(
                            if (entry.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Toggle Save",
                            tint = if (entry.isSaved) colors.accentPurple else colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onCopy, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_result),
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_item),
                            tint = colors.dangerAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Text(
                text = entry.expression,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 14.sp,
                color = colors.textSecondary
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "= ${entry.result}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = colors.accentCyan
                )
                if (entry.exactFraction != null) {
                    Text(
                        text = entry.exactFraction,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 13.sp,
                        color = colors.accentPurple
                    )
                }
            }
        }
    }
}
