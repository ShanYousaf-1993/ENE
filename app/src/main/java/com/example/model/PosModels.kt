package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalPizza
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.OutdoorGrill
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.TakeoutDining
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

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

enum class MenuCategory(val label: String) {
    ALL("All"),
    FAST_FOOD("Fast Food"),
    DESI("Desi & Karahi"),
    BBQ("BBQ"),
    DRINKS("Drinks & Chai")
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

data class MenuItem(
    val id: String,
    val name: String,
    val pricePkr: Long,
    val tag: String,
    val icon: ImageVector,
    val accentColor: Color,
    val category: MenuCategory = MenuCategory.FAST_FOOD,
    val description: String = ""
)

data class HotDeal(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val originalPricePkr: Long,
    val dealPricePkr: Long,
    val accentColor: Color
) {
    val savingsPkr: Long get() = (originalPricePkr - dealPricePkr).coerceAtLeast(0L)
}

object DefaultDealsCatalog {
    val deals: List<HotDeal> = listOf(
        HotDeal(
            id = "deal_zinger_duo",
            title = "Zinger Duo Combo",
            subtitle = "2x Crispy Zinger Burgers + 1x Masala Fries + 2x Cold Drinks",
            badge = "BEST SELLER",
            originalPricePkr = 1590,
            dealPricePkr = 1250,
            accentColor = Color(0xFFF59E0B)
        ),
        HotDeal(
            id = "deal_family_karahi",
            title = "Faisalabad Family Karahi",
            subtitle = "Full Chicken Karahi + 4x Naan + Mint Raita + 1.5L Cold Drink",
            badge = "FAMILY FEAST",
            originalPricePkr = 2150,
            dealPricePkr = 1790,
            accentColor = Color(0xFFEF4444)
        ),
        HotDeal(
            id = "deal_biryani_lunch",
            title = "Royal Biryani Box",
            subtitle = "Special Chicken Biryani + Shami Kabab + Chilled Cold Drink",
            badge = "LUNCH SPECIAL",
            originalPricePkr = 720,
            dealPricePkr = 580,
            accentColor = Color(0xFFFB923C)
        ),
        HotDeal(
            id = "deal_pizza_party",
            title = "Oven Fresh Pizza Deal",
            subtitle = "1x Large Special Pizza + Crispy Masala Fries + 2x Drinks",
            badge = "HOT DEAL",
            originalPricePkr = 1690,
            dealPricePkr = 1390,
            accentColor = Color(0xFFFBBF24)
        )
    )
}

object DefaultMenuCatalog {
    val items: List<MenuItem> = listOf(
        MenuItem(
            id = "zinger",
            name = "Zinger Burger",
            pricePkr = 550,
            tag = "Fast Food",
            icon = Icons.Rounded.LunchDining,
            accentColor = Color(0xFFF59E0B),
            category = MenuCategory.FAST_FOOD,
            description = "Crispy golden chicken fillet, melted cheese & signature ENE garlic mayo"
        ),
        MenuItem(
            id = "biryani",
            name = "Chicken Biryani",
            pricePkr = 480,
            tag = "Desi",
            icon = Icons.Rounded.RiceBowl,
            accentColor = Color(0xFFFB923C),
            category = MenuCategory.DESI,
            description = "Aromatic saffron basmati rice layered with spicy Faisalabadi chicken"
        ),
        MenuItem(
            id = "karahi",
            name = "Karahi",
            pricePkr = 1450,
            tag = "Special",
            icon = Icons.Rounded.LocalFireDepartment,
            accentColor = Color(0xFFEF4444),
            category = MenuCategory.DESI,
            description = "Freshly wok-cooked chicken karahi with tomatoes, ginger & green chilies"
        ),
        MenuItem(
            id = "pizza",
            name = "Pizza",
            pricePkr = 1200,
            tag = "Oven Fresh",
            icon = Icons.Rounded.LocalPizza,
            accentColor = Color(0xFFFBBF24),
            category = MenuCategory.FAST_FOOD,
            description = "Stone-baked crust loaded with tikka chicken, olives & stretchy mozzarella"
        ),
        MenuItem(
            id = "fries",
            name = "Fries",
            pricePkr = 250,
            tag = "Sides",
            icon = Icons.Rounded.Fastfood,
            accentColor = Color(0xFFEAB308),
            category = MenuCategory.FAST_FOOD,
            description = "Crunchy hand-cut golden fries tossed in tangy chat masala"
        ),
        MenuItem(
            id = "cold_drink",
            name = "Cold Drink",
            pricePkr = 120,
            tag = "Chilled",
            icon = Icons.Rounded.LocalDrink,
            accentColor = Color(0xFF38BDF8),
            category = MenuCategory.DRINKS,
            description = "Ice-cold soft drink served fresh with your meal"
        ),
        MenuItem(
            id = "bbq_kabab",
            name = "Seekh Kabab",
            pricePkr = 650,
            tag = "BBQ",
            icon = Icons.Rounded.OutdoorGrill,
            accentColor = Color(0xFFF97316),
            category = MenuCategory.BBQ,
            description = "Smoky charcoal-grilled spiced skewers served with fresh mint chutney"
        ),
        MenuItem(
            id = "chai",
            name = "Doodh Patti Chai",
            pricePkr = 150,
            tag = "Hot",
            icon = Icons.Rounded.LocalCafe,
            accentColor = Color(0xFFD97706),
            category = MenuCategory.DRINKS,
            description = "Rich slow-simmered cardamom milk tea brewed fresh"
        )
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
