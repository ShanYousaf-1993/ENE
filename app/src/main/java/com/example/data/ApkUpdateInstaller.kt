package com.example.data

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

sealed class ApkInstallResult {
    data object LaunchedInstaller : ApkInstallResult()
    data object NeedsInstallPermission : ApkInstallResult()
    data class SignatureConflict(val message: String) : ApkInstallResult()
    data class Failed(val message: String) : ApkInstallResult()
}

object ApkUpdateInstaller {

    private const val UPDATE_APK_FILENAME = "ENE-update.apk"
    private const val MIN_VALID_APK_BYTES = 300_000L
    private const val DOWNLOAD_POLL_INTERVAL_MS = 250L
    private const val DOWNLOAD_TIMEOUT_MS = 180_000L

    @Volatile
    private var pendingReadyApkUrl: String? = null

    @Volatile
    private var pendingReadyApkFile: File? = null

    /**
     * Downloads the APK rapidly using Android's native [DownloadManager] into app-specific
     * external Downloads directory (requires zero storage permissions), verifies APK integrity
     * and package signing compatibility, and launches Android's Package Installer via FileProvider.
     */
    suspend fun downloadAndInstallApk(
        context: Context,
        apkUrl: String,
        onProgress: (Float?) -> Unit
    ): ApkInstallResult {
        val readyFile = pendingReadyApkFile
        val apkFile = if (
            pendingReadyApkUrl == apkUrl &&
            readyFile != null &&
            readyFile.exists() &&
            readyFile.length() >= MIN_VALID_APK_BYTES &&
            hasZipMagicHeader(readyFile)
        ) {
            onProgress(1f)
            readyFile
        } else {
            val downloaded = withContext(Dispatchers.IO) {
                downloadViaDownloadManager(context, apkUrl, onProgress)
            }.getOrElse { err ->
                return ApkInstallResult.Failed(err.message ?: "Unable to download update APK.")
            }
            pendingReadyApkUrl = apkUrl
            pendingReadyApkFile = downloaded
            downloaded
        }

        // Pre-validate APK package info, versionCode, and signing certificate before invoking installer
        val preflightError = withContext(Dispatchers.IO) {
            validateApkCompatibility(context, apkFile)
        }
        if (preflightError != null) {
            return preflightError
        }

        return withContext(Dispatchers.Main) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                try {
                    val settingsIntent = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${context.packageName}")
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(settingsIntent)
                    ApkInstallResult.NeedsInstallPermission
                } catch (_: Exception) {
                    launchApkInstallerIntent(context, apkFile)
                }
            } else {
                launchApkInstallerIntent(context, apkFile)
            }
        }
    }

    private suspend fun downloadViaDownloadManager(
        context: Context,
        apkUrl: String,
        onProgress: (Float?) -> Unit
    ): Result<File> {
        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            ?: return Result.failure(IllegalStateException("DownloadManager unavailable on this device."))

        val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: return Result.failure(IllegalStateException("App download storage is unavailable."))
        if (!downloadsDir.exists()) downloadsDir.mkdirs()

        // Clean any stale previous update files so DownloadManager writes cleanly to UPDATE_APK_FILENAME
        downloadsDir.listFiles()?.forEach { file ->
            if (file.name.startsWith("ENE-update") && file.name.endsWith(".apk")) {
                file.delete()
            }
        }

        val targetFile = File(downloadsDir, UPDATE_APK_FILENAME)

        val downloadId = try {
            val request = DownloadManager.Request(Uri.parse(apkUrl)).apply {
                setTitle("ENE - Eat & Earn Update")
                setDescription("Downloading latest version...")
                setMimeType("application/vnd.android.package-archive")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
                addRequestHeader("User-Agent", "EatAndEarnCustomer/${BuildConfig.VERSION_NAME}")
                setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, UPDATE_APK_FILENAME)
            }
            downloadManager.enqueue(request)
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val startedAt = System.currentTimeMillis()
        val query = DownloadManager.Query().setFilterById(downloadId)

        try {
            while (true) {
                if (System.currentTimeMillis() - startedAt > DOWNLOAD_TIMEOUT_MS) {
                    downloadManager.remove(downloadId)
                    return Result.failure(IllegalStateException("Download timed out. Please try again."))
                }

                var status = DownloadManager.STATUS_PENDING
                var downloadedBytes = 0L
                var totalBytes = -1L
                var reasonCode = 0
                var found = false

                downloadManager.query(query)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        found = true
                        status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                        downloadedBytes = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                        totalBytes = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                        reasonCode = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
                    }
                }

                if (!found) {
                    return Result.failure(IllegalStateException("Download was cancelled."))
                }

                when (status) {
                    DownloadManager.STATUS_RUNNING,
                    DownloadManager.STATUS_PENDING,
                    DownloadManager.STATUS_PAUSED -> {
                        if (totalBytes > 0L) {
                            onProgress((downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                        } else {
                            onProgress(null)
                        }
                    }

                    DownloadManager.STATUS_SUCCESSFUL -> {
                        onProgress(1f)
                        if (!targetFile.exists() || targetFile.length() < MIN_VALID_APK_BYTES || !hasZipMagicHeader(targetFile)) {
                            targetFile.delete()
                            return Result.failure(IllegalStateException("Downloaded file is not a valid Android APK."))
                        }
                        return Result.success(targetFile)
                    }

                    DownloadManager.STATUS_FAILED -> {
                        targetFile.delete()
                        return Result.failure(IllegalStateException("Download failed (code $reasonCode)."))
                    }
                }

                delay(DOWNLOAD_POLL_INTERVAL_MS)
            }
        } catch (e: Exception) {
            downloadManager.remove(downloadId)
            throw e
        }
    }

    @Suppress("DEPRECATION")
    private fun validateApkCompatibility(context: Context, apkFile: File): ApkInstallResult? {
        return try {
            val pm = context.packageManager
            val archiveFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                PackageManager.GET_SIGNATURES
            }
            val archiveInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(archiveFlags.toLong()))
            } else {
                pm.getPackageArchiveInfo(apkFile.absolutePath, archiveFlags)
            } ?: return ApkInstallResult.Failed("Downloaded APK could not be parsed by Android.")

            if (archiveInfo.packageName != context.packageName) {
                return ApkInstallResult.SignatureConflict(
                    "Downloaded update has a different package ID (${archiveInfo.packageName})."
                )
            }

            val archiveVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                archiveInfo.longVersionCode
            } else {
                archiveInfo.versionCode.toLong()
            }
            if (archiveVersionCode < BuildConfig.VERSION_CODE.toLong()) {
                return ApkInstallResult.SignatureConflict(
                    "Installed version is already newer than the downloaded APK."
                )
            }

            val installedInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(archiveFlags.toLong()))
            } else {
                pm.getPackageInfo(context.packageName, archiveFlags)
            }

            val installedDigests = extractCertSha256Set(installedInfo)
            val archiveDigests = extractCertSha256Set(archiveInfo)
            if (installedDigests.isNotEmpty() && archiveDigests.isNotEmpty() && installedDigests != archiveDigests) {
                return ApkInstallResult.SignatureConflict(
                    "Your current app was signed with an older key. Uninstall it once, then install the new update."
                )
            }

            null
        } catch (_: Exception) {
            // If reflection/parsing check is unavailable on a vendor ROM, let Android's installer proceed
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun extractCertSha256Set(info: PackageInfo): Set<String> {
        val signatures: Array<Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            }
        } else {
            info.signatures ?: return emptySet()
        } ?: return emptySet()

        val md = MessageDigest.getInstance("SHA-256")
        return signatures.map { sig ->
            md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    private fun hasZipMagicHeader(file: File): Boolean {
        return try {
            file.inputStream().use { stream ->
                val header = ByteArray(4)
                val count = stream.read(header)
                count == 4 &&
                    header[0] == 0x50.toByte() && // 'P'
                    header[1] == 0x4B.toByte() && // 'K'
                    header[2] == 0x03.toByte() &&
                    header[3] == 0x04.toByte()
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun launchApkInstallerIntent(context: Context, apkFile: File): ApkInstallResult {
        return try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            ApkInstallResult.LaunchedInstaller
        } catch (e: Exception) {
            ApkInstallResult.Failed(e.message ?: "Unable to launch Android installer.")
        }
    }

    fun openDownloadInBrowserFallback(context: Context, apkUrl: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Ignore if no browser is installed
        }
    }
}
