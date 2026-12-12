package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.MenuCategory
import com.example.model.MenuItem

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val pricePkr: Long,
    val tag: String,
    val categoryName: String,
    val description: String,
    val variantsSpec: String,
    val isDeal: Boolean,
    val sortOrder: Int
) {
    fun toMenuItem(): MenuItem {
        val resolvedCategory = if (isDeal) {
            MenuCategory.DEALS
        } else {
            MenuCategory.resolve(
                rawCategory = categoryName,
                itemName = name,
                description = description
            )
        }
        val cleanTag = when {
            resolvedCategory == MenuCategory.FRIES && tag.equals("Burgers", ignoreCase = true) -> "Fries"
            resolvedCategory == MenuCategory.BEVERAGES && tag.equals("Drinks & Sauces", ignoreCase = true) -> {
                if (name.contains("sauce", ignoreCase = true) ||
                    name.contains("dip", ignoreCase = true) ||
                    name.contains("dynamite", ignoreCase = true) ||
                    name.contains("ketchup", ignoreCase = true)
                ) "Sauce" else "Cold Drink"
            }
            else -> tag.ifBlank { resolvedCategory.label }
        }
        return MenuItem(
            id = id,
            name = name,
            pricePkr = pricePkr,
            tag = cleanTag,
            category = resolvedCategory,
            description = description,
            variantsSpec = variantsSpec,
            isDeal = isDeal,
            sortOrder = sortOrder
        )
    }
}

fun MenuItem.toMenuEntity(): MenuItemEntity = MenuItemEntity(
    id = id,
    name = name,
    pricePkr = pricePkr,
    tag = tag,
    categoryName = category.name,
    description = description,
    variantsSpec = variantsSpec,
    isDeal = isDeal,
    sortOrder = sortOrder
)
