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
    val profile: CustomerProfile,
    val syncedToUsersSheet: Boolean,
    val message: String,
    val isError: Boolean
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

    suspend fun seedMenuIfEmpty() {
        if (menuDao.getCount() == 0) {
            menuDao.upsertAll(DefaultMenuCatalog.items.map { it.toMenuEntity() })
        }
    }

    suspend fun refreshMenuSilentlyFromSheets() {
        if (!sheetsApi.isValidConfiguredUrl(API_URL)) return
        val res = sheetsApi.fetchMenuFromSheets(API_URL)
        val remote = res.getOrNull().orEmpty()
        if (remote.isNotEmpty()) {
            menuDao.replaceAllMenu(remote.map { it.toMenuEntity() })
        }
    }

    suspend fun registerCustomer(name: String, email: String, phone: String): AuthOutcome {
        val now = System.currentTimeMillis()
        val payload = UserRegistrationPayload(
            name = name.trim(),
            email = email.trim(),
            phone = phone.trim()
        )

        val synced = if (sheetsApi.isValidConfiguredUrl(API_URL)) {
            sheetsApi.registerCustomerInSheets(API_URL, payload).isSuccess
        } else {
            false
        }

        val profile = CustomerProfile(
            name = name.trim(),
            email = email.trim(),
            phone = phone.trim(),
            registeredAtMillis = now,
            isSyncedToUsersSheet = synced
        )
        settingsStore.saveCustomerProfileAndEnterCustomerMode(profile)

        return if (synced) {
            AuthOutcome(
                profile = profile,
                syncedToUsersSheet = true,
                message = "Welcome, ${profile.name}! Registered in Eat & Earn.",
                isError = false
            )
        } else {
            AuthOutcome(
                profile = profile,
                syncedToUsersSheet = false,
                message = "Welcome, ${profile.name}! Signed in (sync will retry when online).",
                isError = false
            )
        }
    }

    suspend fun logoutCustomer() {
        settingsStore.clearCustomerSession()
    }

    suspend fun saveTransaction(record: LedgerRecord): SaveOutcome {
        val payload = SheetPayload(
            type = record.type,
            orderType = record.orderType,
            customerOrCategory = record.customerOrCategory,
            itemsOrDescription = record.itemsOrDescription,
            paymentMethod = record.paymentMethod,
            amount = record.amount
        )

        val postResult = sheetsApi.postTransaction(API_URL, payload)
        return if (postResult.isSuccess) {
            val syncedRecord = record.copy(isSynced = true)
            dao.upsert(syncedRecord.toEntity())
            SaveOutcome(
                record = syncedRecord,
                syncedToSheets = true,
                message = "Order confirmed & sent to Eat & Earn!",
                isError = false
            )
        } else {
            val localRecord = record.copy(isSynced = false)
            dao.upsert(localRecord.toEntity())
            SaveOutcome(
                record = localRecord,
                syncedToSheets = false,
                message = "Order saved locally; tap Share on WhatsApp to confirm instantly.",
                isError = false
            )
        }
    }
}
