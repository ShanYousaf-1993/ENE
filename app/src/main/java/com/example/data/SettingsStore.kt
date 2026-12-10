package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppRole
import com.example.model.CustomerProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class UpdateTrackingState(
    val recordedBuildId: String,
    val lastReleaseTimestamp: String
)

private val Context.eneDataStore: DataStore<Preferences> by preferencesDataStore(name = "ene_pos_settings")

class SettingsStore(private val context: Context) {

    private val apiUrlKey = stringPreferencesKey("google_sheets_api_url")
    private val appRoleKey = stringPreferencesKey("app_role")
    private val adminPinKey = stringPreferencesKey("admin_pin")

    private val customerNameKey = stringPreferencesKey("customer_name")
    private val customerEmailKey = stringPreferencesKey("customer_email")
    private val customerPhoneKey = stringPreferencesKey("customer_phone")
    private val customerRegisteredAtKey = longPreferencesKey("customer_registered_at")
    private val customerSyncedKey = booleanPreferencesKey("customer_synced")

    private val updateRecordedBuildIdKey = stringPreferencesKey("update_recorded_build_id")
    private val updateLastReleaseTimestampKey = stringPreferencesKey("update_last_release_timestamp")

    val activeApiUrlFlow: Flow<String> = context.eneDataStore.data.map { prefs ->
        val customUrl = prefs[apiUrlKey]?.trim().orEmpty()
        customUrl.ifBlank { API_URL }
    }

    val adminPinFlow: Flow<String> = context.eneDataStore.data.map { prefs ->
        prefs[adminPinKey]?.takeIf { it.length >= 4 } ?: DEFAULT_ADMIN_PIN
    }

    val customerProfileFlow: Flow<CustomerProfile?> = context.eneDataStore.data.map { prefs ->
        val name = prefs[customerNameKey].orEmpty().trim()
        val email = prefs[customerEmailKey].orEmpty().trim()
        val phone = prefs[customerPhoneKey].orEmpty().trim()
        if (name.isBlank() && email.isBlank() && phone.isBlank()) {
            null
        } else {
            CustomerProfile(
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
        when (raw) {
            AppRole.ADMIN.name -> AppRole.ADMIN
            AppRole.CUSTOMER.name -> {
                val hasCustomer = !prefs[customerEmailKey].isNullOrBlank() || !prefs[customerPhoneKey].isNullOrBlank()
                if (hasCustomer) AppRole.CUSTOMER else AppRole.AUTH
            }
            else -> AppRole.AUTH
        }
    }

    suspend fun saveApiUrl(url: String) {
        context.eneDataStore.edit { prefs ->
            val trimmed = url.trim()
            if (trimmed.isBlank()) {
                prefs.remove(apiUrlKey)
            } else {
                prefs[apiUrlKey] = trimmed
            }
        }
    }

    suspend fun resetToDefaultConstant() {
        context.eneDataStore.edit { prefs ->
            prefs.remove(apiUrlKey)
        }
    }

    suspend fun saveCustomerProfileAndEnterCustomerMode(profile: CustomerProfile) {
        context.eneDataStore.edit { prefs ->
            prefs[customerNameKey] = profile.name
            prefs[customerEmailKey] = profile.email
            prefs[customerPhoneKey] = profile.phone
            prefs[customerRegisteredAtKey] = profile.registeredAtMillis
            prefs[customerSyncedKey] = profile.isSyncedToUsersSheet
            prefs[appRoleKey] = AppRole.CUSTOMER.name
        }
    }

    suspend fun setAppRole(role: AppRole) {
        context.eneDataStore.edit { prefs ->
            prefs[appRoleKey] = role.name
        }
    }

    suspend fun clearCustomerSession() {
        context.eneDataStore.edit { prefs ->
            prefs.remove(customerNameKey)
            prefs.remove(customerEmailKey)
            prefs.remove(customerPhoneKey)
            prefs.remove(customerRegisteredAtKey)
            prefs.remove(customerSyncedKey)
            prefs[appRoleKey] = AppRole.AUTH.name
        }
    }

    suspend fun updateAdminPin(newPin: String) {
        context.eneDataStore.edit { prefs ->
            prefs[adminPinKey] = newPin
        }
    }

    suspend fun getUpdateTrackingSnapshot(): UpdateTrackingState {
        val prefs = context.eneDataStore.data.first()
        return UpdateTrackingState(
            recordedBuildId = prefs[updateRecordedBuildIdKey].orEmpty(),
            lastReleaseTimestamp = prefs[updateLastReleaseTimestampKey].orEmpty()
        )
    }

    suspend fun saveUpdateTracking(buildId: String, releaseTimestamp: String) {
        context.eneDataStore.edit { prefs ->
            prefs[updateRecordedBuildIdKey] = buildId
            prefs[updateLastReleaseTimestampKey] = releaseTimestamp
        }
    }

    companion object {
        const val DEFAULT_ADMIN_PIN = "1234"
    }
}
