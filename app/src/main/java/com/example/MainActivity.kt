package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.EatAndEarnHeader
import com.example.ui.components.SheetsSettingsDialog
import com.example.ui.components.ThermalReceiptModal
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExpenseScreen
import com.example.ui.screens.PosScreen
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandAmberBright
import com.example.ui.theme.BrandAmberContainer
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.CoralExpenseContainer
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSlateDeep
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.EatAndEarnTheme
import com.example.ui.theme.EmeraldSale
import com.example.ui.theme.EmeraldSaleContainer
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.PosViewModel

private enum class AppDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    POS(
        label = "New Order",
        selectedIcon = Icons.Rounded.PointOfSale,
        unselectedIcon = Icons.Outlined.PointOfSale,
        testTag = "nav_tab_pos"
    ),
    EXPENSES(
        label = "Expenses",
        selectedIcon = Icons.Rounded.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_tab_expenses"
    ),
    DASHBOARD(
        label = "Dashboard",
        selectedIcon = Icons.Rounded.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_tab_dashboard"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            EatAndEarnTheme {
                EatAndEarnApp()
            }
        }
    }
}

@Composable
fun EatAndEarnApp(
    viewModel: PosViewModel = viewModel()
) {
    var currentTab by rememberSaveable { mutableStateOf(AppDestination.POS) }
    val posState by viewModel.posState.collectAsStateWithLifecycle()
    val expenseState by viewModel.expenseState.collectAsStateWithLifecycle()
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val activeReceipt by viewModel.activeReceipt.collectAsStateWithLifecycle()
    val showSheetsSettings by viewModel.showSheetsSettings.collectAsStateWithLifecycle()
    val activeApiUrl by viewModel.activeApiUrl.collectAsStateWithLifecycle()
    val isApiConfigured = remember(activeApiUrl) { viewModel.isApiConfigured(activeApiUrl) }

    val snackbarHostState = remember { SnackbarHostState() }
    var lastToastWasError by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { toast ->
            lastToastWasError = toast.isError
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = toast.text,
                duration = SnackbarDuration.Short
            )
        }
    }

    // System back button returns to POS Home from secondary tabs
    BackHandler(enabled = currentTab != AppDestination.POS) {
        currentTab = AppDestination.POS
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBg)
    ) {
        val useNavigationRail = maxWidth >= 800.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = DarkSlateBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                EatAndEarnHeader(
                    isApiConfigured = isApiConfigured,
                    pendingSyncCount = dashboardState.pendingSyncCount,
                    isSyncing = dashboardState.isRefreshing,
                    onOpenSettings = viewModel::openSheetsSettings,
                    onRefreshClick = { viewModel.refreshFromGoogleSheets(silentOnUnconfigured = false) }
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    Surface(
                        color = DarkSlateDeep,
                        border = BorderStroke(1.dp, DarkBorder.copy(alpha = 0.5f))
                    ) {
                        NavigationBar(
                            containerColor = DarkSlateDeep,
                            contentColor = TextPrimary,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            AppDestination.entries.forEach { destination ->
                                val selected = currentTab == destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = destination },
                                    icon = {
                                        DestinationIconWithBadge(
                                            destination = destination,
                                            selected = selected,
                                            cartCount = posState.totalItemCount
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = destination.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandAmberBright,
                                        selectedTextColor = BrandAmberBright,
                                        indicatorColor = BrandAmberContainer,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag(destination.testTag)
                                )
                            }
                        }
                    }
                }
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) { data ->
                    val bgColor = if (lastToastWasError) CoralExpenseContainer else EmeraldSaleContainer
                    val borderColor = if (lastToastWasError) CoralExpense else EmeraldSale
                    val icon = if (lastToastWasError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle
                    Snackbar(
                        shape = RoundedCornerShape(16.dp),
                        containerColor = bgColor,
                        contentColor = TextPrimary
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = borderColor,
                                modifier = Modifier
                                    .padding(end = 10.dp)
                                    .size(20.dp)
                            )
                            Text(
                                text = data.visuals.message,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = DarkSlateDeep,
                        contentColor = TextPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppDestination.entries.forEach { destination ->
                            val selected = currentTab == destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = destination },
                                icon = {
                                    DestinationIconWithBadge(
                                        destination = destination,
                                        selected = selected,
                                        cartCount = posState.totalItemCount
                                    )
                                },
                                label = { Text(destination.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrandAmberBright,
                                    selectedTextColor = BrandAmberBright,
                                    indicatorColor = BrandAmberContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(destination.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                    ) {
                        Crossfade(
                            targetState = currentTab,
                            label = "main_tab_crossfade"
                        ) { destination ->
                            when (destination) {
                                AppDestination.POS -> PosScreen(
                                    state = posState,
                                    onSelectOrderType = viewModel::selectOrderType,
                                    onTableNumberChange = viewModel::updateTableNumber,
                                    onCustomerNameChange = viewModel::updateCustomerName,
                                    onCustomerPhoneChange = viewModel::updateCustomerPhone,
                                    onDeliveryAddressChange = viewModel::updateDeliveryAddress,
                                    onAddMenuItem = viewModel::addMenuItem,
                                    onAddCustomItem = viewModel::addCustomItem,
                                    onIncrementItem = viewModel::incrementCartItem,
                                    onDecrementItem = viewModel::decrementCartItem,
                                    onClearCart = viewModel::clearCart,
                                    onDiscountChange = viewModel::updateDiscountInput,
                                    onSelectPaymentMethod = viewModel::selectPaymentMethod,
                                    onSubmitOrder = viewModel::submitSaleOrder
                                )

                                AppDestination.EXPENSES -> ExpenseScreen(
                                    state = expenseState,
                                    todayExpenses = dashboardState.todayExpensesList,
                                    todayExpensesTotalPkr = dashboardState.todayExpensesPkr,
                                    onSelectCategory = viewModel::selectExpenseCategory,
                                    onDescriptionChange = viewModel::updateExpenseDescription,
                                    onAmountChange = viewModel::updateExpenseAmount,
                                    onSelectPaidFrom = viewModel::selectPaidFrom,
                                    onSubmitExpense = viewModel::submitExpense
                                )

                                AppDestination.DASHBOARD -> DashboardScreen(
                                    state = dashboardState,
                                    isApiConfigured = isApiConfigured,
                                    onRefreshClick = { viewModel.refreshFromGoogleSheets(silentOnUnconfigured = false) },
                                    onOpenSettingsClick = viewModel::openSheetsSettings,
                                    onSelectTab = viewModel::selectLedgerTab,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onSelectDateFilter = viewModel::selectDateFilter,
                                    onSelectCustomDate = viewModel::selectCustomDate,
                                    onSaleRecordClick = viewModel::openReceiptFromLedger
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Thermal Digital Receipt Modal
    activeReceipt?.let { receipt ->
        ThermalReceiptModal(
            receipt = receipt,
            onDismiss = viewModel::dismissReceiptModal
        )
    }

    // Google Sheets API Configuration Dialog
    if (showSheetsSettings) {
        SheetsSettingsDialog(
            currentUrl = activeApiUrl,
            isConfigured = isApiConfigured,
            onDismiss = viewModel::closeSheetsSettings,
            onSaveUrl = viewModel::saveApiUrl,
            onResetDefault = viewModel::resetApiUrl
        )
    }
}

@Composable
private fun DestinationIconWithBadge(
    destination: AppDestination,
    selected: Boolean,
    cartCount: Int
) {
    val icon = if (selected) destination.selectedIcon else destination.unselectedIcon
    if (destination == AppDestination.POS && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = BrandAmber,
                    contentColor = Color(0xFF1F1202)
                ) {
                    Text(
                        text = if (cartCount > 99) "99+" else "$cartCount",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = destination.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = destination.label)
    }
}
