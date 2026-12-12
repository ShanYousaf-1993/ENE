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
    val tag = item.tag.lowercase()
    val fullText = "$name $desc $tag"

    // 1. Special Deals & Combos: inspect what the deal actually contains
    if (item.category == MenuCategory.DEALS || item.isDeal) {
        val hasPizza = fullText.contains("pizza")
        val hasBurger = fullText.contains("burger") || fullText.contains("zinger") || fullText.contains("patty")
        val hasShawarma = fullText.contains("shawarma")
        val hasPasta = fullText.contains("pasta")
        val hasWings = fullText.contains("wing") || fullText.contains("nugget")

        return when {
            hasShawarma && !hasPizza -> R.drawable.img_food_shawarma
            hasBurger && !hasPizza -> when {
                fullText.contains("tower") || fullText.contains("mighty") || fullText.contains("double") ->
                    R.drawable.img_food_tower_burger
                fullText.contains("patty") || fullText.contains("paati") || fullText.contains("patti") ->
                    R.drawable.img_food_patty_burger
                else -> R.drawable.img_food_zinger_burger
            }
            hasPasta -> R.drawable.img_food_pasta
            hasPizza && (hasBurger || hasWings || fullText.contains("family") || fullText.contains("dhamaka")) ->
                R.drawable.img_ene_feast_hero_1796989896270
            hasPizza && (fullText.contains("special") || fullText.contains("ene") || fullText.contains("malai") || fullText.contains("crust") || fullText.contains("stuff")) ->
                R.drawable.img_food_pizza_malai_special
            hasPizza -> R.drawable.img_food_pizza_classic
            else -> R.drawable.img_ene_feast_hero_1796989896270
        }
    }

    // 2. Sauces & Dips vs Cold Drinks
    val isSauceName = name.contains("sauce") ||
        name.contains("dip") ||
        name.contains("dynamite") ||
        name.contains("ketchup") ||
        name.contains("chutney") ||
        (name.contains("mayo") && !name.contains("fries") && !name.contains("burger") && !name.contains("shawarma") && !name.contains("roll")) ||
        tag.contains("sauce")
    if (isSauceName) {
        return R.drawable.img_food_sauce
    }
    if (item.category == MenuCategory.BEVERAGES ||
        name.contains("drink") ||
        name.contains("cola") ||
        name.contains("pepsi") ||
        name.contains("sprite") ||
        name.contains("7up") ||
        name.contains("fanta") ||
        name.contains("dew") ||
        name.contains("liter") ||
        name.contains("litre") ||
        name.contains("water") ||
        name.contains("soda")
    ) {
        return R.drawable.img_food_drink
    }

    // 3. Burgers: distinguish Tower/Mighty vs Patty vs Zinger
    if (item.category == MenuCategory.BURGERS || name.contains("burger")) {
        return when {
            fullText.contains("tower") ||
                fullText.contains("mighty") ||
                fullText.contains("double") ||
                fullText.contains("hash") ||
                fullText.contains("jumbo") -> R.drawable.img_food_tower_burger
            (fullText.contains("patty") ||
                fullText.contains("paati") ||
                fullText.contains("patti") ||
                fullText.contains("beef") ||
                fullText.contains("grill")) && !name.contains("zinger") -> R.drawable.img_food_patty_burger
            else -> R.drawable.img_food_zinger_burger
        }
    }

    // 4. Pizza: distinguish Creamy Malai / ENE Special / Stuffed Crust vs Classic Tikka/Fajita/Supreme
    if (item.category == MenuCategory.PIZZA || name.contains("pizza") || name.contains("crust")) {
        val isSpecialtyOrStuffed = fullText.contains("malai") ||
            fullText.contains("ene") ||
            fullText.contains("special") ||
            fullText.contains("crust") ||
            fullText.contains("stuff") ||
            fullText.contains("royal") ||
            fullText.contains("crown") ||
            fullText.contains("behari") ||
            fullText.contains("kabab") ||
            fullText.contains("bonfire") ||
            fullText.contains("lazania") ||
            fullText.contains("lasagna") ||
            fullText.contains("cream")
        return if (isSpecialtyOrStuffed) {
            R.drawable.img_food_pizza_malai_special
        } else {
            R.drawable.img_food_pizza_classic
        }
    }

    // 5. Pasta
    if (item.category == MenuCategory.PASTA || name.contains("pasta") || name.contains("alfredo") || name.contains("lasagna")) {
        return R.drawable.img_food_pasta
    }

    // 6. Sandwiches
    if (item.category == MenuCategory.SANDWICHES || name.contains("sandwich") || name.contains("club")) {
        return R.drawable.img_food_sandwich
    }

    // 7. Platters & Cheese Sticks
    if (item.category == MenuCategory.PLATTERS || name.contains("platter") || name.contains("stick")) {
        return if (name.contains("cheese stick") || name.contains("breadstick") || desc.contains("breadstick")) {
            R.drawable.img_food_pizza_malai_special
        } else {
            R.drawable.img_food_platter
        }
    }

    // 8. Shawarma
    if (item.category == MenuCategory.SHAWARMA || name.contains("shawarma")) {
        return R.drawable.img_food_shawarma
    }

    // 9. Wraps, Paratha Rolls & Stuffed Rolls
    if (item.category == MenuCategory.WRAPS_ROLLS ||
        name.contains("wrap") ||
        name.contains("roll") ||
        name.contains("pratha") ||
        name.contains("paratha")
    ) {
        return R.drawable.img_food_wrap_roll
    }

    // 10. Appetizers & Fries: distinguish Loaded/Pizza/Mayo Fries vs Plain Fries vs Wings/Nuggets
    if (item.category == MenuCategory.APPETIZERS ||
        name.contains("fries") ||
        name.contains("wing") ||
        name.contains("nugget") ||
        name.contains("shot")
    ) {
        return when {
            name.contains("fries") && (
                fullText.contains("loaded") ||
                    fullText.contains("pizza") ||
                    fullText.contains("cheese") ||
                    fullText.contains("mayo") ||
                    fullText.contains("garlic") ||
                    fullText.contains("chicken")
                ) -> R.drawable.img_food_fries_loaded
            name.contains("fries") || fullText.contains("potato") -> R.drawable.img_food_fries_plain
            else -> R.drawable.img_food_wings_nuggets
        }
    }

    return R.drawable.img_food_zinger_burger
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
            category = MenuCategory.fromNameOrLabel(cartItem.name),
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
