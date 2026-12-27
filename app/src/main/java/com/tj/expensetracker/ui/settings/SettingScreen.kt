package com.tj.expensetracker.ui.settings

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tj.expensetracker.ui.components.AnimatedPopItem
import com.tj.expensetracker.ui.components.FinanceSurface
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.GlassBackground

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    visualStyle: AppVisualStyle,
    onVisualStyleChange: (AppVisualStyle) -> Unit,
    onDataManagementClick: () -> Unit,
    onNavigateToBudgets: (() -> Unit)? = null,
    onNavigateToSavingsGoals: (() -> Unit)? = null,
    onNavigateToRecurring: (() -> Unit)? = null,
    onNavigateToImportStatement: (() -> Unit)? = null,
    onNavigateToCalendar: (() -> Unit)? = null
) {
    var showThemeDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showVisualStyleDialog by remember { mutableStateOf(false) }

    val isGlass = visualStyle == AppVisualStyle.GLASS

    val listState = rememberLazyListState()
    val visibleKeys by remember {
        derivedStateOf {
            listState.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? String }.toSet()
        }
    }

    Scaffold(
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings & Features",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val content: @Composable () -> Unit = {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Planning & Features Section
                    item(key = "hdr_tools") {
                        Text(
                            text = "Financial Tools & Planning",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (onNavigateToBudgets != null) {
                        item(key = "set_budgets") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("set_budgets"), delayMillis = 0) {
                                SettingsRow(
                                    visualStyle = visualStyle,
                                    icon = Icons.Default.PieChart,
                                    title = "Budget Management",
                                    subtitle = "Set monthly spending & category limits",
                                    onClick = onNavigateToBudgets
                                )
                            }
                        }
                    }

                    if (onNavigateToSavingsGoals != null) {
                        item(key = "set_goals") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("set_goals"), delayMillis = 50) {
                                SettingsRow(
                                    visualStyle = visualStyle,
                                    icon = Icons.Default.Savings,
                                    title = "Savings Goals",
                                    subtitle = "Track targets for laptop, emergency, or major purchases",
                                    onClick = onNavigateToSavingsGoals
                                )
                            }
                        }
                    }

                    if (onNavigateToRecurring != null) {
                        item(key = "set_recurring") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("set_recurring"), delayMillis = 100) {
                                SettingsRow(
                                    visualStyle = visualStyle,
                                    icon = Icons.Default.EventRepeat,
                                    title = "Recurring Reminders",
                                    subtitle = "Rent, subscriptions, and regular income reminders",
                                    onClick = onNavigateToRecurring
                                )
                            }
                        }
                    }

                    if (onNavigateToImportStatement != null) {
                        item(key = "set_import") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("set_import"), delayMillis = 150) {
                                SettingsRow(
                                    visualStyle = visualStyle,
                                    icon = Icons.Default.FileOpen,
                                    title = "Import Statement (PhonePe / Bank)",
                                    subtitle = "Import CSV payment statements 100% locally",
                                    onClick = onNavigateToImportStatement
                                )
                            }
                        }
                    }

                    if (onNavigateToCalendar != null) {
                        item(key = "set_calendar") {
                            AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("set_calendar"), delayMillis = 200) {
                                SettingsRow(
                                    visualStyle = visualStyle,
                                    icon = Icons.Default.CalendarMonth,
                                    title = "Financial Calendar",
                                    subtitle = "View daily income, expense, and payment timeline",
                                    onClick = onNavigateToCalendar
                                )
                            }
                        }
                    }

                    // Preferences Section
                    item(key = "hdr_prefs") {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Preferences",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    item(key = "set_theme") {
                        AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("set_theme"), delayMillis = 0) {
                            SettingsRow(
                                visualStyle = visualStyle,
                                icon = Icons.Default.Palette,
                                title = "Theme Appearance",
                                subtitle = when (themeMode) {
                                    ThemeMode.SYSTEM -> "System default"
                                    ThemeMode.LIGHT -> "Light theme"
                                    ThemeMode.DARK -> "Dark theme"
                                },
                                onClick = { showThemeDialog = true }
                            )
                        }
                    }

                    item(key = "set_style") {
                        AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("set_style"), delayMillis = 50) {
                            SettingsRow(
                                visualStyle = visualStyle,
                                icon = Icons.Default.Style,
                                title = "Visual Style",
                                subtitle = when (visualStyle) {
                                    AppVisualStyle.CLASSIC -> "Classic Material 3"
                                    AppVisualStyle.GLASS -> "Glassmorphism"
                                    AppVisualStyle.CLAY -> "Claymorphism"
                                },
                                onClick = { showVisualStyleDialog = true }
                            )
                        }
                    }

                    item(key = "set_currency") {
                        AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("set_currency"), delayMillis = 100) {
                            SettingsRow(
                                visualStyle = visualStyle,
                                icon = Icons.Default.Payments,
                                title = "Primary Currency",
                                subtitle = "Indian Rupee (₹ INR)",
                                onClick = { showCurrencyDialog = true }
                            )
                        }
                    }

                    // Data Section
                    item(key = "hdr_data") {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Data & Security",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    item(key = "set_data") {
                        AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("set_data"), delayMillis = 0) {
                            SettingsRow(
                                visualStyle = visualStyle,
                                icon = Icons.Default.Storage,
                                title = "Data Management",
                                subtitle = "CSV export, JSON backup & restore options",
                                onClick = onDataManagementClick
                            )
                        }
                    }

                    // About Section
                    item(key = "hdr_about") {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "About App",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    item(key = "set_about") {
                        AnimatedPopItem(isVisibleInViewport = visibleKeys.contains("set_about"), delayMillis = 0) {
                            SettingsRow(
                                visualStyle = visualStyle,
                                icon = Icons.Default.Info,
                                title = "About TJ Finance",
                                subtitle = "v1.0 • 100% Offline & Private",
                                onClick = { showAboutDialog = true }
                            )
                        }
                    }
                }
            }

            if (isGlass) {
                GlassBackground(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            } else {
                content()
            }
        }
    }

    // Theme Dialog
    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Choose Theme", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onThemeModeChange(mode)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = themeMode == mode,
                                onClick = {
                                    onThemeModeChange(mode)
                                    showThemeDialog = false
                                }
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = when (mode) {
                                    ThemeMode.SYSTEM -> "System Default"
                                    ThemeMode.LIGHT -> "Light Theme"
                                    ThemeMode.DARK -> "Dark Theme"
                                },
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Visual Style Dialog
    if (showVisualStyleDialog) {
        AlertDialog(
            onDismissRequest = { showVisualStyleDialog = false },
            title = { Text("Choose Visual Style", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    AppVisualStyle.entries.forEach { style ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onVisualStyleChange(style)
                                    showVisualStyleDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = visualStyle == style,
                                onClick = {
                                    onVisualStyleChange(style)
                                    showVisualStyleDialog = false
                                }
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = when (style) {
                                        AppVisualStyle.CLASSIC -> "Classic Material 3"
                                        AppVisualStyle.GLASS -> "Glassmorphism"
                                        AppVisualStyle.CLAY -> "Claymorphism"
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = when (style) {
                                        AppVisualStyle.CLASSIC -> "Clean solid cards with subtle shadows"
                                        AppVisualStyle.GLASS -> "Frosted glass surfaces with ambient backdrop"
                                        AppVisualStyle.CLAY -> "Soft puffy 3D clay surfaces with tactile depth"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVisualStyleDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Currency Dialog
    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Currency Settings", fontWeight = FontWeight.Bold) },
            text = {
                Text("Indian Rupee (₹ INR) is configured as the default currency for all transaction formatting.")
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    // About Dialog
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("TJ Finance", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Version 1.0", fontWeight = FontWeight.SemiBold)
                    Text("TJ Finance is a premium personal finance application built with Jetpack Compose, Material 3, and Room database.")
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "100% Offline & Private",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun SettingsRow(
    visualStyle: AppVisualStyle,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    FinanceSurface(
        visualStyle = visualStyle,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
