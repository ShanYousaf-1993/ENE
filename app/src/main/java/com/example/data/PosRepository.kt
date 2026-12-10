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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class SaveOutcome(
    val record: LedgerRecord,
    val syncedToSheets: Boolean,
    val message: String,
    val isError: Boolean
)

data class SyncOutcome(
    val fetchedCount: Int,
    val pushedPendingCount: Int,
    val success: Boolean,
    val message: String
)

data class AuthOutcome(
    val profile: CustomerProfile,
    val syncedToUsersSheet: Boolean,
    val message: String,
    val isError: Boolean
)

data class MenuOpOutcome(
    val syncedToSheets: Boolean,
    val message: String,
    val isError: Boolean = false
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

    val activeApiUrlFlow: Flow<String> = settingsStore.activeApiUrlFlow
    val customerProfileFlow: Flow<CustomerProfile?> = settingsStore.customerProfileFlow
    val appRoleFlow: Flow<AppRole> = settingsStore.appRoleFlow
    val adminPinFlow: Flow<String> = settingsStore.adminPinFlow

    fun isUrlConfigured(url: String): Boolean = sheetsApi.isValidConfiguredUrl(url)

    suspend fun seedMenuIfEmpty() {
        if (menuDao.getCount() == 0) {
            menuDao.upsertAll(DefaultMenuCatalog.items.map { it.toMenuEntity() })
        }
    }

    suspend fun upsertMenuItem(item: MenuItem): MenuOpOutcome {
        menuDao.upsert(item.toMenuEntity())
        val activeUrl = activeApiUrlFlow.first()
        if (!sheetsApi.isValidConfiguredUrl(activeUrl)) {
            return MenuOpOutcome(false, "Saved \"${item.name}\" locally.")
        }
        val res = sheetsApi.upsertMenuItemInSheets(activeUrl, item)
        return if (res.isSuccess) {
            MenuOpOutcome(true, "Saved \"${item.name}\" & synced to Menu sheet!")
        } else {
            MenuOpOutcome(false, "Saved \"${item.name}\" locally (Menu sheet sync pending).")
        }
    }

    suspend fun deleteMenuItem(item: MenuItem): MenuOpOutcome {
        menuDao.deleteById(item.id)
        val activeUrl = activeApiUrlFlow.first()
        if (!sheetsApi.isValidConfiguredUrl(activeUrl)) {
            return MenuOpOutcome(false, "Deleted \"${item.name}\" locally.")
        }
        val res = sheetsApi.deleteMenuItemInSheets(activeUrl, item.id)
        return if (res.isSuccess) {
            MenuOpOutcome(true, "Deleted \"${item.name}\" & removed from Menu sheet.")
        } else {
            MenuOpOutcome(false, "Deleted \"${item.name}\" locally.")
        }
    }

    suspend fun resetMenuToOfficialPaperCatalog(): MenuOpOutcome {
        menuDao.replaceAllMenu(DefaultMenuCatalog.items.map { it.toMenuEntity() })
        return MenuOpOutcome(false, "Restored official ENE paper menu (${DefaultMenuCatalog.items.size} items).")
    }

    suspend fun pushFullMenuToGoogleSheets(): MenuOpOutcome {
        val activeUrl = activeApiUrlFlow.first()
        if (!sheetsApi.isValidConfiguredUrl(activeUrl)) {
            return MenuOpOutcome(false, "Configure Google Sheets API URL first.", isError = true)
        }
        val current = menuDao.getAllSnapshot().map { it.toMenuItem() }
        val res = sheetsApi.pushFullMenuToSheets(activeUrl, current)
        return if (res.isSuccess) {
            MenuOpOutcome(true, "Uploaded ${current.size} menu items & deals to \"Menu\" sheet!")
        } else {
            MenuOpOutcome(false, "Menu upload failed: ${res.exceptionOrNull()?.message}", isError = true)
        }
    }

    suspend fun pullMenuFromGoogleSheets(): MenuOpOutcome {
        val activeUrl = activeApiUrlFlow.first()
        if (!sheetsApi.isValidConfiguredUrl(activeUrl)) {
            return MenuOpOutcome(false, "Configure Google Sheets API URL first.", isError = true)
        }
        val res = sheetsApi.fetchMenuFromSheets(activeUrl)
        return if (res.isSuccess) {
            val remote = res.getOrDefault(emptyList())
            if (remote.isEmpty()) {
                MenuOpOutcome(
                    false,
                    "No items found in \"Menu\" sheet yet. Tap 'Upload Menu to Sheet' first!",
                    isError = false
                )
            } else {
                menuDao.replaceAllMenu(remote.map { it.toMenuEntity() })
                MenuOpOutcome(true, "Synced ${remote.size} live items & prices from \"Menu\" sheet!")
            }
        } else {
            MenuOpOutcome(false, "Could not load Menu sheet: ${res.exceptionOrNull()?.message}", isError = true)
        }
    }

    suspend fun updateApiUrl(url: String) {
        settingsStore.saveApiUrl(url)
    }

    suspend fun resetApiUrl() {
        settingsStore.resetToDefaultConstant()
    }

    suspend fun registerCustomer(name: String, email: String, phone: String): AuthOutcome {
        val activeUrl = activeApiUrlFlow.first()
        val now = System.currentTimeMillis()
        val payload = UserRegistrationPayload(
            name = name.trim(),
            email = email.trim(),
            phone = phone.trim()
        )

        val synced = if (sheetsApi.isValidConfiguredUrl(activeUrl)) {
            sheetsApi.registerCustomerInSheets(activeUrl, payload).isSuccess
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
                message = "Welcome, ${profile.name}! Registered in Eat & Earn Users.",
                isError = false
            )
        } else {
            AuthOutcome(
                profile = profile,
                syncedToUsersSheet = false,
                message = "Welcome, ${profile.name}! Signed in (Users sheet sync pending).",
                isError = false
            )
        }
    }

    suspend fun verifyAndEnterAdmin(enteredPin: String): Boolean {
        val storedPin = adminPinFlow.first()
        return if (enteredPin.trim() == storedPin) {
            settingsStore.setAppRole(AppRole.ADMIN)
            true
        } else {
            false
        }
    }

    suspend fun updateAdminPin(newPin: String) {
        settingsStore.updateAdminPin(newPin.trim())
    }

    suspend fun enterCustomerOrAuthMode() {
        val existingCustomer = customerProfileFlow.first()
        if (existingCustomer != null) {
            settingsStore.setAppRole(AppRole.CUSTOMER)
        } else {
            settingsStore.setAppRole(AppRole.AUTH)
        }
    }

    suspend fun logoutCustomer() {
        settingsStore.clearCustomerSession()
    }

    suspend fun saveTransaction(record: LedgerRecord): SaveOutcome {
        val activeUrl = activeApiUrlFlow.first()
        val payload = SheetPayload(
            type = record.type,
            orderType = record.orderType,
            customerOrCategory = record.customerOrCategory,
            itemsOrDescription = record.itemsOrDescription,
            paymentMethod = record.paymentMethod,
            amount = record.amount
        )

        if (!sheetsApi.isValidConfiguredUrl(activeUrl)) {
            val localRecord = record.copy(isSynced = false)
            dao.upsert(localRecord.toEntity())
            return SaveOutcome(
                record = localRecord,
                syncedToSheets = false,
                message = "${record.type} saved locally. Set Google Sheets API URL to sync live.",
                isError = false
            )
        }

        val postResult = sheetsApi.postTransaction(activeUrl, payload)
        return if (postResult.isSuccess) {
            val syncedRecord = record.copy(isSynced = true)
            dao.upsert(syncedRecord.toEntity())
            SaveOutcome(
                record = syncedRecord,
                syncedToSheets = true,
                message = "${record.type} saved & synced to Google Sheets!",
                isError = false
            )
        } else {
            val localRecord = record.copy(isSynced = false)
            dao.upsert(localRecord.toEntity())
            val reason = postResult.exceptionOrNull()?.message ?: "Network error"
            SaveOutcome(
                record = localRecord,
                syncedToSheets = false,
                message = "Saved locally; Google Sheets sync failed ($reason)",
                isError = true
            )
        }
    }

    suspend fun refreshAndSync(): SyncOutcome {
        val activeUrl = activeApiUrlFlow.first()
        if (!sheetsApi.isValidConfiguredUrl(activeUrl)) {
            return SyncOutcome(
                fetchedCount = 0,
                pushedPendingCount = 0,
                success = false,
                message = "Paste your Google Apps Script Web App URL in Sheets Settings first."
            )
        }

        var pushedCount = 0
        val pending = dao.getUnsynced()
        for (item in pending) {
            val payload = SheetPayload(
                type = item.type,
                orderType = item.orderType,
                customerOrCategory = item.customerOrCategory,
                itemsOrDescription = item.itemsOrDescription,
                paymentMethod = item.paymentMethod,
                amount = item.amount
            )
            val pushRes = sheetsApi.postTransaction(activeUrl, payload)
            if (pushRes.isSuccess) {
                dao.markSynced(item.id)
                pushedCount++
            }
        }

        val fetchResult = sheetsApi.fetchTransactions(activeUrl)
        return if (fetchResult.isSuccess) {
            val remote = fetchResult.getOrDefault(emptyList())
            dao.replaceSyncedCache(remote.map { it.toEntity() })
            val msg = buildString {
                append("Synced ${remote.size} records from Google Sheets")
                if (pushedCount > 0) append(" ($pushedCount pending uploaded)")
            }
            SyncOutcome(
                fetchedCount = remote.size,
                pushedPendingCount = pushedCount,
                success = true,
                message = msg
            )
        } else {
            val err = fetchResult.exceptionOrNull()?.message ?: "Unable to reach Google Sheets"
            SyncOutcome(
                fetchedCount = 0,
                pushedPendingCount = pushedCount,
                success = false,
                message = "Sync failed: $err"
            )
        }
    }
}
