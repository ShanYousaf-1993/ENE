package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BrandInfo
import com.example.model.MenuCategory
import com.example.model.MenuItem
import com.example.model.PkrFormatter
import com.example.model.PriceVariant
import com.example.ui.theme.EneTheme
import com.example.ui.theme.JetBrainsMono

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ItemDetailDialog(
    item: MenuItem,
    qtyMap: Map<String, Int>,
    onAddToCart: (MenuItem, PriceVariant?, Int, String, String) -> Unit,
    onIncrementItem: (String) -> Unit,
    onDecrementItem: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = EneTheme.colors
    val variants = remember(item.id, item.variantsSpec) { item.variants }
    val flavorOptions = remember(item.id, item.name, item.description, item.category, item.isDeal) {
        extractFlavorOptions(item)
    }
    var selectedVariant by remember(item.id, item.variantsSpec) {
        mutableStateOf(variants.firstOrNull())
    }
    var selectedFlavor by remember(item.id) { mutableStateOf("") }
    var kitchenNote by remember(item.id) { mutableStateOf("") }
    var pendingQuantity by remember(item.id, selectedVariant?.label, selectedFlavor, kitchenNote) {
        mutableIntStateOf(1)
    }

    val unitPrice = selectedVariant?.pricePkr ?: item.pricePkr
    val currentCartKey = remember(item.id, selectedVariant?.label, selectedFlavor, kitchenNote) {
        val baseId = if (selectedVariant != null) "${item.id}_${selectedVariant!!.label}" else item.id
        val cleanFlavor = selectedFlavor.trim()
        val cleanNote = kitchenNote.trim()
        buildString {
            append(baseId)
            if (cleanFlavor.isNotBlank()) append("_f_${cleanFlavor.lowercase()}")
            if (cleanNote.isNotBlank()) append("_n_${cleanNote.lowercase().hashCode()}")
        }
    }
    val inCartQty = qtyMap[currentCartKey] ?: 0
    val displayQty = if (inCartQty > 0) inCartQty else pendingQuantity
    val lineTotal = unitPrice * displayQty

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .testTag("item_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Showcase Band
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    item.accentColor.copy(alpha = if (colors.isDark) 0.28f else 0.18f),
                                    colors.surface
                                )
                            )
                        )
                        .padding(start = 18.dp, end = 12.dp, top = 16.dp, bottom = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(item.accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.name,
                                    tint = item.accentColor,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.amberContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (item.isDeal) {
                                                Icon(
                                                    imageVector = Icons.Rounded.LocalOffer,
                                                    contentDescription = null,
                                                    tint = colors.amberBright,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                            Text(
                                                text = item.category.label.uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 10.sp
                                                ),
                                                color = colors.amberSoft
                                            )
                                        }
                                    }

                                    if (item.tag.isNotBlank() && !item.tag.equals(item.category.label, ignoreCase = true)) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = colors.surfaceElevated,
                                            border = BorderStroke(1.dp, colors.border.copy(alpha = 0.7f))
                                        ) {
                                            Text(
                                                text = item.tag,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = colors.textSecondary,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.textPrimary
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_item_detail_button")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceElevated,
                                border = BorderStroke(1.dp, colors.border)
                            ) {
                                Box(
                                    modifier = Modifier.padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close item details",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Body Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Full Untruncated Description & Flavors
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.bg,
                        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (item.isDeal) "WHAT'S INCLUDED & FLAVORS" else "DESCRIPTION & DETAILS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.amberSoft
                            )
                            Text(
                                text = item.description.ifBlank {
                                    "Freshly prepared to order at ${BrandInfo.NAME}, ${BrandInfo.SHORT_ADDRESS}."
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = colors.textPrimary
                            )
                        }
                    }

                    // Size / Portion Selector (if variants exist)
                    if (variants.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "SELECT SIZE / PORTION",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.textSecondary
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                variants.forEach { variant ->
                                    val isSelected = selectedVariant == variant
                                    val vQty = qtyMap["${item.id}_${variant.label}"] ?: 0
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) colors.amber else colors.bg,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) colors.amberBright else colors.border
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("detail_variant_${variant.label}")
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { selectedVariant = variant }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = variant.label,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (isSelected) colors.onAmber else colors.textPrimary
                                            )
                                            Text(
                                                text = PkrFormatter.formatRs(variant.pricePkr),
                                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                                color = if (isSelected) colors.onAmber else colors.amberSoft
                                            )
                                            if (vQty > 0) {
                                                Text(
                                                    text = "×$vQty",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMono,
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    color = if (isSelected) colors.onAmber else colors.emerald
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Pizza / Deal Flavor Picker (when item supports flavor selection)
                    if (flavorOptions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "CHOOSE FLAVOR (OPTIONAL)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.textSecondary
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                flavorOptions.forEach { flavor ->
                                    val isSelected = selectedFlavor == flavor
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (isSelected) colors.amber else colors.bg,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) colors.amberBright else colors.border
                                        ),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .testTag("detail_flavor_${flavor.lowercase().replace(" ", "_")}")
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable {
                                                selectedFlavor = if (isSelected) "" else flavor
                                            }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        ) {
                                            Text(
                                                text = flavor,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                                ),
                                                color = if (isSelected) colors.onAmber else colors.textPrimary,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Quick Kitchen Note Chips + Custom Note Input
                    if (item.category != MenuCategory.BEVERAGES) {
                        val quickNotes = remember {
                            listOf("Extra Sauce", "Less Spicy", "Extra Cheese", "No Onion")
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "KITCHEN NOTE (OPTIONAL)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.textSecondary
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                quickNotes.forEach { preset ->
                                    val active = kitchenNote.equals(preset, ignoreCase = true)
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) colors.amberContainer else colors.bg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) colors.amberBright else colors.border
                                        ),
                                        modifier = Modifier
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable {
                                                kitchenNote = if (active) "" else preset
                                            }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp)
                                        ) {
                                            Text(
                                                text = preset,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (active) colors.amberSoft else colors.textSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = kitchenNote,
                                onValueChange = { if (it.length <= 80) kitchenNote = it },
                                placeholder = {
                                    Text(
                                        text = "e.g., Extra mayo, less spicy...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textMuted
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.EditNote,
                                        contentDescription = null,
                                        tint = colors.amberSoft,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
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
                                    .testTag("item_detail_kitchen_note_input")
                            )
                        }
                    }

                    // Live Cart Status Indicator when already in cart
                    if (inCartQty > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.emeraldContainer,
                            border = BorderStroke(1.dp, colors.emerald.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.emerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$inCartQty in your cart — use − / + below to adjust quantity",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.emerald
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = colors.border.copy(alpha = 0.6f))

                    // Price & Live Quantity Stepper Row (- [qty] +)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "PRICE IN PKR",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                            Text(
                                text = PkrFormatter.formatPkr(unitPrice),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colors.amberBright
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceElevated,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("item_detail_qty_minus")
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = inCartQty > 0 || pendingQuantity > 1) {
                                        if (inCartQty > 0) {
                                            onDecrementItem(currentCartKey)
                                        } else if (pendingQuantity > 1) {
                                            pendingQuantity -= 1
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease quantity",
                                        tint = if (inCartQty > 0 || pendingQuantity > 1) colors.textPrimary else colors.textMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Text(
                                text = "$displayQty",
                                style = MaterialTheme.typography.titleLarge.copy(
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
                                    .testTag("item_detail_qty_plus")
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (inCartQty > 0) {
                                            onIncrementItem(currentCartKey)
                                        } else if (pendingQuantity < 20) {
                                            pendingQuantity += 1
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase quantity",
                                        tint = colors.onAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Primary CTA: Done if already live-synced in cart, or Add to Cart if not yet added
                    Button(
                        onClick = {
                            if (inCartQty == 0) {
                                onAddToCart(
                                    item,
                                    selectedVariant,
                                    pendingQuantity,
                                    selectedFlavor.trim(),
                                    kitchenNote.trim()
                                )
                            }
                            onDismiss()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("item_detail_add_button")
                    ) {
                        Icon(
                            imageVector = if (inCartQty > 0) Icons.Rounded.CheckCircle else Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (inCartQty > 0) {
                                "Done • $inCartQty in Cart (${PkrFormatter.formatPkr(lineTotal)})"
                            } else {
                                "Add $pendingQuantity to Cart • ${PkrFormatter.formatPkr(lineTotal)}"
                            },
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

private fun extractFlavorOptions(item: MenuItem): List<String> {
    val desc = item.description
    val flavorsRegex = Regex("Flavors?:\\s*([^)]+)", RegexOption.IGNORE_CASE)
    val match = flavorsRegex.find(desc)
    if (match != null) {
        val parsed = match.groupValues[1]
            .split(",", "/", "&")
            .map { it.trim().trimEnd('.', ')', ']') }
            .filter { it.length in 3..32 && !it.equals("etc", ignoreCase = true) }
            .distinct()
        if (parsed.size >= 2) return parsed
    }

    val mentionsPizza = item.name.contains("pizza", ignoreCase = true) ||
        desc.contains("pizza", ignoreCase = true)

    if (item.isDeal && mentionsPizza) {
        val isSpecial = desc.contains("special", ignoreCase = true) ||
            desc.contains("ene", ignoreCase = true)
        return if (isSpecial) {
            listOf("ENE Special", "Malai Boti", "Bonfire", "Behari Kabab", "Lazania", "Chicken Tikka", "Chicken Fajita")
        } else {
            listOf("Chicken Tikka", "Chicken Fajita", "Chicken Supreme", "Veggie Lover", "Cheese Lover", "Hot & Spicy")
        }
    }

    if (item.category == MenuCategory.PIZZA) {
        val lowerName = item.name.lowercase()
        val isGenericRegular = lowerName.contains("regular pizza")
        val isGenericSpecial = lowerName.contains("special pizza") && !lowerName.contains("ene special")
        val isGenericCrust = lowerName.contains("crust") || lowerName.contains("stuff")
        return when {
            isGenericRegular -> listOf("Chicken Tikka", "Chicken Fajita", "Chicken Supreme", "Veggie Lover", "Cheese Lover", "Hot & Spicy")
            isGenericSpecial -> listOf("ENE Special", "Malai Boti", "Bonfire", "Behari Kabab", "Lazania")
            isGenericCrust -> listOf("ENE Special", "Malai Boti", "Chicken Tikka", "Chicken Fajita", "Behari Kabab")
            else -> emptyList()
        }
    }

    return emptyList()
}
