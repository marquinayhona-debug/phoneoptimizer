package com.example.phoneoptimizer

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build

object AppScanner {

    // Señales de alerta, no una detección garantizada: combinaciones de permisos
    // que suelen usar los "hacks"/proxies de juegos y algunos troyanos.
    private val riskyPermissions = listOf(
        "android.permission.BIND_ACCESSIBILITY_SERVICE",
        "android.permission.SYSTEM_ALERT_WINDOW",
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.READ_SMS",
        "android.permission.RECEIVE_SMS",
        "android.permission.BIND_DEVICE_ADMIN",
        "android.permission.WRITE_SECURE_SETTINGS",
        "android.permission.PACKAGE_USAGE_STATS"
    )

    fun scan(context: Context): String {
        val pm = context.packageManager
        val apps = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        val sb = StringBuilder()
        var flaggedCount = 0

        sb.appendLine("Revisando ${apps.size} apps instaladas...")
        sb.appendLine()

        for (pkgInfo in apps) {
            val appInfo = pkgInfo.applicationInfo ?: continue
            val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystemApp) continue

            val installerPkg = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    pm.getInstallSourceInfo(pkgInfo.packageName).installingPackageName
                } else {
                    @Suppress("DEPRECATION")
                    pm.getInstallerPackageName(pkgInfo.packageName)
                }
            } catch (e: Exception) {
                null
            }

            val perms = pkgInfo.requestedPermissions?.toList() ?: emptyList()
            val riskyFound = perms.filter { it in riskyPermissions }
            val fromKnownStore = installerPkg == "com.android.vending"

            if (riskyFound.size >= 2 && !fromKnownStore) {
                flaggedCount++
                val name = try {
                    pm.getApplicationLabel(appInfo).toString()
                } catch (e: Exception) {
                    pkgInfo.packageName
                }
                sb.appendLine("⚠️ $name (${pkgInfo.packageName})")
                sb.appendLine("   Instalada desde: ${installerPkg ?: "fuente desconocida"}")
                sb.appendLine("   Permisos sensibles: ${riskyFound.joinToString(", ") { it.substringAfterLast(".") }}")
                sb.appendLine()
            }
        }

        if (flaggedCount == 0) {
            sb.appendLine("No se encontraron apps con combinaciones de permisos sospechosas.")
        } else {
            sb.appendLine("Se marcaron $flaggedCount apps para revisar.")
        }
        sb.appendLine()
        sb.appendLine("Esto NO es un antivirus real: son señales de alerta basadas en permisos, no una detección garantizada. Si no reconoces una app marcada o no la usas, considera desinstalarla. Para una detección real de malware, mantén Play Protect activado (Play Store > perfil > Play Protect).")

        return sb.toString()
    }
}
