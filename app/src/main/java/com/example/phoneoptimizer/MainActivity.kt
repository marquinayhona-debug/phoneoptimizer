package com.example.phoneoptimizer

import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    private lateinit var output: TextView
    private lateinit var gamePackageInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        output = findViewById(R.id.output)
        gamePackageInput = findViewById(R.id.gamePackageInput)

        findViewById<Button>(R.id.btnStorage).setOnClickListener {
            ensureAllFilesAccess()
            append(StorageAnalyzer.analyze())
        }

        findViewById<Button>(R.id.btnBackgroundApps).setOnClickListener {
            ensureUsageAccess()
            append(RunningAppsMonitor.listRunningApps(this))
        }

        findViewById<Button>(R.id.btnGameMode).setOnClickListener { view ->
            val pkg = gamePackageInput.text.toString().trim().ifBlank { null }
            if (GameModeManager.isActive) {
                append(GameModeManager.deactivate(this))
                (view as Button).text = "Activar Modo Juego"
            } else {
                ensureNotificationPolicyAccess()
                append(GameModeManager.activate(this, pkg))
                (view as Button).text = "Desactivar Modo Juego"
            }
        }

        findViewById<Button>(R.id.btnScan).setOnClickListener {
            append(AppScanner.scan(this))
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1
            )
        }

        Thread {
            val rootOk = RootUtils.isRootAvailable()
            runOnUiThread {
                Toast.makeText(
                    this,
                    if (rootOk) "Root/Shizuku detectado ✔" else "Sin acceso root — algunas funciones no van a trabajar",
                    Toast.LENGTH_LONG
                ).show()
            }
        }.start()
    }

    private fun append(text: String) {
        output.append(text)
        output.append("\n\n----------------------------\n\n")
    }

    private fun ensureUsageAccess() {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(), packageName
        )
        if (mode != AppOpsManager.MODE_ALLOWED) {
            Toast.makeText(this, "Activa el 'Acceso de uso' para esta app", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
    }

    private fun ensureAllFilesAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                Toast.makeText(this, "Activa 'Acceso a todos los archivos' para esta app", Toast.LENGTH_LONG).show()
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            }
        }
    }

    private fun ensureNotificationPolicyAccess() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!nm.isNotificationPolicyAccessGranted) {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }
    }
}
