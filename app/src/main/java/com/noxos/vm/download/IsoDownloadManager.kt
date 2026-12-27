package com.noxos.vm.download

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.noxos.vm.data.model.OsType
import java.io.File

class IsoDownloadManager(private val context: Context) {

    private val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    data class IsoSource(
        val name: String,
        val url: String,
        val fileName: String,
        val sizeMb: Long
    )

    fun getAvailableIsos(osType: OsType): List<IsoSource> = when (osType) {
        OsType.KALI_LINUX -> listOf(
            IsoSource(
                name = "Kali Linux 2024.1 (Installer)",
                url = "https://cdimage.kali.org/kali-2024.1/kali-linux-2024.1-installer-arm64.iso",
                fileName = "kali-arm64.iso",
                sizeMb = 3800
            )
        )
        OsType.UBUNTU -> listOf(
            IsoSource(
                name = "Ubuntu 24.04 LTS Server (ARM64)",
                url = "https://cdimage.ubuntu.com/releases/24.04/release/ubuntu-24.04-live-server-arm64.iso",
                fileName = "ubuntu-arm64.iso",
                sizeMb = 2500
            )
        )
        OsType.WINDOWS -> listOf(
            IsoSource(
                name = "Windows 11 (requiere descarga manual)",
                url = "https://www.microsoft.com/software-download/windows11",
                fileName = "windows11.iso",
                sizeMb = 5500
            )
        )
    }

    fun downloadIso(isoSource: IsoSource, destDir: File): Long {
        val destFile = File(destDir, isoSource.fileName)
        if (destFile.exists()) return -1

        val request = DownloadManager.Request(Uri.parse(isoSource.url))
            .setTitle("NoxOS — Descargando ${isoSource.name}")
            .setDescription("${isoSource.sizeMb} MB")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationUri(Uri.fromFile(destFile))
            .setAllowedOverMetered(false)
            .setAllowedOverRoaming(false)

        return downloadManager.enqueue(request)
    }

    fun getDownloadProgress(downloadId: Long): Float {
        val query = DownloadManager.Query().setFilterById(downloadId)
        val cursor = downloadManager.query(query)

        if (cursor.moveToFirst()) {
            val bytesDownloaded = cursor.getLong(
                cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            )
            val bytesTotal = cursor.getLong(
                cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            )
            cursor.close()
            return if (bytesTotal > 0) bytesDownloaded.toFloat() / bytesTotal else 0f
        }
        cursor.close()
        return 0f
    }
}
