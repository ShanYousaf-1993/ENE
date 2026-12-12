package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.BrandInfo
import com.example.model.DefaultMenuCatalog
import com.example.model.MenuCategory
import com.example.model.MenuItem
import com.example.model.PkrFormatter
import com.example.ui.theme.EneTheme
import com.example.ui.theme.JetBrainsMono

private data class PaperMenuSection(
    val key: String,
    val title: String,
    val items: List<MenuItem>
)

@Composable
fun OfficialFlyersDialog(
    menuItems: List<MenuItem>,
    onSelectItem: (MenuItem) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = EneTheme.colors
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Live Menu", "Promo Deals", "Flyer 1", "Flyer 2")

    // Build structured Paper Menu sections prominently featuring Pizza, Burger, Wraps, Pasta, Sauce + live items
    val sections = remember(menuItems) { buildPaperMenuSections(menuItems) }
    var selectedSectionFilter by remember { mutableStateOf("ALL") }

    val visibleSections = remember(sections, selectedSectionFilter) {
        if (selectedSectionFilter == "ALL") sections
        else sections.filter { it.key == selectedSectionFilter }
    }

    val flyerRes = when (selectedTab) {
        1 -> R.drawable.img_ene_flyer_promo
        2 -> R.drawable.img_ene_flyer_front
        else -> R.drawable.img_ene_flyer_back
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .testTag("paper_menu_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.amberContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = colors.amberBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Official ENE Paper Menu",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.textPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { openRestaurantContact(context) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Phone,
                                    contentDescription = "Call or WhatsApp Eat & Earn",
                                    tint = colors.amberSoft,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${BrandInfo.PHONE} • Tap any item to order",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.amberSoft
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_paper_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close paper menu",
                            tint = colors.textSecondary
                        )
                    }
                }

                // Top View Switcher Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) colors.amber else colors.bg,
                            border = BorderStroke(1.dp, if (active) colors.amberBright else colors.border),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("paper_menu_tab_$idx")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTab = idx }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    ),
                                    color = if (active) colors.onAmber else colors.textSecondary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                if (selectedTab == 0) {
                    // Featured Category Filter Chips: All, Pizza, Burger, Wraps, Pasta, Sauce, Deals, More
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        item(key = "filter_all") {
                            PaperCategoryChip(
                                label = "All",
                                selected = selectedSectionFilter == "ALL",
                                onClick = { selectedSectionFilter = "ALL" }
                            )
                        }
                        items(sections, key = { it.key }) { section ->
                            PaperCategoryChip(
                                label = section.title,
                                selected = selectedSectionFilter == section.key,
                                onClick = { selectedSectionFilter = section.key }
                            )
                        }
                    }

                    // Live Paper Menu List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        visibleSections.forEach { section ->
                            item(key = "sec_${section.key}") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.bg,
                                    border = BorderStroke(1.dp, colors.border.copy(alpha = 0.8f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = section.title.uppercase(),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    letterSpacing = 1.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                color = colors.amberBright
                                            )
                                            Text(
                                                text = "${section.items.size} items",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.textMuted
                                            )
                                        }

                                        HorizontalDivider(color = colors.border.copy(alpha = 0.5f))

                                        section.items.forEachIndexed { idx, item ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        onDismiss()
                                                        onSelectItem(item)
                                                    }
                                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                MenuItemPhoto(
                                                    item = item,
                                                    size = 46.dp,
                                                    cornerRadius = 10.dp,
                                                    borderColor = colors.border
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = item.name,
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = colors.textPrimary
                                                    )
                                                    if (item.description.isNotBlank()) {
                                                        Text(
                                                            text = item.description,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = colors.textSecondary
                                                        )
                                                    }
                                                    if (item.variants.isNotEmpty()) {
                                                        Text(
                                                            text = item.variants.joinToString("  •  ") {
                                                                "${it.label}: Rs.${it.pricePkr}"
                                                            },
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = JetBrainsMono,
                                                                fontWeight = FontWeight.SemiBold
                                                            ),
                                                            color = colors.amberSoft
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = if (item.variants.size > 1) {
                                                        "From ${PkrFormatter.formatRs(item.variants.first().pricePkr)}"
                                                    } else {
                                                        PkrFormatter.formatRs(item.pricePkr)
                                                    },
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontFamily = JetBrainsMono,
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    color = colors.amberBright
                                                )
                                            }
                                            if (idx < section.items.lastIndex) {
                                                HorizontalDivider(color = colors.border.copy(alpha = 0.3f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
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
}

@Composable
private fun PaperCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = EneTheme.colors
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) colors.amber else colors.bg,
        border = BorderStroke(1.dp, if (selected) colors.amberBright else colors.border),
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 13.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                ),
                color = if (selected) colors.onAmber else colors.textSecondary,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private fun buildPaperMenuSections(liveItems: List<MenuItem>): List<PaperMenuSection> {
    val source = liveItems.ifEmpty { DefaultMenuCatalog.items }
    val assignedIds = mutableSetOf<String>()

    fun matchOrFallback(
        key: String,
        title: String,
        predicate: (MenuItem) -> Boolean
    ): PaperMenuSection {
        val matched = source.filter { it.id !in assignedIds && predicate(it) }
        val resolved = matched.ifEmpty {
            DefaultMenuCatalog.items.filter(predicate)
        }
        assignedIds.addAll(matched.map { it.id })
        return PaperMenuSection(key = key, title = title, items = resolved)
    }

    val coreSections = listOf(
        matchOrFallback("pizza", "Pizza") {
            !it.isDeal &&
                !it.name.contains("fries", ignoreCase = true) &&
                (it.category == MenuCategory.PIZZA || it.name.contains("pizza", ignoreCase = true))
        },
        matchOrFallback("burger", "Burger") {
            !it.isDeal &&
                !it.name.contains("fries", ignoreCase = true) &&
                (it.category == MenuCategory.BURGERS || it.name.contains("burger", ignoreCase = true))
        },
        matchOrFallback("fries", "Fries") {
            !it.isDeal && (it.category == MenuCategory.FRIES || it.name.contains("fries", ignoreCase = true))
        },
        matchOrFallback("wraps", "Wraps") {
            !it.isDeal && (
                it.category == MenuCategory.WRAPS_ROLLS ||
                    it.name.contains("wrap", ignoreCase = true) ||
                    it.name.contains("roll", ignoreCase = true)
                )
        },
        matchOrFallback("pasta", "Pasta") {
            !it.isDeal && (it.category == MenuCategory.PASTA || it.name.contains("pasta", ignoreCase = true))
        },
        matchOrFallback("sauce", "Sauce") {
            !it.isDeal &&
                !it.name.contains("drink", ignoreCase = true) &&
                !it.name.contains("liter", ignoreCase = true) &&
                !it.name.contains("fries", ignoreCase = true) &&
                (it.name.contains("sauce", ignoreCase = true) || it.name.contains("dip", ignoreCase = true))
        }
    )

    val deals = source.filter { it.id !in assignedIds && (it.isDeal || it.category == MenuCategory.DEALS) }
    assignedIds.addAll(deals.map { it.id })

    val remaining = source.filter { it.id !in assignedIds }

    return buildList {
        addAll(coreSections.filter { it.items.isNotEmpty() })
        if (deals.isNotEmpty()) {
            add(PaperMenuSection(key = "deals", title = "Special Deals", items = deals))
        }
        if (remaining.isNotEmpty()) {
            add(PaperMenuSection(key = "more", title = "More Items", items = remaining))
        }
    }
}
