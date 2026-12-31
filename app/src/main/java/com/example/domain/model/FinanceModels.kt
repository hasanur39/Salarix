package com.example.domain.model

import androidx.compose.runtime.Immutable
import com.example.data.local.entity.LoanWithPayments
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity

enum class FixedExpenseKey {
    RENT, WIFE, ELECTRICITY, GAS, INTERNET, FOOD, MEDICAL, SHOPPING
}

enum class MainTab {
    OVERVIEW, OT, LOANS, MONTH, EXPENSES, REPORTS
}

enum class ReportSection {
    MONTHS, EXPENSES, OT, LOANS
}

@Immutable
data class EditOtRequest(
    val entry: OtEntryEntity,
    val nonce: Long = System.nanoTime()
)

@Immutable
data class EditLoanRequest(
    val loan: com.example.data.local.entity.LoanEntity,
    val nonce: Long = System.nanoTime()
)

enum class LoanFilter {
    ALL, TOOK, GAVE, OPEN, SETTLED
}

@Immutable
data class OtComputed(
    val entry: OtEntryEntity,
    val totalHours: Double,
    val tiffinEligible: Boolean,
    val tiffinAmount: Double,
    val nightAmount: Double,
    val totalAmount: Double
)

@Immutable
data class MonthComputed(
    val record: MonthRecordEntity,
    val miscExpenses: List<MiscExpenseEntity>,
    val grossSalary: Double,
    val otHours: Double,
    val otPay: Double,
    val tiffinTotal: Double,
    val nightTotal: Double,
    val usesDailyOt: Boolean,
    val absenceDeduction: Double,
    val earnedThisMonth: Double,
    val recvAuto: Double,
    val hasPreviousMonth: Boolean,
    val receivedOverride: Boolean,
    val income: Double,
    val fixedTotal: Double,
    val miscTotal: Double,
    val totalExpenses: Double,
    val loanCashIn: Double,
    val loanCashOut: Double,
    val loanNet: Double,
    val netSurplus: Double,
    val tracked: Boolean,
    val carryAuto: Double,
    val openingOverride: Boolean,
    val openingBalance: Double,
    val closingBalance: Double,
    val savingsRatio: Double?,
    val expenseDeltaVsPrevPct: Double? = null,
    val topCategoryKey: FixedExpenseKey? = null,
    val topCategoryIsMisc: Boolean = false,
    val topCategoryAmount: Double = 0.0
)

@Immutable
data class LoanComputed(
    val data: LoanWithPayments,
    val paidAmount: Double,
    val remainingAmount: Double,
    val progressFraction: Float,
    val isSettled: Boolean,
    val isOverdue: Boolean,
    val daysUntilDue: Int? = null,
    val monthsLeftEstimate: Int
)

@Immutable
data class LoanTotals(
    val youOwe: Double,
    val youWillGet: Double,
    val netPosition: Double,
    val openCount: Int,
    val overdueCount: Int = 0,
    val dueSoonCount: Int = 0
)

@Immutable
data class LoanMonthCash(
    val monthId: String,
    val cashIn: Double,
    val cashOut: Double
) {
    val net: Double get() = cashIn - cashOut
}

@Immutable
data class CategoryBreakdown(
    val key: FixedExpenseKey?,
    val isMisc: Boolean,
    val amount: Double,
    val percentage: Double
)

@Immutable
data class SmartInsightsMetrics(
    val grossMonthlySalary: Double = 0.0,
    val effectiveHourlyWage: Double = 0.0,
    val daysLeftInCurrentMonth: Int = 1,
    val dailySafeBudget: Double = 0.0,
    val overallSavingsRatePct: Double? = null,
    val currentMonthExpenseDeltaPct: Double? = null
)

@Immutable
data class OverviewSummary(
    val totalSavedTracked: Double,
    val trackedCount: Int,
    val totalMonthsCount: Int,
    val totalIncome: Double,
    val totalExpensesTracked: Double,
    val totalOtHours: Double,
    val totalOtPayAll: Double,
    val pendingPayAmount: Double,
    val pendingSourceMonthId: String?,
    val pendingPayMonthId: String?,
    val cashInHand: Double?,
    val cashInHandMonthId: String?,
    val bestMonth: MonthComputed?,
    val worstMonth: MonthComputed?,
    val otMonthCount: Int,
    val avgOtHoursPerOtMonth: Double,
    val maxOtPaySingleMonth: Double,
    val rentShareOfIncome: Double,
    val categoryBreakdowns: List<CategoryBreakdown>,
    val smartMetrics: SmartInsightsMetrics = SmartInsightsMetrics()
)

@Immutable
data class FinanceDashboardState(
    val isLoaded: Boolean = false,
    val config: UserConfigEntity = UserConfigEntity(),
    val months: List<MonthComputed> = emptyList(),
    val otEntries: List<OtComputed> = emptyList(),
    val loans: List<LoanComputed> = emptyList(),
    val loanTotals: LoanTotals = LoanTotals(0.0, 0.0, 0.0, 0),
    val loanMonthlyCash: List<LoanMonthCash> = emptyList(),
    val overview: OverviewSummary = OverviewSummary(
        totalSavedTracked = 0.0,
        trackedCount = 0,
        totalMonthsCount = 0,
        totalIncome = 0.0,
        totalExpensesTracked = 0.0,
        totalOtHours = 0.0,
        totalOtPayAll = 0.0,
        pendingPayAmount = 0.0,
        pendingSourceMonthId = null,
        pendingPayMonthId = null,
        cashInHand = null,
        cashInHandMonthId = null,
        bestMonth = null,
        worstMonth = null,
        otMonthCount = 0,
        avgOtHoursPerOtMonth = 0.0,
        maxOtPaySingleMonth = 0.0,
        rentShareOfIncome = 0.0,
        categoryBreakdowns = emptyList()
    )
)
