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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.window.DialogProperties
import com.example.model.MenuCategory
import com.example.model.MenuItem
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

@Composable
fun AdminMenuManagerScreen(
    menuItems: List<MenuItem>,
    isSyncingMenu: Boolean,
    onSaveItem: (
        existingId: String?,
        name: String,
        pricePkr: Long,
        category: MenuCategory,
        tag: String,
        description: String,
        variantsSpec: String,
        isDeal: Boolean
    ) -> Unit,
    onDeleteItem: (MenuItem) -> Unit,
    onPushToSheets: () -> Unit,
    onPullFromSheets: () -> Unit,
    onResetDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(MenuCategory.ALL) }
    var showEditorDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<MenuItem?>(null) }
    var itemPendingDelete by remember { mutableStateOf<MenuItem?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val dealsCount = remember(menuItems) { menuItems.count { it.isDeal } }

    val filteredItems = remember(menuItems, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        menuItems.filter { item ->
            val catMatch = when (selectedCategory) {
                MenuCategory.ALL -> true
                MenuCategory.DEALS -> item.isDeal || item.category == MenuCategory.DEALS
                else -> item.category == selectedCategory
            }
            if (!catMatch) return@filter false
            if (q.isEmpty()) return@filter true
            item.name.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.tag.lowercase().contains(q) ||
                item.category.label.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkSlateBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header & Sheets 2-Way Sync Control Card
        item(key = "menu_manager_header") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(BrandAmberContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestaurantMenu,
                                    contentDescription = null,
                                    tint = BrandAmberSoft,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Menu & Deals Manager",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${menuItems.size} items • $dealsCount deals • Live in Customer & POS",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            border = BorderStroke(1.dp, DarkBorder),
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("admin_reset_paper_menu_button")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showResetConfirm = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Restore,
                                    contentDescription = "Reset to Official ENE Paper Menu",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Primary Add New Item / Deal CTA
                    Button(
                        onClick = {
                            editingItem = null
                            showEditorDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandAmber,
                            contentColor = Color(0xFF1F1202)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_add_menu_item_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add New Item or Deal",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }

                    HorizontalDivider(color = DarkBorder.copy(alpha = 0.5f))

                    // 2-Way Google Sheets "Menu" Tab Sync Controls
                    Text(
                        text = "GOOGLE SHEETS \"MENU\" TAB (2-WAY SYNC)",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPushToSheets,
                            enabled = !isSyncingMenu,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldSale.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = EmeraldSaleContainer.copy(alpha = 0.45f),
                                contentColor = EmeraldSale
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_push_menu_sheets_button")
                        ) {
                            if (isSyncingMenu) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = EmeraldSale
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CloudUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Upload Menu",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onPullFromSheets,
                            enabled = !isSyncingMenu,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SkyDigital.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SkyDigitalContainer.copy(alpha = 0.55f),
                                contentColor = SkyDigital
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_pull_menu_sheets_button")
                        ) {
                            if (isSyncingMenu) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = SkyDigital
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pull Sheet Edits",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }
                    }

                    Text(
                        text = "Tip: Changes made here auto-sync to your \"Menu\" tab. Edit prices in Google Sheets and tap \"Pull Sheet Edits\" to update the app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        // Search Bar
        item(key = "menu_manager_search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search pizza, burger, deal, price...", color = TextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = BrandAmberSoft
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = TextSecondary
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
                    unfocusedTextColor = TextPrimary,
                    cursorColor = BrandAmberBright
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_menu_search_input")
            )
        }

        // Category Filter Row
        item(key = "menu_manager_categories") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MenuCategory.entries, key = { it.name }) { category ->
                    val selected = selectedCategory == category
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) BrandAmberContainer else DarkSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) BrandAmberBright else DarkBorder
                        ),
                        modifier = Modifier
                            .testTag("admin_menu_cat_${category.name.lowercase()}")
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { selectedCategory = category }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = if (selected) BrandAmberBright else category.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) BrandAmberSoft else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Results Count Label
        item(key = "menu_manager_count") {
            Text(
                text = "Showing ${filteredItems.size} of ${menuItems.size} menu items",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }

        // Menu Items List
        if (filteredItems.isEmpty()) {
            item(key = "menu_manager_empty") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestaurantMenu,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "No matching items found",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Try clearing the filter or add a new item using the button above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                AdminMenuItemCard(
                    item = item,
                    onEdit = {
                        editingItem = item
                        showEditorDialog = true
                    },
                    onDelete = { itemPendingDelete = item }
                )
            }
        }
    }

    // Add / Edit Menu Item Dialog
    if (showEditorDialog) {
        MenuItemEditorDialog(
            initialItem = editingItem,
            onDismiss = {
                showEditorDialog = false
                editingItem = null
            },
            onSave = { existingId, name, pricePkr, category, tag, description, variantsSpec, isDeal ->
                onSaveItem(existingId, name, pricePkr, category, tag, description, variantsSpec, isDeal)
                showEditorDialog = false
                editingItem = null
            }
        )
    }

    // Delete Confirmation Dialog
    itemPendingDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = { itemPendingDelete = null },
            containerColor = DarkSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Delete Menu Item?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Remove \"${pending.name}\" from Eat & Earn? It will also be removed from the \"Menu\" sheet if Google Sheets is connected."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteItem(pending)
                        itemPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralExpense,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_delete_item_button")
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemPendingDelete = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Reset Official ENE Paper Menu Confirmation
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = DarkSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Restore Official Paper Menu?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will restore all official Eat & Earn (ENE) paper menu items, sizes, and 14 deals from your printed flyers."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDefault()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandAmber,
                        contentColor = Color(0xFF1F1202)
                    ),
                    modifier = Modifier.testTag("confirm_reset_paper_menu_button")
                ) {
                    Text("Restore Menu", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AdminMenuItemCard(
    item: MenuItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(
            1.dp,
            if (item.isDeal) BrandAmber.copy(alpha = 0.5f) else DarkBorder.copy(alpha = 0.8f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(item.accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (item.isDeal) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = CoralExpenseContainer
                        ) {
                            Text(
                                text = "DEAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                color = CoralExpense,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.displayPriceRange,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = BrandAmberSoft
                    )
                    Text(
                        text = "• ${item.category.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.variants.size > 1) {
                    Text(
                        text = item.variants.joinToString("  •  ") { "${it.label}: ${it.pricePkr}" },
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (item.description.isNotBlank()) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("admin_edit_item_${item.id}")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onEdit)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit ${item.name}",
                            tint = BrandAmberSoft,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoralExpenseContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, CoralExpense.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("admin_delete_item_${item.id}")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onDelete)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete ${item.name}",
                            tint = CoralExpense,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuItemEditorDialog(
    initialItem: MenuItem?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        name: String,
        pricePkr: Long,
        category: MenuCategory,
        tag: String,
        description: String,
        variantsSpec: String,
        isDeal: Boolean
    ) -> Unit
) {
    val isEditing = initialItem != null
    var name by remember(initialItem) { mutableStateOf(initialItem?.name.orEmpty()) }
    var priceInput by remember(initialItem) {
        mutableStateOf(initialItem?.pricePkr?.toString().orEmpty())
    }
    var isDeal by remember(initialItem) { mutableStateOf(initialItem?.isDeal ?: false) }
    var selectedCategory by remember(initialItem) {
        mutableStateOf(
            initialItem?.category?.takeIf { it != MenuCategory.ALL } ?: MenuCategory.BURGERS
        )
    }
    var variantsSpec by remember(initialItem) { mutableStateOf(initialItem?.variantsSpec.orEmpty()) }
    var tag by remember(initialItem) { mutableStateOf(initialItem?.tag.orEmpty()) }
    var description by remember(initialItem) { mutableStateOf(initialItem?.description.orEmpty()) }

    val selectableCategories = remember {
        MenuCategory.entries.filter { it != MenuCategory.ALL }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandAmberBright,
        unfocusedBorderColor = DarkBorder,
        focusedLabelColor = BrandAmberSoft,
        unfocusedLabelColor = TextSecondary,
        cursorColor = BrandAmberBright,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = DarkSurface,
            border = BorderStroke(1.dp, DarkBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditing) "Edit Menu Item" else "Add New Item / Deal",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close editor",
                            tint = TextSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item or Deal Name *") },
                    placeholder = { Text("e.g., Malai Boti Pizza or Deal #9", color = TextMuted) },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_item_name_input")
                )

                OutlinedTextField(
                    value = priceInput,
                    onValueChange = { priceInput = it.filter { ch -> ch.isDigit() }.take(7) },
                    label = { Text("Base Price (PKR) *") },
                    placeholder = { Text("e.g., 550", color = TextMuted) },
                    prefix = { Text("Rs. ", color = BrandAmberSoft, fontFamily = JetBrainsMono) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_item_price_input")
                )

                // Is Special Deal Switch
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSlateBg,
                    border = BorderStroke(1.dp, if (isDeal) BrandAmber.copy(alpha = 0.6f) else DarkBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = null,
                                tint = if (isDeal) BrandAmberBright else TextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                            Column {
                                Text(
                                    text = "Feature as Special Deal",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Shows in Customer Deals carousel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                        Switch(
                            checked = isDeal,
                            onCheckedChange = { checked ->
                                isDeal = checked
                                if (checked) selectedCategory = MenuCategory.DEALS
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF1F1202),
                                checkedTrackColor = BrandAmberBright
                            ),
                            modifier = Modifier.testTag("editor_is_deal_switch")
                        )
                    }
                }

                // Category Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "CATEGORY",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = TextSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(selectableCategories, key = { it.name }) { cat ->
                            val active = selectedCategory == cat
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) BrandAmberContainer else DarkSlateBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (active) BrandAmberBright else DarkBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedCategory = cat
                                        isDeal = (cat == MenuCategory.DEALS)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = cat.icon,
                                        contentDescription = null,
                                        tint = if (active) BrandAmberBright else cat.accentColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) BrandAmberSoft else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Optional Sizes / Variants
                OutlinedTextField(
                    value = variantsSpec,
                    onValueChange = { variantsSpec = it },
                    label = { Text("Sizes / Variants (Optional)") },
                    placeholder = { Text("S:480,M:900,L:1200,XL:1650", color = TextMuted) },
                    supportingText = {
                        Text(
                            text = "Format: Size:Price separated by commas (e.g., F1:400,F2:700). Leave empty for single price.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_variants_input")
                )

                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Badge / Tag (Optional)") },
                    placeholder = { Text("e.g., Special, HOT DEAL, Stuffed Crust", color = TextMuted) },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Deal Items") },
                    placeholder = { Text("e.g., 1 Large Pizza + 10 Hot Wings + 1.5L Drink", color = TextMuted) },
                    maxLines = 3,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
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
                            val parsedPrice = priceInput.toLongOrNull() ?: 0L
                            onSave(
                                initialItem?.id,
                                name,
                                parsedPrice,
                                selectedCategory,
                                tag,
                                description,
                                variantsSpec,
                                isDeal
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandAmber,
                            contentColor = Color(0xFF1F1202)
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("editor_save_item_button")
                    ) {
                        Text(
                            text = if (isEditing) "Save Changes" else "Add to Menu",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
