package com.example.data

import com.example.data.local.TransactionDao
import com.example.data.local.toEntity
import com.example.model.LedgerRecord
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

class PosRepository(
    private val dao: TransactionDao,
    private val sheetsApi: GoogleSheetsApi,
    private val settingsStore: SettingsStore
) {

    val transactionsFlow: Flow<List<LedgerRecord>> = dao.observeAll().map { list ->
        list.map { it.toLedgerRecord() }
    }

    val activeApiUrlFlow: Flow<String> = settingsStore.activeApiUrlFlow

    fun isUrlConfigured(url: String): Boolean = sheetsApi.isValidConfiguredUrl(url)

    suspend fun updateApiUrl(url: String) {
        settingsStore.saveApiUrl(url)
    }

    suspend fun resetApiUrl() {
        settingsStore.resetToDefaultConstant()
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

        // First push any pending offline records to Google Sheets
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

        // Then fetch live records from Google Sheets via GET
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
