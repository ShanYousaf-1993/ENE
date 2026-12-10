package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.DinnerDining
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalPizza
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.OutdoorGrill
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PointOfSale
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
    CUSTOMER,
    ADMIN
}

data class CustomerProfile(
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
    APPETIZERS("Appetizers & Fries", Icons.Rounded.LocalFireDepartment, Color(0xFFFB7185)),
    PLATTERS("Platters & Sticks", Icons.Rounded.DinnerDining, Color(0xFFA78BFA)),
    BEVERAGES("Drinks & Sauces", Icons.Rounded.LocalDrink, Color(0xFF38BDF8));

    companion object {
        fun fromNameOrLabel(raw: String): MenuCategory {
            val cleaned = raw.trim()
            return entries.firstOrNull {
                it.name.equals(cleaned, ignoreCase = true) ||
                    it.label.equals(cleaned, ignoreCase = true)
            } ?: when {
                cleaned.contains("deal", ignoreCase = true) -> DEALS
                cleaned.contains("pizza", ignoreCase = true) || cleaned.contains("crust", ignoreCase = true) || cleaned.contains("topping", ignoreCase = true) -> PIZZA
                cleaned.contains("burger", ignoreCase = true) -> BURGERS
                cleaned.contains("sandwich", ignoreCase = true) -> SANDWICHES
                cleaned.contains("wrap", ignoreCase = true) || cleaned.contains("roll", ignoreCase = true) || cleaned.contains("pratha", ignoreCase = true) -> WRAPS_ROLLS
                cleaned.contains("shawarma", ignoreCase = true) -> SHAWARMA
                cleaned.contains("pasta", ignoreCase = true) -> PASTA
                cleaned.contains("wing", ignoreCase = true) || cleaned.contains("nugget", ignoreCase = true) || cleaned.contains("frie", ignoreCase = true) || cleaned.contains("appet", ignoreCase = true) -> APPETIZERS
                cleaned.contains("platter", ignoreCase = true) || cleaned.contains("stick", ignoreCase = true) -> PLATTERS
                cleaned.contains("drink", ignoreCase = true) || cleaned.contains("bev", ignoreCase = true) || cleaned.contains("sauce", ignoreCase = true) -> BEVERAGES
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

enum class ExpenseCategory(val label: String, val shortLabel: String, val icon: ImageVector, val accentColor: Color) {
    KITCHEN_GROCERIES("Kitchen / Groceries", "Kitchen", Icons.Rounded.Kitchen, Color(0xFFF59E0B)),
    STAFF_SALARY("Staff / Salary", "Staff", Icons.Rounded.Groups, Color(0xFF38BDF8)),
    UTILITY_BILLS("Utility Bills", "Utilities", Icons.Rounded.ElectricBolt, Color(0xFFFBBF24)),
    PACKAGING("Packaging", "Packaging", Icons.Rounded.Inventory2, Color(0xFFA78BFA)),
    MAINTENANCE("Maintenance", "Repair", Icons.Rounded.Build, Color(0xFFFB7185)),
    OTHER("Other", "Other", Icons.Rounded.Category, Color(0xFF94A3B8))
}

enum class PaidFrom(val label: String, val icon: ImageVector) {
    CASH_DRAWER("Cash Drawer", Icons.Rounded.PointOfSale),
    BANK_WALLET("Bank/Wallet", Icons.Rounded.AccountBalance)
}

enum class LedgerFilterTab(val label: String) {
    ALL("All Transactions"),
    ORDERS("Orders"),
    EXPENSES("Expenses")
}

enum class DateFilterOption(val label: String) {
    TODAY("Today"),
    YESTERDAY("Yesterday"),
    LAST_7_DAYS("7 Days"),
    ALL("All Dates")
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
        MenuItem("fries_plain", "Plain Fries", 180, "Cravings", MenuCategory.APPETIZERS, "Crispy salted golden potato fries", "S:180,L:330", sortOrder = 96),
        MenuItem("fries_loaded", "Loaded Fries", 330, "Cravings", MenuCategory.APPETIZERS, "Fries topped with chicken chunks, cheese & sauces", "S:330,L:500", sortOrder = 97),
        MenuItem("fries_pizza", "Pizza Fries", 350, "Cravings", MenuCategory.APPETIZERS, "Oven-baked fries with pizza sauce, olives & cheese", "S:350,L:600", sortOrder = 98),
        MenuItem("fries_mayo_garlic", "Mayo Garlic Fries", 250, "Cravings", MenuCategory.APPETIZERS, "Crispy fries drizzled with ENE garlic mayo", "S:250,L:400", sortOrder = 99),

        // === PLATTERS & CHEESE STICKS ===
        MenuItem("platter_shawarma", "Shawarma Platter", 700, "Platter", MenuCategory.PLATTERS, "Open shawarma platter with pita, chicken, fries & sauces", sortOrder = 110),
        MenuItem("platter_ene", "ENE Platter", 1099, "Signature", MenuCategory.PLATTERS, "Spin Roll, Oven Baked Wings, Fries & Dip Sauce", sortOrder = 111),
        MenuItem("cheese_stick", "Cheese Stick", 650, "Baked", MenuCategory.PLATTERS, "Oven-baked cheesy garlic breadsticks with dip", "M:650,L:950", sortOrder = 112),

        // === BEVERAGES & SAUCES ===
        MenuItem("bev_reg_drink", "Reg Drink", 80, "Chilled", MenuCategory.BEVERAGES, "Chilled regular soft drink", sortOrder = 120),
        MenuItem("bev_1l_drink", "1 Liter Drink", 170, "Chilled", MenuCategory.BEVERAGES, "1 Liter chilled soft drink bottle", sortOrder = 121),
        MenuItem("bev_1_5l_drink", "1.5 Liter Drink", 200, "Chilled", MenuCategory.BEVERAGES, "1.5 Liter chilled family drink bottle", sortOrder = 122),
        MenuItem("sauce_dip", "Dip Sauce / Sp Sauce", 50, "Sauce", MenuCategory.BEVERAGES, "Signature garlic mayo or spicy dip sauce", sortOrder = 123)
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
    val discountPkr: Long = 0L
) {
    val isSale: Boolean get() = type.equals("Sale", ignoreCase = true)
    val isExpense: Boolean get() = type.equals("Expense", ignoreCase = true)
}

data class ReceiptData(
    val orderId: String,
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
    val isSyncedToSheets: Boolean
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
