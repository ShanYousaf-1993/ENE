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
    fun toMenuItem(): MenuItem = MenuItem(
        id = id,
        name = name,
        pricePkr = pricePkr,
        tag = tag,
        category = MenuCategory.fromNameOrLabel(categoryName),
        description = description,
        variantsSpec = variantsSpec,
        isDeal = isDeal,
        sortOrder = sortOrder
    )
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
