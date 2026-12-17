package com.example.phoneoptimizer

import android.app.usage.UsageStatsManager
import android.content.Context

object RunningAppsMonitor {

    fun listRunningApps(context: Context): String {
        val sb = StringBuilder()

        if (RootUtils.isRootAvailable()) {
            sb.appendLine("Procesos en ejecución (root), ordenados por memoria:")
            val ps = RootUtils.exec("ps -A -o NAME,PID,RSS --sort=-RSS")
            ps.filter { it.contains(".") }.take(20).forEach { sb.appendLine(" $it") }
            sb.appendLine()
        }

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val start = end - 1000L * 60 * 60 // última hora

        val stats = try {
            usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
        } catch (e: Exception) {
            null
        }

        if (stats.isNullOrEmpty()) {
            sb.appendLine("Sin datos de uso. Activa el 'Acceso de uso' para esta app si no lo hiciste.")
        } else {
            sb.appendLine("Apps usadas en la última hora:")
            stats.filter { it.totalTimeInForeground > 0 }
                .sortedByDescending { it.totalTimeInForeground }
                .take(15)
                .forEach {
                    val mins = it.totalTimeInForeground / 1000 / 60
                    sb.appendLine(" • ${it.packageName}: $mins min")
                }
        }
        return sb.toString()
    }
}
