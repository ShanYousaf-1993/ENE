package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CartItem
import com.example.model.MenuCategory
import com.example.model.MenuItem

/**
 * Matches each menu item (built-in catalog or live Google Sheet item) to the most
 * accurate real food photograph based on its name, description, tag, and category.
 */
@DrawableRes
fun resolveMenuItemPhotoRes(item: MenuItem): Int {
    val name = item.name.lowercase()
    val desc = item.description.lowercase()
    val nameAndDesc = "$name $desc"

    // 1. Special Deals & Combos: inspect what the deal actually contains
    if (item.category == MenuCategory.DEALS || item.isDeal || name.contains("deal")) {
        val hasPizza = nameAndDesc.contains("pizza")
        val hasBurger = nameAndDesc.contains("burger") || nameAndDesc.contains("zinger") || nameAndDesc.contains("patty")
        val hasShawarma = nameAndDesc.contains("shawarma")
        val hasPasta = nameAndDesc.contains("pasta")
        val hasWings = nameAndDesc.contains("wing") || nameAndDesc.contains("nugget")

        return when {
            hasShawarma && !hasPizza -> R.drawable.img_food_shawarma
            hasBurger && !hasPizza -> when {
                nameAndDesc.contains("tower") || nameAndDesc.contains("mighty") || nameAndDesc.contains("double") ->
                    R.drawable.img_food_tower_burger
                nameAndDesc.contains("patty") || nameAndDesc.contains("paati") || nameAndDesc.contains("patti") ->
                    R.drawable.img_food_patty_burger
                else -> R.drawable.img_food_zinger_burger
            }
            hasPasta -> R.drawable.img_food_pasta
            hasPizza && (hasBurger || hasWings || nameAndDesc.contains("family") || nameAndDesc.contains("dhamaka")) ->
                R.drawable.img_ene_feast_hero_1796989896270
            hasPizza && (nameAndDesc.contains("special") || nameAndDesc.contains("ene") || nameAndDesc.contains("malai") || nameAndDesc.contains("crust") || nameAndDesc.contains("stuff")) ->
                R.drawable.img_food_pizza_malai_special
            hasPizza -> R.drawable.img_food_pizza_classic
            else -> R.drawable.img_ene_feast_hero_1796989896270
        }
    }

    // 2. Cold Drinks FIRST (never let "Drinks & Sauces" tag misclassify drinks as sauces!)
    val isDrinkItem = name.contains("drink") ||
        name.contains("cola") ||
        name.contains("pepsi") ||
        name.contains("sprite") ||
        name.contains("7up") ||
        name.contains("fanta") ||
        name.contains("dew") ||
        name.contains("liter") ||
        name.contains("litre") ||
        name.contains("water") ||
        name.contains("soda") ||
        name.contains("bottle") ||
        name.contains("345ml") ||
        name.contains("500ml") ||
        desc.contains("soft drink") ||
        desc.contains("drink bottle")
    if (isDrinkItem) {
        return R.drawable.img_food_drink
    }

    // 3. Sauces & Dips (strictly by item name, never by "Drinks & Sauces" category tag)
    val isSauceItem = name.contains("sauce") ||
        name.contains("dip") ||
        name.contains("dynamite") ||
        name.contains("ketchup") ||
        name.contains("chutney") ||
        (name.contains("mayo") && !name.contains("fries") && !name.contains("burger") && !name.contains("shawarma") && !name.contains("roll") && !name.contains("pizza"))
    if (isSauceItem) {
        return R.drawable.img_food_sauce
    }

    // 4. Fries BEFORE Burgers & Pizza (so Loaded Fries, Pizza Fries, Plain Fries, Mayo Garlic Fries ALWAYS show Fries!)
    if (name.contains("fries") || name.contains("fry") || item.category == MenuCategory.FRIES) {
        val isLoadedStyle = name.contains("loaded") ||
            name.contains("pizza") ||
            name.contains("cheese") ||
            name.contains("mayo") ||
            name.contains("garlic") ||
            name.contains("chicken") ||
            name.contains("masala") ||
            desc.contains("loaded") ||
            desc.contains("cheese") ||
            desc.contains("pizza sauce") ||
            desc.contains("garlic mayo")
        return if (isLoadedStyle) {
            R.drawable.img_food_fries_loaded
        } else {
            R.drawable.img_food_fries_plain
        }
    }

    // 5. Platters & Cheese Sticks (before Shawarma so "Shawarma Platter" shows platter photo)
    if (name.contains("platter")) {
        return R.drawable.img_food_platter
    }
    if (name.contains("cheese stick") || name.contains("breadstick") || desc.contains("breadstick")) {
        return R.drawable.img_food_pizza_malai_special
    }

    // 6. Burgers (by item name): distinguish Tower/Mighty vs Patty vs Zinger
    if (name.contains("burger")) {
        return when {
            nameAndDesc.contains("tower") ||
                nameAndDesc.contains("mighty") ||
                nameAndDesc.contains("double") ||
                nameAndDesc.contains("hash") ||
                nameAndDesc.contains("jumbo") -> R.drawable.img_food_tower_burger
            (nameAndDesc.contains("patty") ||
                nameAndDesc.contains("paati") ||
                nameAndDesc.contains("patti") ||
                nameAndDesc.contains("beef") ||
                nameAndDesc.contains("grill")) && !name.contains("zinger") -> R.drawable.img_food_patty_burger
            else -> R.drawable.img_food_zinger_burger
        }
    }

    // 7. Sandwiches
    if (name.contains("sandwich") || name.contains("club")) {
        return R.drawable.img_food_sandwich
    }

    // 8. Shawarma
    if (name.contains("shawarma")) {
        return R.drawable.img_food_shawarma
    }

    // 9. Wraps, Paratha Rolls & Stuffed Rolls
    if (name.contains("wrap") || name.contains("roll") || name.contains("pratha") || name.contains("paratha")) {
        return R.drawable.img_food_wrap_roll
    }

    // 10. Pasta
    if (name.contains("pasta") || name.contains("alfredo") || name.contains("lasagna")) {
        return R.drawable.img_food_pasta
    }

    // 11. Wings & Nuggets
    if (name.contains("wing") || name.contains("nugget") || name.contains("hot shot") || name.contains("strip")) {
        return R.drawable.img_food_wings_nuggets
    }

    // 12. Pizza: distinguish Creamy Malai / ENE Special / Stuffed Crust vs Classic Tikka/Fajita/Supreme
    if (name.contains("pizza") || name.contains("crust") || name.contains("topping")) {
        val isSpecialtyOrStuffed = nameAndDesc.contains("malai") ||
            nameAndDesc.contains("ene") ||
            nameAndDesc.contains("special") ||
            nameAndDesc.contains("crust") ||
            nameAndDesc.contains("stuff") ||
            nameAndDesc.contains("royal") ||
            nameAndDesc.contains("crown") ||
            nameAndDesc.contains("behari") ||
            nameAndDesc.contains("kabab") ||
            nameAndDesc.contains("bonfire") ||
            nameAndDesc.contains("lazania") ||
            nameAndDesc.contains("lasagna") ||
            nameAndDesc.contains("cream")
        return if (isSpecialtyOrStuffed) {
            R.drawable.img_food_pizza_malai_special
        } else {
            R.drawable.img_food_pizza_classic
        }
    }

    // 13. Category fallback only when item name did not identify the dish
    return when (item.category) {
        MenuCategory.BEVERAGES -> R.drawable.img_food_drink
        MenuCategory.FRIES -> R.drawable.img_food_fries_plain
        MenuCategory.APPETIZERS -> R.drawable.img_food_wings_nuggets
        MenuCategory.BURGERS -> R.drawable.img_food_zinger_burger
        MenuCategory.PIZZA -> R.drawable.img_food_pizza_classic
        MenuCategory.PASTA -> R.drawable.img_food_pasta
        MenuCategory.SANDWICHES -> R.drawable.img_food_sandwich
        MenuCategory.SHAWARMA -> R.drawable.img_food_shawarma
        MenuCategory.WRAPS_ROLLS -> R.drawable.img_food_wrap_roll
        MenuCategory.PLATTERS -> R.drawable.img_food_platter
        MenuCategory.DEALS -> R.drawable.img_ene_feast_hero_1796989896270
        MenuCategory.ALL -> R.drawable.img_food_zinger_burger
    }
}

/**
 * Framed photorealistic thumbnail for menu items, deals, cart add-ons, and detail headers.
 */
@Composable
fun MenuItemPhoto(
    item: MenuItem,
    size: Dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
) {
    val photoRes = remember(item.id, item.name, item.description, item.tag, item.category, item.isDeal) {
        resolveMenuItemPhotoRes(item)
    }
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            Image(
                painter = painterResource(id = photoRes),
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Framed photorealistic thumbnail for items already inside the customer's cart.
 */
@Composable
fun CartItemPhoto(
    cartItem: CartItem,
    menuItems: List<MenuItem>,
    size: Dp = 44.dp,
    cornerRadius: Dp = 11.dp,
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
) {
    val matchedMenuItem = remember(cartItem.id, cartItem.name, menuItems) {
        menuItems.firstOrNull { candidate ->
            cartItem.id == candidate.id ||
                cartItem.id.startsWith("${candidate.id}_") ||
                cartItem.name.startsWith(candidate.name, ignoreCase = true)
        } ?: MenuItem(
            id = cartItem.id,
            name = cartItem.name,
            pricePkr = cartItem.unitPricePkr,
            tag = "",
            category = MenuCategory.resolve(rawCategory = "", itemName = cartItem.name),
            isDeal = cartItem.name.contains("deal", ignoreCase = true)
        )
    }
    MenuItemPhoto(
        item = matchedMenuItem,
        size = size,
        cornerRadius = cornerRadius,
        modifier = modifier,
        borderColor = borderColor
    )
}
