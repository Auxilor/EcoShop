package wiki.ecohub.ecoshop.history.service

import wiki.ecohub.ecoshop.selling.service.SellLogEntry
import wiki.ecohub.core.plugin.EcoPlugin
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Writes every buy and sale to a log file per day, under `logs/shop`. Safe to call from the main thread; the actual
 * file write happens asynchronously.
 */
class ShopLogger(
    private val plugin: EcoPlugin
) {
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val timestampFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    val logDirectory = File(plugin.dataFolder, "logs/shop")

    /** Logs a purchase. */
    fun logBuy(player: String, itemId: String, amount: Int, price: Double) {
        logAsync("$player BUY $itemId x$amount for $price")
    }

    /** Logs a sale made outside the sell menu, such as by a wand, a chest or `/sell`. */
    fun logSale(entry: SellLogEntry) {
        logAsync("${entry.playerName} SELL ${entry.itemId} x${entry.units} for ${entry.value} via ${entry.source.name}")
    }

    private fun logAsync(details: String) {
        val now = LocalDateTime.now()
        val line = "[${now.format(timestampFormatter)}] $details"

        plugin.scheduler.async().run {
            writeLine(now.toLocalDate(), line)
        }
    }

    @Synchronized
    private fun writeLine(day: LocalDate, line: String) {
        try {
            logDirectory.mkdirs()
            File(logDirectory, "${day.format(dateFormatter)}.log").appendText("$line\n")
        } catch (e: IOException) {
            plugin.logger.warning("[EcoShop] Failed to write shop log entry: ${e.message.orEmpty()}")
        }
    }
}
