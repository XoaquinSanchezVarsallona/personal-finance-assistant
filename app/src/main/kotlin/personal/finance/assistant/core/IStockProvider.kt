package personal.finance.assistant.core

import java.util.Date

interface IStockProvider<Stocks> {
    fun getStocksByIndustry(industry: String): Stocks

    fun getStocksByToken(token: String): Stocks

    fun resolveActionGrowthInPercentage(
        buyTime: Date,
        sellTime: Date,
    ): Float
}
