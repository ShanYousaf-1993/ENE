package com.example.data

import com.example.data.local.MenuDao
import com.example.data.local.TransactionDao
import com.example.data.local.toEntity
import com.example.data.local.toMenuEntity
import com.example.model.AppRole
import com.example.model.CustomerProfile
import com.example.model.DefaultMenuCatalog
import com.example.model.LedgerRecord
import com.example.model.MenuItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class SaveOutcome(
    val record: LedgerRecord,
    val syncedToSheets: Boolean,
    val message: String,
    val isError: Boolean
)

data class AuthOutcome(
    val profile: CustomerProfile?,
    val syncedToUsersSheet: Boolean,
    val message: String,
    val isError: Boolean,
    val isAlreadyRegistered: Boolean = false
)

class PosRepository(
    private val dao: TransactionDao,
    private val menuDao: MenuDao,
    private val sheetsApi: GoogleSheetsApi,
    private val settingsStore: SettingsStore
) {

    val transactionsFlow: Flow<List<LedgerRecord>> = dao.observeAll().map { list ->
        list.map { it.toLedgerRecord() }
    }

    val menuItemsFlow: Flow<List<MenuItem>> = menuDao.observeAllMenu().map { list ->
        list.map { it.toMenuItem() }
    }

    val customerProfileFlow: Flow<CustomerProfile?> = settingsStore.customerProfileFlow
    val appRoleFlow: Flow<AppRole> = settingsStore.appRoleFlow

    suspend fun getCurrentCustomerProfile(): CustomerProfile? =
        settingsStore.getCurrentCustomerProfile()

    suspend fun getSavedDeliveryAddress(): String =
        settingsStore.getSavedDeliveryAddress()

    suspend fun saveDeliveryAddress(address: String) {
        settingsStore.saveDeliveryAddress(address)
    }

    suspend fun seedMenuIfEmpty() {
        if (menuDao.getCount() == 0) {
            menuDao.upsertAll(DefaultMenuCatalog.items.map { it.toMenuEntity() })
        }
    }

    suspend fun refreshMenuSilentlyFromSheets(): Boolean {
        if (!sheetsApi.isValidConfiguredUrl(API_URL)) return false
        val res = sheetsApi.fetchMenuFromSheets(API_URL)
        val remote = res.getOrNull().orEmpty()
        if (remote.isNotEmpty()) {
            menuDao.replaceAllMenu(remote.map { it.toMenuEntity() })
            return true
        }
        return false
    }

    suspend fun loginCustomer(name: String, phone: String): AuthOutcome {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        val now = System.currentTimeMillis()

        val apiResult = sheetsApi.loginCustomerInSheets(
            targetUrl = API_URL,
            payload = UserLoginPayload(name = cleanName, phone = cleanPhone)
        )

        val response = apiResult.getOrElse {
            return AuthOutcome(
                profile = null,
                syncedToUsersSheet = false,
                message = "Unable to connect to Eat & Earn server. Check your internet and try again.",
                isError = true
            )
        }

        if (!response.isSuccess) {
            return AuthOutcome(
                profile = null,
                syncedToUsersSheet = false,
                message = response.message.ifBlank {
                    "Account not found for this mobile number. Please Sign Up first."
                },
                isError = true
            )
        }

        val profile = CustomerProfile(
            customerId = response.customerId,
            name = response.name.ifBlank { cleanName },
            email = response.email,
            phone = response.phone.ifBlank { cleanPhone },
            registeredAtMillis = now,
            isSyncedToUsersSheet = true
        )
        settingsStore.saveCustomerProfileAndEnterCustomerMode(profile)

        val idLabel = if (profile.customerId.isNotBlank()) " (${profile.customerId})" else ""
        return AuthOutcome(
            profile = profile,
            syncedToUsersSheet = true,
            message = "Welcome back, ${profile.name}$idLabel!",
            isError = false
        )
    }

    suspend fun registerCustomer(name: String, email: String, phone: String): AuthOutcome {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val cleanPhone = phone.trim()
        val now = System.currentTimeMillis()

        val payload = UserRegistrationPayload(
            name = cleanName,
            email = cleanEmail,
            phone = cleanPhone
        )

        val apiResult = sheetsApi.registerCustomerInSheets(API_URL, payload)
        val response = apiResult.getOrElse {
            return AuthOutcome(
                profile = null,
                syncedToUsersSheet = false,
                message = "Unable to connect to Eat & Earn server. Check your internet and try again.",
                isError = true
            )
        }

        if (response.isAlreadyRegistered) {
            return AuthOutcome(
                profile = null,
                syncedToUsersSheet = false,
                message = "This customer is already registered",
                isError = true,
                isAlreadyRegistered = true
            )
        }

        if (!response.isSuccess) {
            return AuthOutcome(
                profile = null,
                syncedToUsersSheet = false,
                message = response.message.ifBlank { "Registration failed. Please try again." },
                isError = true
            )
        }

        val profile = CustomerProfile(
            customerId = response.customerId,
            name = response.name.ifBlank { cleanName },
            email = response.email.ifBlank { cleanEmail },
            phone = response.phone.ifBlank { cleanPhone },
            registeredAtMillis = now,
            isSyncedToUsersSheet = true
        )
        settingsStore.saveCustomerProfileAndEnterCustomerMode(profile)

        val idLabel = if (profile.customerId.isNotBlank()) " (${profile.customerId})" else ""
        return AuthOutcome(
            profile = profile,
            syncedToUsersSheet = true,
            message = "Welcome, ${profile.name}$idLabel! Registered in Eat & Earn.",
            isError = false
        )
    }

    suspend fun logoutCustomer() {
        settingsStore.clearCustomerSession()
    }

    suspend fun syncCustomerOrdersFromSheets(profile: CustomerProfile): Boolean {
        if (!sheetsApi.isValidConfiguredUrl(API_URL)) return false
        val result = sheetsApi.fetchOrdersFromSheets(
            targetUrl = API_URL,
            customerId = profile.customerId,
            phone = profile.phone
        )
        val remoteEntries = result.getOrNull() ?: return false
        if (remoteEntries.isEmpty()) return true

        val localMap = dao.getAllOnce().associateBy { it.id.trim().uppercase() }
        val profilePhoneDigits = profile.phone.filter { it.isDigit() }
        val profileNameLower = profile.name.trim().lowercase()
        val profileCustId = profile.customerId.trim()

        val toUpsert = remoteEntries.mapNotNull { entry ->
            val remote = entry.record
            val key = remote.id.trim().uppercase()
            val existing = localMap[key]

            val matchesCustomerId = profileCustId.isNotBlank() &&
                entry.customerId.equals(profileCustId, ignoreCase = true)
            val remotePhoneDigits = remote.customerPhone.filter { it.isDigit() }
            val labelDigits = remote.customerOrCategory.filter { it.isDigit() }
            val matchesPhone = profilePhoneDigits.length >= 7 && (
                remotePhoneDigits.endsWith(profilePhoneDigits.takeLast(7)) ||
                    labelDigits.endsWith(profilePhoneDigits.takeLast(7))
                )
            val matchesName = profileNameLower.isNotBlank() &&
                remote.customerOrCategory.lowercase().contains(profileNameLower)

            if (existing == null && !matchesCustomerId && !matchesPhone && !matchesName) {
                return@mapNotNull null
            }

            if (existing != null) {
                existing.copy(
                    status = remote.status,
                    isSynced = true,
                    itemsOrDescription = existing.itemsOrDescription.ifBlank { remote.itemsOrDescription },
                    customerOrCategory = existing.customerOrCategory.ifBlank { remote.customerOrCategory },
                    customerPhone = existing.customerPhone.ifBlank { remote.customerPhone },
                    amount = if (existing.amount > 0L) existing.amount else remote.amount
                )
            } else {
                remote.copy(
                    customerPhone = remote.customerPhone.ifBlank { profile.phone },
                    customerOrCategory = remote.customerOrCategory.ifBlank { profile.name }
                ).toEntity()
            }
        }

        if (toUpsert.isNotEmpty()) {
            dao.upsertAll(toUpsert)
        }
        return true
    }

    suspend fun saveTransaction(
        record: LedgerRecord,
        customerId: String,
        phone: String
    ): SaveOutcome {
        val payload = SheetPayload(
            type = record.type,
            orderType = record.orderType,
            customerOrCategory = record.customerOrCategory,
            itemsOrDescription = record.itemsOrDescription,
            paymentMethod = record.paymentMethod,
            amount = record.amount,
            customerId = customerId,
            phone = phone,
            status = "Pending"
        )

        val postResult = sheetsApi.postTransaction(API_URL, payload)
        val response = postResult.getOrNull()

        return if (response != null && response.isSuccess) {
            val resolvedOrderId = if (response.orderId.isNotBlank()) {
                settingsStore.syncNextOrderSeqFromBackend(response.orderId)
                response.orderId
            } else {
                settingsStore.allocateOfflineSequentialOrderId()
            }
            val syncedRecord = record.copy(id = resolvedOrderId, isSynced = true)
            dao.upsert(syncedRecord.toEntity())
            SaveOutcome(
                record = syncedRecord,
                syncedToSheets = true,
                message = "Order $resolvedOrderId confirmed & sent to Eat & Earn!",
                isError = false
            )
        } else {
            val fallbackSeqId = settingsStore.allocateOfflineSequentialOrderId()
            val localRecord = record.copy(id = fallbackSeqId, isSynced = false)
            dao.upsert(localRecord.toEntity())
            SaveOutcome(
                record = localRecord,
                syncedToSheets = false,
                message = "Order $fallbackSeqId saved locally; tap Share on WhatsApp to confirm instantly.",
                isError = false
            )
        }
    }
}
