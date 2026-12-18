package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.DinnerDining
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalPizza
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.OutdoorGrill
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.TakeoutDining
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object BrandInfo {
    const val NAME = "Eat N Earn"
    const val SHORT_NAME = "ENE"
    const val TAGLINE = "Where Cravings Come True"
    const val QUALITY_SLOGAN = "Quality is our Priority"
    const val FOOTER_SLOGAN = "A Slice of Happiness in Every Bite!"
    const val ADDRESS = "Main Samundri Road, Hari Singh Pul, Faisalabad"
    const val SHORT_ADDRESS = "Hari Singh Pul, Samundri Rd, Faisalabad"
    const val PHONE = "0304-0231684"
}

enum class AppRole {
    AUTH,
    CUSTOMER
}

data class CustomerProfile(
    val customerId: String = "",
    val name: String,
    val email: String,
    val phone: String,
    val registeredAtMillis: Long,
    val isSyncedToUsersSheet: Boolean
)

enum class MenuCategory(
    val label: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    ALL("All", Icons.Rounded.Restaurant, Color(0xFFF59E0B)),
    DEALS("Special Deals", Icons.Rounded.LocalOffer, Color(0xFFEF4444)),
    PIZZA("Pizza", Icons.Rounded.LocalPizza, Color(0xFFFBBF24)),
    BURGERS("Burgers", Icons.Rounded.LunchDining, Color(0xFFF59E0B)),
    SANDWICHES("Sandwiches", Icons.Rounded.BakeryDining, Color(0xFFFB923C)),
    WRAPS_ROLLS("Wraps & Rolls", Icons.Rounded.Fastfood, Color(0xFFF97316)),
    SHAWARMA("Shawarma", Icons.Rounded.OutdoorGrill, Color(0xFFEA580C)),
    PASTA("Pasta", Icons.Rounded.RamenDining, Color(0xFFEAB308)),
    FRIES("Fries", Icons.Rounded.Fastfood, Color(0xFFF59E0B)),
    APPETIZERS("Appetizers", Icons.Rounded.LocalFireDepartment, Color(0xFFFB7185)),
    PLATTERS("Platters & Sticks", Icons.Rounded.DinnerDining, Color(0xFFA78BFA)),
    BEVERAGES("Drinks & Sauces", Icons.Rounded.LocalDrink, Color(0xFF38BDF8));

    companion object {
        fun fromNameOrLabel(raw: String): MenuCategory = resolve(rawCategory = raw)

        fun resolve(
            rawCategory: String,
            itemName: String = "",
            description: String = ""
        ): MenuCategory {
            val cleanedCat = rawCategory.trim()
            val lowerName = itemName.trim().lowercase(Locale.US)
            val lowerDesc = description.trim().lowercase(Locale.US)
            val lowerCat = cleanedCat.lowercase(Locale.US)

            // 1. Deals take top priority if explicitly marked as deal
            if (lowerCat.contains("deal") || lowerName.contains("deal")) {
                return DEALS
            }

            // 2. Unmistakable item-name overrides prevent Google Sheet fallback bugs
            //    (e.g., "Loaded Fries (S)" or "Pizza Fries" mistakenly falling into Burgers or Pizza)
            if (lowerName.isNotBlank()) {
                when {
                    lowerName.contains("fries") || lowerName.contains("fry") -> return FRIES
                    lowerName.contains("platter") || lowerName.contains("cheese stick") || lowerName.contains("breadstick") -> return PLATTERS
                    lowerName.contains("drink") ||
                        lowerName.contains("cola") ||
                        lowerName.contains("pepsi") ||
                        lowerName.contains("sprite") ||
                        lowerName.contains("7up") ||
                        lowerName.contains("fanta") ||
                        lowerName.contains("dew") ||
                        lowerName.contains("liter") ||
                        lowerName.contains("litre") ||
                        lowerName.contains("soda") ||
                        lowerName.contains("water") ||
                        lowerName.contains("sauce") ||
                        lowerName.contains("dip") ||
                        lowerName.contains("dynamite") ||
                        lowerName.contains("ketchup") -> return BEVERAGES
                    lowerName.contains("shawarma") -> return SHAWARMA
                    lowerName.contains("pasta") || lowerName.contains("alfredo") -> return PASTA
                    lowerName.contains("sandwich") -> return SANDWICHES
                    lowerName.contains("wrap") || lowerName.contains("roll") || lowerName.contains("pratha") || lowerName.contains("paratha") -> return WRAPS_ROLLS
                    lowerName.contains("wing") || lowerName.contains("nugget") || lowerName.contains("hot shot") -> return APPETIZERS
                    lowerName.contains("burger") -> return BURGERS
                    lowerName.contains("pizza") || lowerName.contains("crust") || lowerName.contains("topping") -> return PIZZA
                }
            }

            // 3. Match explicit category name or label
            return entries.firstOrNull {
                it.name.equals(cleanedCat, ignoreCase = true) ||
                    it.label.equals(cleanedCat, ignoreCase = true)
            } ?: when {
                lowerCat.contains("deal") -> DEALS
                lowerCat.contains("frie") || lowerCat.contains("fry") || lowerCat.contains("craving") -> FRIES
                lowerCat.contains("pizza") || lowerCat.contains("crust") || lowerCat.contains("topping") -> PIZZA
                lowerCat.contains("burger") -> BURGERS
                lowerCat.contains("sandwich") -> SANDWICHES
                lowerCat.contains("wrap") || lowerCat.contains("roll") || lowerCat.contains("pratha") || lowerCat.contains("paratha") -> WRAPS_ROLLS
                lowerCat.contains("shawarma") -> SHAWARMA
                lowerCat.contains("pasta") -> PASTA
                lowerCat.contains("wing") || lowerCat.contains("nugget") || lowerCat.contains("appet") || lowerCat.contains("starter") || lowerCat.contains("snack") -> APPETIZERS
                lowerCat.contains("platter") || lowerCat.contains("stick") -> PLATTERS
                lowerCat.contains("drink") || lowerCat.contains("bev") || lowerCat.contains("sauce") || lowerCat.contains("dip") -> BEVERAGES
                lowerDesc.contains("fries") -> FRIES
                else -> BURGERS
            }
        }
    }
}

enum class OrderType(val label: String, val icon: ImageVector) {
    DINE_IN("Dine-In", Icons.Rounded.Restaurant),
    TAKEAWAY("Takeaway", Icons.Rounded.TakeoutDining),
    DELIVERY("Delivery", Icons.Rounded.DeliveryDining)
}

enum class PaymentMethod(val label: String, val shortLabel: String, val icon: ImageVector) {
    CASH("Cash", "Cash", Icons.Rounded.Payments),
    JAZZCASH_EASYPAISA("JazzCash / EasyPaisa", "Wallet", Icons.Rounded.PhoneAndroid),
    BANK_TRANSFER("Bank Transfer", "Bank", Icons.Rounded.AccountBalance)
}

enum class OrderStatus(
    val label: String,
    val stepIndex: Int,
    val isTerminal: Boolean
) {
    PENDING("Order Placed", 0, false),
    CONFIRMED("Confirmed", 1, false),
    PREPARING("Preparing", 1, false),
    OUT_FOR_DELIVERY("Out for Delivery", 2, false),
    DELIVERED("Delivered", 3, true),
    CANCELLED("Cancelled", -1, true);

    fun displayLabel(orderType: String): String {
        return if (this == OUT_FOR_DELIVERY && !orderType.equals("Delivery", ignoreCase = true)) {
            "Ready for Pickup"
        } else {
            label
        }
    }

    companion object {
        fun fromRaw(raw: String?): OrderStatus {
            val cleaned = raw.orEmpty().trim().lowercase(Locale.US)
            if (cleaned.isBlank()) return PENDING
            return when {
                cleaned.contains("cancel") ||
                    cleaned.contains("reject") ||
                    cleaned.contains("declin") ||
                    cleaned.contains("void") -> CANCELLED

                cleaned.contains("deliver") ||
                    cleaned.contains("complet") ||
                    cleaned == "done" ||
                    cleaned.contains("served") ||
                    cleaned.contains("picked") ||
                    cleaned.contains("finish") ||
                    cleaned == "closed" -> DELIVERED

                cleaned.contains("out") ||
                    cleaned.contains("way") ||
                    cleaned.contains("dispatch") ||
                    cleaned.contains("rider") ||
                    cleaned.contains("ready") ||
                    cleaned.contains("serving") -> OUT_FOR_DELIVERY

                cleaned.contains("prepar") ||
                    cleaned.contains("cook") ||
                    cleaned.contains("kitchen") ||
                    cleaned.contains("bak") ||
                    cleaned.contains("progress") ||
                    cleaned.contains("process") -> PREPARING

                cleaned.contains("confirm") ||
                    cleaned.contains("accept") ||
                    cleaned.contains("approv") ||
                    cleaned.contains("receiv") -> CONFIRMED

                else -> PENDING
            }
        }
    }
}

data class PriceVariant(
    val label: String,
    val pricePkr: Long
)

data class MenuItem(
    val id: String,
    val name: String,
    val pricePkr: Long,
    val tag: String,
    val category: MenuCategory,
    val description: String = "",
    val variantsSpec: String = "", // e.g., "S:480,M:900,L:1200,XL:1650"
    val isDeal: Boolean = false,
    val sortOrder: Int = 100
) {
    val icon: ImageVector get() = category.icon
    val accentColor: Color get() = category.accentColor

    val variants: List<PriceVariant>
        get() = parseVariantsSpec(variantsSpec)

    val displayPriceRange: String
        get() {
            val list = variants
            return if (list.size > 1) {
                "Rs. ${list.first().pricePkr}–${list.last().pricePkr}"
            } else {
                PkrFormatter.formatPkr(pricePkr)
            }
        }

    companion object {
        fun parseVariantsSpec(spec: String): List<PriceVariant> {
            if (spec.isBlank()) return emptyList()
            return spec.split(",")
                .mapNotNull { token ->
                    val parts = token.split(":")
                    if (parts.size != 2) return@mapNotNull null
                    val lbl = parts[0].trim()
                    val price = parts[1].filter { it.isDigit() }.toLongOrNull() ?: return@mapNotNull null
                    if (lbl.isBlank() || price <= 0L) null else PriceVariant(lbl, price)
                }
        }
    }
}

object DefaultMenuCatalog {
    private const val REG_PIZZA_SIZES = "S:480,M:900,L:1200,XL:1650"
    private const val SPEC_PIZZA_SIZES = "S:550,M:999,L:1400,XL:1900"
    private const val CRUST_PIZZA_SIZES = "M:1050,L:1590,XL:1990"

    val items: List<MenuItem> = listOf(
        // === FEATURED & SPECIAL DEALS (All 14 from ENE Printed Flyers) ===
        MenuItem("deal_tiktok", "TikTok Deal", 2099, "TRENDING", MenuCategory.DEALS, "Special Large Pizza + Special Medium Pizza + 1.5L Drink", isDeal = true, sortOrder = 1),
        MenuItem("deal_dhamaka", "Dhamaka Deal", 2299, "HOT DEAL", MenuCategory.DEALS, "Special XL Pizza + 10 Hot Wings + 1.5L Drink", isDeal = true, sortOrder = 2),
        MenuItem("deal_weekend", "Weekend Deal", 1699, "WEEKEND", MenuCategory.DEALS, "Special Large Pizza + Special F1 Pasta + 1L Drink", isDeal = true, sortOrder = 3),
        MenuItem("deal_veshi", "Veshi Deal", 2699, "MEGA DEAL", MenuCategory.DEALS, "2 Special Large Pizzas + 1.5L Drink", isDeal = true, sortOrder = 4),
        MenuItem("deal_1", "Deal #1", 1050, "DEAL #1", MenuCategory.DEALS, "2 Small Pizzas (Reg. Flavor) + 1L Drink", isDeal = true, sortOrder = 5),
        MenuItem("deal_2", "Deal #2", 1480, "DEAL #2", MenuCategory.DEALS, "1 Medium Pizza (Reg. Flavor) + 5pc Hot Wings + Fries F1 + 1L Drink", isDeal = true, sortOrder = 6),
        MenuItem("deal_3", "Deal #3", 1899, "DEAL #3", MenuCategory.DEALS, "1 Large Pizza (Reg. Flavor) + 10pc Hot Wings + 1.5L Drink", isDeal = true, sortOrder = 7),
        MenuItem("deal_4", "Deal #4", 2199, "DEAL #4", MenuCategory.DEALS, "1 Large Pizza (Reg. Flavor) + 2 Zinger Burgers + 5pc Nuggets + 1.5L Drink", isDeal = true, sortOrder = 8),
        MenuItem("deal_5", "Deal #5", 1750, "DEAL #5", MenuCategory.DEALS, "1 Medium Pizza (Special Flavor) + F2 Pasta + 1L Drink", isDeal = true, sortOrder = 9),
        MenuItem("deal_6", "Deal #6", 1470, "DEAL #6", MenuCategory.DEALS, "4 Zinger Burgers + 1L Drink", isDeal = true, sortOrder = 10),
        MenuItem("deal_7", "Deal #7", 1030, "DEAL #7", MenuCategory.DEALS, "5 Chicken Shawarma + 1L Drink", isDeal = true, sortOrder = 11),
        MenuItem("deal_8", "Deal #8", 1099, "DEAL #8", MenuCategory.DEALS, "4 Zinger Shawarma + 1L Drink", isDeal = true, sortOrder = 12),
        MenuItem("deal_family_1", "Family Deal 1", 3450, "FAMILY", MenuCategory.DEALS, "1 XL Pizza + 1 Medium Pizza + 2 Zinger Burgers + Fries + 1.5L Drink", isDeal = true, sortOrder = 13),
        MenuItem("deal_family_2", "Family Deal 2", 3300, "FAMILY", MenuCategory.DEALS, "2 Large Pizzas (ENE Special) + Stuff Rolls + 1.5L Drink", isDeal = true, sortOrder = 14),

        // === REGULAR FLAVORS PIZZA (S:480, M:900, L:1200, XL:1650) ===
        MenuItem("pizza_tikka", "Chicken Tikka Pizza", 480, "Regular", MenuCategory.PIZZA, "Classic spiced chicken tikka & mozzarella", REG_PIZZA_SIZES, sortOrder = 20),
        MenuItem("pizza_fajita", "Chicken Fajita Pizza", 480, "Regular", MenuCategory.PIZZA, "Fajita marinated chicken, capsicum & onions", REG_PIZZA_SIZES, sortOrder = 21),
        MenuItem("pizza_supreme", "Chicken Supreme Pizza", 480, "Regular", MenuCategory.PIZZA, "Loaded chicken, olives, mushrooms & sweet corn", REG_PIZZA_SIZES, sortOrder = 22),
        MenuItem("pizza_veggie", "Veggie Lover Pizza", 480, "Regular", MenuCategory.PIZZA, "Fresh garden veggies & melted mozzarella", REG_PIZZA_SIZES, sortOrder = 23),
        MenuItem("pizza_cheese", "Cheese Lover Pizza", 480, "Regular", MenuCategory.PIZZA, "Double rich mozzarella & cheddar blend", REG_PIZZA_SIZES, sortOrder = 24),
        MenuItem("pizza_hot_spicy", "Hot & Spicy Pizza", 480, "Regular", MenuCategory.PIZZA, "Fiery jalapenos, spicy chicken & chili sauce", REG_PIZZA_SIZES, sortOrder = 25),

        // === SPECIAL FLAVORS PIZZA (S:550, M:999, L:1400, XL:1900) ===
        MenuItem("pizza_ene_special", "ENE Special Pizza", 550, "Special", MenuCategory.PIZZA, "House signature ENE loaded specialty pizza", SPEC_PIZZA_SIZES, sortOrder = 26),
        MenuItem("pizza_malai_boti", "Malai Boti Pizza", 550, "Special", MenuCategory.PIZZA, "Creamy charcoal malai boti chunks & white sauce", SPEC_PIZZA_SIZES, sortOrder = 27),
        MenuItem("pizza_bonfire", "Bonfire Pizza", 550, "Special", MenuCategory.PIZZA, "Smoky bonfire chicken with tangy fiery drizzle", SPEC_PIZZA_SIZES, sortOrder = 28),
        MenuItem("pizza_behari", "Behari Kabab Pizza", 550, "Special", MenuCategory.PIZZA, "Authentic spicy Behari kabab strips & onions", SPEC_PIZZA_SIZES, sortOrder = 29),
        MenuItem("pizza_lazania", "Lazania Pizza", 550, "Special", MenuCategory.PIZZA, "Creamy lasagna-style cheesy baked pizza", SPEC_PIZZA_SIZES, sortOrder = 30),

        // === CRUST & STUFFED PIZZA (M:1050, L:1590, XL:1990) ===
        MenuItem("crust_royal", "Royal Crust Pizza", 1050, "Stuffed Crust", MenuCategory.PIZZA, "Rich royal stuffed crust with special topping", CRUST_PIZZA_SIZES, sortOrder = 31),
        MenuItem("crust_crown", "Crown Crust Pizza", 1050, "Stuffed Crust", MenuCategory.PIZZA, "Signature crown crust filled with kabab bites", CRUST_PIZZA_SIZES, sortOrder = 32),
        MenuItem("crust_cheese_stuff", "Cheese Stuff Pizza", 1050, "Stuffed Crust", MenuCategory.PIZZA, "Molten mozzarella-stuffed golden crust", CRUST_PIZZA_SIZES, sortOrder = 33),
        MenuItem("crust_kabab_stuff", "Kabab Stuff Pizza", 1050, "Stuffed Crust", MenuCategory.PIZZA, "Seekh kabab stuffed crust edge to edge", CRUST_PIZZA_SIZES, sortOrder = 34),
        MenuItem("crust_ene_stuff", "ENE Stuff Pizza", 1050, "Stuffed Crust", MenuCategory.PIZZA, "Eat N Earn signature stuffed crust pizza", CRUST_PIZZA_SIZES, sortOrder = 35),
        MenuItem("pizza_extra_topping", "Extra Topping", 80, "Add-on", MenuCategory.PIZZA, "Extra cheese or chicken topping for pizza", "S:80,M:150,L:250,XL:350", sortOrder = 36),

        // === BURGERS ===
        MenuItem("burger_zinger", "Zinger Burger", 350, "Burger", MenuCategory.BURGERS, "Crispy golden zinger fillet with lettuce & mayo", sortOrder = 40),
        MenuItem("burger_patty", "Patty Burger", 260, "Burger", MenuCategory.BURGERS, "Juicy spiced chicken patty in a toasted bun", sortOrder = 41),
        MenuItem("burger_tower", "Tower Burger", 530, "Burger", MenuCategory.BURGERS, "Crispy zinger layered with hash brown & cheese", sortOrder = 42),
        MenuItem("burger_mighty", "Mighty Burger", 580, "Burger", MenuCategory.BURGERS, "Double crispy zinger fillets & double cheese", sortOrder = 43),

        // === SANDWICHES ===
        MenuItem("sand_mexican", "Mexican Sandwich", 580, "Sandwich", MenuCategory.SANDWICHES, "Toasted club sandwich with spicy Mexican chicken", sortOrder = 50),
        MenuItem("sand_crunch", "Crunch Sandwich", 630, "Sandwich", MenuCategory.SANDWICHES, "Crispy crunch chicken & melted cheese layers", sortOrder = 51),
        MenuItem("sand_malai_boti", "Malai Boti Sandwich", 670, "Sandwich", MenuCategory.SANDWICHES, "Creamy malai boti grilled club sandwich", sortOrder = 52),

        // === WRAPS, PRATHA ROLLS & STUF ROLLS ===
        MenuItem("wrap_arabic", "Arabic Wrap", 400, "Wrap", MenuCategory.WRAPS_ROLLS, "Garlic-marinated chicken wrapped in soft tortilla", sortOrder = 60),
        MenuItem("wrap_crunch", "Crunch Wrap", 430, "Wrap", MenuCategory.WRAPS_ROLLS, "Crispy fried chicken strips & special sauce wrap", sortOrder = 61),
        MenuItem("wrap_wrapster", "Wrapster", 450, "Wrap", MenuCategory.WRAPS_ROLLS, "Signature ENE loaded cheesy crunch wrapster", sortOrder = 62),
        MenuItem("roll_zinger_pratha", "Zinger Roll Pratha", 300, "Pratha Roll", MenuCategory.WRAPS_ROLLS, "Crispy zinger rolled in flaky golden paratha", sortOrder = 63),
        MenuItem("roll_malai_pratha", "Malai Boti Roll Pratha", 330, "Pratha Roll", MenuCategory.WRAPS_ROLLS, "Creamy malai boti & chutney in paratha", sortOrder = 64),
        MenuItem("roll_kabab_pratha", "Kabab Roll Pratha", 300, "Pratha Roll", MenuCategory.WRAPS_ROLLS, "Smoky seekh kabab rolled in fresh paratha", sortOrder = 65),
        MenuItem("roll_cheese_pratha", "Cheese Roll Pratha", 330, "Pratha Roll", MenuCategory.WRAPS_ROLLS, "Cheesy chicken roll wrapped in crisp paratha", sortOrder = 66),
        MenuItem("stuf_garlic", "Garlic Stuf Roll", 500, "Stuf Roll", MenuCategory.WRAPS_ROLLS, "Oven-baked garlic butter stuffed rolls", sortOrder = 67),
        MenuItem("stuf_kabab", "Kabab Stuf Roll", 550, "Stuf Roll", MenuCategory.WRAPS_ROLLS, "Oven-baked seekh kabab & cheese stuffed rolls", sortOrder = 68),
        MenuItem("stuf_malai_boti", "Malai Boti Stuf Roll", 600, "Stuf Roll", MenuCategory.WRAPS_ROLLS, "Oven-baked malai boti & mozzarella stuffed rolls", sortOrder = 69),

        // === SHAWARMA ===
        MenuItem("shawarma_chicken", "Chicken Shawarma", 190, "Shawarma", MenuCategory.SHAWARMA, "Classic garlic sauce & spiced chicken shawarma", sortOrder = 70),
        MenuItem("shawarma_zinger", "Zinger Shawarma", 250, "Shawarma", MenuCategory.SHAWARMA, "Crispy zinger strips wrapped in pita bread", sortOrder = 71),
        MenuItem("shawarma_sp_zinger", "Special Zinger Shawarma", 300, "Shawarma", MenuCategory.SHAWARMA, "Loaded special zinger shawarma with extra sauce", sortOrder = 72),
        MenuItem("shawarma_malai", "Malai Boti Shawarma", 300, "Shawarma", MenuCategory.SHAWARMA, "Tender malai boti chunks & creamy garlic dip", sortOrder = 73),
        MenuItem("shawarma_kabab", "Kabab Shawarma", 250, "Shawarma", MenuCategory.SHAWARMA, "Grilled seekh kabab shawarma with salad", sortOrder = 74),
        MenuItem("shawarma_cheese", "Cheese Shawarma", 270, "Shawarma", MenuCategory.SHAWARMA, "Melted cheese & juicy chicken shawarma", sortOrder = 75),

        // === PASTA (F1 / F2) ===
        MenuItem("pasta_ene_special", "ENE Special Pasta", 400, "Pasta", MenuCategory.PASTA, "Oven-baked signature ENE cheesy pasta", "F1:400,F2:700", sortOrder = 80),
        MenuItem("pasta_creamy", "Creamy Pasta", 350, "Pasta", MenuCategory.PASTA, "Rich Alfredo creamy chicken pasta", "F1:350,F2:650", sortOrder = 81),
        MenuItem("pasta_crunch", "Crunch Pasta", 450, "Pasta", MenuCategory.PASTA, "Creamy baked pasta topped with crispy zinger", "F1:450,F2:750", sortOrder = 82),
        MenuItem("pasta_flaming", "Flaming Pasta", 350, "Pasta", MenuCategory.PASTA, "Spicy fiery red-sauce baked pasta", "F1:350,F2:650", sortOrder = 83),

        // === APPETIZERS & CRAVINGS (FRIES) ===
        MenuItem("app_hot_wings_6", "Hot Wings (6pcs)", 350, "Appetizer", MenuCategory.APPETIZERS, "6 crispy spiced chicken wings", sortOrder = 90),
        MenuItem("app_hot_wings_12", "Hot Wings (12pcs)", 650, "Appetizer", MenuCategory.APPETIZERS, "12 crispy spiced chicken wings", sortOrder = 91),
        MenuItem("app_baked_wings_10", "Oven Baked Wings (10pcs)", 700, "Appetizer", MenuCategory.APPETIZERS, "10 glazed oven-baked smoky wings", sortOrder = 92),
        MenuItem("app_baked_wings_20", "Oven Baked Wings (20pcs)", 1350, "Appetizer", MenuCategory.APPETIZERS, "20 glazed oven-baked wings party pack", sortOrder = 93),
        MenuItem("app_nuggets_5", "Nuggets (5pcs)", 250, "Appetizer", MenuCategory.APPETIZERS, "5 golden crispy chicken nuggets", sortOrder = 94),
        MenuItem("app_nuggets_10", "Nuggets (10pcs)", 470, "Appetizer", MenuCategory.APPETIZERS, "10 golden crispy chicken nuggets", sortOrder = 95),
        MenuItem("fries_plain", "Plain Fries", 180, "Fries", MenuCategory.FRIES, "Crispy salted golden potato fries", "S:180,L:330", sortOrder = 96),
        MenuItem("fries_loaded", "Loaded Fries", 330, "Fries", MenuCategory.FRIES, "Fries topped with chicken chunks, cheese & sauces", "S:330,L:500", sortOrder = 97),
        MenuItem("fries_pizza", "Pizza Fries", 350, "Fries", MenuCategory.FRIES, "Oven-baked fries with pizza sauce, olives & cheese", "S:350,L:600", sortOrder = 98),
        MenuItem("fries_mayo_garlic", "Mayo Garlic Fries", 250, "Fries", MenuCategory.FRIES, "Crispy fries drizzled with ENE garlic mayo", "S:250,L:400", sortOrder = 99),

        // === PLATTERS & CHEESE STICKS ===
        MenuItem("platter_shawarma", "Shawarma Platter", 700, "Platter", MenuCategory.PLATTERS, "Open shawarma platter with pita, chicken, fries & sauces", sortOrder = 110),
        MenuItem("platter_ene", "ENE Platter", 1099, "Signature", MenuCategory.PLATTERS, "Spin Roll, Oven Baked Wings, Fries & Dip Sauce", sortOrder = 111),
        MenuItem("cheese_stick", "Cheese Stick", 650, "Baked", MenuCategory.PLATTERS, "Oven-baked cheesy garlic breadsticks with dip", "M:650,L:950", sortOrder = 112),

        // === BEVERAGES & SAUCES ===
        MenuItem("bev_reg_drink", "Reg Drink", 80, "Chilled", MenuCategory.BEVERAGES, "Chilled regular soft drink", sortOrder = 120),
        MenuItem("bev_1l_drink", "1 Liter Drink", 170, "Chilled", MenuCategory.BEVERAGES, "1 Liter chilled soft drink bottle", sortOrder = 121),
        MenuItem("bev_1_5l_drink", "1.5 Liter Drink", 200, "Chilled", MenuCategory.BEVERAGES, "1.5 Liter chilled family drink bottle", sortOrder = 122),
        MenuItem("sauce_dip", "Dip Sauce / Sp Sauce", 50, "Sauce", MenuCategory.BEVERAGES, "Signature garlic mayo or spicy dip sauce", sortOrder = 123),
        MenuItem("sauce_garlic_mayo", "Garlic Mayo Sauce", 60, "Sauce", MenuCategory.BEVERAGES, "Creamy house-made garlic mayo dipping sauce", sortOrder = 124),
        MenuItem("sauce_dynamite", "Dynamite / Chili Sauce", 70, "Sauce", MenuCategory.BEVERAGES, "Tangy fiery dynamite dipping sauce for burgers, wraps & fries", sortOrder = 125)
    )
}

data class CartItem(
    val id: String,
    val name: String,
    val unitPricePkr: Long,
    val quantity: Int,
    val isCustom: Boolean = false
) {
    val lineTotal: Long get() = unitPricePkr * quantity
}

data class LedgerRecord(
    val id: String,
    val type: String, // "Sale" or "Expense"
    val orderType: String, // "Dine-In", "Takeaway", "Delivery", "N/A"
    val customerOrCategory: String,
    val itemsOrDescription: String,
    val paymentMethod: String,
    val amount: Long,
    val timestampMillis: Long,
    val isSynced: Boolean,
    val customerPhone: String = "",
    val discountPkr: Long = 0L,
    val status: String = OrderStatus.PENDING.label
) {
    val isSale: Boolean get() = type.equals("Sale", ignoreCase = true)
    val isExpense: Boolean get() = type.equals("Expense", ignoreCase = true)
    val orderStatus: OrderStatus get() = OrderStatus.fromRaw(status)
    val isActiveOrder: Boolean get() = isSale && !orderStatus.isTerminal
    val isHistoryOrder: Boolean get() = isSale && orderStatus.isTerminal
}

data class ReceiptData(
    val orderId: String,
    val customerId: String = "",
    val orderType: String,
    val customerOrTable: String,
    val customerPhone: String,
    val items: List<CartItem>,
    val itemsSummaryText: String,
    val subtotalPkr: Long,
    val discountPkr: Long,
    val grandTotalPkr: Long,
    val paymentMethod: String,
    val timestampMillis: Long,
    val isSyncedToSheets: Boolean,
    val kitchenNote: String = ""
)

object PkrFormatter {
    private val numberFormat: NumberFormat
        get() = NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 0
        }

    fun formatPkr(amount: Long): String {
        val sign = if (amount < 0) "-" else ""
        return "${sign}PKR ${numberFormat.format(abs(amount))}"
    }

    fun formatPkr(amount: Double): String = formatPkr(amount.roundToLong())

    fun formatRs(amount: Long): String {
        val sign = if (amount < 0) "-" else ""
        return "${sign}Rs. ${numberFormat.format(abs(amount))}"
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
        return sdf.format(Date(millis))
    }

    fun formatTimeOnly(millis: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.US)
        return sdf.format(Date(millis))
    }

    fun formatDayKey(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(millis))
    }
}
