package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Discount
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.CartItem
import com.example.model.MenuCategory
import com.example.model.MenuItem
import com.example.model.OrderType
import com.example.model.PaymentMethod
import com.example.model.PkrFormatter
import com.example.model.PriceVariant
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandAmberBright
import com.example.ui.theme.BrandAmberContainer
import com.example.ui.theme.BrandAmberSoft
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldSale
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.PosUiState
import kotlinx.coroutines.launch

@Composable
fun PosScreen(
    state: PosUiState,
    menuItems: List<MenuItem>,
    onSelectOrderType: (OrderType) -> Unit,
    onSelectCategory: (MenuCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onTableNumberChange: (String) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onCustomerPhoneChange: (String) -> Unit,
    onDeliveryAddressChange: (String) -> Unit,
    onAddMenuItem: (MenuItem, PriceVariant?) -> Unit,
    onAddCustomItem: (String, Long) -> Unit,
    onIncrementItem: (String) -> Unit,
    onDecrementItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onDiscountChange: (String) -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onSubmitOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCustomItemDialog by remember { mutableStateOf(false) }
    var variantPickerItem by remember { mutableStateOf<MenuItem?>(null) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val filteredMenu = remember(menuItems, state.selectedCategory, state.searchQuery) {
        val q = state.searchQuery.trim().lowercase()
        menuItems.filter { item ->
            val catMatch = state.selectedCategory == MenuCategory.ALL || item.category == state.selectedCategory
            val qMatch = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.tag.lowercase().contains(q) ||
                item.category.label.lowercase().contains(q)
            if (q.isNotEmpty()) qMatch else catMatch
        }
    }

    val qtyByBaseItem = remember(state.cartItems) {
        val map = mutableMapOf<String, Int>()
        state.cartItems.forEach { ci ->
            val baseKey = ci.id.substringBeforeLast("_")
            map[ci.id] = (map[ci.id] ?: 0) + ci.quantity
            if (baseKey != ci.id) {
                map[baseKey] = (map[baseKey] ?: 0) + ci.quantity
            }
        }
        map
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val gridColumns = if (maxWidth >= 680.dp) 4 else 2
        val bottomPadding = if (state.cartItems.isNotEmpty()) 112.dp else 28.dp

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Order Type Segmented Toggle
            item(key = "order_type_toggle") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel(title = "ORDER TYPE")
                    OrderTypeSegmentedBar(
                        selected = state.orderType,
                        onSelect = onSelectOrderType
                    )
                }
            }

            // 2. Table No. / Customer Info
            item(key = "customer_info") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (state.orderType == OrderType.DINE_IN) {
                                PosCompactInput(
                                    value = state.tableNumber,
                                    onValueChange = onTableNumberChange,
                                    label = "Table No.",
                                    placeholder = "e.g. 04",
                                    leadingIcon = Icons.Rounded.TableRestaurant,
                                    modifier = Modifier
                                        .weight(0.75f)
                                        .testTag("table_number_input")
                                )
                            }
                            PosCompactInput(
                                value = state.customerName,
                                onValueChange = onCustomerNameChange,
                                label = "Customer Name",
                                placeholder = "Optional",
                                leadingIcon = Icons.Rounded.Person,
                                modifier = Modifier
                                    .weight(1.25f)
                                    .testTag("customer_name_input")
                            )
                        }
                        PosCompactInput(
                            value = state.customerPhone,
                            onValueChange = onCustomerPhoneChange,
                            label = "Phone Number (WhatsApp / Delivery)",
                            placeholder = "03XX-XXXXXXX (Optional)",
                            leadingIcon = Icons.Rounded.Phone,
                            keyboardType = KeyboardType.Phone,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("customer_phone_input")
                        )
                        AnimatedVisibility(visible = state.orderType == OrderType.DELIVERY) {
                            PosCompactInput(
                                value = state.deliveryAddress,
                                onValueChange = onDeliveryAddressChange,
                                label = "Delivery Address (Faisalabad)",
                                placeholder = "House / Street / Block (Optional)",
                                leadingIcon = Icons.Rounded.LocationOn,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("delivery_address_input")
                            )
                        }
                    }
                }
            }

            // 3. Menu Header + Custom Item Button + Search + Category Filter Chips
            item(key = "menu_controls") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionLabel(title = "ENE MENU & DEALS (${filteredMenu.size})")
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BrandAmberContainer,
                            border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .testTag("add_custom_item_button")
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showCustomItemDialog = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddCircleOutline,
                                    contentDescription = "Add custom menu item",
                                    tint = BrandAmberSoft,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Custom Item",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandAmberSoft
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search Pizza, Burger, Deal, Shawarma...", color = TextMuted) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = BrandAmberSoft, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandAmberBright,
                            unfocusedBorderColor = DarkBorder,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pos_menu_search")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MenuCategory.entries) { category ->
                            val isSelected = category == state.selectedCategory
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) BrandAmber else DarkSurface,
                                border = BorderStroke(1.dp, if (isSelected) BrandAmberBright else DarkBorder),
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onSelectCategory(category) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 13.dp)
                                ) {
                                    Text(
                                        text = category.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                        ),
                                        color = if (isSelected) Color(0xFF1F1202) else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Quick-Select Menu Grid
            val rows = filteredMenu.chunked(gridColumns)
            items(rows.size, key = { idx -> "pos_row_$idx" }) { rowIdx ->
                val rowItems = rows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { item ->
                        MenuGridCard(
                            item = item,
                            quantityInCart = qtyByBaseItem[item.id] ?: 0,
                            onClick = {
                                if (item.variants.size > 1) {
                                    variantPickerItem = item
                                } else {
                                    onAddMenuItem(item, item.variants.firstOrNull())
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(gridColumns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // 5. Cart Summary & Checkout Card
            item(key = "cart_checkout_card") {
                CartAndCheckoutCard(
                    state = state,
                    onIncrementItem = onIncrementItem,
                    onDecrementItem = onDecrementItem,
                    onClearCart = onClearCart,
                    onDiscountChange = onDiscountChange,
                    onSelectPaymentMethod = onSelectPaymentMethod,
                    onSubmitOrder = onSubmitOrder
                )
            }
        }

        // Always-visible Sticky Checkout Bar as soon as an item is added
        AnimatedVisibility(
            visible = state.cartItems.isNotEmpty(),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1E293B),
                border = BorderStroke(1.5.dp, BrandAmberBright),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                coroutineScope.launch {
                                    val lastIndex = listState.layoutInfo.totalItemsCount - 1
                                    if (lastIndex >= 0) listState.animateScrollToItem(lastIndex)
                                }
                            }
                            .padding(vertical = 2.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = "${state.totalItemCount} ${if (state.totalItemCount == 1) "item" else "items"} • ${state.orderType.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandAmberSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = PkrFormatter.formatPkr(state.grandTotalPkr),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = TextPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = "Tap to edit discount/payment",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = onSubmitOrder,
                        enabled = !state.isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandAmber,
                            contentColor = Color(0xFF1F1202)
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("sticky_confirm_order_button")
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF1F1202)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Confirm Order",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                }
            }
        }
    }

    // Size Picker Dialog for Pizzas / Pastas / Fries / Cheese Sticks
    variantPickerItem?.let { item ->
        Dialog(onDismissRequest = { variantPickerItem = null }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Select Size — ${item.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    if (item.description.isNotBlank()) {
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    item.variants.forEach { variant ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DarkSlateBg,
                            border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onAddMenuItem(item, variant)
                                    variantPickerItem = null
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = variant.label,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = PkrFormatter.formatPkr(variant.pricePkr),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = BrandAmberBright
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { variantPickerItem = null },
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            }
        }
    }

    if (showCustomItemDialog) {
        AddCustomItemDialog(
            onDismiss = { showCustomItemDialog = false },
            onConfirm = { name, price ->
                onAddCustomItem(name, price)
                showCustomItemDialog = false
            }
        )
    }
}

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold
        ),
        color = TextSecondary
    )
}

@Composable
private fun OrderTypeSegmentedBar(
    selected: OrderType,
    onSelect: (OrderType) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OrderType.entries.forEach { type ->
                val isSelected = type == selected
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) BrandAmber else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("order_type_${type.name.lowercase()}")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(type) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = type.icon,
                            contentDescription = type.label,
                            tint = if (isSelected) Color(0xFF1F1202) else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = if (isSelected) Color(0xFF1F1202) else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PosCompactInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        placeholder = { Text(placeholder, color = TextMuted) },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = BrandAmberSoft,
                modifier = Modifier.size(18.dp)
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BrandAmberBright,
            unfocusedBorderColor = DarkBorder,
            focusedLabelColor = BrandAmberSoft,
            unfocusedLabelColor = TextSecondary,
            focusedContainerColor = DarkSlateBg,
            unfocusedContainerColor = DarkSlateBg,
            cursorColor = BrandAmberBright,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
        ),
        modifier = modifier
    )
}

@Composable
private fun MenuGridCard(
    item: MenuItem,
    quantityInCart: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isInCart = quantityInCart > 0

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isInCart) Color(0xFF282016) else DarkSurface,
        border = BorderStroke(
            width = if (isInCart) 1.5.dp else 1.dp,
            color = if (isInCart) BrandAmberBright else DarkBorder
        ),
        modifier = modifier
            .testTag("menu_item_${item.id}")
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(item.accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.name,
                        tint = item.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (isInCart) {
                    Surface(shape = CircleShape, color = BrandAmberBright) {
                        Text(
                            text = "x$quantityInCart",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = Color(0xFF1F1202),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Surface(shape = RoundedCornerShape(8.dp), color = DarkSurfaceElevated) {
                        Text(
                            text = if (item.variants.size > 1) "${item.variants.size} Sizes" else item.tag,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = TextSecondary,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.displayPriceRange,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = BrandAmberSoft,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CartAndCheckoutCard(
    state: PosUiState,
    onIncrementItem: (String) -> Unit,
    onDecrementItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onDiscountChange: (String) -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onSubmitOrder: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = BrandAmberSoft, modifier = Modifier.size(20.dp))
                    Text("Order Summary", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    if (state.totalItemCount > 0) {
                        Surface(shape = CircleShape, color = BrandAmberContainer) {
                            Text(
                                text = "${state.totalItemCount} items",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandAmberSoft,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                if (state.cartItems.isNotEmpty()) {
                    TextButton(onClick = onClearCart, modifier = Modifier.testTag("clear_cart_button")) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear cart", tint = CoralExpense, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear", color = CoralExpense, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (state.cartItems.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSlateBg,
                    border = BorderStroke(1.dp, DarkBorder.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Tap items above to start an order", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                        Text("Or use '+ Custom Item' for special kitchen orders", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.cartItems.forEach { cartItem ->
                        CartLineItemRow(
                            item = cartItem,
                            onDecrement = { onDecrementItem(cartItem.id) },
                            onIncrement = { onIncrementItem(cartItem.id) }
                        )
                    }
                }

                HorizontalDivider(color = DarkBorder.copy(alpha = 0.7f))

                OutlinedTextField(
                    value = state.discountInput,
                    onValueChange = onDiscountChange,
                    label = { Text("Discount (PKR)") },
                    placeholder = { Text("0", color = TextMuted) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Discount, contentDescription = null, tint = BrandAmberSoft, modifier = Modifier.size(18.dp))
                    },
                    prefix = {
                        Text("PKR ", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono), color = TextSecondary)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandAmberBright,
                        unfocusedBorderColor = DarkBorder,
                        focusedLabelColor = BrandAmberSoft,
                        unfocusedLabelColor = TextSecondary,
                        focusedContainerColor = DarkSlateBg,
                        unfocusedContainerColor = DarkSlateBg,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discount_pkr_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel(title = "PAYMENT METHOD")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaymentMethod.entries.forEach { method ->
                            val isSelected = method == state.paymentMethod
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) BrandAmberContainer else DarkSlateBg,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) BrandAmberBright else DarkBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("payment_method_${method.name.lowercase()}")
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectPaymentMethod(method) }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = method.icon,
                                        contentDescription = method.label,
                                        tint = if (isSelected) BrandAmberSoft else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = method.shortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) BrandAmberSoft else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    Text("Selected: ${state.paymentMethod.label}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSlateBg,
                    border = BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(
                                text = PkrFormatter.formatPkr(state.subtotalPkr),
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                                color = TextPrimary
                            )
                        }
                        AnimatedVisibility(visible = state.appliedDiscountPkr > 0L) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Discount", style = MaterialTheme.typography.bodyMedium, color = EmeraldSale)
                                Text(
                                    text = "- ${PkrFormatter.formatPkr(state.appliedDiscountPkr)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                                    color = EmeraldSale
                                )
                            }
                        }
                        HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Grand Total", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text(
                                text = PkrFormatter.formatPkr(state.grandTotalPkr),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = BrandAmberBright,
                                modifier = Modifier.testTag("grand_total_pkr")
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onSubmitOrder,
                enabled = state.cartItems.isNotEmpty() && !state.isSubmitting,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandAmber,
                    contentColor = Color(0xFF1F1202),
                    disabledContainerColor = DarkSurfaceElevated,
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("save_print_receipt_button")
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = Color(0xFF1F1202))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Saving to Google Sheets...", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                } else {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Confirm Order & Print/Share Receipt",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CartLineItemRow(
    item: CartItem,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkSlateBg,
        border = BorderStroke(1.dp, DarkBorder.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${PkrFormatter.formatRs(item.unitPricePkr)} × ${item.quantity} = ${PkrFormatter.formatPkr(item.lineTotal)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                    color = BrandAmberSoft
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("qty_minus_${item.id}")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onDecrement)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity of ${item.name}", tint = TextPrimary, modifier = Modifier.size(20.dp))
                    }
                }

                Text(
                    text = "${item.quantity}",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandAmber,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("qty_plus_${item.id}")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onIncrement)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase quantity of ${item.name}", tint = Color(0xFF1F1202), modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AddCustomItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = DarkSurface,
            border = BorderStroke(1.dp, DarkBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Add Custom Order Item", style = MaterialTheme.typography.titleLarge, color = TextPrimary)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    placeholder = { Text("e.g., Extra Cheese / Custom Platter", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandAmberBright,
                        unfocusedBorderColor = DarkBorder,
                        focusedLabelColor = BrandAmberSoft,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_item_name_input")
                )

                OutlinedTextField(
                    value = priceInput,
                    onValueChange = { priceInput = it.filter { ch -> ch.isDigit() }.take(7) },
                    label = { Text("Price (PKR)") },
                    placeholder = { Text("e.g., 750", color = TextMuted) },
                    prefix = {
                        Text("PKR ", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono), color = TextSecondary)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandAmberBright,
                        unfocusedBorderColor = DarkBorder,
                        focusedLabelColor = BrandAmberSoft,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_item_price_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            val price = priceInput.toLongOrNull() ?: 0L
                            onConfirm(name, price)
                        },
                        enabled = name.isNotBlank() && (priceInput.toLongOrNull() ?: 0L) > 0L,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandAmber, contentColor = Color(0xFF1F1202)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("confirm_custom_item_button")
                    ) {
                        Text("Add Item", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
