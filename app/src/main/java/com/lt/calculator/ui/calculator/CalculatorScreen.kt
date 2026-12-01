package com.lt.calculator.ui.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.lt.calculator.presentation.CalculatorUiState
import com.lt.calculator.presentation.CalculatorViewModel
import com.lt.calculator.ui.theme.AnimatedLtLogo
import com.lt.calculator.ui.theme.GlassKeySurface
import com.lt.calculator.ui.theme.JetBrainsMonoFamily
import com.lt.calculator.ui.theme.LiquidGlassPanel
import com.lt.calculator.ui.theme.LocalLtColors
import kotlin.math.abs

private data class SciKeySpec(
    val primary: String,
    val shiftLabel: String = "",
    val alphaLabel: String = "",
    val testTag: String,
    val accentTint: KeyTint = KeyTint.DEFAULT,
    val onPrimary: () -> Unit,
    val onShift: (() -> Unit)? = null,
    val onAlpha: (() -> Unit)? = null
)

private enum class KeyTint {
    DEFAULT, SHIFT, ALPHA, MODE, DANGER, OPERATOR, EQUALS, NUMERIC
}

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onOpenModes: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.92f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TopBrandBar(
                        angleLabel = prefs.angleUnit.label,
                        hasMemory = abs(prefs.memoryValue) > 1e-12,
                        uiState = uiState,
                        reducedMotion = prefs.reducedMotion,
                        onCycleAngle = viewModel::cycleAngleUnit,
                        onOpenModes = onOpenModes,
                        onOpenTools = onOpenTools,
                        onOpenHistory = onOpenHistory,
                        onOpenSettings = onOpenSettings
                    )
                    DisplayGlassPanel(
                        uiState = uiState,
                        reducedMotion = prefs.reducedMotion,
                        onToggleFraction = viewModel::toggleFractionDisplay,
                        onSave = viewModel::saveCurrentCalculation,
                        modifier = Modifier.weight(1f)
                    )
                }
                LandscapeKeypad(
                    viewModel = viewModel,
                    uiState = uiState,
                    reducedMotion = prefs.reducedMotion,
                    hapticEnabled = prefs.hapticEnabled,
                    onOpenModes = onOpenModes,
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TopBrandBar(
                    angleLabel = prefs.angleUnit.label,
                    hasMemory = abs(prefs.memoryValue) > 1e-12,
                    uiState = uiState,
                    reducedMotion = prefs.reducedMotion,
                    onCycleAngle = viewModel::cycleAngleUnit,
                    onOpenModes = onOpenModes,
                    onOpenTools = onOpenTools,
                    onOpenHistory = onOpenHistory,
                    onOpenSettings = onOpenSettings
                )
                DisplayGlassPanel(
                    uiState = uiState,
                    reducedMotion = prefs.reducedMotion,
                    onToggleFraction = viewModel::toggleFractionDisplay,
                    onSave = viewModel::saveCurrentCalculation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.33f)
                )
                PortraitKeypad(
                    viewModel = viewModel,
                    uiState = uiState,
                    reducedMotion = prefs.reducedMotion,
                    hapticEnabled = prefs.hapticEnabled,
                    onOpenModes = onOpenModes,
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.67f)
                )
            }
        }
    }
}

@Composable
private fun TopBrandBar(
    angleLabel: String,
    hasMemory: Boolean,
    uiState: CalculatorUiState,
    reducedMotion: Boolean,
    onCycleAngle: () -> Unit,
    onOpenModes: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalLtColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedLtLogo(size = 30.dp, reducedMotion = reducedMotion)
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "LT",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.accentCyan
                    )
                    Text(
                        text = "fx-991X",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusChip(
                        text = angleLabel,
                        color = colors.accentCyan,
                        onClick = onCycleAngle,
                        testTag = "angle_chip"
                    )
                    if (uiState.isShiftActive) {
                        StatusChip(text = "S", color = colors.shiftAccent)
                    }
                    if (uiState.isAlphaActive) {
                        StatusChip(text = "A", color = colors.alphaAccent)
                    }
                    if (hasMemory) {
                        StatusChip(text = "M", color = colors.accentPurple)
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onOpenTools, modifier = Modifier.testTag("tools_button")) {
                Icon(Icons.Outlined.Science, contentDescription = stringResource(R.string.cd_tools), tint = colors.accentCyan)
            }
            IconButton(onClick = onOpenModes, modifier = Modifier.testTag("modes_button")) {
                Icon(Icons.Outlined.Apps, contentDescription = stringResource(R.string.cd_modes), tint = colors.accentPurple)
            }
            IconButton(onClick = onOpenHistory, modifier = Modifier.testTag("history_button")) {
                Icon(Icons.Outlined.History, contentDescription = stringResource(R.string.cd_history), tint = colors.textPrimary)
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("settings_button")) {
                Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.cd_settings), tint = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun StatusChip(
    text: String,
    color: Color,
    onClick: (() -> Unit)? = null,
    testTag: String? = null
) {
    val mod = Modifier
        .clip(RoundedCornerShape(6.dp))
        .background(color.copy(alpha = 0.16f))
        .border(0.8.dp, color.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .let { if (testTag != null) it.testTag(testTag) else it }
        .padding(horizontal = 6.dp, vertical = 1.dp)

    Box(modifier = mod) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun DisplayGlassPanel(
    uiState: CalculatorUiState,
    reducedMotion: Boolean,
    onToggleFraction: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLtColors.current
    val context = LocalContext.current
    val exprScroll = rememberScrollState()

    LaunchedEffect(uiState.expression) {
        exprScroll.animateScrollTo(exprScroll.maxValue)
    }

    LiquidGlassPanel(
        modifier = modifier,
        cornerRadius = 22.dp,
        glowAccent = if (uiState.errorMessage != null) colors.dangerAccent else colors.accentCyan
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar inside display: Natural Math label + Copy / Save / Share / S<=>D
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiState.statusBanner ?: "NATURAL TEXTBOOK",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (uiState.statusBanner != null) colors.accentCyan else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (uiState.exactFraction != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.accentPurple.copy(alpha = 0.22f))
                                .border(1.dp, colors.accentPurple.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                .clickable(onClick = onToggleFraction)
                                .testTag("sd_toggle_button")
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "S⇔D",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.highlight
                            )
                        }
                    }
                    IconButton(
                        onClick = onSave,
                        modifier = Modifier.size(34.dp).testTag("save_calc_button")
                    ) {
                        Icon(
                            Icons.Outlined.BookmarkAdd,
                            contentDescription = stringResource(R.string.cd_save_calculation),
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val textToCopy = if (uiState.showFraction && uiState.exactFraction != null) {
                                uiState.exactFraction
                            } else uiState.mainResult
                            cm.setPrimaryClip(ClipData.newPlainText("LT Result", textToCopy))
                        },
                        modifier = Modifier.size(34.dp).testTag("copy_result_button")
                    ) {
                        Icon(
                            Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_result),
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val shareText = "${uiState.expression.ifBlank { "0" }} = ${uiState.mainResult}\n— LT Calculator"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Calculation"))
                        },
                        modifier = Modifier.size(34.dp).testTag("share_result_button")
                    ) {
                        Icon(
                            Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.cd_share_result),
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Natural Mathematical Notation Expression Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .horizontalScroll(exprScroll),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NaturalMathRenderer(
                        node = uiState.naturalNode,
                        fontSize = 23.sp,
                        textColor = colors.textPrimary
                    )
                    if (!uiState.justEvaluated) {
                        Spacer(Modifier.width(3.dp))
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(24.dp)
                                .background(colors.accentCyan, CircleShape)
                        )
                    }
                }
            }

            // Error / Live Preview / Main Result Display
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                AnimatedVisibility(visible = uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.dangerAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("error_message_text")
                    )
                }
                if (uiState.errorMessage == null && uiState.previewResult.isNotEmpty() && !uiState.justEvaluated) {
                    Text(
                        text = "= ${uiState.previewResult}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 15.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val displayedResult = if (uiState.showFraction && uiState.exactFraction != null) {
                    uiState.exactFraction
                } else {
                    uiState.mainResult
                }
                AnimatedContent(
                    targetState = displayedResult,
                    transitionSpec = {
                        if (reducedMotion) fadeIn() togetherWith fadeOut()
                        else (fadeIn() + slideInVertically { it / 3 }) togetherWith fadeOut()
                    },
                    label = "resultReveal"
                ) { value ->
                    Text(
                        text = value,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (value.length > 14) 24.sp else 32.sp,
                        color = if (uiState.justEvaluated) colors.accentCyan else colors.textPrimary,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculator_result")
                    )
                }
            }
        }
    }
}

@Composable
private fun PortraitKeypad(
    viewModel: CalculatorViewModel,
    uiState: CalculatorUiState,
    reducedMotion: Boolean,
    hapticEnabled: Boolean,
    onOpenModes: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sciRows = buildScientificRows(viewModel, uiState, onOpenModes, onOpenSettings)
    val numRows = buildNumericRows(viewModel, uiState)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Scientific keypad block (4 rows × 6 keys)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.45f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            sciRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    row.forEach { spec ->
                        CalculatorKeyButton(
                            spec = spec,
                            isShift = uiState.isShiftActive,
                            isAlpha = uiState.isAlphaActive,
                            isVarSelect = uiState.isStoPending || uiState.isRclPending,
                            reducedMotion = reducedMotion,
                            hapticEnabled = hapticEnabled,
                            onPlaySound = viewModel::playKeyFeedbackSound,
                            onSelectVariable = viewModel::handleVariableKey,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }

        // Numeric & operator block (4 rows × 5 keys)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.55f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            numRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { spec ->
                        CalculatorKeyButton(
                            spec = spec,
                            isShift = uiState.isShiftActive,
                            isAlpha = uiState.isAlphaActive,
                            isVarSelect = uiState.isStoPending || uiState.isRclPending,
                            reducedMotion = reducedMotion,
                            hapticEnabled = hapticEnabled,
                            onPlaySound = viewModel::playKeyFeedbackSound,
                            onSelectVariable = viewModel::handleVariableKey,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LandscapeKeypad(
    viewModel: CalculatorViewModel,
    uiState: CalculatorUiState,
    reducedMotion: Boolean,
    hapticEnabled: Boolean,
    onOpenModes: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sciRows = buildScientificRows(viewModel, uiState, onOpenModes, onOpenSettings)
    val numRows = buildNumericRows(viewModel, uiState)
    val extraLandscapeRow = listOf(
        SciKeySpec("sinh", "sinh⁻¹", "", "key_sinh", onPrimary = { viewModel.appendToken("sinh(") }, onShift = { viewModel.appendToken("asinh(") }),
        SciKeySpec("cosh", "cosh⁻¹", "", "key_cosh", onPrimary = { viewModel.appendToken("cosh(") }, onShift = { viewModel.appendToken("acosh(") }),
        SciKeySpec("tanh", "tanh⁻¹", "", "key_tanh", onPrimary = { viewModel.appendToken("tanh(") }, onShift = { viewModel.appendToken("atanh(") }),
        SciKeySpec("nCr", "nPr", "", "key_ncr", onPrimary = { viewModel.appendToken("nCr(") }, onShift = { viewModel.appendToken("nPr(") }),
        SciKeySpec("|x|", "gcd", "lcm", "key_abs", onPrimary = { viewModel.appendToken("abs(") }, onShift = { viewModel.appendToken("gcd(") }, onAlpha = { viewModel.appendToken("lcm(") }),
        SciKeySpec(",", "eˣ", "φ", "key_comma", onPrimary = { viewModel.appendToken(",") }, onShift = { viewModel.appendToken("exp(") }, onAlpha = { viewModel.appendToken("phi") })
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Left: Expanded scientific matrix (5 rows × 6 keys)
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            (sciRows + listOf(extraLandscapeRow)).forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    row.forEach { spec ->
                        CalculatorKeyButton(
                            spec = spec,
                            isShift = uiState.isShiftActive,
                            isAlpha = uiState.isAlphaActive,
                            isVarSelect = uiState.isStoPending || uiState.isRclPending,
                            reducedMotion = reducedMotion,
                            hapticEnabled = hapticEnabled,
                            onPlaySound = viewModel::playKeyFeedbackSound,
                            onSelectVariable = viewModel::handleVariableKey,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
        // Right: Numeric & operator block
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            numRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    row.forEach { spec ->
                        CalculatorKeyButton(
                            spec = spec,
                            isShift = uiState.isShiftActive,
                            isAlpha = uiState.isAlphaActive,
                            isVarSelect = uiState.isStoPending || uiState.isRclPending,
                            reducedMotion = reducedMotion,
                            hapticEnabled = hapticEnabled,
                            onPlaySound = viewModel::playKeyFeedbackSound,
                            onSelectVariable = viewModel::handleVariableKey,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

private fun buildScientificRows(
    viewModel: CalculatorViewModel,
    uiState: CalculatorUiState,
    onOpenModes: () -> Unit,
    onOpenSettings: () -> Unit
): List<List<SciKeySpec>> = listOf(
    listOf(
        SciKeySpec("SHIFT", "", "", "key_shift", KeyTint.SHIFT, onPrimary = viewModel::toggleShift),
        SciKeySpec("ALPHA", "", "", "key_alpha", KeyTint.ALPHA, onPrimary = viewModel::toggleAlpha),
        SciKeySpec("MODE", "SETUP", "", "key_mode", KeyTint.MODE, onPrimary = onOpenModes, onShift = onOpenSettings),
        SciKeySpec("SETUP", "CLR", "", "key_setup", KeyTint.MODE, onPrimary = onOpenSettings, onShift = viewModel::allClear),
        SciKeySpec("STO", "RCL", "", "key_sto", onPrimary = viewModel::triggerSto, onShift = viewModel::triggerRcl),
        SciKeySpec("M+", "M-", "MC", "key_mplus", onPrimary = { viewModel.memoryAdd(false) }, onShift = { viewModel.memoryAdd(true) }, onAlpha = viewModel::memoryClear)
    ),
    listOf(
        SciKeySpec("a/b", "mod", "", "key_frac", onPrimary = { viewModel.appendToken("/") }, onShift = { viewModel.appendToken("mod") }),
        SciKeySpec("√", "∛", "ⁿ√", "key_sqrt", onPrimary = { viewModel.appendToken("√(") }, onShift = { viewModel.appendToken("∛(") }, onAlpha = { viewModel.appendToken("nroot(") }),
        SciKeySpec("x²", "x³", "x⁻¹", "key_sq", onPrimary = { viewModel.appendToken("^2") }, onShift = { viewModel.appendToken("^3") }, onAlpha = { viewModel.appendToken("^(-1)") }),
        SciKeySpec("xʸ", "ⁿ√", "", "key_pow", onPrimary = { viewModel.appendToken("^") }, onShift = { viewModel.appendToken("nroot(") }),
        SciKeySpec("log", "10ˣ", "logₐ", "key_log", onPrimary = { viewModel.appendToken("log(") }, onShift = { viewModel.appendToken("10^") }, onAlpha = { viewModel.appendToken("logBase(") }),
        SciKeySpec("ln", "eˣ", "e", "key_ln", onPrimary = { viewModel.appendToken("ln(") }, onShift = { viewModel.appendToken("exp(") }, onAlpha = { viewModel.appendToken("e") })
    ),
    listOf(
        SciKeySpec("(−)", "Abs", "A", "key_neg", onPrimary = { viewModel.appendToken("-") }, onShift = { viewModel.appendToken("abs(") }, onAlpha = { viewModel.appendToken("A") }),
        SciKeySpec("x!", "nCr", "B", "key_fact", onPrimary = { viewModel.appendToken("!") }, onShift = { viewModel.appendToken("nCr(") }, onAlpha = { viewModel.appendToken("B") }),
        SciKeySpec("hyp", "nPr", "C", "key_hyp", onPrimary = { viewModel.appendToken("sinh(") }, onShift = { viewModel.appendToken("nPr(") }, onAlpha = { viewModel.appendToken("C") }),
        SciKeySpec("sin", "sin⁻¹", "D", "key_sin", onPrimary = { viewModel.appendToken("sin(") }, onShift = { viewModel.appendToken("asin(") }, onAlpha = { viewModel.appendToken("D") }),
        SciKeySpec("cos", "cos⁻¹", "E", "key_cos", onPrimary = { viewModel.appendToken("cos(") }, onShift = { viewModel.appendToken("acos(") }, onAlpha = { viewModel.appendToken("E") }),
        SciKeySpec("tan", "tan⁻¹", "F", "key_tan", onPrimary = { viewModel.appendToken("tan(") }, onShift = { viewModel.appendToken("atan(") }, onAlpha = { viewModel.appendToken("F") })
    ),
    listOf(
        SciKeySpec("(", "floor", "X", "key_lparen", onPrimary = { viewModel.appendToken("(") }, onShift = { viewModel.appendToken("floor(") }, onAlpha = { viewModel.appendToken("X") }),
        SciKeySpec(")", "ceil", "Y", "key_rparen", onPrimary = { viewModel.appendToken(")") }, onShift = { viewModel.appendToken("ceil(") }, onAlpha = { viewModel.appendToken("Y") }),
        SciKeySpec("π", "e", "M", "key_pi", onPrimary = { viewModel.appendToken("π") }, onShift = { viewModel.appendToken("e") }, onAlpha = { viewModel.appendToken("M") }),
        SciKeySpec("%", "mod", ",", "key_pct", onPrimary = { viewModel.appendToken("%") }, onShift = { viewModel.appendToken("mod") }, onAlpha = { viewModel.appendToken(",") }),
        SciKeySpec("RCL", "STO", "", "key_rcl", onPrimary = viewModel::triggerRcl, onShift = viewModel::triggerSto),
        SciKeySpec("S⇔D", "gcd", "lcm", "key_sd", onPrimary = viewModel::toggleFractionDisplay, onShift = { viewModel.appendToken("gcd(") }, onAlpha = { viewModel.appendToken("lcm(") })
    )
)

private fun buildNumericRows(
    viewModel: CalculatorViewModel,
    uiState: CalculatorUiState
): List<List<SciKeySpec>> = listOf(
    listOf(
        SciKeySpec("7", "", "", "key_7", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("7") }),
        SciKeySpec("8", "", "", "key_8", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("8") }),
        SciKeySpec("9", "", "", "key_9", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("9") }),
        SciKeySpec("DEL", "INS", "", "key_del", KeyTint.DANGER, onPrimary = viewModel::backspace),
        SciKeySpec("AC", "OFF", "", "key_ac", KeyTint.DANGER, onPrimary = viewModel::allClear)
    ),
    listOf(
        SciKeySpec("4", "", "", "key_4", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("4") }),
        SciKeySpec("5", "", "", "key_5", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("5") }),
        SciKeySpec("6", "", "", "key_6", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("6") }),
        SciKeySpec("×", "", "", "key_mul", KeyTint.OPERATOR, onPrimary = { viewModel.appendToken("×") }),
        SciKeySpec("÷", "", "", "key_div", KeyTint.OPERATOR, onPrimary = { viewModel.appendToken("÷") })
    ),
    listOf(
        SciKeySpec("1", "", "", "key_1", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("1") }),
        SciKeySpec("2", "", "", "key_2", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("2") }),
        SciKeySpec("3", "", "", "key_3", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("3") }),
        SciKeySpec("+", "", "", "key_add", KeyTint.OPERATOR, onPrimary = { viewModel.appendToken("+") }),
        SciKeySpec("−", "", "", "key_sub", KeyTint.OPERATOR, onPrimary = { viewModel.appendToken("-") })
    ),
    listOf(
        SciKeySpec("0", "Rnd", "", "key_0", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("0") }, onShift = { viewModel.appendToken("round(") }),
        SciKeySpec(".", "Ran#", "", "key_dot", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken(".") }, onShift = { viewModel.appendToken(String.format(java.util.Locale.US, "%.3f", kotlin.random.Random.nextDouble())) }),
        SciKeySpec("×10ˣ", "π", "e", "key_exp10", KeyTint.NUMERIC, onPrimary = { viewModel.appendToken("E") }, onShift = { viewModel.appendToken("π") }, onAlpha = { viewModel.appendToken("e") }),
        SciKeySpec("Ans", "%", "", "key_ans", KeyTint.OPERATOR, onPrimary = { viewModel.appendToken("Ans") }, onShift = { viewModel.appendToken("%") }),
        SciKeySpec("=", "", "", "key_equals", KeyTint.EQUALS, onPrimary = viewModel::evaluate)
    )
)

@Composable
private fun CalculatorKeyButton(
    spec: SciKeySpec,
    isShift: Boolean,
    isAlpha: Boolean,
    isVarSelect: Boolean,
    reducedMotion: Boolean,
    hapticEnabled: Boolean,
    onPlaySound: () -> Unit,
    onSelectVariable: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLtColors.current
    val isVarKey = isVarSelect && spec.alphaLabel in setOf("A", "B", "C", "D", "E", "F", "X", "Y", "M")

    val container = when {
        isVarKey -> colors.accentPurple.copy(alpha = 0.28f)
        spec.accentTint == KeyTint.SHIFT -> if (isShift) colors.shiftAccent.copy(alpha = 0.34f) else colors.shiftAccent.copy(alpha = 0.16f)
        spec.accentTint == KeyTint.ALPHA -> if (isAlpha) colors.alphaAccent.copy(alpha = 0.34f) else colors.alphaAccent.copy(alpha = 0.16f)
        spec.accentTint == KeyTint.MODE -> colors.accentPurple.copy(alpha = 0.18f)
        spec.accentTint == KeyTint.DANGER -> colors.dangerAccent.copy(alpha = 0.22f)
        spec.accentTint == KeyTint.OPERATOR -> colors.accentCyan.copy(alpha = 0.16f)
        spec.accentTint == KeyTint.EQUALS -> colors.accentCyan
        spec.accentTint == KeyTint.NUMERIC -> colors.glassKeyElevated
        else -> colors.glassKey
    }

    val border = when {
        isVarKey -> colors.alphaAccent.copy(alpha = 0.85f)
        spec.accentTint == KeyTint.SHIFT -> colors.shiftAccent.copy(alpha = if (isShift) 0.9f else 0.45f)
        spec.accentTint == KeyTint.ALPHA -> colors.alphaAccent.copy(alpha = if (isAlpha) 0.9f else 0.45f)
        spec.accentTint == KeyTint.MODE -> colors.accentPurple.copy(alpha = 0.45f)
        spec.accentTint == KeyTint.DANGER -> colors.dangerAccent.copy(alpha = 0.55f)
        spec.accentTint == KeyTint.OPERATOR -> colors.accentCyan.copy(alpha = 0.45f)
        spec.accentTint == KeyTint.EQUALS -> colors.highlight
        else -> colors.glassBorder
    }

    val labelColor = when (spec.accentTint) {
        KeyTint.SHIFT -> colors.shiftAccent
        KeyTint.ALPHA -> colors.alphaAccent
        KeyTint.DANGER -> colors.dangerAccent
        KeyTint.EQUALS -> if (colors.isDark) Color(0xFF05101E) else Color.White
        KeyTint.OPERATOR -> colors.accentCyan
        else -> colors.textPrimary
    }

    GlassKeySurface(
        onClick = {
            when {
                isVarKey -> onSelectVariable(spec.alphaLabel)
                isShift && spec.onShift != null -> spec.onShift.invoke()
                isAlpha && spec.onAlpha != null -> spec.onAlpha.invoke()
                else -> spec.onPrimary()
            }
        },
        modifier = modifier.testTag(spec.testTag),
        containerColor = container,
        borderColor = border,
        reducedMotion = reducedMotion,
        hapticEnabled = hapticEnabled,
        onPlaySound = onPlaySound
    ) {
        if (spec.primary == "DEL") {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                    contentDescription = "Delete",
                    tint = labelColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 3.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (spec.shiftLabel.isNotEmpty() || spec.alphaLabel.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = spec.shiftLabel,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.shiftAccent.copy(alpha = if (isShift) 1f else 0.85f),
                            maxLines = 1
                        )
                        Text(
                            text = spec.alphaLabel,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.alphaAccent.copy(alpha = if (isAlpha) 1f else 0.85f),
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = spec.primary,
                    fontFamily = if (spec.accentTint == KeyTint.NUMERIC || spec.accentTint == KeyTint.OPERATOR || spec.accentTint == KeyTint.EQUALS) {
                        JetBrainsMonoFamily
                    } else MaterialTheme.typography.labelSmall.fontFamily,
                    fontWeight = if (spec.accentTint == KeyTint.NUMERIC || spec.accentTint == KeyTint.EQUALS) {
                        FontWeight.Bold
                    } else FontWeight.SemiBold,
                    fontSize = when {
                        spec.accentTint == KeyTint.EQUALS -> 22.sp
                        spec.accentTint == KeyTint.NUMERIC && spec.primary.length == 1 -> 19.sp
                        spec.primary.length >= 4 -> 10.5.sp
                        else -> 13.sp
                    },
                    color = labelColor,
                    maxLines = 1
                )
            }
        }
    }
}
