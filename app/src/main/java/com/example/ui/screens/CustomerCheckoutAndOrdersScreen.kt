package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TakeoutDining
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BrandInfo
import com.example.model.CustomerProfile
import com.example.model.LedgerRecord
import com.example.model.MenuCategory
import com.example.model.MenuItem
import com.example.model.OrderType
import com.example.model.PaymentMethod
import com.example.model.PkrFormatter
import com.example.ui.components.CartItemPhoto
import com.example.ui.components.LiveOrderTrackingCard
import com.example.ui.components.MenuItemPhoto
import com.example.ui.components.OrderHistoryCard
import com.example.ui.components.OrdersSegmentedTabs
import com.example.ui.components.OrdersSubTab
import com.example.ui.components.openRestaurantDirections
import com.example.ui.theme.EneTheme
import com.example.ui.theme.JetBrainsMono
import com.example.viewmodel.CustomerOrderUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerCartScreen(
    profile: CustomerProfile?,
    menuItems: List<MenuItem>,
    orderState: CustomerOrderUiState,
    onAddQuickAddOn: (MenuItem) -> Unit,
    onIncrementItem: (String) -> Unit,
    onDecrementItem: (String) -> Unit,
    onSelectOrderType: (OrderType) -> Unit,
    onDeliveryAddressChange: (String) -> Unit,
    onKitchenNoteChange: (String) -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onPlaceOrder: () -> Unit,
    onBrowseMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EneTheme.colors
    val context = LocalContext.current

    val qtyMap = remember(orderState.cartItems) {
        orderState.cartItems.associate { it.id to it.quantity }
    }

    val quickAddOns = remember(menuItems) {
        menuItems.filter { item ->
            !item.isDeal && (
                item.category == MenuCategory.BEVERAGES ||
                    item.name.contains("fries", ignoreCase = true) ||
                    item.name.contains("sauce", ignoreCase = true) ||
                    item.name.contains("dip", ignoreCase = true) ||
                    item.name.contains("drink", ignoreCase = true)
                )
        }.sortedBy { item ->
            when {
                item.category == MenuCategory.BEVERAGES -> 0
                item.name.contains("fries", ignoreCase = true) -> 1
                else -> 2
            }
        }.take(8)
    }

    if (orderState.cartItems.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = if (colors.isDark) 0.dp else 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(colors.amberContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            tint = colors.amberBright,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = "Your cart is empty",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Explore our Hot Deals & Faisalabad signature dishes to start your order.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Button(
                        onClick = onBrowseMenu,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestaurantMenu,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Browse Menu & Deals", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Cart Items List
        item(key = "cart_items_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = if (colors.isDark) 0.dp else 1.5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "YOUR ORDER (${orderState.totalItemCount} ITEMS)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.amberSoft
                    )

                    orderState.cartItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.bg, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CartItemPhoto(
                                    cartItem = item,
                                    menuItems = menuItems,
                                    size = 44.dp,
                                    cornerRadius = 11.dp,
                                    borderColor = colors.border
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = PkrFormatter.formatPkr(item.lineTotal),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                        color = colors.amberSoft
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.surfaceElevated,
                                    border = BorderStroke(1.dp, colors.border),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onDecrementItem(item.id) }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Remove one ${item.name}",
                                            tint = colors.textPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${item.quantity}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.amber,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onIncrementItem(item.id) }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Add one ${item.name}",
                                            tint = colors.onAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1.5 Quick Add-Ons ("Complete Your Meal — Add Drink / Dip / Fries")
        if (quickAddOns.isNotEmpty()) {
            item(key = "cart_quick_addons") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "COMPLETE YOUR MEAL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.amberSoft
                        )
                        Text(
                            text = "Drinks, Dips & Fries",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(quickAddOns, key = { it.id }) { addOn ->
                            val firstVariant = addOn.variants.firstOrNull()
                            val addOnCartId = if (firstVariant != null) "${addOn.id}_${firstVariant.label}" else addOn.id
                            val addOnQty = qtyMap[addOnCartId] ?: 0
                            val addOnPrice = firstVariant?.pricePkr ?: addOn.pricePkr

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surface,
                                border = BorderStroke(
                                    width = if (addOnQty > 0) 1.5.dp else 1.dp,
                                    color = if (addOnQty > 0) colors.amberBright else colors.border
                                ),
                                modifier = Modifier
                                    .width(156.dp)
                                    .testTag("cart_addon_${addOn.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MenuItemPhoto(
                                            item = addOn,
                                            size = 42.dp,
                                            cornerRadius = 11.dp,
                                            borderColor = if (addOnQty > 0) colors.amberBright else colors.border
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = addOn.name,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = PkrFormatter.formatRs(addOnPrice),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMono,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = colors.amberSoft
                                            )
                                        }
                                    }

                                    if (addOnQty == 0) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = colors.amberContainer,
                                            border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onAddQuickAddOn(addOn) }
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = "Add ${addOn.name}",
                                                    tint = colors.amberSoft,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Add",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = colors.amberSoft
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(9.dp),
                                                color = colors.surfaceElevated,
                                                border = BorderStroke(1.dp, colors.border),
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .clickable { onDecrementItem(addOnCartId) }
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Remove,
                                                        contentDescription = "Remove one ${addOn.name}",
                                                        tint = colors.textPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "$addOnQty",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = JetBrainsMono,
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                color = colors.textPrimary
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(9.dp),
                                                color = colors.amber,
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .clickable { onIncrementItem(addOnCartId) }
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Add,
                                                        contentDescription = "Add one ${addOn.name}",
                                                        tint = colors.onAmber,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Delivery vs Takeaway + Customer Info
        item(key = "delivery_details_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = if (colors.isDark) 0.dp else 1.5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "HOW WOULD YOU LIKE YOUR ORDER?",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val options = listOf(
                            OrderType.DELIVERY to Icons.Rounded.DeliveryDining,
                            OrderType.TAKEAWAY to Icons.Rounded.TakeoutDining
                        )
                        options.forEach { (type, icon) ->
                            val selected = orderState.orderType == type
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.amber else colors.bg,
                                border = BorderStroke(1.dp, if (selected) colors.amberBright else colors.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("customer_mode_${type.name.lowercase()}")
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectOrderType(type) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = type.label,
                                        tint = if (selected) colors.onAmber else colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (type == OrderType.TAKEAWAY) "Self Pickup" else "Home Delivery",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        ),
                                        color = if (selected) colors.onAmber else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Registered Customer Contact Strip
                    if (profile != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.bg,
                            border = BorderStroke(1.dp, colors.border.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                val idSuffix = if (profile.customerId.isNotBlank()) " (${profile.customerId})" else ""
                                Text(
                                    text = "Ordering as: ${profile.name}$idSuffix",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                val contactLine = listOf(profile.phone, profile.email)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • ")
                                if (contactLine.isNotBlank()) {
                                    Text(
                                        text = contactLine,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = orderState.orderType == OrderType.DELIVERY) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedTextField(
                                value = orderState.deliveryAddress,
                                onValueChange = onDeliveryAddressChange,
                                label = { Text("Delivery Address (Faisalabad) *") },
                                placeholder = { Text("e.g., House 12, Street 4, Peoples Colony", color = colors.textMuted) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = colors.amberSoft
                                    )
                                },
                                trailingIcon = {
                                    if (orderState.deliveryAddress.isNotEmpty()) {
                                        IconButton(
                                            onClick = { onDeliveryAddressChange("") },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("clear_delivery_address_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Clear delivery address",
                                                tint = colors.textMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                },
                                singleLine = false,
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.amberBright,
                                    unfocusedBorderColor = colors.border,
                                    focusedLabelColor = colors.amberSoft,
                                    unfocusedLabelColor = colors.textSecondary,
                                    focusedContainerColor = colors.bg,
                                    unfocusedContainerColor = colors.bg,
                                    focusedTextColor = colors.textPrimary,
                                    unfocusedTextColor = colors.textPrimary,
                                    cursorColor = colors.amberBright
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("customer_delivery_address_input")
                            )
                            Text(
                                text = "Saved automatically for your next delivery order",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }

                    // 1-Tap Google Maps Pickup Directions when Self Pickup is selected
                    AnimatedVisibility(visible = orderState.orderType == OrderType.TAKEAWAY) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.bg,
                            border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { openRestaurantDirections(context) }
                                .testTag("pickup_directions_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.amberContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = colors.amberBright,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Pickup from ${BrandInfo.NAME}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = BrandInfo.ADDRESS,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.amber
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Directions,
                                            contentDescription = "Open Google Maps Directions",
                                            tint = colors.onAmber,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Maps",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = colors.onAmber
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Order-level Kitchen / Delivery Note (Optional)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "KITCHEN / DELIVERY NOTE (OPTIONAL)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textSecondary
                        )

                        val notePresets = remember {
                            listOf("Less Spicy", "Extra Mayo/Dip", "Ring Bell", "Call on Arrival")
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            notePresets.forEach { preset ->
                                val isActive = orderState.kitchenNote.contains(preset, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isActive) colors.amberContainer else colors.bg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isActive) colors.amberBright else colors.border
                                    ),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable {
                                            val current = orderState.kitchenNote.trim()
                                            val updated = if (isActive) {
                                                current.split(",")
                                                    .map { it.trim() }
                                                    .filter { it.isNotBlank() && !it.equals(preset, ignoreCase = true) }
                                                    .joinToString(", ")
                                            } else if (current.isBlank()) {
                                                preset
                                            } else {
                                                "$current, $preset"
                                            }
                                            onKitchenNoteChange(updated.take(120))
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = preset,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isActive) colors.amberSoft else colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = orderState.kitchenNote,
                            onValueChange = { if (it.length <= 120) onKitchenNoteChange(it) },
                            placeholder = {
                                Text(
                                    text = "e.g., Less spicy, extra garlic mayo, call at gate...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = null,
                                    tint = colors.amberSoft,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                if (orderState.kitchenNote.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onKitchenNoteChange("") },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear kitchen note",
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.amberBright,
                                unfocusedBorderColor = colors.border,
                                focusedContainerColor = colors.bg,
                                unfocusedContainerColor = colors.bg,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                cursorColor = colors.amberBright
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("customer_kitchen_note_input")
                        )
                    }
                }
            }
        }

        // 3. Payment Method & Place Order CTA
        item(key = "customer_checkout_summary") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = if (colors.isDark) 0.dp else 1.5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "PAYMENT METHOD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaymentMethod.entries.forEach { method ->
                            val selected = method == orderState.paymentMethod
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) colors.amberContainer else colors.bg,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) colors.amberBright else colors.border
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectPaymentMethod(method) }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = method.icon,
                                        contentDescription = method.label,
                                        tint = if (selected) colors.amberSoft else colors.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (method == PaymentMethod.CASH) "Cash" else method.shortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) colors.amberSoft else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.border.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Payable",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                        Text(
                            text = PkrFormatter.formatPkr(orderState.grandTotalPkr),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.amberBright
                        )
                    }

                    Button(
                        onClick = onPlaceOrder,
                        enabled = !orderState.isSubmitting,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("customer_place_order_button")
                    ) {
                        if (orderState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = colors.onAmber
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Placing Your Order...",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Place Order • ${PkrFormatter.formatPkr(orderState.grandTotalPkr)}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerOrdersProfileScreen(
    profile: CustomerProfile?,
    orders: List<LedgerRecord>,
    isRefreshingOrders: Boolean,
    lastSyncedMillis: Long,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onPullToRefreshOrders: () -> Unit,
    onSilentPollOrders: () -> Unit,
    onOrderClick: (LedgerRecord) -> Unit,
    onReorderClick: (LedgerRecord) -> Unit,
    onBrowseMenu: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EneTheme.colors
    val context = LocalContext.current

    val activeOrders = remember(orders) { orders.filter { it.isActiveOrder } }
    val historyOrders = remember(orders) { orders.filter { it.isHistoryOrder } }

    var selectedSubTab by rememberSaveable {
        mutableStateOf(
            if (activeOrders.isNotEmpty() || historyOrders.isEmpty()) OrdersSubTab.TRACK
            else OrdersSubTab.HISTORY
        )
    }
    var accountExpanded by rememberSaveable { mutableStateOf(false) }

    // Auto-switch to Track whenever a brand-new active order arrives and History was previously empty
    var lastActiveCount by remember { mutableStateOf(activeOrders.size) }
    LaunchedEffect(activeOrders.size) {
        if (activeOrders.size > lastActiveCount) {
            selectedSubTab = OrdersSubTab.TRACK
        }
        lastActiveCount = activeOrders.size
    }

    // Live auto-poll every 15 seconds while viewing active orders in Track
    LaunchedEffect(selectedSubTab, activeOrders.isNotEmpty()) {
        if (selectedSubTab == OrdersSubTab.TRACK && activeOrders.isNotEmpty()) {
            while (true) {
                delay(15_000L)
                onSilentPollOrders()
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshingOrders,
        onRefresh = onPullToRefreshOrders,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Compact Customer Profile Header (tap to expand Account, Directions, Theme & Sign Out)
            item(key = "customer_profile_card") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    shadowElevation = if (colors.isDark) 0.dp else 1.5.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { accountExpanded = !accountExpanded }
                                .testTag("profile_expand_toggle")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(colors.amberContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                val initials = profile?.name
                                    ?.split(" ")
                                    ?.take(2)
                                    ?.mapNotNull { it.firstOrNull()?.uppercaseChar() }
                                    ?.joinToString("")
                                    ?.ifBlank { "EN" } ?: "EN"
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = colors.amberBright
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.name ?: "Guest Customer",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudDone,
                                        contentDescription = null,
                                        tint = colors.emerald,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    val customerId = profile?.customerId.orEmpty()
                                    val phoneVal = profile?.phone.orEmpty()
                                    val subLabel = buildString {
                                        if (customerId.isNotBlank()) append(customerId)
                                        if (customerId.isNotBlank() && phoneVal.isNotBlank()) append(" • ")
                                        if (phoneVal.isNotBlank()) append(phoneVal)
                                        if (isBlank()) append("Eat & Earn Member")
                                    }
                                    Text(
                                        text = subLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            IconButton(
                                onClick = { accountExpanded = !accountExpanded },
                                modifier = Modifier.testTag("profile_expand_icon")
                            ) {
                                Icon(
                                    imageVector = if (accountExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (accountExpanded) "Hide account details" else "Show account details",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = accountExpanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                HorizontalDivider(color = colors.border.copy(alpha = 0.6f))

                                val emailValue = profile?.email.orEmpty()
                                if (emailValue.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Email,
                                            contentDescription = null,
                                            tint = colors.amberSoft,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = emailValue,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                }

                                // 1-Tap Google Maps Directions Row
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.bg,
                                    border = BorderStroke(1.dp, colors.border.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { openRestaurantDirections(context) }
                                        .testTag("profile_directions_button")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Directions,
                                                contentDescription = null,
                                                tint = colors.amberBright,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "Restaurant Directions",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = colors.textPrimary
                                                )
                                                Text(
                                                    text = "Samundri Road, Hari Singh Pul",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.textSecondary
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Open Maps",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colors.amberSoft
                                        )
                                    }
                                }

                                // Dual Theme Switcher Row
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.bg,
                                    border = BorderStroke(1.dp, colors.border.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onToggleTheme)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                                contentDescription = null,
                                                tint = colors.amberBright,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "App Theme",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = colors.textPrimary
                                                )
                                                Text(
                                                    text = if (isDarkTheme) "Dark Mode Active" else "Light Mode Active",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.textSecondary
                                                )
                                            }
                                        }
                                        Switch(
                                            checked = isDarkTheme,
                                            onCheckedChange = { onToggleTheme() },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = colors.onAmber,
                                                checkedTrackColor = colors.amber,
                                                uncheckedThumbColor = colors.amberBright,
                                                uncheckedTrackColor = colors.surfaceElevated,
                                                uncheckedBorderColor = colors.border
                                            ),
                                            modifier = Modifier.testTag("profile_theme_switch")
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = onLogout,
                                    border = BorderStroke(1.dp, colors.coral.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("customer_logout_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                                        contentDescription = null,
                                        tint = colors.coral,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sign Out", color = colors.coral, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Track & History Segmented Switcher
            item(key = "orders_segmented_tabs") {
                OrdersSegmentedTabs(
                    selectedTab = selectedSubTab,
                    activeCount = activeOrders.size,
                    historyCount = historyOrders.size,
                    onSelectTab = { selectedSubTab = it }
                )
            }

            // 3. Live Sync Header Bar with Manual Refresh Action
            item(key = "orders_status_sync_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedSubTab == OrdersSubTab.TRACK) {
                                "LIVE ORDER TRACKING"
                            } else {
                                "DELIVERED & PAST ORDERS"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textSecondary
                        )
                        val syncSubtitle = if (lastSyncedMillis > 0L) {
                            "Synced at ${PkrFormatter.formatTimeOnly(lastSyncedMillis)} • Pull down to refresh"
                        } else {
                            "Pull down to check latest kitchen status"
                        }
                        Text(
                            text = syncSubtitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = colors.textMuted
                        )
                    }

                    IconButton(
                        onClick = onPullToRefreshOrders,
                        modifier = Modifier.testTag("refresh_order_status_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh live order status",
                            tint = colors.amberBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 4. Content for Selected Tab (Track vs History)
            if (selectedSubTab == OrdersSubTab.TRACK) {
                if (activeOrders.isEmpty()) {
                    item(key = "empty_track_orders") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(colors.amberContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalShipping,
                                        contentDescription = null,
                                        tint = colors.amberBright,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = "No active orders right now",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Place an order to track it live from our kitchen until Eat & Earn marks it Delivered.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onBrowseMenu,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.amber,
                                        contentColor = colors.onAmber
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("track_empty_browse_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestaurantMenu,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Order Now", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                } else {
                    items(activeOrders, key = { "track_${it.id}" }) { order ->
                        LiveOrderTrackingCard(
                            order = order,
                            onViewReceipt = { onOrderClick(order) }
                        )
                    }
                }
            } else {
                if (historyOrders.isEmpty()) {
                    item(key = "empty_history_orders") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = colors.amberSoft,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = "No past orders yet",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Once Eat & Earn marks your order Delivered or Cancelled, it moves here for 1-tap Reorder and Receipt viewing.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(historyOrders, key = { "history_${it.id}" }) { order ->
                        OrderHistoryCard(
                            order = order,
                            onViewReceipt = { onOrderClick(order) },
                            onReorderClick = { onReorderClick(order) }
                        )
                    }
                }
            }
        }
    }
}
