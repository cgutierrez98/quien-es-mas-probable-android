package com.quienesmasprobable.app.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long
)

sealed interface UpdateStatus {
    data object Idle : UpdateStatus
    data object Checking : UpdateStatus
    data object UpToDate : UpdateStatus
    data class Available(val release: ReleaseInfo) : UpdateStatus
    data class Downloading(val release: ReleaseInfo, val progress: Float) : UpdateStatus
    data class ReadyToInstall(val release: ReleaseInfo, val apkFile: File) : UpdateStatus
    data class Error(val message: String) : UpdateStatus
}

object VersionComparator {
    fun normalize(version: String): String =
        version.trim().removePrefix("v").removePrefix("V").substringBefore("-")

    fun isNewer(currentVersion: String, candidateVersion: String): Boolean {
        val currentParts = parseParts(currentVersion)
        val candidateParts = parseParts(candidateVersion)
        val maxLen = maxOf(currentParts.size, candidateParts.size)
        for (i in 0 until maxLen) {
            val c = currentParts.getOrElse(i) { 0 }
            val n = candidateParts.getOrElse(i) { 0 }
            if (n > c) return true
            if (n < c) return false
        }
        return false
    }

    private fun parseParts(version: String): List<Int> {
        val clean = normalize(version)
        if (clean.isBlank()) return listOf(0)
        return clean.split(".").map { part ->
            part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }
}

class GitHubUpdateManager(private val context: Context) {

    suspend fun checkLatestRelease(currentVersion: String): Result<ReleaseInfo?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = URL(LATEST_RELEASE_URL)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "QuienEsMasProbable-Android/$currentVersion")
                }

                try {
                    val code = connection.responseCode
                    if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                        return@runCatching null
                    }
                    if (code !in 200..299) {
                        error("No se pudo comprobar actualizaciones (HTTP $code)")
                    }
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    val tagName = json.optString("tag_name")
                    if (tagName.isBlank()) return@runCatching null

                    val latestVersion = VersionComparator.normalize(tagName)
                    if (!VersionComparator.isNewer(currentVersion, latestVersion)) {
                        return@runCatching null
                    }

                    val assets = json.optJSONArray("assets") ?: return@runCatching null
                    var apkName: String? = null
                    var apkUrl: String? = null
                    var apkSize = 0L

                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        val name = asset.optString("name")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkName = name
                            apkUrl = asset.optString("browser_download_url")
                            apkSize = asset.optLong("size", 0L)
                            break
                        }
                    }

                    if (apkName == null || apkUrl.isNullOrBlank()) {
                        return@runCatching null
                    }

                    ReleaseInfo(
                        tagName = tagName,
                        versionName = latestVersion,
                        releaseNotes = json.optString("body").trim(),
                        htmlUrl = json.optString("html_url"),
                        apkName = apkName,
                        apkDownloadUrl = apkUrl,
                        apkSizeBytes = apkSize
                    )
                } finally {
                    connection.disconnect()
                }
            }
        }

    suspend fun downloadApk(
        release: ReleaseInfo,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply {
                mkdirs()
                // Clean old cached APKs
                listFiles()?.forEach { old -> if (old.name != release.apkName) old.delete() }
            }
            val safeName = release.apkName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val targetFile = File(updatesDir, safeName)

            val connection = (URL(release.apkDownloadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 12000
                readTimeout = 30000
                setRequestProperty("User-Agent", "QuienEsMasProbable-Android")
            }

            try {
                val code = connection.responseCode
                if (code !in 200..299) {
                    error("Error al descargar el APK (HTTP $code)")
                }
                val totalBytes = if (connection.contentLengthLong > 0) {
                    connection.contentLengthLong
                } else {
                    release.apkSizeBytes
                }

                connection.inputStream.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var downloaded = 0L
                        var lastReported = -1f
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0) {
                                val progress = (downloaded.toFloat() / totalBytes).coerceIn(0f, 1f)
                                if (progress - lastReported >= 0.01f || progress == 1f) {
                                    lastReported = progress
                                    onProgress(progress)
                                }
                            }
                        }
                        output.flush()
                    }
                }
                onProgress(1f)
                targetFile
            } finally {
                connection.disconnect()
            }
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun launchInstaller(apkFile: File): Boolean {
        return runCatching {
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    companion object {
        const val REPO_OWNER = "cgutierrez98"
        const val REPO_NAME = "quien-es-mas-probable-android"
        const val LATEST_RELEASE_URL =
            "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
    }
}
