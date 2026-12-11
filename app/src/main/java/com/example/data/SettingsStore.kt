package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppRole
import com.example.model.CustomerProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.eneDataStore: DataStore<Preferences> by preferencesDataStore(name = "ene_pos_settings")

class SettingsStore(private val context: Context) {

    private val appRoleKey = stringPreferencesKey("app_role")

    private val customerIdKey = stringPreferencesKey("customer_id")
    private val customerNameKey = stringPreferencesKey("customer_name")
    private val customerEmailKey = stringPreferencesKey("customer_email")
    private val customerPhoneKey = stringPreferencesKey("customer_phone")
    private val customerRegisteredAtKey = longPreferencesKey("customer_registered_at")
    private val customerSyncedKey = booleanPreferencesKey("customer_synced")

    private val isDarkThemeKey = booleanPreferencesKey("is_dark_theme")
    private val dismissedUpdateVersionCodeKey = intPreferencesKey("dismissed_update_version_code")
    private val nextOfflineOrderSeqKey = intPreferencesKey("next_offline_order_seq_ene_o")
    private val savedDeliveryAddressKey = stringPreferencesKey("saved_delivery_address")

    val isDarkThemeFlow: Flow<Boolean> = context.eneDataStore.data.map { prefs ->
        prefs[isDarkThemeKey] ?: true
    }

    val customerProfileFlow: Flow<CustomerProfile?> = context.eneDataStore.data.map { prefs ->
        mapPrefsToCustomerProfile(prefs)
    }

    val savedDeliveryAddressFlow: Flow<String> = context.eneDataStore.data.map { prefs ->
        prefs[savedDeliveryAddressKey].orEmpty()
    }

    suspend fun getCurrentCustomerProfile(): CustomerProfile? {
        return mapPrefsToCustomerProfile(context.eneDataStore.data.first())
    }

    suspend fun getSavedDeliveryAddress(): String {
        return context.eneDataStore.data.first()[savedDeliveryAddressKey].orEmpty()
    }

    suspend fun saveDeliveryAddress(address: String) {
        val clean = address.trim()
        context.eneDataStore.edit { prefs ->
            if (clean.isBlank()) {
                prefs.remove(savedDeliveryAddressKey)
            } else {
                prefs[savedDeliveryAddressKey] = clean
            }
        }
    }

    private fun mapPrefsToCustomerProfile(prefs: Preferences): CustomerProfile? {
        val rawCustomerId = prefs[customerIdKey].orEmpty().trim()
        val customerId = when {
            rawCustomerId.isBlank() -> ""
            rawCustomerId.startsWith("ENE-C", ignoreCase = true) -> "ENE-C" + rawCustomerId.substring(5).trim()
            rawCustomerId.all { it.isDigit() } -> "ENE-C$rawCustomerId"
            else -> rawCustomerId
        }
        val name = prefs[customerNameKey].orEmpty().trim()
        val email = prefs[customerEmailKey].orEmpty().trim()
        val phone = prefs[customerPhoneKey].orEmpty().trim()
        return if (name.isBlank() && phone.isBlank()) {
            null
        } else {
            CustomerProfile(
                customerId = customerId,
                name = name.ifBlank { "Valued Customer" },
                email = email,
                phone = phone,
                registeredAtMillis = prefs[customerRegisteredAtKey] ?: System.currentTimeMillis(),
                isSyncedToUsersSheet = prefs[customerSyncedKey] ?: false
            )
        }
    }

    val appRoleFlow: Flow<AppRole> = context.eneDataStore.data.map { prefs ->
        val raw = prefs[appRoleKey]
        if (raw == AppRole.CUSTOMER.name) {
            val hasCustomer = !prefs[customerPhoneKey].isNullOrBlank() && !prefs[customerNameKey].isNullOrBlank()
            if (hasCustomer) AppRole.CUSTOMER else AppRole.AUTH
        } else {
            AppRole.AUTH
        }
    }

    suspend fun saveCustomerProfileAndEnterCustomerMode(profile: CustomerProfile) {
        context.eneDataStore.edit { prefs ->
            prefs[customerIdKey] = profile.customerId
            prefs[customerNameKey] = profile.name
            prefs[customerEmailKey] = profile.email
            prefs[customerPhoneKey] = profile.phone
            prefs[customerRegisteredAtKey] = profile.registeredAtMillis
            prefs[customerSyncedKey] = profile.isSyncedToUsersSheet
            prefs[appRoleKey] = AppRole.CUSTOMER.name
        }
    }

    suspend fun clearCustomerSession() {
        context.eneDataStore.edit { prefs ->
            prefs.remove(customerIdKey)
            prefs.remove(customerNameKey)
            prefs.remove(customerEmailKey)
            prefs.remove(customerPhoneKey)
            prefs.remove(customerRegisteredAtKey)
            prefs.remove(customerSyncedKey)
            prefs.remove(savedDeliveryAddressKey)
            prefs[appRoleKey] = AppRole.AUTH.name
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.eneDataStore.edit { prefs ->
            prefs[isDarkThemeKey] = isDark
        }
    }

    suspend fun getDismissedUpdateVersionCode(): Int {
        return context.eneDataStore.data.first()[dismissedUpdateVersionCodeKey] ?: 0
    }

    suspend fun setDismissedUpdateVersionCode(versionCode: Int) {
        context.eneDataStore.edit { prefs ->
            prefs[dismissedUpdateVersionCodeKey] = versionCode
        }
    }

    suspend fun syncNextOrderSeqFromBackend(backendOrderId: String) {
        val trailingDigits = Regex("(\\d+)$").find(backendOrderId.trim())?.value?.toIntOrNull() ?: return
        if (trailingDigits < 101) return
        context.eneDataStore.edit { prefs ->
            val currentNext = prefs[nextOfflineOrderSeqKey] ?: 101
            val candidateNext = trailingDigits + 1
            if (candidateNext > currentNext) {
                prefs[nextOfflineOrderSeqKey] = candidateNext
            }
        }
    }

    suspend fun allocateOfflineSequentialOrderId(): String {
        var allocated = 101
        context.eneDataStore.edit { prefs ->
            val currentNext = (prefs[nextOfflineOrderSeqKey] ?: 101).coerceAtLeast(101)
            allocated = currentNext
            prefs[nextOfflineOrderSeqKey] = currentNext + 1
        }
        return "ENE-O$allocated"
    }
}
