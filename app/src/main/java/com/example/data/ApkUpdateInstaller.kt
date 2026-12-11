package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed class ApkInstallResult {
    data object LaunchedInstaller : ApkInstallResult()
    data object NeedsInstallPermission : ApkInstallResult()
    data class Failed(val message: String) : ApkInstallResult()
}

object ApkUpdateInstaller {

    private val downloadClient: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Downloads the APK from [apkUrl] to app cache, validates that it is a real ZIP/APK archive,
     * and launches Android's Package Installer via FileProvider content:// URI.
     */
    suspend fun downloadAndInstallApk(
        context: Context,
        apkUrl: String,
        onProgress: (Float?) -> Unit
    ): ApkInstallResult {
        val downloadedFile = withContext(Dispatchers.IO) {
            downloadVerifiedApk(context, apkUrl, onProgress)
        }.getOrElse { err ->
            return ApkInstallResult.Failed(err.message ?: "Unable to download update APK.")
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
                    launchApkInstallerIntent(context, downloadedFile)
                }
            } else {
                launchApkInstallerIntent(context, downloadedFile)
            }
        }
    }

    private fun downloadVerifiedApk(
        context: Context,
        apkUrl: String,
        onProgress: (Float?) -> Unit
    ): Result<File> {
        return try {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val tempFile = File(updatesDir, "ENE-update.apk.part")
            val finalFile = File(updatesDir, "ENE-update.apk")
            if (tempFile.exists()) tempFile.delete()

            val request = Request.Builder()
                .url(apkUrl)
                .get()
                .header("User-Agent", "EatAndEarnCustomer/${BuildConfig.VERSION_NAME}")
                .header("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
                .build()

            downloadClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return Result.failure(IOException("Download failed (HTTP ${response.code})."))
                }
                val body = response.body
                    ?: return Result.failure(IOException("Empty APK response from server."))

                val contentType = response.header("Content-Type").orEmpty()
                if (contentType.contains("text/html", ignoreCase = true)) {
                    return Result.failure(IOException("Update link returned a webpage instead of an APK file."))
                }

                val totalBytes = body.contentLength()
                var bytesReadTotal = 0L
                val buffer = ByteArray(16 * 1024)

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            bytesReadTotal += read
                            if (totalBytes > 0L) {
                                onProgress((bytesReadTotal.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                            } else {
                                onProgress(null)
                            }
                        }
                        output.flush()
                    }
                }

                // Validate ZIP/APK magic bytes ("PK\x03\x04") and minimum realistic APK size (> 500 KB)
                if (tempFile.length() < 512_000L || !hasZipMagicHeader(tempFile)) {
                    tempFile.delete()
                    return Result.failure(IOException("Downloaded file is not a valid Android APK."))
                }

                if (finalFile.exists()) finalFile.delete()
                if (!tempFile.renameTo(finalFile)) {
                    tempFile.copyTo(finalFile, overwrite = true)
                    tempFile.delete()
                }
                Result.success(finalFile)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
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
