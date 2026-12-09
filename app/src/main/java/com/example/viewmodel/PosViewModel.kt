package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.API_URL
import com.example.data.GoogleSheetsApi
import com.example.data.PosRepository
import com.example.data.SettingsStore
import com.example.data.local.AppDatabase
import com.example.model.CartItem
import com.example.model.DateFilterOption
import com.example.model.ExpenseCategory
import com.example.model.LedgerFilterTab
import com.example.model.LedgerRecord
import com.example.model.MenuItem
import com.example.model.OrderType
import com.example.model.PaidFrom
import com.example.model.PaymentMethod
import com.example.model.PkrFormatter
import com.example.model.ReceiptData
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import kotlin.math.max

data class ToastMessage(
    val text: String,
    val isError: Boolean = false
)

data class PosUiState(
    val orderType: OrderType = OrderType.DINE_IN,
    val tableNumber: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "",
    val cartItems: List<CartItem> = emptyList(),
    val discountInput: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val isSubmitting: Boolean = false
) {
    val subtotalPkr: Long
        get() = cartItems.sumOf { it.lineTotal }

    val rawDiscountPkr: Long
        get() = discountInput.filter { it.isDigit() }.toLongOrNull() ?: 0L

    val appliedDiscountPkr: Long
        get() = rawDiscountPkr.coerceIn(0L, subtotalPkr)

    val grandTotalPkr: Long
        get() = max(0L, subtotalPkr - appliedDiscountPkr)

    val totalItemCount: Int
        get() = cartItems.sumOf { it.quantity }
}

data class ExpenseUiState(
    val category: ExpenseCategory = ExpenseCategory.KITCHEN_GROCERIES,
    val description: String = "",
    val amountInput: String = "",
    val paidFrom: PaidFrom = PaidFrom.CASH_DRAWER,
    val isSubmitting: Boolean = false
) {
    val parsedAmountPkr: Long
        get() = amountInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
}

data class DashboardFilterState(
    val selectedTab: LedgerFilterTab = LedgerFilterTab.ALL,
    val searchQuery: String = "",
    val dateFilter: DateFilterOption = DateFilterOption.ALL,
    val customDateMillis: Long? = null,
    val isRefreshing: Boolean = false,
    val lastSyncedAtMillis: Long? = null
)

data class DashboardUiState(
    val todaySalesPkr: Long = 0L,
    val todaySalesCount: Int = 0,
    val todayExpensesPkr: Long = 0L,
    val todayExpensesCount: Int = 0,
    val netCashBalancePkr: Long = 0L,
    val pendingSyncCount: Int = 0,
    val totalRecordsCount: Int = 0,
    val todayExpensesList: List<LedgerRecord> = emptyList(),
    val filteredRecords: List<LedgerRecord> = emptyList(),
    val selectedTab: LedgerFilterTab = LedgerFilterTab.ALL,
    val searchQuery: String = "",
    val dateFilter: DateFilterOption = DateFilterOption.ALL,
    val customDateMillis: Long? = null,
    val isRefreshing: Boolean = false,
    val lastSyncedAtMillis: Long? = null
)

class PosViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PosRepository = PosRepository(
        dao = AppDatabase.getInstance(application).transactionDao(),
        sheetsApi = GoogleSheetsApi(),
        settingsStore = SettingsStore(application)
    )

    private val _posState = MutableStateFlow(PosUiState())
    val posState: StateFlow<PosUiState> = _posState.asStateFlow()

    private val _expenseState = MutableStateFlow(ExpenseUiState())
    val expenseState: StateFlow<ExpenseUiState> = _expenseState.asStateFlow()

    private val _filterState = MutableStateFlow(DashboardFilterState())

    private val _activeReceipt = MutableStateFlow<ReceiptData?>(null)
    val activeReceipt: StateFlow<ReceiptData?> = _activeReceipt.asStateFlow()

    private val _showSheetsSettings = MutableStateFlow(false)
    val showSheetsSettings: StateFlow<Boolean> = _showSheetsSettings.asStateFlow()

    private val _toastEvents = MutableSharedFlow<ToastMessage>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<ToastMessage> = _toastEvents.asSharedFlow()

    val activeApiUrl: StateFlow<String> = repository.activeApiUrlFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = API_URL
    )

    val dashboardState: StateFlow<DashboardUiState> = combine(
        repository.transactionsFlow,
        _filterState
    ) { allRecords, filters ->
        val todayKey = PkrFormatter.formatDayKey(System.currentTimeMillis())
        val todayRecords = allRecords.filter { PkrFormatter.formatDayKey(it.timestampMillis) == todayKey }
        val todaySales = todayRecords.filter { it.isSale }
        val todayExpenses = todayRecords.filter { it.isExpense }
        val todaySalesSum = todaySales.sumOf { it.amount }
        val todayExpensesSum = todayExpenses.sumOf { it.amount }

        val filtered = filterRecords(allRecords, filters)

        DashboardUiState(
            todaySalesPkr = todaySalesSum,
            todaySalesCount = todaySales.size,
            todayExpensesPkr = todayExpensesSum,
            todayExpensesCount = todayExpenses.size,
            netCashBalancePkr = todaySalesSum - todayExpensesSum,
            pendingSyncCount = allRecords.count { !it.isSynced },
            totalRecordsCount = allRecords.size,
            todayExpensesList = todayExpenses,
            filteredRecords = filtered,
            selectedTab = filters.selectedTab,
            searchQuery = filters.searchQuery,
            dateFilter = filters.dateFilter,
            customDateMillis = filters.customDateMillis,
            isRefreshing = filters.isRefreshing,
            lastSyncedAtMillis = filters.lastSyncedAtMillis
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    init {
        viewModelScope.launch {
            val url = repository.activeApiUrlFlow.first()
            if (repository.isUrlConfigured(url)) {
                refreshFromGoogleSheets(silentOnUnconfigured = true)
            }
        }
    }

    fun isApiConfigured(url: String): Boolean = repository.isUrlConfigured(url)

    // --- POS Actions ---

    fun selectOrderType(type: OrderType) {
        _posState.update { it.copy(orderType = type) }
    }

    fun updateTableNumber(value: String) {
        _posState.update { it.copy(tableNumber = value) }
    }

    fun updateCustomerName(value: String) {
        _posState.update { it.copy(customerName = value) }
    }

    fun updateCustomerPhone(value: String) {
        _posState.update { it.copy(customerPhone = value) }
    }

    fun updateDeliveryAddress(value: String) {
        _posState.update { it.copy(deliveryAddress = value) }
    }

    fun addMenuItem(item: MenuItem) {
        _posState.update { state ->
            val existing = state.cartItems.find { it.id == item.id }
            val updatedCart = if (existing != null) {
                state.cartItems.map {
                    if (it.id == item.id) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                state.cartItems + CartItem(
                    id = item.id,
                    name = item.name,
                    unitPricePkr = item.pricePkr,
                    quantity = 1,
                    isCustom = false
                )
            }
            state.copy(cartItems = updatedCart)
        }
    }

    fun addCustomItem(name: String, pricePkr: Long) {
        val cleanName = name.trim()
        if (cleanName.isBlank() || pricePkr <= 0L) {
            emitToast("Enter a valid item name and PKR price", isError = true)
            return
        }
        val customId = "custom_${UUID.randomUUID().toString().take(8)}"
        _posState.update { state ->
            state.copy(
                cartItems = state.cartItems + CartItem(
                    id = customId,
                    name = cleanName,
                    unitPricePkr = pricePkr,
                    quantity = 1,
                    isCustom = true
                )
            )
        }
        emitToast("Added $cleanName (${PkrFormatter.formatPkr(pricePkr)})")
    }

    fun incrementCartItem(itemId: String) {
        _posState.update { state ->
            state.copy(
                cartItems = state.cartItems.map {
                    if (it.id == itemId) it.copy(quantity = it.quantity + 1) else it
                }
            )
        }
    }

    fun decrementCartItem(itemId: String) {
        _posState.update { state ->
            state.copy(
                cartItems = state.cartItems.mapNotNull {
                    if (it.id != itemId) it
                    else if (it.quantity > 1) it.copy(quantity = it.quantity - 1)
                    else null
                }
            )
        }
    }

    fun clearCart() {
        _posState.update {
            it.copy(
                cartItems = emptyList(),
                discountInput = "",
                tableNumber = "",
                customerName = "",
                customerPhone = "",
                deliveryAddress = ""
            )
        }
    }

    fun updateDiscountInput(input: String) {
        val digitsOnly = input.filter { it.isDigit() }.take(7)
        _posState.update { it.copy(discountInput = digitsOnly) }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _posState.update { it.copy(paymentMethod = method) }
    }

    fun submitSaleOrder() {
        val state = _posState.value
        if (state.isSubmitting) return
        if (state.cartItems.isEmpty()) {
            emitToast("Add at least one menu item to create an order", isError = true)
            return
        }

        viewModelScope.launch {
            _posState.update { it.copy(isSubmitting = true) }

            val now = System.currentTimeMillis()
            val orderId = generateOrderId("ENE", now)
            val customerLabel = buildCustomerOrTableLabel(state)
            val itemsSummary = buildItemsSummary(state)
            val grandTotal = state.grandTotalPkr
            val subtotal = state.subtotalPkr
            val discount = state.appliedDiscountPkr
            val cartSnapshot = state.cartItems.toList()

            val record = LedgerRecord(
                id = orderId,
                type = "Sale",
                orderType = state.orderType.label,
                customerOrCategory = customerLabel,
                itemsOrDescription = itemsSummary,
                paymentMethod = state.paymentMethod.label,
                amount = grandTotal,
                timestampMillis = now,
                isSynced = false,
                customerPhone = state.customerPhone.trim(),
                discountPkr = discount
            )

            val outcome = repository.saveTransaction(record)

            _posState.update {
                it.copy(
                    cartItems = emptyList(),
                    discountInput = "",
                    tableNumber = "",
                    customerName = "",
                    customerPhone = "",
                    deliveryAddress = "",
                    isSubmitting = false
                )
            }

            _activeReceipt.value = ReceiptData(
                orderId = orderId,
                orderType = state.orderType.label,
                customerOrTable = customerLabel,
                customerPhone = state.customerPhone.trim(),
                items = cartSnapshot,
                itemsSummaryText = itemsSummary,
                subtotalPkr = subtotal,
                discountPkr = discount,
                grandTotalPkr = grandTotal,
                paymentMethod = state.paymentMethod.label,
                timestampMillis = now,
                isSyncedToSheets = outcome.syncedToSheets
            )

            emitToast(outcome.message, isError = outcome.isError)
        }
    }

    fun openReceiptFromLedger(record: LedgerRecord) {
        if (!record.isSale) return
        _activeReceipt.value = ReceiptData(
            orderId = record.id,
            orderType = record.orderType,
            customerOrTable = record.customerOrCategory,
            customerPhone = record.customerPhone,
            items = emptyList(),
            itemsSummaryText = record.itemsOrDescription,
            subtotalPkr = record.amount + record.discountPkr,
            discountPkr = record.discountPkr,
            grandTotalPkr = record.amount,
            paymentMethod = record.paymentMethod,
            timestampMillis = record.timestampMillis,
            isSyncedToSheets = record.isSynced
        )
    }

    fun dismissReceiptModal() {
        _activeReceipt.value = null
    }

    // --- Expense Actions ---

    fun selectExpenseCategory(category: ExpenseCategory) {
        _expenseState.update { it.copy(category = category) }
    }

    fun updateExpenseDescription(value: String) {
        _expenseState.update { it.copy(description = value) }
    }

    fun updateExpenseAmount(value: String) {
        val digits = value.filter { it.isDigit() }.take(8)
        _expenseState.update { it.copy(amountInput = digits) }
    }

    fun selectPaidFrom(paidFrom: PaidFrom) {
        _expenseState.update { it.copy(paidFrom = paidFrom) }
    }

    fun submitExpense() {
        val state = _expenseState.value
        if (state.isSubmitting) return
        val amount = state.parsedAmountPkr
        val desc = state.description.trim()

        if (desc.isBlank()) {
            emitToast("Please enter an expense description", isError = true)
            return
        }
        if (amount <= 0L) {
            emitToast("Please enter a valid expense amount in PKR", isError = true)
            return
        }

        viewModelScope.launch {
            _expenseState.update { it.copy(isSubmitting = true) }
            val now = System.currentTimeMillis()
            val expenseId = generateOrderId("EXP", now)

            val record = LedgerRecord(
                id = expenseId,
                type = "Expense",
                orderType = "N/A",
                customerOrCategory = state.category.label,
                itemsOrDescription = desc,
                paymentMethod = state.paidFrom.label,
                amount = amount,
                timestampMillis = now,
                isSynced = false
            )

            val outcome = repository.saveTransaction(record)

            _expenseState.update {
                it.copy(
                    description = "",
                    amountInput = "",
                    isSubmitting = false
                )
            }
            emitToast(outcome.message, isError = outcome.isError)
        }
    }

    // --- Dashboard & Sync Actions ---

    fun selectLedgerTab(tab: LedgerFilterTab) {
        _filterState.update { it.copy(selectedTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun selectDateFilter(option: DateFilterOption) {
        _filterState.update { it.copy(dateFilter = option, customDateMillis = null) }
    }

    fun selectCustomDate(millis: Long?) {
        _filterState.update {
            it.copy(
                customDateMillis = millis,
                dateFilter = if (millis != null) DateFilterOption.ALL else it.dateFilter
            )
        }
    }

    fun refreshFromGoogleSheets(silentOnUnconfigured: Boolean = false) {
        if (_filterState.value.isRefreshing) return
        viewModelScope.launch {
            val currentUrl = repository.activeApiUrlFlow.first()
            if (!repository.isUrlConfigured(currentUrl)) {
                if (!silentOnUnconfigured) {
                    emitToast("Paste your Google Apps Script URL in Sheets Settings first.", isError = true)
                    _showSheetsSettings.value = true
                }
                return@launch
            }

            _filterState.update { it.copy(isRefreshing = true) }
            val outcome = repository.refreshAndSync()
            _filterState.update {
                it.copy(
                    isRefreshing = false,
                    lastSyncedAtMillis = if (outcome.success) System.currentTimeMillis() else it.lastSyncedAtMillis
                )
            }
            emitToast(outcome.message, isError = !outcome.success)
        }
    }

    fun openSheetsSettings() {
        _showSheetsSettings.value = true
    }

    fun closeSheetsSettings() {
        _showSheetsSettings.value = false
    }

    fun saveApiUrl(newUrl: String) {
        val trimmed = newUrl.trim()
        if (trimmed.isNotEmpty() && !trimmed.startsWith("https://")) {
            emitToast("Google Apps Script URL must start with https://", isError = true)
            return
        }
        viewModelScope.launch {
            repository.updateApiUrl(trimmed)
            _showSheetsSettings.value = false
            if (repository.isUrlConfigured(trimmed)) {
                emitToast("Google Sheets URL saved. Syncing now...")
                refreshFromGoogleSheets(silentOnUnconfigured = false)
            } else {
                emitToast("Reset to default API_URL constant")
            }
        }
    }

    fun resetApiUrl() {
        viewModelScope.launch {
            repository.resetApiUrl()
            emitToast("Restored code constant API_URL")
        }
    }

    // --- Helpers ---

    private fun buildCustomerOrTableLabel(state: PosUiState): String {
        val table = state.tableNumber.trim()
        val name = state.customerName.trim()
        val address = state.deliveryAddress.trim()
        return when {
            state.orderType == OrderType.DINE_IN && table.isNotBlank() && name.isNotBlank() ->
                "Table $table • $name"
            state.orderType == OrderType.DINE_IN && table.isNotBlank() ->
                "Table $table"
            state.orderType == OrderType.DELIVERY && name.isNotBlank() && address.isNotBlank() ->
                "$name • $address"
            state.orderType == OrderType.DELIVERY && address.isNotBlank() ->
                address
            name.isNotBlank() -> name
            state.customerPhone.isNotBlank() -> state.customerPhone.trim()
            state.orderType == OrderType.DINE_IN -> "Walk-in Table"
            state.orderType == OrderType.DELIVERY -> "Delivery Customer"
            else -> "Walk-in Customer"
        }
    }

    private fun buildItemsSummary(state: PosUiState): String {
        val itemsPart = state.cartItems.joinToString(", ") { "${it.quantity}x ${it.name}" }
        return if (state.appliedDiscountPkr > 0L) {
            "$itemsPart (Disc: ${PkrFormatter.formatPkr(state.appliedDiscountPkr)})"
        } else {
            itemsPart
        }
    }

    private fun generateOrderId(prefix: String, millis: Long): String {
        val shortNum = ((millis / 1000L) % 10000L).toString().padStart(4, '0')
        return "$prefix-$shortNum"
    }

    private fun filterRecords(
        records: List<LedgerRecord>,
        filters: DashboardFilterState
    ): List<LedgerRecord> {
        val query = filters.searchQuery.trim().lowercase()
        val nowMillis = System.currentTimeMillis()
        val todayKey = PkrFormatter.formatDayKey(nowMillis)
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayKey = PkrFormatter.formatDayKey(yesterdayCal.timeInMillis)
        val sevenDaysAgoMillis = nowMillis - 7L * 24L * 60L * 60L * 1000L
        val customKey = filters.customDateMillis?.let { PkrFormatter.formatDayKey(it) }

        return records.filter { rec ->
            val tabMatches = when (filters.selectedTab) {
                LedgerFilterTab.ALL -> true
                LedgerFilterTab.ORDERS -> rec.isSale
                LedgerFilterTab.EXPENSES -> rec.isExpense
            }
            if (!tabMatches) return@filter false

            val recDayKey = PkrFormatter.formatDayKey(rec.timestampMillis)
            val dateMatches = when {
                customKey != null -> recDayKey == customKey
                filters.dateFilter == DateFilterOption.TODAY -> recDayKey == todayKey
                filters.dateFilter == DateFilterOption.YESTERDAY -> recDayKey == yesterdayKey
                filters.dateFilter == DateFilterOption.LAST_7_DAYS -> rec.timestampMillis >= sevenDaysAgoMillis
                else -> true
            }
            if (!dateMatches) return@filter false

            if (query.isEmpty()) return@filter true
            rec.id.lowercase().contains(query) ||
                rec.customerOrCategory.lowercase().contains(query) ||
                rec.itemsOrDescription.lowercase().contains(query) ||
                rec.paymentMethod.lowercase().contains(query) ||
                rec.orderType.lowercase().contains(query)
        }
    }

    private fun emitToast(text: String, isError: Boolean = false) {
        _toastEvents.tryEmit(ToastMessage(text = text, isError = isError))
    }
}
