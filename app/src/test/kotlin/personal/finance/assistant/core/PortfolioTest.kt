package personal.finance.assistant.core

import java.time.LocalDate
import java.util.Currency
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class PortfolioTest {
    private val usd = Currency.getInstance("USD")
    private val ars = Currency.getInstance("ARS")
    private val day = LocalDate.of(2026, 12, 1)
    private val instrumentId = UUID.randomUUID()
    private val portfolio = Portfolio(UUID.randomUUID())

    @Test
    fun `reconstructs cash and positions at an inclusive date`() {
        val buyDate = day.plusDays(1)
        val sellDate = day.plusDays(2)
        portfolio.record(cash(CashMovementType.DEPOSIT, "1000"))
        portfolio.record(cash(CashMovementType.DEPOSIT, "5000", currency = ars))
        portfolio.record(trade(TradeSide.BUY, "5", "100", buyDate, "2"))
        portfolio.record(trade(TradeSide.SELL, "2", "120", sellDate, "1"))

        val beforeSale = portfolio.snapshot(buyDate)
        assertEquals(buyDate, beforeSale.asOf)
        assertEquals(mapOf(usd to "498".toBigDecimal(), ars to "5000".toBigDecimal()), beforeSale.cashByCurrency)
        assertEquals(mapOf(instrumentId to "5".toBigDecimal()), beforeSale.quantityByInstrument)

        val afterSale = portfolio.snapshot(sellDate)
        assertEquals(mapOf(usd to "737".toBigDecimal(), ars to "5000".toBigDecimal()), afterSale.cashByCurrency)
        assertEquals(mapOf(instrumentId to "3".toBigDecimal()), afterSale.quantityByInstrument)
        assertEquals(PortfolioSnapshot(day.minusDays(1), emptyMap(), emptyMap()), portfolio.snapshot(day.minusDays(1)))
    }

    @Test
    fun `applies deposits withdrawals net dividends and expenses to their own currency`() {
        portfolio.record(cash(CashMovementType.DEPOSIT, "100", currency = ars))
        portfolio.record(cash(CashMovementType.NET_DIVIDEND, "30", currency = ars))
        portfolio.record(cash(CashMovementType.EXPENSE, "20", currency = ars))
        portfolio.record(cash(CashMovementType.WITHDRAWAL, "50", currency = ars))
        portfolio.record(cash(CashMovementType.DEPOSIT, "7"))

        assertFailsWith<IllegalArgumentException> { portfolio.record(cash(CashMovementType.WITHDRAWAL, "8")) }
        assertEquals(mapOf(ars to "60".toBigDecimal(), usd to "7".toBigDecimal()), portfolio.snapshot(day).cashByCurrency)
    }

    @Test
    fun `keeps fractional quantities exact and drops closed positions`() {
        portfolio.record(cash(CashMovementType.DEPOSIT, "1.000"))
        portfolio.record(trade(TradeSide.BUY, "0.3", "1.23", commission = "0.01"))
        portfolio.record(trade(TradeSide.SELL, "0.1", "2.45", commission = "0.02"))

        val partial = portfolio.snapshot(day)
        assertEquals("0.2".toBigDecimal(), partial.quantityByInstrument[instrumentId])
        assertEquals("0.846".toBigDecimal(), partial.cashByCurrency[usd])

        portfolio.record(trade(TradeSide.SELL, "0.2", "1"))
        assertTrue(portfolio.snapshot(day).quantityByInstrument.isEmpty())
    }

    @Test
    fun `rejects duplicate movement IDs`() {
        val deposit = cash(CashMovementType.DEPOSIT, "100")
        portfolio.record(deposit)

        assertFailsWith<IllegalArgumentException> { portfolio.record(deposit.copy(amount = "200".toBigDecimal())) }
        assertEquals(listOf(deposit), portfolio.movements())
        assertEquals(deposit.amount, portfolio.snapshot(day).cashByCurrency[usd])
    }

    @Test
    fun `rejects trades that overdraw cash or oversell a position`() {
        val deposit = cash(CashMovementType.DEPOSIT, "100")
        portfolio.record(deposit)
        assertFailsWith<IllegalArgumentException> { portfolio.record(trade(TradeSide.BUY, "1", "100", commission = "1")) }

        val buy = trade(TradeSide.BUY, "1", "100")
        portfolio.record(buy)
        assertFailsWith<IllegalArgumentException> { portfolio.record(trade(TradeSide.SELL, "2", "100")) }

        assertEquals(listOf(deposit, buy), portfolio.movements())
        val snapshot = portfolio.snapshot(day)
        assertEquals("1".toBigDecimal(), snapshot.quantityByInstrument[instrumentId])
        assertEquals("0".toBigDecimal(), snapshot.cashByCurrency[usd])
    }

    @Test
    fun `records retroactive movements in date order with stable same-day order`() {
        val firstDeposit = cash(CashMovementType.DEPOSIT, "100")
        val middleDate = day.plusDays(1)
        val laterBuy = trade(TradeSide.BUY, "1", "100", day.plusDays(2))
        val middleDeposit = cash(CashMovementType.DEPOSIT, "125", middleDate)
        val middleWithdrawal = cash(CashMovementType.WITHDRAWAL, "110", middleDate)

        listOf(firstDeposit, laterBuy, middleDeposit, middleWithdrawal).forEach(portfolio::record)

        assertEquals(listOf(firstDeposit, middleDeposit, middleWithdrawal, laterBuy), portfolio.movements())
        assertEquals("115".toBigDecimal(), portfolio.snapshot(middleDate).cashByCurrency[usd])
        assertEquals("15".toBigDecimal(), portfolio.snapshot(laterBuy.date).cashByCurrency[usd])
    }

    @Test
    fun `rejects a retroactive movement that would invalidate a later trade`() {
        val deposit = cash(CashMovementType.DEPOSIT, "100")
        val buy = trade(TradeSide.BUY, "1", "100", day.plusDays(2))
        portfolio.record(deposit)
        portfolio.record(buy)
        val before = portfolio.snapshot(buy.date)

        val withdrawal = cash(CashMovementType.WITHDRAWAL, "1", day.plusDays(1))
        assertFailsWith<IllegalArgumentException> { portfolio.record(withdrawal) }

        assertEquals(listOf(deposit, buy), portfolio.movements())
        assertEquals(before, portfolio.snapshot(buy.date))
    }

    @Test
    fun `rejects invalid amounts and trade inputs`() {
        assertFailsWith<IllegalArgumentException> { cash(CashMovementType.DEPOSIT, "0") }
        assertFailsWith<IllegalArgumentException> { cash(CashMovementType.WITHDRAWAL, "-1") }
        assertFailsWith<IllegalArgumentException> { trade(TradeSide.BUY, "0", "1") }
        assertFailsWith<IllegalArgumentException> { trade(TradeSide.BUY, "1", "-1") }
        assertFailsWith<IllegalArgumentException> { trade(TradeSide.SELL, "1", "1", commission = "-1") }
    }

    private fun cash(
        type: CashMovementType,
        amount: String,
        date: LocalDate = day,
        currency: Currency = usd,
    ) = PortfolioMovement.Cash(UUID.randomUUID(), date, type, currency, amount.toBigDecimal())

    private fun trade(
        side: TradeSide,
        quantity: String,
        unitPrice: String,
        date: LocalDate = day,
        commission: String = "0",
    ) = PortfolioMovement.Trade(
        id = UUID.randomUUID(),
        date = date,
        instrumentId = instrumentId,
        side = side,
        currency = usd,
        quantity = quantity.toBigDecimal(),
        unitPrice = unitPrice.toBigDecimal(),
        commission = commission.toBigDecimal(),
    )
}
