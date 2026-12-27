package com.noxos.vm.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.net.URL

data class AppUpdate(
    val versionName: String,
    val downloadUrl: String,
    val releaseNotes: String
)

object UpdateChecker {

    private const val GITHUB_API = "https://api.github.com/repos/elpugsito77/NoxOS/releases/latest"
    private const val CURRENT_VERSION = "1.1.0"

    suspend fun checkForUpdate(): AppUpdate? = withContext(Dispatchers.IO) {
        try {
            val response = URL(GITHUB_API).readText()
            val json = org.json.JSONObject(response)
            val latestVersion = json.getString("tag_name").removePrefix("v")
            if (isNewerVersion(latestVersion, CURRENT_VERSION)) {
                val assets = json.getJSONArray("assets")
                var apkUrl = ""
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    if (asset.getString("name").endsWith(".apk")) {
                        apkUrl = asset.getString("browser_download_url")
                        break
                    }
                }
                if (apkUrl.isNotEmpty()) {
                    AppUpdate(
                        versionName = latestVersion,
                        downloadUrl = apkUrl,
                        releaseNotes = json.optString("body", "Nueva version disponible")
                    )
                } else null
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun downloadUpdate(context: Context, update: AppUpdate) {
        val request = DownloadManager.Request(Uri.parse(update.downloadUrl))
            .setTitle("NoxOS ${update.versionName}")
            .setDescription("Descargando actualizacion...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                "NoxOS-${update.versionName}.apk"
            )
            .setMimeType("application/vnd.android.package-archive")

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").map { it.toIntOrNull() ?: 0 }
        val currentParts = current.split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(latestParts.size, currentParts.size)) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }
}
