package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

// Increment this constant whenever a new APK update is pushed to GitHub Releases.
const val APP_BUILD_ID = "v1.0.5"

const val GITHUB_LATEST_RELEASE_API =
    "https://api.github.com/repos/ShanYousaf-1993/ENE/releases/tags/latest"

const val APK_DOWNLOAD_URL =
    "https://github.com/ShanYousaf-1993/ENE/releases/download/latest/ENE-latest.apk"

data class AppUpdateInfo(
    val currentBuildId: String,
    val remoteTagOrVersion: String,
    val publishedAtIso: String,
    val downloadUrl: String = APK_DOWNLOAD_URL
)

class AppUpdateChecker(
    private val context: Context,
    private val settingsStore: SettingsStore
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    /**
     * Checks GitHub Releases API silently on startup.
     * Returns [AppUpdateInfo] if a newer build is available, or null if offline, up-to-date, or on any error.
     */
    suspend fun checkForUpdateSilently(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        try {
            if (!isNetworkAvailable()) return@withContext null

            val request = Request.Builder()
                .url(GITHUB_LATEST_RELEASE_API)
                .get()
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "ENE-Android-App/$APP_BUILD_ID")
                .build()

            val body = client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                response.body?.string().orEmpty()
            }
            if (body.isBlank()) return@withContext null

            val json = JSONObject(body)
            val tagName = json.optString("tag_name", "").trim()
            val releaseName = json.optString("name", "").trim()
            val releaseBody = json.optString("body", "").trim()
            val publishedAt = json.optString("published_at", "").trim()

            // For rolling "latest" releases, GitHub updates the APK asset's updated_at timestamp
            // even if published_at remains unchanged — pick whichever ISO timestamp is newer.
            val assetUpdatedAt = findApkAssetUpdatedAt(json)
            val effectiveTimestamp = pickNewerIsoTimestamp(publishedAt, assetUpdatedAt)

            // 1. Check if release metadata declares an explicit semantic version (e.g., v1.0.6)
            val remoteSemVer = extractVersionTag(tagName)
                ?: extractVersionTag(releaseName)
                ?: extractVersionTag(releaseBody)

            if (remoteSemVer != null && isVersionNewer(remoteSemVer, APP_BUILD_ID)) {
                return@withContext AppUpdateInfo(
                    currentBuildId = APP_BUILD_ID,
                    remoteTagOrVersion = remoteSemVer,
                    publishedAtIso = effectiveTimestamp,
                    downloadUrl = APK_DOWNLOAD_URL
                )
            }

            // 2. Compare release published_at / asset updated_at against locally stored timestamp
            if (effectiveTimestamp.isBlank()) return@withContext null

            val storedState = settingsStore.getUpdateTrackingSnapshot()
            if (storedState.recordedBuildId != APP_BUILD_ID || storedState.lastReleaseTimestamp.isBlank()) {
                // First run after installing this build: record the current GitHub release timestamp
                // as our baseline so we only prompt when a newer build is subsequently pushed.
                settingsStore.saveUpdateTracking(
                    buildId = APP_BUILD_ID,
                    releaseTimestamp = effectiveTimestamp
                )
                return@withContext null
            }

            val remoteMillis = parseIsoTimestampMillis(effectiveTimestamp)
            val savedMillis = parseIsoTimestampMillis(storedState.lastReleaseTimestamp)
            val isNewerRelease = if (remoteMillis > 0L && savedMillis > 0L) {
                remoteMillis > savedMillis
            } else {
                effectiveTimestamp > storedState.lastReleaseTimestamp
            }

            if (isNewerRelease) {
                AppUpdateInfo(
                    currentBuildId = APP_BUILD_ID,
                    remoteTagOrVersion = remoteSemVer ?: releaseName.ifBlank { tagName.ifBlank { "latest" } },
                    publishedAtIso = effectiveTimestamp,
                    downloadUrl = APK_DOWNLOAD_URL
                )
            } else {
                null
            }
        } catch (_: Exception) {
            // Silent failure so offline or rate-limited environments never disrupt app usage
            null
        }
    }

    suspend fun acknowledgeUpdateStarted(info: AppUpdateInfo) {
        if (info.publishedAtIso.isNotBlank()) {
            settingsStore.saveUpdateTracking(
                buildId = APP_BUILD_ID,
                releaseTimestamp = info.publishedAtIso
            )
        }
    }

    private fun isNetworkAvailable(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val activeNetwork = cm.activeNetwork ?: return false
            val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    private fun findApkAssetUpdatedAt(json: JSONObject): String {
        val assets = json.optJSONArray("assets") ?: return ""
        var latest = ""
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "")
            if (name.endsWith(".apk", ignoreCase = true)) {
                val updated = asset.optString("updated_at", "").trim()
                if (updated.isNotBlank()) {
                    latest = pickNewerIsoTimestamp(latest, updated)
                }
            }
        }
        return latest
    }

    private fun pickNewerIsoTimestamp(a: String, b: String): String {
        if (a.isBlank()) return b
        if (b.isBlank()) return a
        val aMs = parseIsoTimestampMillis(a)
        val bMs = parseIsoTimestampMillis(b)
        return when {
            aMs > 0L && bMs > 0L -> if (bMs > aMs) b else a
            else -> if (b > a) b else a
        }
    }

    private fun parseIsoTimestampMillis(iso: String): Long {
        if (iso.isBlank()) return 0L
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = sdf.parse(iso)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // Try next format
            }
        }
        return 0L
    }

    private fun extractVersionTag(text: String): String? {
        if (text.isBlank()) return null
        val match = VERSION_REGEX.find(text) ?: return null
        return "v${match.groupValues[1]}"
    }

    private fun isVersionNewer(remote: String, current: String): Boolean {
        val rParts = remote.removePrefix("v").removePrefix("V").split(".").map { it.toIntOrNull() ?: 0 }
        val cParts = current.removePrefix("v").removePrefix("V").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    companion object {
        private val VERSION_REGEX = Regex("""(?i)\bv?(\d+\.\d+(?:\.\d+)?)\b""")
    }
}
