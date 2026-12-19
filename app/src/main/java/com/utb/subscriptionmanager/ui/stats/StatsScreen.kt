package com.utb.subscriptionmanager.ui.stats

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.utb.subscriptionmanager.R
import com.utb.subscriptionmanager.domain.Currency
import com.utb.subscriptionmanager.ui.common.formatPrice
import com.utb.subscriptionmanager.ui.common.labelRes
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val LEAD_DAYS_OPTIONS = listOf(1, 3, 7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: StatsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var notificationDenied by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notificationDenied = false
            val sent = viewModel.sendTestNotification()
            scope.launch {
                val messageRes = if (sent) {
                    R.string.stats_notification_sent
                } else {
                    R.string.stats_notification_denied
                }
                snackbarHostState.showSnackbar(context.getString(messageRes))
            }
        } else {
            notificationDenied = true
            scope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.stats_notification_denied))
            }
        }
    }

    val onTestNotificationClick: () -> Unit = {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED

        if (needsPermission) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val sent = viewModel.sendTestNotification()
            notificationDenied = !sent
            scope.launch {
                val messageRes = if (sent) {
                    R.string.stats_notification_sent
                } else {
                    R.string.stats_notification_denied
                }
                snackbarHostState.showSnackbar(context.getString(messageRes))
            }
        }
    }

    val onExportCsvClick: () -> Unit = {
        scope.launch {
            val ok = CsvExporter.exportAndShare(context, uiState.subscriptions)
            if (!ok) {
                snackbarHostState.showSnackbar(context.getString(R.string.stats_export_error))
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.stats_title)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SpendingCard(
                categorySpends = uiState.categorySpends,
                totalMonthlyCost = uiState.totalMonthlyCost,
                mainCurrency = uiState.mainCurrency,
                hasAnySubscriptions = uiState.hasAnySubscriptions
            )

            SettingsCard(
                mainCurrency = uiState.mainCurrency,
                reminderLeadDays = uiState.reminderLeadDays,
                onMainCurrencySelected = viewModel::onMainCurrencySelected,
                onReminderLeadDaysSelected = viewModel::onReminderLeadDaysSelected
            )

            ToolsCard(
                hasAnySubscriptions = uiState.hasAnySubscriptions,
                notificationDenied = notificationDenied,
                onTestNotificationClick = onTestNotificationClick,
                onExportCsvClick = onExportCsvClick
            )
        }
    }
}

@Composable
private fun SpendingCard(
    categorySpends: List<CategorySpendItem>,
    totalMonthlyCost: Double,
    mainCurrency: Currency,
    hasAnySubscriptions: Boolean
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.stats_section_spending),
                style = MaterialTheme.typography.titleMedium
            )

            if (!hasAnySubscriptions) {
                Text(
                    text = stringResource(R.string.stats_empty_spending),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = stringResource(
                        R.string.stats_total_monthly,
                        formatPrice(totalMonthlyCost, mainCurrency)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                categorySpends.forEach { item ->
                    val percent = (item.share * 100f).roundToInt()
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(item.category.labelRes()),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = stringResource(
                                    R.string.stats_category_value,
                                    formatPrice(item.monthlyAmount, mainCurrency),
                                    percent
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { item.share },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    mainCurrency: Currency,
    reminderLeadDays: Int,
    onMainCurrencySelected: (Currency) -> Unit,
    onReminderLeadDaysSelected: (Int) -> Unit
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.stats_section_settings),
                style = MaterialTheme.typography.titleMedium
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.stats_setting_main_currency),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Currency.entries.forEach { currency ->
                        FilterChip(
                            selected = mainCurrency == currency,
                            onClick = { onMainCurrencySelected(currency) },
                            label = { Text(currency.name) }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.stats_setting_reminder_lead),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LEAD_DAYS_OPTIONS.forEach { days ->
                        FilterChip(
                            selected = reminderLeadDays == days,
                            onClick = { onReminderLeadDaysSelected(days) },
                            label = {
                                Text(pluralStringResource(R.plurals.stats_lead_days, days, days))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolsCard(
    hasAnySubscriptions: Boolean,
    notificationDenied: Boolean,
    onTestNotificationClick: () -> Unit,
    onExportCsvClick: () -> Unit
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.stats_section_tools),
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedButton(
                onClick = onTestNotificationClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.stats_action_test_notification))
            }

            if (notificationDenied) {
                Text(
                    text = stringResource(R.string.stats_notification_denied),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = onExportCsvClick,
                enabled = hasAnySubscriptions,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.stats_action_export_csv))
            }
        }
    }
}
