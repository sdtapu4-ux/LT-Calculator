package com.lt.calculator.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lt.calculator.core.model.AngleUnit
import com.lt.calculator.core.model.NotationFormat
import com.lt.calculator.core.model.ThemeMode
import com.lt.calculator.presentation.CalculatorViewModel
import com.lt.calculator.ui.theme.AnimatedLtLogo
import com.lt.calculator.ui.theme.LiquidGlassPanel
import com.lt.calculator.ui.theme.LocalLtColors
import com.lt.calculator.ui.theme.LtChipSelector
import com.lt.calculator.ui.theme.ModeScreenScaffold
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit
) {
    val colors = LocalLtColors.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()

    ModeScreenScaffold(
        title = "Settings & Setup",
        subtitle = "Customize Engine, Display & Feedback",
        onBack = onBack
    ) {
        // Theme & Visuals
        LiquidGlassPanel(cornerRadius = 18.dp, glowAccent = colors.accentCyan) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium, color = colors.accentCyan)
                LtChipSelector(
                    options = ThemeMode.entries.map { it.label },
                    selectedIndex = ThemeMode.entries.indexOf(prefs.themeMode),
                    onSelect = { viewModel.setThemeMode(ThemeMode.entries[it]) },
                    modifier = Modifier.testTag("theme_selector")
                )
                SettingToggleRow(
                    title = "Ambient Particle Glow",
                    subtitle = "Subtle floating neon light particles",
                    checked = prefs.showParticles,
                    onCheckedChange = viewModel::setShowParticles
                )
                SettingToggleRow(
                    title = "Reduced Motion",
                    subtitle = "Minimize transitions and pulse animations",
                    checked = prefs.reducedMotion,
                    onCheckedChange = viewModel::setReducedMotion
                )
            }
        }

        // Math Engine Setup
        LiquidGlassPanel(cornerRadius = 18.dp, glowAccent = colors.accentPurple) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Mathematical Engine", style = MaterialTheme.typography.titleMedium, color = colors.accentPurple)
                Text("Angle Unit", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                LtChipSelector(
                    options = AngleUnit.entries.map { it.label },
                    selectedIndex = AngleUnit.entries.indexOf(prefs.angleUnit),
                    onSelect = { viewModel.setAngleUnit(AngleUnit.entries[it]) }
                )

                Text("Number Format", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                LtChipSelector(
                    options = NotationFormat.entries.map { it.label },
                    selectedIndex = NotationFormat.entries.indexOf(prefs.notationFormat),
                    onSelect = { viewModel.setNotationFormat(NotationFormat.entries[it]) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Decimal Precision", style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                    Text(
                        "${prefs.decimalPrecision} digits",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accentCyan
                    )
                }
                Slider(
                    value = prefs.decimalPrecision.toFloat(),
                    onValueChange = { viewModel.setDecimalPrecision(it.roundToInt()) },
                    valueRange = 2f..12f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accentCyan,
                        activeTrackColor = colors.accentCyan
                    )
                )
            }
        }

        // Tactile & Sound Feedback
        LiquidGlassPanel(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tactile & Audio", style = MaterialTheme.typography.titleMedium, color = colors.accentCyan)
                SettingToggleRow(
                    title = "Haptic Key Feedback",
                    subtitle = "Crisp tactile pulse on button presses",
                    checked = prefs.hapticEnabled,
                    onCheckedChange = viewModel::setHapticEnabled
                )
                SettingToggleRow(
                    title = "Synthesized Key Clicks",
                    subtitle = "Low-latency offline acoustic tap sound",
                    checked = prefs.soundEnabled,
                    onCheckedChange = viewModel::setSoundEnabled
                )
            }
        }

        // Branding & Developer Info
        LiquidGlassPanel(cornerRadius = 18.dp, glowAccent = colors.accentPurple) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AnimatedLtLogo(size = 52.dp, reducedMotion = prefs.reducedMotion)
                Column {
                    Text(
                        "LT Calculator (fx-991X Class)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Text(
                        androidx.compose.ui.res.stringResource(com.example.R.string.developer_credit),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.accentCyan
                    )
                    Text(
                        "100% Offline Scientific Engine • Room + DataStore",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalLtColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.bgPrimary,
                checkedTrackColor = colors.accentCyan
            )
        )
    }
}
