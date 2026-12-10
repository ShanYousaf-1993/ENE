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
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingBag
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
import com.example.model.AppRole
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.CustomerHeader
import com.example.ui.components.EatAndEarnHeader
import com.example.ui.components.SheetsSettingsDialog
import com.example.ui.components.ThermalReceiptModal
import com.example.ui.screens.AdminMenuManagerScreen
import com.example.ui.screens.AdminPinDialog
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.CustomerCartScreen
import com.example.ui.screens.CustomerMenuScreen
import com.example.ui.screens.CustomerOrdersProfileScreen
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
import com.example.ui.theme.EatAndEarnTheme
import com.example.ui.theme.EmeraldSale
import com.example.ui.theme.EmeraldSaleContainer
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.PosViewModel

private enum class AdminDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    POS("POS", Icons.Rounded.PointOfSale, Icons.Outlined.PointOfSale, "nav_tab_pos"),
    MENU("Menu", Icons.Rounded.RestaurantMenu, Icons.Outlined.RestaurantMenu, "nav_tab_menu"),
    EXPENSES("Expenses", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_tab_expenses"),
    DASHBOARD("Ledger", Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_tab_dashboard")
}

private enum class CustomerDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    MENU("Menu & Deals", Icons.Rounded.RestaurantMenu, Icons.Outlined.RestaurantMenu, "customer_nav_menu"),
    CART("Cart", Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag, "customer_nav_cart"),
    ORDERS("My Orders", Icons.Rounded.Person, Icons.Outlined.Person, "customer_nav_orders")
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
    val appRole by viewModel.appRole.collectAsStateWithLifecycle()
    val customerProfile by viewModel.customerProfile.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val customerOrderState by viewModel.customerOrderState.collectAsStateWithLifecycle()
    val customerOrders by viewModel.customerOrders.collectAsStateWithLifecycle()
    val menuItems by viewModel.menuItems.collectAsStateWithLifecycle()
    val isSyncingMenu by viewModel.isSyncingMenu.collectAsStateWithLifecycle()

    val posState by viewModel.posState.collectAsStateWithLifecycle()
    val expenseState by viewModel.expenseState.collectAsStateWithLifecycle()
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val activeReceipt by viewModel.activeReceipt.collectAsStateWithLifecycle()
    val showSheetsSettings by viewModel.showSheetsSettings.collectAsStateWithLifecycle()
    val showAdminPinDialog by viewModel.showAdminPinDialog.collectAsStateWithLifecycle()
    val adminPinError by viewModel.adminPinError.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBg)
    ) {
        Crossfade(
            targetState = appRole,
            label = "app_role_crossfade"
        ) { role ->
            when (role) {
                AppRole.AUTH -> {
                    Scaffold(
                        containerColor = DarkSlateDeep,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = {
                            EatAndEarnSnackbarHost(snackbarHostState, lastToastWasError)
                        }
                    ) { innerPadding ->
                        AuthGateScreen(
                            state = authState,
                            onNameChange = viewModel::updateAuthFullName,
                            onEmailChange = viewModel::updateAuthEmail,
                            onPhoneChange = viewModel::updateAuthPhone,
                            onSubmitCustomer = viewModel::registerCustomer,
                            onOpenAdminLogin = viewModel::openAdminPinDialog,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }

                AppRole.CUSTOMER -> {
                    CustomerAppShell(
                        viewModel = viewModel,
                        profile = customerProfile,
                        menuItems = menuItems,
                        orderState = customerOrderState,
                        customerOrders = customerOrders,
                        snackbarHostState = snackbarHostState,
                        lastToastWasError = lastToastWasError
                    )
                }

                AppRole.ADMIN -> {
                    AdminAppShell(
                        viewModel = viewModel,
                        menuItems = menuItems,
                        isSyncingMenu = isSyncingMenu,
                        posState = posState,
                        expenseState = expenseState,
                        dashboardState = dashboardState,
                        isApiConfigured = isApiConfigured,
                        snackbarHostState = snackbarHostState,
                        lastToastWasError = lastToastWasError
                    )
                }
            }
        }
    }

    // Thermal Digital Receipt Modal (shared by Customer Orders & Admin POS)
    activeReceipt?.let { receipt ->
        ThermalReceiptModal(
            receipt = receipt,
            onDismiss = viewModel::dismissReceiptModal
        )
    }

    // Admin PIN Login Dialog
    if (showAdminPinDialog) {
        AdminPinDialog(
            errorMessage = adminPinError,
            onDismiss = viewModel::closeAdminPinDialog,
            onSubmitPin = viewModel::submitAdminPin
        )
    }

    // Admin Google Sheets API & PIN Settings Dialog
    if (showSheetsSettings) {
        SheetsSettingsDialog(
            currentUrl = activeApiUrl,
            isConfigured = isApiConfigured,
            onDismiss = viewModel::closeSheetsSettings,
            onSaveUrl = viewModel::saveApiUrl,
            onResetDefault = viewModel::resetApiUrl,
            onUpdateAdminPin = viewModel::updateAdminPin
        )
    }

    // Built-in GitHub Releases Auto-Update Popup (for both Customers & Admins)
    availableUpdate?.let { updateInfo ->
        AppUpdateDialog(
            updateInfo = updateInfo,
            onUpdateNow = viewModel::onUpdateNowClicked,
            onDismissLater = viewModel::dismissUpdateDialog
        )
    }
}

@Composable
private fun CustomerAppShell(
    viewModel: PosViewModel,
    profile: com.example.model.CustomerProfile?,
    menuItems: List<com.example.model.MenuItem>,
    orderState: com.example.viewmodel.CustomerOrderUiState,
    customerOrders: List<com.example.model.LedgerRecord>,
    snackbarHostState: SnackbarHostState,
    lastToastWasError: Boolean
) {
    var currentTab by rememberSaveable { mutableStateOf(CustomerDestination.MENU) }

    BackHandler(enabled = currentTab != CustomerDestination.MENU) {
        currentTab = CustomerDestination.MENU
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 800.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = DarkSlateBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = { CustomerHeader() },
            bottomBar = {
                if (!useRail) {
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
                            CustomerDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        NavIconWithBadge(
                                            icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            label = dest.label,
                                            badgeCount = if (dest == CustomerDestination.CART) orderState.totalItemCount else 0
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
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
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            },
            snackbarHost = { EatAndEarnSnackbarHost(snackbarHostState, lastToastWasError) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = DarkSlateDeep,
                        contentColor = TextPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        CustomerDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = dest.label,
                                        badgeCount = if (dest == CustomerDestination.CART) orderState.totalItemCount else 0
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrandAmberBright,
                                    selectedTextColor = BrandAmberBright,
                                    indicatorColor = BrandAmberContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(dest.testTag)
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
                        Crossfade(targetState = currentTab, label = "customer_tab_crossfade") { dest ->
                            when (dest) {
                                CustomerDestination.MENU -> CustomerMenuScreen(
                                    profile = profile,
                                    menuItems = menuItems,
                                    orderState = orderState,
                                    onSelectCategory = viewModel::selectCustomerCategory,
                                    onSearchQueryChange = viewModel::updateCustomerSearchQuery,
                                    onAddMenuItem = viewModel::addMenuItemToCustomerCart,
                                    onIncrementItem = viewModel::incrementCustomerCartItem,
                                    onDecrementItem = viewModel::decrementCustomerCartItem,
                                    onGoToCart = { currentTab = CustomerDestination.CART }
                                )

                                CustomerDestination.CART -> CustomerCartScreen(
                                    profile = profile,
                                    orderState = orderState,
                                    onIncrementItem = viewModel::incrementCustomerCartItem,
                                    onDecrementItem = viewModel::decrementCustomerCartItem,
                                    onSelectOrderType = viewModel::selectCustomerOrderType,
                                    onDeliveryAddressChange = viewModel::updateCustomerDeliveryAddress,
                                    onSelectPaymentMethod = viewModel::selectCustomerPaymentMethod,
                                    onPlaceOrder = viewModel::placeCustomerOrder,
                                    onBrowseMenu = { currentTab = CustomerDestination.MENU }
                                )

                                CustomerDestination.ORDERS -> CustomerOrdersProfileScreen(
                                    profile = profile,
                                    orders = customerOrders,
                                    onOrderClick = viewModel::openReceiptFromLedger,
                                    onLogout = viewModel::logoutCustomer,
                                    onOpenAdminLogin = viewModel::openAdminPinDialog
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAppShell(
    viewModel: PosViewModel,
    menuItems: List<com.example.model.MenuItem>,
    isSyncingMenu: Boolean,
    posState: com.example.viewmodel.PosUiState,
    expenseState: com.example.viewmodel.ExpenseUiState,
    dashboardState: com.example.viewmodel.DashboardUiState,
    isApiConfigured: Boolean,
    snackbarHostState: SnackbarHostState,
    lastToastWasError: Boolean
) {
    var currentTab by rememberSaveable { mutableStateOf(AdminDestination.POS) }

    BackHandler(enabled = currentTab != AdminDestination.POS) {
        currentTab = AdminDestination.POS
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 800.dp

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
                    onRefreshClick = { viewModel.refreshFromGoogleSheets(silentOnUnconfigured = false) },
                    onSwitchToCustomer = viewModel::switchToCustomerMode
                )
            },
            bottomBar = {
                if (!useRail) {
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
                            AdminDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        NavIconWithBadge(
                                            icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            label = dest.label,
                                            badgeCount = if (dest == AdminDestination.POS) posState.totalItemCount else 0
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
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
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            },
            snackbarHost = { EatAndEarnSnackbarHost(snackbarHostState, lastToastWasError) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = DarkSlateDeep,
                        contentColor = TextPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AdminDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = dest.label,
                                        badgeCount = if (dest == AdminDestination.POS) posState.totalItemCount else 0
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrandAmberBright,
                                    selectedTextColor = BrandAmberBright,
                                    indicatorColor = BrandAmberContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(dest.testTag)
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
                        Crossfade(targetState = currentTab, label = "admin_tab_crossfade") { dest ->
                            when (dest) {
                                AdminDestination.POS -> PosScreen(
                                    state = posState,
                                    menuItems = menuItems,
                                    onSelectOrderType = viewModel::selectOrderType,
                                    onSelectCategory = viewModel::selectPosCategory,
                                    onSearchQueryChange = viewModel::updatePosSearchQuery,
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

                                AdminDestination.MENU -> AdminMenuManagerScreen(
                                    menuItems = menuItems,
                                    isSyncingMenu = isSyncingMenu,
                                    onSaveItem = viewModel::saveMenuItem,
                                    onDeleteItem = viewModel::deleteMenuItem,
                                    onPushToSheets = viewModel::pushMenuToGoogleSheets,
                                    onPullFromSheets = viewModel::pullMenuFromGoogleSheets,
                                    onResetDefault = viewModel::resetMenuToOfficialPaperCatalog
                                )

                                AdminDestination.EXPENSES -> ExpenseScreen(
                                    state = expenseState,
                                    todayExpenses = dashboardState.todayExpensesList,
                                    todayExpensesTotalPkr = dashboardState.todayExpensesPkr,
                                    onSelectCategory = viewModel::selectExpenseCategory,
                                    onDescriptionChange = viewModel::updateExpenseDescription,
                                    onAmountChange = viewModel::updateExpenseAmount,
                                    onSelectPaidFrom = viewModel::selectPaidFrom,
                                    onSubmitExpense = viewModel::submitExpense
                                )

                                AdminDestination.DASHBOARD -> DashboardScreen(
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
}

@Composable
private fun EatAndEarnSnackbarHost(
    snackbarHostState: SnackbarHostState,
    lastToastWasError: Boolean
) {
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

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    label: String,
    badgeCount: Int
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = BrandAmber,
                    contentColor = Color(0xFF1F1202)
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else "$badgeCount",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}
