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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.BrandInfo
import com.example.model.CustomerProfile
import com.example.model.MenuCategory
import com.example.model.MenuItem
import com.example.model.PkrFormatter
import com.example.model.PriceVariant
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandAmberBright
import com.example.ui.theme.BrandAmberContainer
import com.example.ui.theme.BrandAmberSoft
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSlateDeep
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.CustomerOrderUiState

@Composable
fun CustomerMenuScreen(
    profile: CustomerProfile?,
    menuItems: List<MenuItem>,
    orderState: CustomerOrderUiState,
    onSelectCategory: (MenuCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAddMenuItem: (MenuItem, PriceVariant?) -> Unit,
    onIncrementItem: (String) -> Unit,
    onDecrementItem: (String) -> Unit,
    onGoToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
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

    val bottomPadding = if (orderState.cartItems.isNotEmpty()) 104.dp else 28.dp

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Official ENE Brand Hero Card (Logo + "Quality is our Priority" + "A Slice of Happiness in Every Bite!")
            item(key = "customer_hero_banner") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF0A0B0E),
                    border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(195.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ene_official_quality),
                                contentDescription = "ENE Eat N Earn — Quality is our Priority",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF090A0E).copy(alpha = 0.94f),
                                                Color(0xFF090A0E).copy(alpha = 0.52f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_ene_official_logo),
                                        contentDescription = "ENE Eat N Earn Official Logo",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .height(62.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = BrandAmber,
                                        modifier = Modifier
                                            .testTag("customer_view_flyers_button")
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { showFlyersDialog = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MenuBook,
                                                contentDescription = null,
                                                tint = Color(0xFF1F1202),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Paper Menu",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = Color(0xFF1F1202)
                                            )
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    val firstName = profile?.name?.substringBefore(" ")?.ifBlank { "Friend" } ?: "Friend"
                                    Text(
                                        text = "Salam, $firstName!",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = BrandInfo.FOOTER_SLOGAN,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BrandAmberSoft
                                    )
                                }
                            }
                        }

                        // Official Delivery & Address Footer Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkSurface)
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = BrandInfo.SHORT_ADDRESS,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Phone,
                                    contentDescription = null,
                                    tint = BrandAmberSoft,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = BrandInfo.PHONE,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = BrandAmberSoft
                                )
                            }
                        }
                    }
                }
            }

            // 2. Quick Search Bar
            item(key = "customer_search") {
                OutlinedTextField(
                    value = orderState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search Pizza, Zinger, Shawarma, Pasta, Deals...", color = TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = BrandAmberSoft,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (orderState.searchQuery.isNotEmpty()) {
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
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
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
                                tint = BrandAmberBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "ENE SPECIAL DEALS (${dealsList.size})",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = BrandAmberSoft
                            )
                        }
                        Text(
                            text = "Swipe →",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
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
                                onAddDeal = { onAddMenuItem(deal, null) }
                            )
                        }
                    }
                }
            }

            // 4. Category Filter Chips
            item(key = "menu_categories") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (orderState.searchQuery.isNotBlank()) "SEARCH RESULTS" else "MENU CATEGORIES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(MenuCategory.entries) { category ->
                            val isSelected = category == orderState.selectedCategory
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) BrandAmber else DarkSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) BrandAmberBright else DarkBorder
                                ),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("customer_cat_${category.name.lowercase()}")
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onSelectCategory(category) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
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

            // 5. Filtered Menu Items (Supports both Single Price & Multi-Size S/M/L/XL/F1/F2)
            if (filteredMenu.isEmpty()) {
                item(key = "empty_search") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DarkSurface,
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("No items found", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Try another category or search term.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            } else {
                items(filteredMenu, key = { it.id }) { item ->
                    CustomerMenuItemCard(
                        item = item,
                        qtyMap = qtyMap,
                        onAdd = { variant -> onAddMenuItem(item, variant) },
                        onIncrement = onIncrementItem,
                        onDecrement = onDecrementItem,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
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
                color = BrandAmber,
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
                            color = Color(0xFF1F1202)
                        ) {
                            Text(
                                text = "${orderState.totalItemCount}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = BrandAmberBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = "View Cart & Order",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF1F1202)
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
                            color = Color(0xFF1F1202)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Go to cart",
                            tint = Color(0xFF1F1202),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (showFlyersDialog) {
        OfficialFlyersDialog(onDismiss = { showFlyersDialog = false })
    }
}

@Composable
private fun HotDealItemCard(
    deal: MenuItem,
    quantityInCart: Int,
    onAddDeal: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DarkSurface,
        border = BorderStroke(
            width = if (quantityInCart > 0) 1.5.dp else 1.dp,
            color = if (quantityInCart > 0) BrandAmberBright else deal.accentColor.copy(alpha = 0.5f)
        ),
        modifier = Modifier.width(262.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            deal.accentColor.copy(alpha = 0.16f),
                            DarkSurface
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = deal.accentColor.copy(alpha = 0.22f)
            ) {
                Text(
                    text = deal.tag.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    ),
                    color = BrandAmberSoft,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = deal.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = deal.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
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
                    color = BrandAmberBright
                )

                Button(
                    onClick = onAddDeal,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandAmber,
                        contentColor = Color(0xFF1F1202)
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
                        text = if (quantityInCart > 0) "Added ($quantityInCart)" else "Add Deal",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                    )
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
    onAdd: (PriceVariant?) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val variants = item.variants
    val singleQty = qtyMap[item.id] ?: 0
    val totalQty = if (variants.isEmpty()) singleQty else variants.sumOf { qtyMap["${item.id}_${it.label}"] ?: 0 }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DarkSurface,
        border = BorderStroke(
            width = if (totalQty > 0) 1.5.dp else 1.dp,
            color = if (totalQty > 0) BrandAmberBright else DarkBorder
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(item.accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.name,
                        tint = item.accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DarkSurfaceElevated
                        ) {
                            Text(
                                text = item.tag,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (item.description.isNotBlank()) {
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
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
                            color = BrandAmberSoft
                        )
                    }
                }

                // Single-price Add / Stepper
                if (variants.isEmpty()) {
                    if (singleQty == 0) {
                        Button(
                            onClick = { onAdd(null) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandAmberContainer,
                                contentColor = BrandAmberSoft
                            ),
                            border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.6f)),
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
                                color = DarkSurfaceElevated,
                                border = BorderStroke(1.dp, DarkBorder),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onDecrement(item.id) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Remove one", tint = TextPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = "$singleQty",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = TextPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BrandAmber,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onIncrement(item.id) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add one", tint = Color(0xFF1F1202), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Multi-Size Selector Pills (S / M / L / XL / F1 / F2)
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
                            color = if (vQty > 0) BrandAmber else DarkSlateBg,
                            border = BorderStroke(
                                1.dp,
                                if (vQty > 0) BrandAmberBright else DarkBorder
                            ),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("customer_variant_${item.id}_${variant.label}")
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onAdd(variant) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = variant.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (vQty > 0) Color(0xFF1F1202) else TextPrimary
                                )
                                Text(
                                    text = "Rs.${variant.pricePkr}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                    color = if (vQty > 0) Color(0xFF1F1202) else BrandAmberSoft
                                )
                                if (vQty > 0) {
                                    Text(
                                        text = "×$vQty",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = Color(0xFF1F1202)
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

@Composable
private fun OfficialFlyersDialog(
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Promo Deals", "Menu Page 1", "Menu Page 2")
    val flyerRes = when (selectedTab) {
        0 -> R.drawable.img_ene_flyer_promo
        1 -> R.drawable.img_ene_flyer_front
        else -> R.drawable.img_ene_flyer_back
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            shape = RoundedCornerShape(22.dp),
            color = DarkSurface,
            border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Official ENE Paper Menu",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary
                        )
                        Text(
                            text = "${BrandInfo.TAGLINE} • ${BrandInfo.PHONE}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandAmberSoft
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close flyers",
                            tint = TextSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) BrandAmber else DarkSlateBg,
                            border = BorderStroke(1.dp, if (active) BrandAmberBright else DarkBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTab = idx }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color(0xFF1F1202) else TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    Image(
                        painter = painterResource(id = flyerRes),
                        contentDescription = "Official ENE ${tabs[selectedTab]}",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }
        }
    }
}
