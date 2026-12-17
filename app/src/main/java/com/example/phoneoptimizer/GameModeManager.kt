package com.example.phoneoptimizer

import android.app.NotificationManager
import android.content.Context

object GameModeManager {

    private var previousGovernor: String? = null
    var isActive = false
        private set

    // Paquetes que nunca se deben cerrar.
    private val protectedPackages = setOf(
        "com.example.phoneoptimizer",
        "com.android.systemui",
        "android",
        "com.android.phone",
        "com.android.settings",
        "com.android.launcher",
        "com.meizu.flyme.launcher"
    )

    fun activate(context: Context, gamePackage: String?): String {
        val sb = StringBuilder()

        if (!RootUtils.isRootAvailable()) {
            return "No se detectó acceso root/Shizuku. El Modo Juego necesita permisos de root para cerrar apps de verdad y ajustar el CPU."
        }

        val running = RootUtils.exec("ps -A -o NAME")
        var closed = 0
        for (line in running) {
            val pkg = line.trim()
            if (pkg.isBlank() || !pkg.contains(".")) continue
            if (pkg in protectedPackages) continue
            if (gamePackage != null && pkg == gamePackage) continue
            RootUtils.exec("am force-stop $pkg")
            closed++
        }
        sb.appendLine("Apps cerradas: $closed")

        val currentGov = RootUtils.exec("cat /sys/devices/system/cpu/cpu0/cpufreq/scaling_governor").firstOrNull()
        if (currentGov != null && !currentGov.startsWith("Error")) {
            previousGovernor = currentGov
            RootUtils.exec(
                "for g in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; do echo performance > \$g; done"
            )
            sb.appendLine("CPU en modo rendimiento (antes: $currentGov)")
        } else {
            sb.appendLine("No se pudo leer/cambiar el gobernador de CPU en este kernel.")
        }

        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.isNotificationPolicyAccessGranted) {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
                sb.appendLine("No Molestar activado.")
            } else {
                sb.appendLine("No Molestar: falta permiso (Ajustes > Apps > Acceso especial > No molestar).")
            }
        } catch (e: Exception) {
            sb.appendLine("No se pudo activar No Molestar: ${e.message}")
        }

        isActive = true
        sb.insert(0, "🎮 Modo Juego ACTIVADO\n")
        return sb.toString()
    }

    fun deactivate(context: Context): String {
        val sb = StringBuilder()

        if (previousGovernor != null && RootUtils.isRootAvailable()) {
            RootUtils.exec(
                "for g in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; do echo $previousGovernor > \$g; done"
            )
            sb.appendLine("CPU devuelto a: $previousGovernor")
        }

        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.isNotificationPolicyAccessGranted) {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
                sb.appendLine("No Molestar desactivado.")
            }
        } catch (e: Exception) {
            // ignorar
        }

        isActive = false
        sb.insert(0, "Modo Juego DESACTIVADO\n")
        return sb.toString()
    }
}
