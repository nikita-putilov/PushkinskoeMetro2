package ru.pushelectrotrans.pushkinskoemetro.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import ru.pushelectrotrans.pushkinskoemetro.BuildConfig
import ru.pushelectrotrans.pushkinskoemetro.data.Version
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val versionName: String,
    val notes: String,
    val downloadUrl: String
)

sealed class UpdateCheckResult {
    data class Available(val info: UpdateInfo) : UpdateCheckResult()
    object UpToDate : UpdateCheckResult()
    data class Error(val reason: String) : UpdateCheckResult()
}

/**
 * Checks the latest GitHub release and installs the APK over the current version.
 *
 * A silent background installation is not possible on stock Android: the system
 * installer confirmation is always shown once. No uninstall is needed as long as
 * the APK is signed with the same key (see the signing config in build.gradle.kts).
 */
class UpdateManager(private val context: Context) {

    suspend fun check(): UpdateCheckResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val endpoint = "https://api.github.com/repos/${BuildConfig.GITHUB_REPO}/releases/latest"
            connection = URL(endpoint).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty(
                "User-Agent",
                "PushkinskoeMetro/${BuildConfig.VERSION_NAME}"
            )

            if (connection.responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateCheckResult.Error(REASON_NO_RELEASE)
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)

            val rawTag = json.optString("tag_name").ifBlank { json.optString("name") }
            val version = rawTag.trim().removePrefix("v").ifBlank { "-" }
            val notes = ReleaseNotes.format(json.optString("body"))

            val assets = json.optJSONArray("assets")
            var apkUrl: String? = null
            if (assets != null) {
                for (index in 0 until assets.length()) {
                    val asset = assets.optJSONObject(index) ?: continue
                    if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }
            }

            val downloadUrl = apkUrl
            if (downloadUrl.isNullOrBlank()) {
                return@withContext UpdateCheckResult.Error(REASON_NO_APK)
            }

            if (Version.isNewer(version, BuildConfig.VERSION_NAME)) {
                UpdateCheckResult.Available(UpdateInfo(version, notes, downloadUrl))
            } else {
                UpdateCheckResult.UpToDate
            }
        } catch (throwable: Throwable) {
            UpdateCheckResult.Error(throwable.localizedMessage ?: REASON_UNKNOWN)
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun download(
        url: String,
        onProgress: (Int) -> Unit
    ): File? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val directory = File(context.cacheDir, "updates").apply { mkdirs() }
            val file = File(directory, "app-update.apk")
            if (file.exists()) file.delete()

            val currentConnection = URL(url).openConnection() as HttpURLConnection
            connection = currentConnection
            currentConnection.connectTimeout = 15_000
            currentConnection.readTimeout = 30_000
            currentConnection.inputStream.use { input ->
                FileOutputStream(file).use { output ->
                    val total = currentConnection.contentLength
                    val buffer = ByteArray(16 * 1024)
                    var read: Int
                    var downloaded = 0
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0) {
                            onProgress(((downloaded * 100L / total)).toInt().coerceIn(0, 100))
                        }
                    }
                }
            }

            if (file.length() > 0) file else null
        } catch (throwable: Throwable) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    fun canInstallApk(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    fun install(file: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openInstallSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    companion object {
        const val REASON_NO_RELEASE = "release_missing"
        const val REASON_NO_APK = "apk_missing"
        const val REASON_UNKNOWN = "unknown"
        const val REASON_DOWNLOAD_FAILED = "download_failed"
    }
}
