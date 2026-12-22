package personal.finance.assistant.core

import java.math.BigDecimal
import java.time.LocalDate
import java.util.Currency
import java.util.UUID

class Portfolio(val userId: UUID) {
    private var history = emptyList<PortfolioMovement>()

    @Synchronized
    fun record(movement: PortfolioMovement) {
        require(history.none { it.id == movement.id }) { "Duplicate movement ${movement.id}" }

        // The stable sort keeps registration order when movements share a date.
        val candidateHistory = (history + movement).sortedBy { it.date }
        // shortcut: replay the full history on each write, revisit when bulk imports are added.
        project(candidateHistory, candidateHistory.last().date)
        history = candidateHistory
    }

    @Synchronized
    fun movements(): List<PortfolioMovement> = history.toList()

    @Synchronized
    fun snapshot(asOf: LocalDate): PortfolioSnapshot = project(history, asOf)

    private fun project(
        movements: List<PortfolioMovement>,
        asOf: LocalDate,
    ): PortfolioSnapshot {
        val cash = mutableMapOf<Currency, BigDecimal>()
        val positions = mutableMapOf<UUID, BigDecimal>()

        for (movement in movements) {
            if (movement.date.isAfter(asOf)) break

            val cashDelta =
                when (movement) {
                    is PortfolioMovement.Cash -> if (movement.type.creditsCash) movement.amount else -movement.amount
                    is PortfolioMovement.Trade -> applyTrade(movement, positions)
                }

            val balance = cash.getOrDefault(movement.currency, BigDecimal.ZERO) + cashDelta
            require(balance.signum() >= 0) {
                "Insufficient ${movement.currency} cash for movement ${movement.id} on ${movement.date}"
            }
            cash[movement.currency] = balance
        }

        return PortfolioSnapshot(asOf, cash, positions.filterValues { it.signum() > 0 })
    }

    private fun applyTrade(
        trade: PortfolioMovement.Trade,
        positions: MutableMap<UUID, BigDecimal>,
    ): BigDecimal {
        val quantityDelta = if (trade.side == TradeSide.BUY) trade.quantity else -trade.quantity
        val quantity = positions.getOrDefault(trade.instrumentId, BigDecimal.ZERO) + quantityDelta
        require(quantity.signum() >= 0) {
            "Insufficient position for instrument ${trade.instrumentId} in movement ${trade.id} on ${trade.date}"
        }
        positions[trade.instrumentId] = quantity

        val grossCashDelta = -quantityDelta * trade.unitPrice
        return grossCashDelta - trade.commission
    }
}

data class PortfolioSnapshot(
    val asOf: LocalDate,
    val cashByCurrency: Map<Currency, BigDecimal>,
    val quantityByInstrument: Map<UUID, BigDecimal>,
)
