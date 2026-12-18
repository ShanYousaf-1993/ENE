package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppRole
import com.example.model.CustomerProfile
import com.example.model.LedgerRecord
import com.example.model.MenuItem
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.CustomerHeader
import com.example.ui.components.ThermalReceiptModal
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.CustomerCartScreen
import com.example.ui.screens.CustomerMenuScreen
import com.example.ui.screens.CustomerOrdersProfileScreen
import com.example.ui.theme.EatAndEarnTheme
import com.example.ui.theme.EneTheme
import com.example.viewmodel.CustomerOrderUiState
import com.example.viewmodel.PosViewModel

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
            val viewModel: PosViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            DisposableEffect(isDarkTheme) {
                if (isDarkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    )
                }
                onDispose {}
            }

            EatAndEarnTheme(darkTheme = isDarkTheme) {
                EatAndEarnApp(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme
                )
            }
        }
    }
}

@Composable
fun EatAndEarnApp(
    viewModel: PosViewModel = viewModel(),
    isDarkTheme: Boolean = true
) {
    val colors = EneTheme.colors
    val appRole by viewModel.appRole.collectAsStateWithLifecycle()
    val customerProfile by viewModel.customerProfile.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val customerOrderState by viewModel.customerOrderState.collectAsStateWithLifecycle()
    val customerOrders by viewModel.customerOrders.collectAsStateWithLifecycle()
    val menuItems by viewModel.menuItems.collectAsStateWithLifecycle()
    val activeReceipt by viewModel.activeReceipt.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
    val isRefreshingMenu by viewModel.isRefreshingMenu.collectAsStateWithLifecycle()
    val isRefreshingOrders by viewModel.isRefreshingOrders.collectAsStateWithLifecycle()
    val lastOrdersSyncedMillis by viewModel.lastOrdersSyncedMillis.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var lastToastWasError by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START || event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppForegrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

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

    var currentTab by rememberSaveable { mutableStateOf(CustomerDestination.MENU) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        Crossfade(
            targetState = appRole,
            label = "app_role_crossfade"
        ) { role ->
            when (role) {
                AppRole.AUTH -> {
                    Scaffold(
                        containerColor = colors.bgDeep,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = {
                            EatAndEarnSnackbarHost(snackbarHostState, lastToastWasError)
                        }
                    ) { innerPadding ->
                        AuthGateScreen(
                            state = authState,
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = viewModel::toggleThemeMode,
                            onSelectMode = viewModel::selectAuthMode,
                            onNameChange = viewModel::updateAuthFullName,
                            onEmailChange = viewModel::updateAuthEmail,
                            onPhoneChange = viewModel::updateAuthPhone,
                            onSubmitAuth = viewModel::submitAuth,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }

                AppRole.CUSTOMER -> {
                    CustomerAppShell(
                        viewModel = viewModel,
                        isDarkTheme = isDarkTheme,
                        isRefreshingMenu = isRefreshingMenu,
                        isRefreshingOrders = isRefreshingOrders,
                        lastOrdersSyncedMillis = lastOrdersSyncedMillis,
                        onToggleTheme = viewModel::toggleThemeMode,
                        currentTab = currentTab,
                        onSelectTab = { currentTab = it },
                        profile = customerProfile,
                        menuItems = menuItems,
                        orderState = customerOrderState,
                        customerOrders = customerOrders,
                        snackbarHostState = snackbarHostState,
                        lastToastWasError = lastToastWasError
                    )
                }
            }
        }

        // Customer Order Receipt Popup rendered over the full edge-to-edge viewport,
        // locking underlying screens & bottom navigation tabs completely
        activeReceipt?.let { receipt ->
            ThermalReceiptModal(
                receipt = receipt,
                onDismiss = {
                    viewModel.dismissReceiptModal()
                    if (currentTab == CustomerDestination.CART) {
                        currentTab = CustomerDestination.ORDERS
                    }
                }
            )
        }
    }

    // Built-in Google Sheets -> GitHub Releases Auto-Update Popup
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
    isDarkTheme: Boolean,
    isRefreshingMenu: Boolean,
    isRefreshingOrders: Boolean,
    lastOrdersSyncedMillis: Long,
    onToggleTheme: () -> Unit,
    currentTab: CustomerDestination,
    onSelectTab: (CustomerDestination) -> Unit,
    profile: CustomerProfile?,
    menuItems: List<MenuItem>,
    orderState: CustomerOrderUiState,
    customerOrders: List<LedgerRecord>,
    snackbarHostState: SnackbarHostState,
    lastToastWasError: Boolean
) {
    val colors = EneTheme.colors
    val activeOrderCount = remember(customerOrders) { customerOrders.count { it.isActiveOrder } }

    LaunchedEffect(currentTab) {
        when (currentTab) {
            CustomerDestination.MENU -> viewModel.onMenuEntered()
            CustomerDestination.ORDERS -> viewModel.onOrdersScreenEntered()
            else -> Unit
        }
    }

    BackHandler(enabled = currentTab != CustomerDestination.MENU) {
        onSelectTab(CustomerDestination.MENU)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 800.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.bg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                CustomerHeader(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme
                )
            },
            bottomBar = {
                if (!useRail) {
                    Column(modifier = Modifier.background(colors.bgDeep)) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = colors.border.copy(alpha = 0.55f)
                        )
                        NavigationBar(
                            containerColor = colors.bgDeep,
                            contentColor = colors.textPrimary,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            CustomerDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { onSelectTab(dest) },
                                    icon = {
                                        NavIconWithBadge(
                                            icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            label = dest.label,
                                            badgeCount = when (dest) {
                                                CustomerDestination.CART -> orderState.totalItemCount
                                                CustomerDestination.ORDERS -> activeOrderCount
                                                else -> 0
                                            }
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.5.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                letterSpacing = 0.1.sp
                                            ),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.amberBright,
                                        selectedTextColor = colors.amberBright,
                                        indicatorColor = colors.amber.copy(alpha = if (colors.isDark) 0.18f else 0.16f),
                                        unselectedIconColor = colors.textSecondary,
                                        unselectedTextColor = colors.textSecondary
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
                        containerColor = colors.bgDeep,
                        contentColor = colors.textPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        CustomerDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onSelectTab(dest) },
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = dest.label,
                                        badgeCount = when (dest) {
                                            CustomerDestination.CART -> orderState.totalItemCount
                                            CustomerDestination.ORDERS -> activeOrderCount
                                            else -> 0
                                        }
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.amberBright,
                                    selectedTextColor = colors.amberBright,
                                    indicatorColor = colors.amber.copy(alpha = if (colors.isDark) 0.18f else 0.16f),
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary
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
                                    isRefreshing = isRefreshingMenu,
                                    onPullToRefresh = viewModel::onPullToRefreshMenu,
                                    onSelectCategory = viewModel::selectCustomerCategory,
                                    onSearchQueryChange = viewModel::updateCustomerSearchQuery,
                                    onAddMenuItem = viewModel::addMenuItemToCustomerCart,
                                    onIncrementItem = viewModel::incrementCustomerCartItem,
                                    onDecrementItem = viewModel::decrementCustomerCartItem,
                                    onGoToCart = { onSelectTab(CustomerDestination.CART) }
                                )

                                CustomerDestination.CART -> CustomerCartScreen(
                                    profile = profile,
                                    menuItems = menuItems,
                                    orderState = orderState,
                                    onAddQuickAddOn = { addOn ->
                                        viewModel.addMenuItemToCustomerCart(
                                            item = addOn,
                                            variant = addOn.variants.firstOrNull(),
                                            quantity = 1
                                        )
                                    },
                                    onIncrementItem = viewModel::incrementCustomerCartItem,
                                    onDecrementItem = viewModel::decrementCustomerCartItem,
                                    onSelectOrderType = viewModel::selectCustomerOrderType,
                                    onDeliveryAddressChange = viewModel::updateCustomerDeliveryAddress,
                                    onKitchenNoteChange = viewModel::updateCustomerKitchenNote,
                                    onSelectPaymentMethod = viewModel::selectCustomerPaymentMethod,
                                    onPlaceOrder = viewModel::placeCustomerOrder,
                                    onBrowseMenu = { onSelectTab(CustomerDestination.MENU) }
                                )

                                CustomerDestination.ORDERS -> CustomerOrdersProfileScreen(
                                    profile = profile,
                                    orders = customerOrders,
                                    isRefreshingOrders = isRefreshingOrders,
                                    lastSyncedMillis = lastOrdersSyncedMillis,
                                    isDarkTheme = isDarkTheme,
                                    onToggleTheme = onToggleTheme,
                                    onPullToRefreshOrders = viewModel::onPullToRefreshOrders,
                                    onSilentPollOrders = { viewModel.refreshOrdersSilentlyFromSheets(force = true) },
                                    onOrderClick = viewModel::openReceiptFromLedger,
                                    onReorderClick = { record ->
                                        if (viewModel.reorderFromLedger(record)) {
                                            onSelectTab(CustomerDestination.CART)
                                        }
                                    },
                                    onBrowseMenu = { onSelectTab(CustomerDestination.MENU) },
                                    onLogout = viewModel::logoutCustomer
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
    val colors = EneTheme.colors
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) { data ->
        val bgColor = if (lastToastWasError) colors.coralContainer else colors.emeraldContainer
        val borderColor = if (lastToastWasError) colors.coral else colors.emerald
        val icon = if (lastToastWasError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle
        Snackbar(
            shape = RoundedCornerShape(16.dp),
            containerColor = bgColor,
            contentColor = colors.textPrimary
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
                    color = colors.textPrimary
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
    val colors = EneTheme.colors
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = colors.amber,
                    contentColor = colors.onAmber
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else "$badgeCount",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(22.dp)
            )
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(22.dp)
        )
    }
}
