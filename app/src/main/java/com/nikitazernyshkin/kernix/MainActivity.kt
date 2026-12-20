package com.nikitazernyshkin.kernix

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.nikitazernyshkin.kernix.ui.navigation.AppNavigation
import com.nikitazernyshkin.kernix.ui.theme.KernixTheme
import com.nikitazernyshkin.kernix.viewModel.ProcessViewModel
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private val viewModel: ProcessViewModel by viewModels()

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        if (grantResult == PackageManager.PERMISSION_GRANTED) {
            viewModel.refreshProcesses()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppSettings.init(applicationContext)
        AppSettings.applyLocale(this)

        Shizuku.addRequestPermissionResultListener(permissionListener)

        if (ShizukuManager.shizukuPing()) {
            if (ShizukuManager.checkPermission()) {
                viewModel.refreshProcesses()
            } else {
                ShizukuManager.requestPermission(100)
            }
        } else {
            viewModel.refreshProcesses()
        }

        setContent {
            KernixTheme {
                AppNavigation(processViewModel = viewModel)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeRequestPermissionResultListener(permissionListener)
    }
}
