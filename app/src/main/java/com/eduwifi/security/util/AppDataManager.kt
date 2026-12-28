package com.eduwifi.security.util

import android.content.Context
import java.io.File

/**
 * Centraliza limpeza de cache/dados locais do app (pedido nas
 * Configurações: apagar cache, logs e relatórios antigos).
 */
object AppDataManager {

    data class SpaceInfo(val cacheBytes: Long, val filesBytes: Long) {
        val totalBytes get() = cacheBytes + filesBytes
    }

    fun currentSpaceUsage(context: Context): SpaceInfo {
        val cache = dirSize(context.cacheDir)
        val files = dirSize(context.filesDir)
        return SpaceInfo(cache, files)
    }

    /** Apaga só a pasta de cache do app (equivalente ao botão "Limpar cache" do Android). */
    fun clearCache(context: Context): Boolean = deleteContents(context.cacheDir)

    /**
     * Apaga logs e relatórios salvos (pasta files/reports e files/logs),
     * preservando outras configurações do app se existirem.
     */
    fun clearLogsAndReports(context: Context): Boolean {
        val reportsOk = deleteContents(File(context.filesDir, "reports"))
        val logsOk = deleteContents(File(context.filesDir, "logs"))
        return reportsOk && logsOk
    }

    /** Apaga logs/relatórios com mais de [maxAgeDays] dias. */
    fun clearOldReports(context: Context, maxAgeDays: Int = 30): Int {
        val cutoff = System.currentTimeMillis() - maxAgeDays * 24L * 3600 * 1000
        var removed = 0
        listOf(File(context.filesDir, "reports"), File(context.filesDir, "logs")).forEach { dir ->
            dir.listFiles()?.forEach { f ->
                if (f.lastModified() < cutoff && f.delete()) removed++
            }
        }
        return removed
    }

    /** Apaga TUDO: cache + dados do app (equivalente a "Limpar dados"). */
    fun clearAllAppData(context: Context): Boolean {
        val cache = deleteContents(context.cacheDir)
        val files = deleteContents(context.filesDir)
        return cache && files
    }

    private fun dirSize(dir: File): Long {
        if (!dir.exists()) return 0
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    private fun deleteContents(dir: File): Boolean {
        if (!dir.exists()) return true
        var ok = true
        dir.listFiles()?.forEach { f ->
            if (f.isDirectory) {
                ok = deleteContents(f) && ok
                ok = f.delete() && ok
            } else {
                ok = f.delete() && ok
            }
        }
        return ok
    }
}
