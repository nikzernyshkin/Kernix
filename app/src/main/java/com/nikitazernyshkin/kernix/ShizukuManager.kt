package com.nikitazernyshkin.kernix

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuManager {
    
    fun shizukuPing(): Boolean {
        return try {
            // pingBinder() сам по себе возвращает True или False, не нужно сравнивать с null
            Shizuku.pingBinder()
        } catch (_: Exception) {
            false
        }
    }

    fun checkPermission(): Boolean {
        return try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Exception) {
            false
        }
    }

    fun requestPermission(code: Int) {
        try {
            // Запрашиваем права только если сервис Shizuku вообще активен в системе
            if (shizukuPing()) {
                Shizuku.requestPermission(code)
            }
        } catch (_: Exception) {
            println("Shizuku error")
        }
    }
}
