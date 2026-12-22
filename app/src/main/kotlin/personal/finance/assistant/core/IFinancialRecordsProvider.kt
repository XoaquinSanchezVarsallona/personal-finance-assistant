package personal.finance.assistant.core

import java.util.Date

interface IFinancialRecordsProvider<FinancialRecord> {
    fun lastFinancialRecord(token: String): FinancialRecord

    fun getFinancialRecords(token: String): List<FinancialRecord>

    fun financialIndicators(
        token: String,
        from: Date,
    ): Float
}
