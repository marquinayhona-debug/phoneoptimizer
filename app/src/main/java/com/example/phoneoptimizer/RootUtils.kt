package com.example.phoneoptimizer

import com.topjohnwu.superuser.Shell

object RootUtils {

    init {
        Shell.enableVerboseLogging = false
        Shell.setDefaultBuilder(
            Shell.Builder.create().setFlags(Shell.FLAG_REDIRECT_STDERR)
        )
    }

    fun isRootAvailable(): Boolean = try {
        Shell.getShell().isRoot
    } catch (e: Exception) {
        false
    }

    fun exec(cmd: String): List<String> {
        return try {
            Shell.cmd(cmd).exec().out
        } catch (e: Exception) {
            listOf("Error ejecutando: ${e.message}")
        }
    }
}
