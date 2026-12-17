package com.example.phoneoptimizer

import android.os.Environment
import android.os.StatFs
import java.io.File

object StorageAnalyzer {

    data class FolderSize(val path: String, val sizeBytes: Long)

    fun analyze(maxResults: Int = 15): String {
        val root = Environment.getExternalStorageDirectory()
        val sizes = mutableListOf<FolderSize>()

        root.listFiles()?.forEach { f ->
            if (f.isDirectory) {
                sizes.add(FolderSize(f.name, folderSize(f)))
            }
        }
        sizes.sortByDescending { it.sizeBytes }

        val sb = StringBuilder()
        val stat = StatFs(root.path)
        val totalBytes = stat.totalBytes
        val freeBytes = stat.availableBytes
        val usedBytes = totalBytes - freeBytes
        val usedPercent = if (totalBytes > 0) (usedBytes * 100 / totalBytes) else 0

        sb.appendLine("Almacenamiento: ${humanReadable(usedBytes)} usados de ${humanReadable(totalBytes)} ($usedPercent%)")
        sb.appendLine("Libre: ${humanReadable(freeBytes)}")
        sb.appendLine()
        if (usedPercent >= 85) {
            sb.appendLine("⚠️ Queda poco espacio libre. Esto puede ralentizar todo el sistema, no solo el juego.")
            sb.appendLine()
        }
        sb.appendLine("Carpetas que más ocupan:")
        sizes.take(maxResults).forEach {
            sb.appendLine(" • ${it.path}: ${humanReadable(it.sizeBytes)}")
        }
        return sb.toString()
    }

    private fun folderSize(dir: File): Long {
        var size = 0L
        val files = dir.listFiles() ?: return 0L
        for (f in files) {
            size += try {
                if (f.isDirectory) folderSize(f) else f.length()
            } catch (e: Exception) {
                0L
            }
        }
        return size
    }

    private fun humanReadable(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val units = arrayOf("KB", "MB", "GB", "TB")
        var value = bytes.toDouble()
        var i = -1
        do {
            value /= 1024
            i++
        } while (value >= 1024 && i < units.size - 1)
        return String.format("%.1f %s", value, units[i])
    }
}
