package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DateFilterOption
import com.example.model.LedgerFilterTab
import com.example.model.LedgerRecord
import com.example.model.PkrFormatter
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandAmberBright
import com.example.ui.theme.BrandAmberContainer
import com.example.ui.theme.BrandAmberSoft
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.CoralExpenseContainer
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldSale
import com.example.ui.theme.EmeraldSaleContainer
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SkyDigital
import com.example.ui.theme.SkyDigitalContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.DashboardUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: DashboardUiState,
    isApiConfigured: Boolean,
    onRefreshClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onSelectTab: (LedgerFilterTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectDateFilter: (DateFilterOption) -> Unit,
    onSelectCustomDate: (Long?) -> Unit,
    onSaleRecordClick: (LedgerRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Google Sheets Connection / Pending Sync Banner
        if (!isApiConfigured || state.pendingSyncCount > 0) {
            item(key = "sheets_sync_banner") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BrandAmberContainer.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isApiConfigured) Icons.Rounded.CloudSync else Icons.Rounded.Link,
                                contentDescription = null,
                                tint = BrandAmberSoft,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = if (!isApiConfigured) "Connect Google Sheets" else "${state.pendingSyncCount} Pending Upload",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (!isApiConfigured) {
                                        "Paste your Apps Script Web App URL to load & save live ledger data."
                                    } else {
                                        "Tap Sync Now to upload offline records and fetch latest rows."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandAmberSoft
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = if (!isApiConfigured) onOpenSettingsClick else onRefreshClick,
                            enabled = !state.isRefreshing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandAmber,
                                contentColor = Color(0xFF1F1202)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("banner_sheets_action_button")
                        ) {
                            Text(
                                text = if (!isApiConfigured) "Setup" else "Sync",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                }
            }
        }

        // KPI Section: Net Cash Balance Hero Card + Today's Sales & Today's Expenses
        item(key = "kpi_cards") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Hero KPI: Net Cash Balance (PKR)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF2B1F0E),
                                        DarkSurface,
                                        Color(0xFF142136)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BrandAmber.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccountBalanceWallet,
                                            contentDescription = null,
                                            tint = BrandAmberBright,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "NET CASH BALANCE (TODAY)",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                letterSpacing = 1.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = BrandAmberSoft
                                        )
                                        Text(
                                            text = state.lastSyncedAtMillis?.let {
                                                "Synced ${PkrFormatter.formatTimeOnly(it)}"
                                            } ?: "Live from Google Sheets",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DarkSurfaceElevated,
                                    border = BorderStroke(1.dp, DarkBorder),
                                    modifier = Modifier
                                        .height(42.dp)
                                        .testTag("dashboard_refresh_button")
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = !state.isRefreshing, onClick = onRefreshClick)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (state.isRefreshing) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = BrandAmberBright
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "Refresh from Google Sheets",
                                                tint = BrandAmberSoft,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = if (state.isRefreshing) "Syncing" else "Refresh",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }

                            Text(
                                text = PkrFormatter.formatPkr(state.netCashBalancePkr),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = if (state.netCashBalancePkr >= 0) TextPrimary else Color(0xFFFCA5A5),
                                modifier = Modifier.testTag("kpi_net_balance")
                            )
                        }
                    }
                }

                // Side-by-side KPIs: Today's Sales & Today's Expenses
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        title = "Today's Sales",
                        amountPkr = state.todaySalesPkr,
                        subtitle = "${state.todaySalesCount} orders",
                        accentColor = EmeraldSale,
                        containerTint = EmeraldSaleContainer,
                        icon = Icons.Rounded.TrendingUp,
                        testTag = "kpi_today_sales",
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "Today's Expenses",
                        amountPkr = state.todayExpensesPkr,
                        subtitle = "${state.todayExpensesCount} entries",
                        accentColor = CoralExpense,
                        containerTint = CoralExpenseContainer,
                        icon = Icons.Rounded.TrendingDown,
                        testTag = "kpi_today_expenses",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Filterable History Tabs: All Transactions | Orders | Expenses
        item(key = "ledger_tabs") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    LedgerFilterTab.entries.forEach { tab ->
                        val isSelected = tab == state.selectedTab
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) BrandAmber else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("ledger_tab_${tab.name.lowercase()}")
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectTab(tab) }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = if (isSelected) Color(0xFF1F1202) else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search Bar + Date Filter Chips
        item(key = "search_and_date_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search Order ID, Customer, Category...", color = TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = BrandAmberSoft,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandAmberBright,
                        unfocusedBorderColor = DarkBorder,
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface,
                        cursorColor = BrandAmberBright,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ledger_search_input")
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(DateFilterOption.entries) { option ->
                        val isSelected = state.customDateMillis == null && state.dateFilter == option
                        DateFilterChip(
                            label = option.label,
                            isSelected = isSelected,
                            onClick = { onSelectDateFilter(option) },
                            tag = "date_filter_${option.name.lowercase()}"
                        )
                    }
                    item(key = "pick_custom_date") {
                        val customLabel = state.customDateMillis?.let {
                            PkrFormatter.formatDayKey(it)
                        } ?: "Pick Date"
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (state.customDateMillis != null) BrandAmberContainer else DarkSurface,
                            border = BorderStroke(
                                1.dp,
                                if (state.customDateMillis != null) BrandAmberBright else DarkBorder
                            ),
                            modifier = Modifier
                                .height(38.dp)
                                .testTag("custom_date_picker_chip")
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showDatePicker = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = "Pick specific date",
                                    tint = if (state.customDateMillis != null) BrandAmberSoft else TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = customLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (state.customDateMillis != null) BrandAmberSoft else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Ledger Header Count
        item(key = "ledger_list_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TRANSACTION LEDGER",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextSecondary
                )
                Text(
                    text = "${state.filteredRecords.size} shown",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        // Ledger List or Empty State
        if (state.filteredRecords.isEmpty()) {
            item(key = "empty_ledger") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(DarkSurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = BrandAmberSoft,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = if (state.totalRecordsCount == 0) "No transactions recorded yet" else "No matching transactions",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (state.totalRecordsCount == 0) {
                                "Create a Sale in New Order, log an Expense, or tap Refresh to pull records from Google Sheets."
                            } else {
                                "Try clearing your search query or switching to All Dates."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(state.filteredRecords, key = { it.id }) { record ->
                LedgerTransactionCard(
                    record = record,
                    onClick = {
                        if (record.isSale) onSaleRecordClick(record)
                    }
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.customDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectCustomDate(datePickerState.selectedDateMillis)
                        showDatePicker = false
                    }
                ) {
                    Text("Apply", color = BrandAmberBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    amountPkr: Long,
    subtitle: String,
    accentColor: Color,
    containerTint: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(containerTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = PkrFormatter.formatPkr(amountPkr),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(testTag)
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun DateFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (isSelected) BrandAmberContainer else DarkSurface,
        border = BorderStroke(1.dp, if (isSelected) BrandAmberBright else DarkBorder),
        modifier = Modifier
            .height(38.dp)
            .testTag(tag)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isSelected) BrandAmberSoft else TextSecondary
            )
        }
    }
}

@Composable
private fun LedgerTransactionCard(
    record: LedgerRecord,
    onClick: () -> Unit
) {
    val isSale = record.isSale
    val accent = if (isSale) EmeraldSale else CoralExpense
    val badgeBg = if (isSale) EmeraldSaleContainer else CoralExpenseContainer

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ledger_item_${record.id}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = isSale, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSale) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = record.type,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = record.customerOrCategory,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${if (isSale) "+" else "-"}${PkrFormatter.formatPkr(record.amount)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = accent
                    )
                }

                Text(
                    text = record.itemsOrDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniBadge(
                        text = "#${record.id}",
                        bg = DarkSlateBg,
                        fg = TextSecondary
                    )
                    if (isSale && record.orderType.isNotBlank() && record.orderType != "N/A") {
                        MiniBadge(
                            text = record.orderType,
                            bg = SkyDigitalContainer,
                            fg = SkyDigital
                        )
                    }
                    MiniBadge(
                        text = record.paymentMethod,
                        bg = DarkSurfaceElevated,
                        fg = TextSecondary
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = PkrFormatter.formatDateTime(record.timestampMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (record.isSynced) Icons.Rounded.CloudDone else Icons.Rounded.Schedule,
                            contentDescription = if (record.isSynced) "Synced to Google Sheets" else "Pending sync",
                            tint = if (record.isSynced) EmeraldSale else BrandAmberSoft,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isSale) {
                                if (record.isSynced) "Synced • Tap receipt" else "Local • Tap receipt"
                            } else {
                                if (record.isSynced) "Synced" else "Pending sync"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = if (record.isSynced) TextMuted else BrandAmberSoft
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniBadge(text: String, bg: Color, fg: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
