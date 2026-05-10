package com.fedar.calculatorapp.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fedar.calculatorapp.i18n.AppLanguage
import com.fedar.calculatorapp.logic.CompoundingFrequency
import com.fedar.calculatorapp.logic.ValidationError
import net.sergeych.sprintf.sprintf

@Composable
fun App() {
    val viewModel = viewModel { CalculatorViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF4FC3F7),
            secondary = Color(0xFF80CBC4),
            background = Color(0xFF0D1117),
            surface = Color(0xFF161B22),
            surfaceVariant = Color(0xFF21262D),
            onSurface = Color(0xFFE6EDF3),
            onBackground = Color(0xFFE6EDF3)
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                AppTopBar(title = state.strings.appTitle)

                NavigationTabs(
                    selectedTab = state.selectedTab,
                    strings = state.strings,
                    onTabSelected = viewModel::onTabChange
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    when (state.selectedTab) {
                        0 -> CalculatorTab(state = state, viewModel = viewModel)
                        1 -> ChartTab(state = state, strings = state.strings)
                        2 -> HistoryTab(state = state, onClear = viewModel::clearHistory, strings = state.strings)
                        3 -> SettingsTab(state = state, onLanguageChange = viewModel::onLanguageChange)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(title: String) {
    TopAppBar(
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun NavigationTabs(
    selectedTab: Int,
    strings: com.fedar.calculatorapp.i18n.Strings,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf(
        strings.calculator to Icons.Default.Calculate,
        strings.chart to Icons.Default.BarChart,
        strings.history to Icons.Default.History,
        strings.settings to Icons.Default.Settings
    )

    TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        tabs.forEachIndexed { index, (label, icon) ->
            Tab(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                text = { Text(label, fontSize = 11.sp) },
                icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp)) }
            )
        }
    }
}

@Composable
fun CalculatorTab(state: CalculatorState, viewModel: CalculatorViewModel) {
    val s = state.strings
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CalculatorTextField(
                        value = state.principalText,
                        onValueChange = viewModel::onPrincipalChange,
                        label = s.principal,
                        suffix = s.currency,
                        hasError = state.errors.any { it is ValidationError.EmptyPrincipal || it is ValidationError.NegativePrincipal || it is ValidationError.ZeroPrincipal }
                    )

                    CalculatorTextField(
                        value = state.rateText,
                        onValueChange = viewModel::onRateChange,
                        label = s.annualRate,
                        suffix = s.percent,
                        hasError = state.errors.any { it is ValidationError.EmptyRate || it is ValidationError.NegativeRate || it is ValidationError.RateTooHigh }
                    )

                    state.rateText.toDoubleOrNull()?.let { rate ->
                        Slider(
                            value = rate.toFloat().coerceIn(0f, 30f),
                            onValueChange = { viewModel.onRateChange(it.toInt().toString()) },
                            valueRange = 0f..30f,
                            steps = 29,
                            colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary)
                        )
                    }

                    CalculatorTextField(
                        value = state.yearsText,
                        onValueChange = viewModel::onYearsChange,
                        label = s.years,
                        suffix = "yr",
                        hasError = state.errors.any { it is ValidationError.EmptyYears || it is ValidationError.NegativeYears || it is ValidationError.YearsTooHigh }
                    )

                    Text(s.compounding, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompoundingFrequency.values().forEach { freq ->
                            val label = when (freq) {
                                CompoundingFrequency.MONTHLY -> s.monthly
                                CompoundingFrequency.QUARTERLY -> s.quarterly
                                CompoundingFrequency.ANNUALLY -> s.annually
                            }
                            FilterChip(
                                selected = state.frequency == freq,
                                onClick = { viewModel.onFrequencyChange(freq) },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        if (state.errors.isNotEmpty()) {
            item {
                AnimatedVisibility(
                    visible = state.errors.isNotEmpty(),
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            state.errors.forEach { error ->
                                Text(
                                    text = errorMessage(error, state.strings),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = viewModel::calculate,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.calculate)
                }
                OutlinedButton(
                    onClick = viewModel::reset,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.reset)
                }
            }
        }

        state.result?.let { result ->
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = expandVertically() + fadeIn()
                ) {
                    ResultCard(
                        result = result,
                        strings = s
                    )
                }
            }

            item {
                GrowthChart(
                    result = result,
                    principal = state.principalText.toDoubleOrNull() ?: 0.0,
                    title = s.growthChart,
                    useGradient = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun CalculatorTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    suffix: String = "",
    hasError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        suffix = if (suffix.isNotEmpty()) { { Text(suffix) } } else null,
        isError = hasError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    )
}

@Composable
fun ResultCard(result: com.fedar.calculatorapp.logic.CalculatorResult, strings: com.fedar.calculatorapp.i18n.Strings) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AnimatedCounter(
                label = strings.finalAmount,
                value = result.finalAmount
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            AnimatedCounter(
                label = strings.totalProfit,
                value = result.totalProfit
            )
        }
    }
}

@Composable
fun AnimatedCounter(label: String, value: Double) {
    val animValue by animateFloatAsState(
        targetValue = value.toFloat(),
        animationSpec = tween(800, easing = EaseOutCubic),
        label = "counter"
    )
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = "$ %.2f".sprintf(animValue),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun ChartTab(state: CalculatorState, strings: com.fedar.calculatorapp.i18n.Strings) {
    val result = state.result
    if (result == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.BarChart,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Run a calculation first",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GrowthChart(
                result = result,
                principal = state.principalText.toDoubleOrNull() ?: 0.0,
                title = strings.growthChart,
                useGradient = true,
                modifier = Modifier.fillMaxWidth()
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(strings.year, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(strings.amount, modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(strings.profit, modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    result.yearlyBreakdown.forEach { data ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text("${data.year}", modifier = Modifier.weight(1f), fontSize = 12.sp)
                            Text("${"%.2f".sprintf(data.amount)}", modifier = Modifier.weight(2f), fontSize = 12.sp)
                            Text(
                                "${"%.2f".sprintf(data.profit)}",
                                modifier = Modifier.weight(2f),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryTab(
    state: CalculatorState,
    onClear: () -> Unit,
    strings: com.fedar.calculatorapp.i18n.Strings
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.history, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (state.history.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Text(strings.clearHistory, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (state.history.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(strings.noHistory, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.history) { record ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("P: ${"%.2f".sprintf(record.principal)}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("→ ${"%.2f".sprintf(record.finalAmount)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Text(
                                "${record.annualRate}% • ${record.years}yr • ${record.frequency}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsTab(
    state: CalculatorState,
    onLanguageChange: (AppLanguage) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(state.strings.settings, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(state.strings.language, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                AppLanguage.values().forEach { lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onLanguageChange(lang) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(lang.displayName)
                        if (state.language == lang) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

fun errorMessage(error: ValidationError, s: com.fedar.calculatorapp.i18n.Strings): String = when (error) {
    is ValidationError.EmptyPrincipal -> "${s.principal}: ${s.errorEmpty}"
    is ValidationError.EmptyRate -> "${s.annualRate}: ${s.errorEmpty}"
    is ValidationError.EmptyYears -> "${s.years}: ${s.errorEmpty}"
    is ValidationError.NegativePrincipal -> "${s.principal}: ${s.errorNegative}"
    is ValidationError.NegativeRate -> "${s.annualRate}: ${s.errorNegative}"
    is ValidationError.NegativeYears -> "${s.years}: ${s.errorNegative}"
    is ValidationError.ZeroPrincipal -> "${s.principal}: ${s.errorNegative}"
    is ValidationError.RateTooHigh -> "${s.annualRate}: ${s.errorTooHigh}"
    is ValidationError.YearsTooHigh -> "${s.years}: ${s.errorTooHigh}"
    is ValidationError.InvalidNumber -> s.errorInvalid
}
