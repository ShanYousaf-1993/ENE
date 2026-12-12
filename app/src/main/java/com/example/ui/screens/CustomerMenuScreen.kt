package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BrandInfo
import com.example.model.CustomerProfile
import com.example.model.MenuCategory
import com.example.model.MenuItem
import com.example.model.PkrFormatter
import com.example.model.PriceVariant
import com.example.ui.components.ItemDetailDialog
import com.example.ui.components.MenuItemPhoto
import com.example.ui.components.OfficialFlyersDialog
import com.example.ui.components.openRestaurantContact
import com.example.ui.theme.BrandAmberSoft
import com.example.ui.theme.EneTheme
import com.example.ui.theme.JetBrainsMono
import com.example.viewmodel.CustomerOrderUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerMenuScreen(
    profile: CustomerProfile?,
    menuItems: List<MenuItem>,
    orderState: CustomerOrderUiState,
    isRefreshing: Boolean,
    onPullToRefresh: () -> Unit,
    onSelectCategory: (MenuCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAddMenuItem: (MenuItem, PriceVariant?, Int, String, String) -> Unit,
    onIncrementItem: (String) -> Unit,
    onDecrementItem: (String) -> Unit,
    onGoToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EneTheme.colors
    val context = LocalContext.current

    val qtyMap = remember(orderState.cartItems) {
        orderState.cartItems.associate { it.id to it.quantity }
    }

    val dealsList = remember(menuItems) {
        menuItems.filter { it.isDeal || it.category == MenuCategory.DEALS }
    }

    val filteredMenu = remember(menuItems, orderState.selectedCategory, orderState.searchQuery) {
        val q = orderState.searchQuery.trim().lowercase()
        menuItems.filter { item ->
            val catOk = when (orderState.selectedCategory) {
                MenuCategory.ALL -> !item.isDeal
                else -> item.category == orderState.selectedCategory
            }
            val queryOk = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.category.label.lowercase().contains(q) ||
                item.tag.lowercase().contains(q)
            if (q.isNotEmpty()) queryOk else catOk
        }
    }

    var showFlyersDialog by remember { mutableStateOf(false) }
    var selectedDetailItem by remember { mutableStateOf<MenuItem?>(null) }

    val bottomPadding = if (orderState.cartItems.isNotEmpty()) 104.dp else 28.dp

    Box(modifier = modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onPullToRefresh,
            modifier = Modifier
                .fillMaxSize()
                .testTag("customer_menu_pull_refresh")
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            // 1. Clean Full-Width Fast-Food Hero Banner + Bottom-Only Dark Overlay Panel
            item(key = "customer_hero_banner") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF090A0E),
                    border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.55f)),
                    shadowElevation = if (colors.isDark) 0.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Unobstructed full-width food artwork (Wraps, Pasta, Sauces, Burger, Pizza & Fries)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ene_feast_hero_1796989896270),
                                contentDescription = "ENE Eat N Earn Fast Food Feast — Wraps, Pasta, Sauces, Zinger Burger, Pizza & Fries",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Soft bottom edge blend only (upper and left food artwork stays 100% bright & clear)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0xFF090A0E)
                                            )
                                        )
                                    )
                            )
                        }

                        // Bottom dark area covering ONLY the greeting, slogan, and single Paper Menu | Phone row
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF090A0E))
                                .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val firstName = profile?.name?.substringBefore(" ")?.ifBlank { "Friend" } ?: "Friend"
                            Text(
                                text = "Salam, $firstName!",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFFF8FAFC),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = BrandInfo.FOOTER_SLOGAN,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrandAmberSoft,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Single horizontal action row: Paper Menu on left, Phone parallel on right
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.amber,
                                    modifier = Modifier
                                        .height(40.dp)
                                        .testTag("customer_view_flyers_button")
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { showFlyersDialog = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = "Open Paper Menu",
                                            tint = colors.onAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Paper Menu",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = colors.onAmber,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFF171A21),
                                    border = BorderStroke(1.dp, BrandAmberSoft.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .height(40.dp)
                                        .testTag("hero_phone_contact_button")
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { openRestaurantContact(context) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Phone,
                                            contentDescription = "Call or WhatsApp Eat & Earn",
                                            tint = BrandAmberSoft,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = BrandInfo.PHONE,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color(0xFFF8FAFC),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Quick Search Bar with prominent Clear (X) button
            item(key = "customer_search") {
                OutlinedTextField(
                    value = orderState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "Search food or deals...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = colors.amberSoft,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (orderState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("customer_search_clear_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.amberBright,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.surface,
                        unfocusedContainerColor = colors.surface,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        cursorColor = colors.amberBright
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("customer_menu_search")
                )
            }

            // 3. Hot Deals Carousel (Hidden when searching specifically)
            if (dealsList.isNotEmpty() && orderState.searchQuery.isBlank() && orderState.selectedCategory != MenuCategory.DEALS) {
                item(key = "hot_deals_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = colors.amberBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "ENE SPECIAL DEALS (${dealsList.size})",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colors.amberSoft
                            )
                        }
                        Text(
                            text = "Tap any deal →",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                    }
                }

                item(key = "hot_deals_carousel") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(dealsList, key = { it.id }) { deal ->
                            HotDealItemCard(
                                deal = deal,
                                quantityInCart = qtyMap[deal.id] ?: 0,
                                onCardClick = { selectedDetailItem = deal },
                                onAddDeal = { onAddMenuItem(deal, null, 1, "", "") },
                                onIncrementDeal = { onIncrementItem(deal.id) },
                                onDecrementDeal = { onDecrementItem(deal.id) }
                            )
                        }
                    }
                }
            }

            // 4. Category Filter Chips (Cleanly fitted without mid-word clipping)
            item(key = "menu_categories") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (orderState.searchQuery.isNotBlank()) "SEARCH RESULTS" else "MENU CATEGORIES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(MenuCategory.entries, key = { it.name }) { category ->
                            val isSelected = category == orderState.selectedCategory
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) colors.amber else colors.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) colors.amberBright else colors.border
                                ),
                                modifier = Modifier
                                    .height(42.dp)
                                    .testTag("customer_cat_${category.name.lowercase()}")
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onSelectCategory(category) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 15.dp)
                                ) {
                                    Text(
                                        text = category.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                        ),
                                        color = if (isSelected) colors.onAmber else colors.textSecondary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Filtered Menu Items (Tap card for full Item Detail Popup, or quick-add / stepper directly)
            if (filteredMenu.isEmpty()) {
                item(key = "empty_search") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("No items found", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text("Try another category or search term.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        }
                    }
                }
            } else {
                items(filteredMenu, key = { it.id }) { item ->
                    CustomerMenuItemCard(
                        item = item,
                        qtyMap = qtyMap,
                        onCardClick = { selectedDetailItem = item },
                        onAdd = { variant -> onAddMenuItem(item, variant, 1, "", "") },
                        onIncrement = onIncrementItem,
                        onDecrement = onDecrementItem,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            }
        }

        // Sticky Floating "View Cart" Dock
        AnimatedVisibility(
            visible = orderState.cartItems.isNotEmpty(),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.amber,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("customer_sticky_view_cart_button")
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onGoToCart)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.onAmber
                        ) {
                            Text(
                                text = "${orderState.totalItemCount}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = BrandAmberSoft,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = "View Cart & Order",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.onAmber
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = PkrFormatter.formatPkr(orderState.grandTotalPkr),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.onAmber
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Go to cart",
                            tint = colors.onAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (showFlyersDialog) {
        OfficialFlyersDialog(
            menuItems = menuItems,
            onSelectItem = { selectedDetailItem = it },
            onDismiss = { showFlyersDialog = false }
        )
    }

    selectedDetailItem?.let { detailItem ->
        ItemDetailDialog(
            item = detailItem,
            qtyMap = qtyMap,
            onAddToCart = onAddMenuItem,
            onIncrementItem = onIncrementItem,
            onDecrementItem = onDecrementItem,
            onDismiss = { selectedDetailItem = null }
        )
    }
}

@Composable
private fun HotDealItemCard(
    deal: MenuItem,
    quantityInCart: Int,
    onCardClick: () -> Unit,
    onAddDeal: () -> Unit,
    onIncrementDeal: () -> Unit,
    onDecrementDeal: () -> Unit
) {
    val colors = EneTheme.colors

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(
            width = if (quantityInCart > 0) 1.5.dp else 1.dp,
            color = if (quantityInCart > 0) colors.amberBright else deal.accentColor.copy(alpha = 0.5f)
        ),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp,
        modifier = Modifier
            .width(282.dp)
            .testTag("deal_card_${deal.id}")
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onCardClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            deal.accentColor.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                            colors.surface
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = deal.accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.14f)
                ) {
                    Text(
                        text = deal.tag.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = colors.amberSoft,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "Details",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textMuted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalAlignment = Alignment.Top
            ) {
                MenuItemPhoto(
                    item = deal,
                    size = 64.dp,
                    cornerRadius = 14.dp,
                    borderColor = if (quantityInCart > 0) {
                        colors.amberBright
                    } else {
                        deal.accentColor.copy(alpha = 0.55f)
                    }
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = deal.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = deal.description,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                        color = colors.textSecondary,
                        maxLines = 3,
                        minLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = PkrFormatter.formatRs(deal.pricePkr),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.amberBright
                )

                if (quantityInCart == 0) {
                    Button(
                        onClick = onAddDeal,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("add_deal_${deal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Add Deal",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("deal_minus_${deal.id}")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onDecrementDeal)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Remove one ${deal.name}",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "$quantityInCart",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.textPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.amber,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("deal_plus_${deal.id}")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onIncrementDeal)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add one ${deal.name}",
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomerMenuItemCard(
    item: MenuItem,
    qtyMap: Map<String, Int>,
    onCardClick: () -> Unit,
    onAdd: (PriceVariant?) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EneTheme.colors
    val variants = item.variants
    val singleQty = qtyMap[item.id] ?: 0
    val totalQty = if (variants.isEmpty()) singleQty else variants.sumOf { qtyMap["${item.id}_${it.label}"] ?: 0 }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(
            width = if (totalQty > 0) 1.5.dp else 1.dp,
            color = if (totalQty > 0) colors.amberBright else colors.border
        ),
        shadowElevation = if (colors.isDark) 0.dp else 1.5.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("menu_item_card_${item.id}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuItemPhoto(
                    item = item,
                    size = 64.dp,
                    cornerRadius = 14.dp,
                    borderColor = if (totalQty > 0) {
                        colors.amberBright.copy(alpha = 0.85f)
                    } else {
                        colors.border
                    }
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (item.tag.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.surfaceElevated
                        ) {
                            Text(
                                text = item.tag,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = colors.textSecondary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (item.description.isNotBlank()) {
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = colors.textSecondary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (variants.isEmpty()) {
                        Text(
                            text = PkrFormatter.formatRs(item.pricePkr),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.amberSoft
                        )
                    }
                }

                // Single-price Add / Stepper (- [qty] +)
                if (variants.isEmpty()) {
                    if (singleQty == 0) {
                        Button(
                            onClick = { onAdd(null) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.amberContainer,
                                contentColor = colors.amberSoft
                            ),
                            border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("customer_add_${item.id}")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add ${item.name}", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceElevated,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("customer_minus_${item.id}")
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onDecrement(item.id) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Remove one", tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = "$singleQty",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colors.textPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.amber,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("customer_plus_${item.id}")
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onIncrement(item.id) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add one", tint = colors.onAmber, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Multi-Size Selector Pills (S / M / L / XL / F1 / F2) with inline - / + when in cart
            if (variants.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    variants.forEach { variant ->
                        val vKey = "${item.id}_${variant.label}"
                        val vQty = qtyMap[vKey] ?: 0
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (vQty > 0) colors.amber else colors.bg,
                            border = BorderStroke(
                                1.dp,
                                if (vQty > 0) colors.amberBright else colors.border
                            ),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("customer_variant_${item.id}_${variant.label}")
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onAdd(variant) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = variant.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (vQty > 0) colors.onAmber else colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "Rs.${variant.pricePkr}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                    color = if (vQty > 0) colors.onAmber else colors.amberSoft,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (vQty > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(colors.onAmber.copy(alpha = 0.18f))
                                            .clickable { onDecrement(vKey) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Decrease ${variant.label}",
                                            tint = colors.onAmber,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = "$vQty",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = colors.onAmber
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(colors.onAmber.copy(alpha = 0.18f))
                                            .clickable { onIncrement(vKey) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Increase ${variant.label}",
                                            tint = colors.onAmber,
                                            modifier = Modifier.size(14.dp)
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
