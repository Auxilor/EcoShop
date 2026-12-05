package com.willfp.ecoshop.history.service

import com.willfp.ecoshop.selling.service.SellLogEntry
import wiki.ecohub.core.plugin.EcoPlugin
import java.io.BufferedWriter
import java.io.File
import java.io.FileWriter
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Writes every buy and sale to a log file per day, under `logs/shop`. */
class ShopLogger(
    private val plugin: EcoPlugin
) {
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val timestampFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    val logDirectory = File(plugin.dataFolder, "logs/shop")

    @Volatile
    private var currentDay: LocalDate? = null
    private var writer: BufferedWriter? = null

    /**
     * Logs a transaction. Safe to call from the main thread; the actual
     * file write happens asynchronously.
     */
    /** Logs a sale made outside the sell menu, such as by a wand, a chest or `/sell`. */
    fun logSale(entry: SellLogEntry) {
        log(
            player = entry.playerName,
            type = "SELL",
            itemId = entry.itemId,
            amount = entry.units,
            price = entry.value,
            source = entry.source.name
        )
    }

    fun log(player: String, type: String, itemId: String, amount: Int, price: Double, source: String? = null) {
        val now = LocalDateTime.now()
        val line = "[${now.format(timestampFormatter)}] $player $type $itemId x$amount for $price" +
                (source?.let { " via $it" } ?: "")

        plugin.scheduler.async().run {
            writeLine(now.toLocalDate(), line)
        }
    }

    @Synchronized
    private fun writeLine(day: LocalDate, line: String) {
        try {
            if (currentDay != day || writer == null) {
                writer?.close()
                logDirectory.mkdirs()
                val file = File(logDirectory, "${day.format(dateFormatter)}.log")
                writer = BufferedWriter(FileWriter(file, true))
                currentDay = day
            }

            writer?.appendLine(line)
            writer?.flush()
        } catch (e: Exception) {
            plugin.logger.warning("[EcoShop] Failed to write shop log entry: ${e.message}")
        }
    }
}
