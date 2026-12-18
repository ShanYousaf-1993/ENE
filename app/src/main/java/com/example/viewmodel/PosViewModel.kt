package com.example.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppUpdateChecker
import com.example.data.AppUpdateInfo
import com.example.data.GoogleSheetsApi
import com.example.data.PosRepository
import com.example.data.SettingsStore
import com.example.data.local.AppDatabase
import com.example.model.AppRole
import com.example.model.CartItem
import com.example.model.CustomerProfile
import com.example.model.DefaultMenuCatalog
import com.example.model.LedgerRecord
import com.example.model.MenuCategory
import com.example.model.MenuItem
import com.example.model.OrderType
import com.example.model.PaymentMethod
import com.example.model.PkrFormatter
import com.example.model.PriceVariant
import com.example.model.ReceiptData
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ToastMessage(
    val text: String,
    val isError: Boolean = false
)

enum class AuthMode {
    LOGIN,
    SIGN_UP
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val isSubmitting: Boolean = false,
    val validationError: String? = null,
    val showSwitchToLoginAction: Boolean = false
)

data class CustomerOrderUiState(
    val selectedCategory: MenuCategory = MenuCategory.ALL,
    val searchQuery: String = "",
    val cartItems: List<CartItem> = emptyList(),
    val orderType: OrderType = OrderType.DELIVERY,
    val deliveryAddress: String = "",
    val kitchenNote: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val isSubmitting: Boolean = false
) {
    val totalItemCount: Int get() = cartItems.sumOf { it.quantity }
    val grandTotalPkr: Long get() = cartItems.sumOf { it.lineTotal }
}

class PosViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val settingsStore = SettingsStore(application)
    private val sheetsApi = GoogleSheetsApi()
    private val updateChecker = AppUpdateChecker(application, sheetsApi)

    private val repository: PosRepository = PosRepository(
        dao = db.transactionDao(),
        menuDao = db.menuDao(),
        sheetsApi = sheetsApi,
        settingsStore = settingsStore
    )

    val isDarkTheme: StateFlow<Boolean> = settingsStore.isDarkThemeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val appRole: StateFlow<AppRole> = repository.appRoleFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppRole.AUTH
    )

    val customerProfile: StateFlow<CustomerProfile?> = repository.customerProfileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val menuItems: StateFlow<List<MenuItem>> = repository.menuItemsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DefaultMenuCatalog.items
    )

    private val _authState = MutableStateFlow(AuthUiState(mode = AuthMode.LOGIN))
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _customerOrderState = MutableStateFlow(CustomerOrderUiState())
    val customerOrderState: StateFlow<CustomerOrderUiState> = _customerOrderState.asStateFlow()

    private val _activeReceipt = MutableStateFlow<ReceiptData?>(null)
    val activeReceipt: StateFlow<ReceiptData?> = _activeReceipt.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppUpdateInfo?>(null)
    val availableUpdate: StateFlow<AppUpdateInfo?> = _availableUpdate.asStateFlow()

    private val _isRefreshingMenu = MutableStateFlow(false)
    val isRefreshingMenu: StateFlow<Boolean> = _isRefreshingMenu.asStateFlow()

    private val _isRefreshingOrders = MutableStateFlow(false)
    val isRefreshingOrders: StateFlow<Boolean> = _isRefreshingOrders.asStateFlow()

    private val _lastOrdersSyncedMillis = MutableStateFlow(0L)
    val lastOrdersSyncedMillis: StateFlow<Long> = _lastOrdersSyncedMillis.asStateFlow()

    private val _toastEvents = MutableSharedFlow<ToastMessage>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<ToastMessage> = _toastEvents.asSharedFlow()

    val customerOrders: StateFlow<List<LedgerRecord>> = combine(
        repository.transactionsFlow,
        repository.customerProfileFlow
    ) { allRecords, profile ->
        if (profile == null) {
            emptyList()
        } else {
            val nameLower = profile.name.trim().lowercase()
            val phoneClean = profile.phone.filter { it.isDigit() }
            allRecords.filter { rec ->
                if (!rec.isSale) return@filter false
                val matchesPhone = phoneClean.length >= 7 &&
                    (rec.customerPhone.filter { it.isDigit() }.endsWith(phoneClean.takeLast(7)) ||
                        rec.customerOrCategory.filter { it.isDigit() }.endsWith(phoneClean.takeLast(7)))
                val matchesName = nameLower.isNotBlank() &&
                    rec.customerOrCategory.lowercase().contains(nameLower)
                matchesPhone || matchesName
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private var menuRefreshJob: Job? = null
    private var ordersRefreshJob: Job? = null
    private var updateCheckJob: Job? = null
    private var lastForegroundRefreshMillis: Long = 0L
    private var lastMenuRefreshMillis: Long = 0L
    private var lastOrdersRefreshAttemptMillis: Long = 0L
    private var dismissedUpdateVersionCodeInSession: Int = 0

    init {
        refreshLiveDataFromSheets(force = true)
        viewModelScope.launch {
            val savedAddress = repository.getSavedDeliveryAddress()
            if (savedAddress.isNotBlank()) {
                _customerOrderState.update { state ->
                    if (state.deliveryAddress.isBlank()) state.copy(deliveryAddress = savedAddress) else state
                }
            }
        }
    }

    /**
     * Called automatically whenever the app launches or resumes into the foreground (ON_START / ON_RESUME).
     * Immediately fetches live menu/deals/PKR prices (?action=menu) and appConfig update check
     * (?action=appConfig&app=customer) without requiring any manual refresh.
     */
    fun onAppForegrounded() {
        refreshLiveDataFromSheets(force = false)
    }

    /**
     * Called automatically whenever the customer enters or switches back to the Menu screen.
     * Ensures Google Sheet menu/price changes are reflected immediately when online.
     */
    fun onMenuEntered() {
        refreshMenuOnlyFromSheets(force = false)
    }

    /**
     * Called automatically when entering My Orders or polling live order statuses.
     */
    fun onOrdersScreenEntered() {
        refreshOrdersSilentlyFromSheets(force = false)
    }

    /**
     * Triggered by pull-to-refresh or the live Refresh button on My Orders (Track / History).
     */
    fun onPullToRefreshOrders() {
        if (_isRefreshingOrders.value) return
        viewModelScope.launch {
            _isRefreshingOrders.value = true
            try {
                val profile = customerProfile.value ?: repository.getCurrentCustomerProfile()
                val synced = if (profile != null) {
                    repository.syncCustomerOrdersFromSheets(profile)
                } else {
                    false
                }
                if (synced) {
                    val now = System.currentTimeMillis()
                    lastOrdersRefreshAttemptMillis = now
                    _lastOrdersSyncedMillis.value = now
                }
                emitToast(
                    text = if (synced) "Order status updated!" else "Showing latest saved orders (check internet to sync)",
                    isError = !synced
                )
            } finally {
                _isRefreshingOrders.value = false
            }
        }
    }

    fun refreshOrdersSilentlyFromSheets(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastOrdersRefreshAttemptMillis < ORDERS_REFRESH_DEBOUNCE_MS) {
            return
        }
        lastOrdersRefreshAttemptMillis = now

        if (ordersRefreshJob?.isActive != true) {
            ordersRefreshJob = viewModelScope.launch {
                val profile = customerProfile.value ?: repository.getCurrentCustomerProfile() ?: return@launch
                val synced = repository.syncCustomerOrdersFromSheets(profile)
                if (synced) {
                    _lastOrdersSyncedMillis.value = System.currentTimeMillis()
                }
            }
        }
    }

    /**
     * Triggered by pull-to-refresh on the Menu screen for instant manual sync of live prices & deals.
     */
    fun onPullToRefreshMenu() {
        if (_isRefreshingMenu.value) return
        viewModelScope.launch {
            _isRefreshingMenu.value = true
            try {
                repository.seedMenuIfEmpty()
                val synced = repository.refreshMenuSilentlyFromSheets()
                lastMenuRefreshMillis = System.currentTimeMillis()
                lastForegroundRefreshMillis = lastMenuRefreshMillis
                emitToast(
                    text = if (synced) "Live menu & prices updated!" else "Showing saved menu (check internet to sync)",
                    isError = !synced
                )
            } finally {
                _isRefreshingMenu.value = false
            }
        }
    }

    private fun refreshMenuOnlyFromSheets(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastMenuRefreshMillis < FOREGROUND_REFRESH_DEBOUNCE_MS) {
            return
        }
        lastMenuRefreshMillis = now

        if (menuRefreshJob?.isActive != true) {
            menuRefreshJob = viewModelScope.launch {
                repository.seedMenuIfEmpty()
                repository.refreshMenuSilentlyFromSheets()
            }
        }
    }

    private fun refreshLiveDataFromSheets(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastForegroundRefreshMillis < FOREGROUND_REFRESH_DEBOUNCE_MS) {
            return
        }
        lastForegroundRefreshMillis = now

        refreshMenuOnlyFromSheets(force = true)
        refreshOrdersSilentlyFromSheets(force = force)

        if (updateCheckJob?.isActive != true) {
            updateCheckJob = viewModelScope.launch {
                val update = updateChecker.checkForUpdateSilently()
                if (update == null) {
                    _availableUpdate.value = null
                    return@launch
                }
                if (update.forceUpdate) {
                    _availableUpdate.value = update
                    return@launch
                }
                val persistedDismissed = settingsStore.getDismissedUpdateVersionCode()
                val isDismissedForVersion =
                    update.latestVersionCode <= dismissedUpdateVersionCodeInSession ||
                        update.latestVersionCode <= persistedDismissed
                if (!isDismissedForVersion) {
                    _availableUpdate.value = update
                }
            }
        }
    }

    companion object {
        private const val FOREGROUND_REFRESH_DEBOUNCE_MS = 1_500L
        private const val ORDERS_REFRESH_DEBOUNCE_MS = 4_000L
    }

    fun onUpdateNowClicked() {
        val current = _availableUpdate.value
        if (current != null && !current.forceUpdate) {
            dismissedUpdateVersionCodeInSession = current.latestVersionCode
            _availableUpdate.value = null
        }
    }

    fun dismissUpdateDialog() {
        val current = _availableUpdate.value
        if (current != null && !current.forceUpdate) {
            dismissedUpdateVersionCodeInSession = current.latestVersionCode
            _availableUpdate.value = null
            viewModelScope.launch {
                settingsStore.setDismissedUpdateVersionCode(current.latestVersionCode)
            }
        }
    }

    fun toggleThemeMode() {
        val nextIsDark = !isDarkTheme.value
        viewModelScope.launch {
            settingsStore.setDarkTheme(nextIsDark)
        }
    }

    // --- Customer Login (default) & Sign Up ---

    fun selectAuthMode(mode: AuthMode) {
        _authState.update {
            it.copy(
                mode = mode,
                validationError = null,
                showSwitchToLoginAction = false
            )
        }
    }

    fun updateAuthFullName(value: String) {
        _authState.update {
            it.copy(
                fullName = value,
                validationError = null,
                showSwitchToLoginAction = false
            )
        }
    }

    fun updateAuthEmail(value: String) {
        _authState.update {
            it.copy(
                email = value,
                validationError = null,
                showSwitchToLoginAction = false
            )
        }
    }

    fun updateAuthPhone(value: String) {
        _authState.update {
            it.copy(
                phone = value,
                validationError = null,
                showSwitchToLoginAction = false
            )
        }
    }

    fun submitAuth() {
        when (_authState.value.mode) {
            AuthMode.LOGIN -> loginCustomer()
            AuthMode.SIGN_UP -> registerCustomer()
        }
    }

    fun loginCustomer() {
        val state = _authState.value
        if (state.isSubmitting) return

        val name = state.fullName.trim()
        // Keep phone strictly as String so leading zeros (e.g. 0304...) are preserved
        val phone = state.phone.trim()
        val phoneDigits = phone.filter { it.isDigit() }

        if (name.length < 2) {
            _authState.update {
                it.copy(
                    validationError = "Please enter your full name",
                    showSwitchToLoginAction = false
                )
            }
            return
        }
        if (phoneDigits.isBlank()) {
            _authState.update {
                it.copy(
                    validationError = "Mobile / WhatsApp number is required",
                    showSwitchToLoginAction = false
                )
            }
            return
        }
        if (phoneDigits.length < 10) {
            _authState.update {
                it.copy(
                    validationError = "Enter a valid Mobile / WhatsApp number (e.g. 0304-0231684)",
                    showSwitchToLoginAction = false
                )
            }
            return
        }

        viewModelScope.launch {
            _authState.update {
                it.copy(
                    isSubmitting = true,
                    validationError = null,
                    showSwitchToLoginAction = false
                )
            }
            val outcome = repository.loginCustomer(name = name, phone = phone)
            if (outcome.profile != null) {
                _authState.value = AuthUiState(mode = AuthMode.LOGIN)
                refreshLiveDataFromSheets(force = true)
                emitToast(outcome.message, isError = false)
            } else {
                _authState.update {
                    it.copy(
                        isSubmitting = false,
                        validationError = outcome.message,
                        showSwitchToLoginAction = false
                    )
                }
                emitToast(outcome.message, isError = true)
            }
        }
    }

    fun registerCustomer() {
        val state = _authState.value
        if (state.isSubmitting) return

        val name = state.fullName.trim()
        val email = state.email.trim()
        // Keep phone strictly as String so leading zeros (e.g. 0304...) are preserved
        val phone = state.phone.trim()
        val phoneDigits = phone.filter { it.isDigit() }

        if (name.length < 2) {
            _authState.update {
                it.copy(
                    validationError = "Please enter your full name",
                    showSwitchToLoginAction = false
                )
            }
            return
        }
        if (phoneDigits.isBlank()) {
            _authState.update {
                it.copy(
                    validationError = "Mobile / WhatsApp number is required",
                    showSwitchToLoginAction = false
                )
            }
            return
        }
        if (phoneDigits.length < 10) {
            _authState.update {
                it.copy(
                    validationError = "Enter a valid Mobile / WhatsApp number (e.g. 0304-0231684)",
                    showSwitchToLoginAction = false
                )
            }
            return
        }
        if (email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authState.update {
                it.copy(
                    validationError = "Please enter a valid email address or leave it blank",
                    showSwitchToLoginAction = false
                )
            }
            return
        }

        viewModelScope.launch {
            _authState.update {
                it.copy(
                    isSubmitting = true,
                    validationError = null,
                    showSwitchToLoginAction = false
                )
            }
            val outcome = repository.registerCustomer(name = name, email = email, phone = phone)
            if (outcome.isAlreadyRegistered) {
                _authState.update {
                    it.copy(
                        isSubmitting = false,
                        validationError = "This customer is already registered",
                        showSwitchToLoginAction = true
                    )
                }
                emitToast("This customer is already registered", isError = true)
            } else if (outcome.profile != null) {
                _authState.value = AuthUiState(mode = AuthMode.LOGIN)
                refreshLiveDataFromSheets(force = true)
                emitToast(outcome.message, isError = false)
            } else {
                _authState.update {
                    it.copy(
                        isSubmitting = false,
                        validationError = outcome.message,
                        showSwitchToLoginAction = false
                    )
                }
                emitToast(outcome.message, isError = true)
            }
        }
    }

    fun logoutCustomer() {
        viewModelScope.launch {
            _customerOrderState.value = CustomerOrderUiState()
            _authState.value = AuthUiState(mode = AuthMode.LOGIN)
            repository.logoutCustomer()
            emitToast("Signed out")
        }
    }

    // --- Customer Ordering Actions ---

    fun selectCustomerCategory(category: MenuCategory) {
        _customerOrderState.update { it.copy(selectedCategory = category) }
    }

    fun updateCustomerSearchQuery(query: String) {
        _customerOrderState.update { it.copy(searchQuery = query) }
    }

    fun addMenuItemToCustomerCart(
        item: MenuItem,
        variant: PriceVariant? = null,
        quantity: Int = 1,
        selectedFlavor: String = "",
        kitchenNote: String = ""
    ) {
        val safeQty = quantity.coerceAtLeast(1)
        val cleanFlavor = selectedFlavor.trim()
        val cleanNote = kitchenNote.trim()
        val baseId = if (variant != null) "${item.id}_${variant.label}" else item.id
        val cartId = buildString {
            append(baseId)
            if (cleanFlavor.isNotBlank()) append("_f_${cleanFlavor.lowercase()}")
            if (cleanNote.isNotBlank()) append("_n_${cleanNote.lowercase().hashCode()}")
        }
        val baseName = if (variant != null) "${item.name} (${variant.label})" else item.name
        val cartName = buildString {
            append(baseName)
            if (cleanFlavor.isNotBlank()) append(" [$cleanFlavor]")
            if (cleanNote.isNotBlank()) append(" • $cleanNote")
        }
        val unitPrice = variant?.pricePkr ?: item.pricePkr

        _customerOrderState.update { state ->
            val existing = state.cartItems.find { it.id == cartId }
            val updated = if (existing != null) {
                state.cartItems.map {
                    if (it.id == cartId) it.copy(quantity = it.quantity + safeQty) else it
                }
            } else {
                state.cartItems + CartItem(
                    id = cartId,
                    name = cartName,
                    unitPricePkr = unitPrice,
                    quantity = safeQty,
                    isCustom = false
                )
            }
            state.copy(cartItems = updated)
        }
        if (item.isDeal || variant != null || safeQty > 1 || cleanFlavor.isNotBlank() || cleanNote.isNotBlank()) {
            val qtyPrefix = if (safeQty > 1) "${safeQty}x " else ""
            emitToast("Added $qtyPrefix$cartName (${PkrFormatter.formatPkr(unitPrice * safeQty)})")
        }
    }

    fun incrementCustomerCartItem(itemId: String) {
        _customerOrderState.update { state ->
            state.copy(
                cartItems = state.cartItems.map {
                    if (it.id == itemId) it.copy(quantity = it.quantity + 1) else it
                }
            )
        }
    }

    fun decrementCustomerCartItem(itemId: String) {
        _customerOrderState.update { state ->
            state.copy(
                cartItems = state.cartItems.mapNotNull {
                    if (it.id != itemId) it
                    else if (it.quantity > 1) it.copy(quantity = it.quantity - 1)
                    else null
                }
            )
        }
    }

    fun selectCustomerOrderType(type: OrderType) {
        _customerOrderState.update { it.copy(orderType = type) }
    }

    fun updateCustomerDeliveryAddress(address: String) {
        _customerOrderState.update { it.copy(deliveryAddress = address) }
    }

    fun updateCustomerKitchenNote(note: String) {
        _customerOrderState.update { it.copy(kitchenNote = note) }
    }

    fun selectCustomerPaymentMethod(method: PaymentMethod) {
        _customerOrderState.update { it.copy(paymentMethod = method) }
    }

    fun placeCustomerOrder() {
        val state = _customerOrderState.value
        if (state.isSubmitting) return
        if (state.cartItems.isEmpty()) {
            emitToast("Add items or deals to your cart first", isError = true)
            return
        }
        if (state.orderType == OrderType.DELIVERY && state.deliveryAddress.trim().length < 4) {
            emitToast("Please enter your delivery address in Faisalabad", isError = true)
            return
        }

        viewModelScope.launch {
            _customerOrderState.update { it.copy(isSubmitting = true) }

            val profile = customerProfile.value ?: repository.getCurrentCustomerProfile()
            val now = System.currentTimeMillis()
            val customerId = profile?.customerId.orEmpty()
            val customerName = profile?.name?.ifBlank { "Customer" } ?: "Customer"
            val phone = profile?.phone.orEmpty()
            val address = state.deliveryAddress.trim()
            val note = state.kitchenNote.trim()

            // Remember customer's Faisalabad delivery address for effortless next order
            if (state.orderType == OrderType.DELIVERY && address.isNotBlank()) {
                repository.saveDeliveryAddress(address)
            }

            val customerLabel = buildString {
                append(customerName)
                if (phone.isNotBlank()) append(" ($phone)")
                if (state.orderType == OrderType.DELIVERY && address.isNotBlank()) {
                    append(" • $address")
                }
            }

            val rawItemsSummary = state.cartItems.joinToString(", ") { "${it.quantity}x ${it.name}" }
            val itemsSummary = if (note.isNotBlank()) {
                "$rawItemsSummary | Note: $note"
            } else {
                rawItemsSummary
            }
            val grandTotal = state.grandTotalPkr
            val cartSnapshot = state.cartItems.toList()

            val pendingRecord = LedgerRecord(
                id = "",
                type = "Sale",
                orderType = state.orderType.label,
                customerOrCategory = customerLabel,
                itemsOrDescription = itemsSummary,
                paymentMethod = state.paymentMethod.label,
                amount = grandTotal,
                timestampMillis = now,
                isSynced = false,
                customerPhone = phone,
                discountPkr = 0L
            )

            val outcome = repository.saveTransaction(
                record = pendingRecord,
                customerId = customerId,
                phone = phone
            )
            val finalOrderId = outcome.record.id

            _customerOrderState.update {
                it.copy(
                    cartItems = emptyList(),
                    kitchenNote = "",
                    isSubmitting = false
                )
            }

            _activeReceipt.value = ReceiptData(
                orderId = finalOrderId,
                customerId = customerId,
                orderType = state.orderType.label,
                customerOrTable = customerLabel,
                customerPhone = phone,
                items = cartSnapshot,
                itemsSummaryText = rawItemsSummary,
                subtotalPkr = grandTotal,
                discountPkr = 0L,
                grandTotalPkr = grandTotal,
                paymentMethod = state.paymentMethod.label,
                timestampMillis = now,
                isSyncedToSheets = outcome.syncedToSheets,
                kitchenNote = note
            )

            emitToast(
                if (outcome.syncedToSheets) "Order $finalOrderId confirmed! Eat & Earn is preparing it."
                else "Order $finalOrderId saved! Tap Share on WhatsApp to confirm instantly.",
                isError = false
            )
        }
    }

    /**
     * 1-Tap Reorder: Parses a past order from My Orders, resolves items against the live menu
     * (using up-to-date PKR prices), and loads them straight into the Cart.
     */
    fun reorderFromLedger(record: LedgerRecord): Boolean {
        if (!record.isSale) return false
        val rawDesc = record.itemsOrDescription.trim()
        if (rawDesc.isBlank()) return false

        val noteSplit = rawDesc.split(" | Note:", ignoreCase = true)
        val itemsPart = noteSplit.firstOrNull().orEmpty().trim()
        val parsedNote = noteSplit.getOrNull(1)?.trim().orEmpty()

        val liveMenu = menuItems.value
        val tokens = itemsPart.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val parsedEntries = tokens.mapNotNull { token ->
            val match = Regex("^(\\d+)x\\s+(.+)$", RegexOption.IGNORE_CASE).find(token)
            val qty = match?.groupValues?.get(1)?.toIntOrNull()?.coerceAtLeast(1) ?: 1
            val label = (match?.groupValues?.get(2) ?: token).trim()
            if (label.isBlank()) null else qty to label
        }

        if (parsedEntries.isEmpty()) return false

        val totalQtyFallback = parsedEntries.sumOf { it.first }.coerceAtLeast(1)
        val rebuilt = mutableListOf<CartItem>()

        parsedEntries.forEachIndexed { idx, (qty, fullLabel) ->
            // Strip optional trailing item note (" • ...") and flavor (" [...]") to match base menu item
            val withoutItemNote = fullLabel.substringBefore(" • ").trim()
            val flavorMatch = Regex("\\[(.+?)\\]$").find(withoutItemNote)
            val flavor = flavorMatch?.groupValues?.get(1)?.trim().orEmpty()
            val withoutFlavor = if (flavorMatch != null) {
                withoutItemNote.removeRange(flavorMatch.range).trim()
            } else {
                withoutItemNote
            }
            val variantMatch = Regex("\\(([^()]+)\\)$").find(withoutFlavor)
            val variantLabel = variantMatch?.groupValues?.get(1)?.trim().orEmpty()
            val baseName = if (variantMatch != null) {
                withoutFlavor.removeRange(variantMatch.range).trim()
            } else {
                withoutFlavor
            }

            val matchedMenu = liveMenu.firstOrNull { it.name.equals(baseName, ignoreCase = true) }
                ?: liveMenu.firstOrNull { it.name.equals(withoutFlavor, ignoreCase = true) }

            if (matchedMenu != null) {
                val matchedVariant = if (variantLabel.isNotBlank()) {
                    matchedMenu.variants.firstOrNull { it.label.equals(variantLabel, ignoreCase = true) }
                } else {
                    null
                }
                val unitPrice = matchedVariant?.pricePkr ?: matchedMenu.pricePkr
                val baseId = if (matchedVariant != null) "${matchedMenu.id}_${matchedVariant.label}" else matchedMenu.id
                val cartId = if (flavor.isNotBlank()) "${baseId}_f_${flavor.lowercase()}" else baseId
                val existingIdx = rebuilt.indexOfFirst { it.id == cartId }
                if (existingIdx >= 0) {
                    val prev = rebuilt[existingIdx]
                    rebuilt[existingIdx] = prev.copy(quantity = prev.quantity + qty)
                } else {
                    rebuilt += CartItem(
                        id = cartId,
                        name = fullLabel,
                        unitPricePkr = unitPrice,
                        quantity = qty,
                        isCustom = false
                    )
                }
            } else {
                val approxUnitPrice = (record.amount / totalQtyFallback).coerceAtLeast(50L)
                rebuilt += CartItem(
                    id = "reorder_${record.id}_$idx",
                    name = fullLabel,
                    unitPricePkr = approxUnitPrice,
                    quantity = qty,
                    isCustom = true
                )
            }
        }

        if (rebuilt.isEmpty()) return false

        _customerOrderState.update { state ->
            state.copy(
                cartItems = rebuilt,
                kitchenNote = parsedNote
            )
        }
        val itemCount = rebuilt.sumOf { it.quantity }
        emitToast("Loaded $itemCount item${if (itemCount == 1) "" else "s"} from ${record.id} into your cart!")
        return true
    }

    fun openReceiptFromLedger(record: LedgerRecord) {
        if (!record.isSale) return
        val noteSplit = record.itemsOrDescription.split(" | Note:", ignoreCase = true)
        val itemsText = noteSplit.firstOrNull().orEmpty().trim()
        val parsedNote = noteSplit.getOrNull(1)?.trim().orEmpty()
        _activeReceipt.value = ReceiptData(
            orderId = record.id,
            customerId = customerProfile.value?.customerId.orEmpty(),
            orderType = record.orderType,
            customerOrTable = record.customerOrCategory,
            customerPhone = record.customerPhone,
            items = emptyList(),
            itemsSummaryText = itemsText,
            subtotalPkr = record.amount + record.discountPkr,
            discountPkr = record.discountPkr,
            grandTotalPkr = record.amount,
            paymentMethod = record.paymentMethod,
            timestampMillis = record.timestampMillis,
            isSyncedToSheets = record.isSynced,
            kitchenNote = parsedNote
        )
    }

    fun dismissReceiptModal() {
        _activeReceipt.value = null
    }

    private fun emitToast(text: String, isError: Boolean = false) {
        _toastEvents.tryEmit(ToastMessage(text = text, isError = isError))
    }
}
