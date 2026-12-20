package com.nikitazernyshkin.kernix.viewModel

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.Application
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nikitazernyshkin.kernix.ProcessInfo
import com.nikitazernyshkin.kernix.ProcessParser
import com.nikitazernyshkin.kernix.ShellExecutor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

data class SystemMetrics(
    val cpuLoad: Int = 0,
    val gpuLoad: Int = 0,
    val ramUsedMb: Long = 0,
    val ramTotalMb: Long = 0,
    val storageUsedGb: Float = 0f,
    val storageTotalGb: Float = 0f,
    val cpuTemp: Float = 0f,
    val batteryLevel: Int = 0,
    val batteryTemp: Float = 0f
)

class ProcessViewModel(application: Application) : AndroidViewModel(application) {
    var metrics by mutableStateOf(SystemMetrics())
        private set

    private val shellMetricsCmd = """
        read _ a b c i _ < /proc/stat
        sleep 0.1
        read _ e f g j _ < /proc/stat
        t=${'$'}((e+f+g+j-a-b-c-i))
        cpu=${'$'}((t>0 ? (t-(j-i))*100/t : 0))
        gpu=${'$'}(cat /sys/class/kgsl/kgsl-3d0/gpu_busy_percentage 2>/dev/null | tr -dc '0-9')
        [ -z "${'$'}gpu" ] && gpu=${'$'}(cat /sys/class/devfreq/*gpu*/load 2>/dev/null | cut -d'@' -f1 | tr -dc '0-9')
        temp=${'$'}(cat /sys/class/thermal/thermal_zone0/temp 2>/dev/null | tr -dc '0-9')
        echo "${'$'}cpu ${'$'}{gpu:-0} ${'$'}{temp:-0}"
    """.trimIndent().replace("\n", "; ")

    init {
        startMonitoring()
    }

    private fun startMonitoring() {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

            while (isActive) {
                val memInfo = ActivityManager.MemoryInfo()
                activityManager.getMemoryInfo(memInfo)
                val ramTotalMb = memInfo.totalMem / (1024 * 1024)
                val ramUsedMb = (memInfo.totalMem - memInfo.availMem) / (1024 * 1024)

                val statFs = StatFs(Environment.getDataDirectory().path)
                val storageTotalGb = statFs.totalBytes / (1024f * 1024f * 1024f)
                val storageUsedGb = (statFs.totalBytes - statFs.availableBytes) / (1024f * 1024f * 1024f)

                val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 0
                val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                val batteryPct = if (scale > 0) (level * 100) / scale else 0
                val batteryTemp = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f

                var cpuLoad = 0
                var gpuLoad = 0
                var cpuTemp = 0f

                if (Shizuku.pingBinder()) {
                    val parts = ShellExecutor(shellMetricsCmd).trim().split(" ")
                    if (parts.size >= 3) {
                        cpuLoad = parts[0].toIntOrNull() ?: 0
                        gpuLoad = parts[1].toIntOrNull() ?: 0
                        val rawTemp = parts[2].toFloatOrNull() ?: 0f
                        cpuTemp = if (rawTemp > 1000) rawTemp / 1000f else rawTemp
                    }
                }

                withContext(Dispatchers.Main) {
                    metrics = SystemMetrics(
                        cpuLoad = cpuLoad,
                        gpuLoad = gpuLoad,
                        ramUsedMb = ramUsedMb,
                        ramTotalMb = ramTotalMb,
                        storageUsedGb = storageUsedGb,
                        storageTotalGb = storageTotalGb,
                        cpuTemp = cpuTemp,
                        batteryLevel = batteryPct,
                        batteryTemp = batteryTemp
                    )
                }
                delay(4000L)
            }
        }
    }

    private val _allProcesses = MutableStateFlow(listOf<ProcessInfo>())
    private val searchQuery = MutableStateFlow("")

    val queryState = searchQuery.asStateFlow()

    val state = _allProcesses.combine(searchQuery) { processes, query ->
        if (query.isBlank()) {
            processes
        } else {
            processes.filter { it.name.contains(query, ignoreCase = true) }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        listOf()
    )

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun refreshProcesses() {
        viewModelScope.launch(Dispatchers.IO) {
            _allProcesses.value =
                if (Shizuku.pingBinder()) {
                    ProcessParser(ShellExecutor("ps -A")).distinctBy { it.name }
                        .sortedByDescending { it.name.contains(".") }
                } else {
                    val usm =
                        getApplication<Application>().getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

                    if (hasUsageStatsPermission(getApplication())) {
                        val stats = usm.queryUsageStats(
                            UsageStatsManager.INTERVAL_DAILY,
                            System.currentTimeMillis() - 60000,
                            System.currentTimeMillis()
                        )
                        stats.map { ProcessInfo("", 0, it.packageName) }.distinctBy { it.name }
                    } else {
                        emptyList()
                    }
                }
        }
    }

    fun killProcess(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (Shizuku.pingBinder()) {
                ShellExecutor("am force-stop $name")
                delay(500)
                refreshProcesses()
            }
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        searchQuery.value = newQuery
    }
}
