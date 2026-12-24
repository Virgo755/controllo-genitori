package com.example.parental

import android.app.usage.UsageStatsManager
import android.content.Context
import java.time.LocalDate
import java.time.ZoneId

object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("limits", Context.MODE_PRIVATE)

    fun getLimits(c: Context): Map<String, Int> =
        sp(c).all.mapNotNull { (k, v) -> (v as? Int)?.let { k to it } }.toMap()

    fun setLimit(c: Context, pkg: String, minutes: Int) =
        sp(c).edit().putInt(pkg, minutes).apply()

    fun removeLimit(c: Context, pkg: String) =
        sp(c).edit().remove(pkg).apply()
}

object Usage {
    fun minutesToday(c: Context, pkg: String): Long {
        val usm = c.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault())
            .toInstant().toEpochMilli()
        val stats = usm.queryAndAggregateUsageStats(start, System.currentTimeMillis())
        return (stats[pkg]?.totalTimeInForeground ?: 0L) / 60000
    }

    fun topAppsToday(c: Context): List<Pair<String, Long>> {
        val usm = c.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault())
            .toInstant().toEpochMilli()
        return usm.queryAndAggregateUsageStats(start, System.currentTimeMillis())
            .map { it.key to it.value.totalTimeInForeground / 60000 }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
    }
}
