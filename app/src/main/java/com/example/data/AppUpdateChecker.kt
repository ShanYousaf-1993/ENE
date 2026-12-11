package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale

data class AppUpdateInfo(
    val currentVersionCode: Int,
    val currentVersionName: String,
    val latestVersionCode: Int,
    val versionName: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val forceUpdate: Boolean
)

class AppUpdateChecker(
    private val context: Context,
    private val sheetsApi: GoogleSheetsApi
) {

    /**
     * Fetches GET ${API_URL}?action=appConfig&app=customer on launch/resume.
     * Returns [AppUpdateInfo] only when `latestVersionCode > BuildConfig.VERSION_CODE` and
     * `apkDownloadUrl` is a valid non-empty `.apk` URL; otherwise returns null silently.
     */
    suspend fun checkForUpdateSilently(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        try {
            if (!isNetworkAvailable()) return@withContext null

            val responseBody = sheetsApi.fetchAppConfigJson(
                targetUrl = API_URL,
                app = "customer"
            ).getOrNull()?.trim().orEmpty()

            if (responseBody.isBlank() || !responseBody.startsWith("{")) {
                return@withContext null
            }

            val root = JSONObject(responseBody)
            val payloadObj = root.optJSONObject("data")
                ?: root.optJSONObject("config")
                ?: root.optJSONObject("appConfig")
                ?: root

            val norm = normalizeKeys(payloadObj)

            val latestVersionCode = pickInt(
                norm,
                "latestversioncode",
                "versioncode",
                "latestcode"
            )
            val rawApkUrl = pickStr(
                norm,
                "apkdownloadurl",
                "downloadurl",
                "apkurl",
                "url"
            )
            val apkDownloadUrl = sanitizeApkDownloadUrl(rawApkUrl)

            if (latestVersionCode <= BuildConfig.VERSION_CODE || !isValidApkUrl(apkDownloadUrl)) {
                return@withContext null
            }

            val versionName = pickStr(
                norm,
                "versionname",
                "latestversionname",
                "version"
            ).ifBlank { "v$latestVersionCode" }

            val releaseNotes = pickStr(
                norm,
                "releasenotes",
                "notes",
                "changelog",
                "message"
            )

            val forceUpdate = pickBool(
                norm,
                "forceupdate",
                "mandatory",
                "required"
            )

            AppUpdateInfo(
                currentVersionCode = BuildConfig.VERSION_CODE,
                currentVersionName = BuildConfig.VERSION_NAME,
                latestVersionCode = latestVersionCode,
                versionName = versionName,
                releaseNotes = releaseNotes,
                apkDownloadUrl = apkDownloadUrl,
                forceUpdate = forceUpdate
            )
        } catch (_: Exception) {
            // Silent failure so offline or unreachable endpoints never block the customer app
            null
        }
    }

    private fun sanitizeApkDownloadUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return ""
        return try {
            val uri = Uri.parse(trimmed)
            val host = uri.host.orEmpty().lowercase(Locale.US)
            val path = uri.path.orEmpty().lowercase(Locale.US)
            if ((host == "www.google.com" || host == "google.com") && path == "/url") {
                val unwrapped = uri.getQueryParameter("q") ?: uri.getQueryParameter("url")
                unwrapped?.trim().orEmpty().ifBlank { trimmed }
            } else {
                trimmed
            }
        } catch (_: Exception) {
            trimmed
        }
    }

    private fun isValidApkUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return false
        return try {
            val uri = Uri.parse(trimmed)
            val scheme = uri.scheme?.lowercase(Locale.US).orEmpty()
            val host = uri.host.orEmpty()
            val path = uri.path.orEmpty()
            (scheme == "https" || scheme == "http") &&
                host.isNotBlank() &&
                path.endsWith(".apk", ignoreCase = true)
        } catch (_: Exception) {
            false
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

    private fun normalizeKeys(obj: JSONObject): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            map[key.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")] = obj.opt(key)
        }
        return map
    }

    private fun pickStr(map: Map<String, Any?>, vararg keys: String): String {
        for (key in keys) {
            val value = map[key]?.toString()?.trim()
            if (!value.isNullOrEmpty() && !value.equals("null", ignoreCase = true)) {
                return value
            }
        }
        return ""
    }

    private fun pickInt(map: Map<String, Any?>, vararg keys: String): Int {
        for (key in keys) {
            val raw = map[key] ?: continue
            when (raw) {
                is Number -> return raw.toInt()
                is String -> raw.trim().toDoubleOrNull()?.toInt()?.let { return it }
            }
        }
        return 0
    }

    private fun pickBool(map: Map<String, Any?>, vararg keys: String): Boolean {
        for (key in keys) {
            val raw = map[key] ?: continue
            when (raw) {
                is Boolean -> return raw
                is Number -> return raw.toInt() != 0
                is String -> {
                    val trimmed = raw.trim().lowercase(Locale.US)
                    if (trimmed == "true" || trimmed == "1" || trimmed == "yes") return true
                    if (trimmed == "false" || trimmed == "0" || trimmed == "no") return false
                }
            }
        }
        return false
    }
}
