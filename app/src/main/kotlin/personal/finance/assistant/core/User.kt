package personal.finance.assistant.core

import java.math.BigDecimal
import java.util.UUID

class User(
    val id: UUID,
    val riskManagement: Risk,
    val fixedCosts: BigDecimal,
    val variableCosts: BigDecimal,
)

enum class Risk {
    LOW,
    MEDIUM,
    HIGH,
}
