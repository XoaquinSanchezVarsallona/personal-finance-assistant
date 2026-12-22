
package personal.finance.assistant.core

import java.math.BigDecimal
import java.time.LocalDate
import java.util.Currency
import java.util.UUID

sealed interface PortfolioMovement {
    val id: UUID
    val date: LocalDate
    val currency: Currency

    data class Trade(
        override val id: UUID,
        override val date: LocalDate,
        val instrumentId: UUID,
        val side: TradeSide,
        override val currency: Currency,
        val quantity: BigDecimal,
        val unitPrice: BigDecimal,
        val commission: BigDecimal = BigDecimal.ZERO,
    ) : PortfolioMovement {
        init {
            require(quantity.signum() > 0) { "Trade quantity must be positive" }
            require(unitPrice.signum() > 0) { "Trade unit price must be positive" }
            require(commission.signum() >= 0) { "Trade commission must be nonnegative" }
        }
    }

    data class Cash(
        override val id: UUID,
        override val date: LocalDate,
        val type: CashMovementType,
        override val currency: Currency,
        val amount: BigDecimal,
    ) : PortfolioMovement {
        init {
            require(amount.signum() > 0) { "Cash movement amount must be positive" }
        }
    }
}

enum class TradeSide {
    BUY,
    SELL,
}

enum class CashMovementType(internal val creditsCash: Boolean) {
    DEPOSIT(creditsCash = true),
    WITHDRAWAL(creditsCash = false),
    NET_DIVIDEND(creditsCash = true),
    EXPENSE(creditsCash = false),
}
