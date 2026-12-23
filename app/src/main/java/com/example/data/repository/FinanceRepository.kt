package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.data.local.entity.LoanWithPayments
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.MonthWithMisc
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity
import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val db: AppDatabase) {

    private val configDao = db.configDao()
    private val monthDao = db.monthDao()
    private val otDao = db.otDao()
    private val loanDao = db.loanDao()

    val configFlow: Flow<UserConfigEntity?> = configDao.observeConfig()
    val monthsFlow: Flow<List<MonthWithMisc>> = monthDao.observeMonthsWithMisc()
    val otEntriesFlow: Flow<List<OtEntryEntity>> = otDao.observeAll()
    val loansFlow: Flow<List<LoanWithPayments>> = loanDao.observeLoansWithPayments()

    suspend fun ensureSeeded(currentMonthId: String) {
        db.withTransaction {
            val existingConfig = configDao.getConfigOnce()
            if (existingConfig == null) {
                configDao.upsertConfig(UserConfigEntity(id = 1))
            }
            val existingMonths = monthDao.getMonthsWithMiscOnce()
            if (existingMonths.isEmpty()) {
                monthDao.insertMonthIfAbsent(MonthRecordEntity(monthId = currentMonthId))
            }
        }
    }

    suspend fun saveConfig(config: UserConfigEntity) {
        configDao.upsertConfig(config.copy(id = 1))
    }

    suspend fun updateConfig(transform: (UserConfigEntity) -> UserConfigEntity) {
        db.withTransaction {
            val current = configDao.getConfigOnce() ?: UserConfigEntity(id = 1)
            configDao.upsertConfig(transform(current).copy(id = 1))
        }
    }

    suspend fun ensureMonthExists(monthId: String) {
        monthDao.insertMonthIfAbsent(MonthRecordEntity(monthId = monthId))
    }

    suspend fun saveMonth(month: MonthRecordEntity) {
        monthDao.upsertMonth(month)
    }

    suspend fun updateMonth(monthId: String, transform: (MonthRecordEntity) -> MonthRecordEntity) {
        db.withTransaction {
            val current = monthDao.getMonthOnce(monthId) ?: MonthRecordEntity(monthId = monthId)
            monthDao.upsertMonth(transform(current).copy(monthId = monthId))
        }
    }

    suspend fun deleteMonth(monthId: String, fallbackCurrentMonthId: String): String {
        return db.withTransaction {
            monthDao.deleteMonthById(monthId)
            val remaining = monthDao.getMonthsWithMiscOnce()
            if (remaining.isEmpty()) {
                monthDao.insertMonthIfAbsent(MonthRecordEntity(monthId = fallbackCurrentMonthId))
                fallbackCurrentMonthId
            } else {
                remaining.last().month.monthId
            }
        }
    }

    suspend fun addMiscExpense(monthId: String, label: String = "", amount: Double = 0.0) {
        db.withTransaction {
            monthDao.insertMonthIfAbsent(MonthRecordEntity(monthId = monthId))
            val nextOrder = monthDao.getMaxMiscSortOrder(monthId) + 1
            monthDao.insertMisc(
                MiscExpenseEntity(
                    monthId = monthId,
                    label = label,
                    amount = amount,
                    sortOrder = nextOrder
                )
            )
        }
    }

    suspend fun updateMiscExpense(item: MiscExpenseEntity) {
        monthDao.updateMisc(item)
    }

    suspend fun deleteMiscExpense(id: Long) {
        monthDao.deleteMiscById(id)
    }

    suspend fun upsertOtEntry(entry: OtEntryEntity) {
        db.withTransaction {
            val existingByDate = otDao.getByDate(entry.date)
            val targetId = if (entry.id != 0L) entry.id else (existingByDate?.id ?: 0L)
            if (targetId != 0L) {
                otDao.deleteDuplicateDate(entry.date, targetId)
            }
            val savedId = otDao.upsert(entry.copy(id = targetId))
            val effectiveId = if (targetId != 0L) targetId else savedId
            otDao.deleteDuplicateDate(entry.date, effectiveId)
            val monthId = entry.date.take(7)
            if (monthId.length == 7) {
                monthDao.insertMonthIfAbsent(MonthRecordEntity(monthId = monthId))
            }
        }
    }

    suspend fun deleteOtEntry(id: Long) {
        otDao.deleteById(id)
    }

    suspend fun saveLoan(loan: LoanEntity) {
        loanDao.upsertLoan(loan)
    }

    suspend fun deleteLoan(id: Long) {
        loanDao.deleteLoanById(id)
    }

    suspend fun addLoanPayment(payment: LoanPaymentEntity) {
        loanDao.insertPayment(payment)
    }

    suspend fun updateLoanPayment(payment: LoanPaymentEntity) {
        loanDao.insertPayment(payment)
    }

    suspend fun deleteLoanPayment(paymentId: Long) {
        loanDao.deletePaymentById(paymentId)
    }

    suspend fun getSnapshot(): DatabaseSnapshot {
        return db.withTransaction {
            DatabaseSnapshot(
                config = configDao.getConfigOnce() ?: UserConfigEntity(),
                months = monthDao.getMonthsWithMiscOnce(),
                otEntries = otDao.getAllOnce(),
                loans = loanDao.getLoansWithPaymentsOnce()
            )
        }
    }

    suspend fun replaceAllData(
        config: UserConfigEntity,
        months: List<MonthWithMisc>,
        otEntries: List<OtEntryEntity>,
        loans: List<LoanWithPayments>
    ) {
        db.withTransaction {
            loanDao.clearAllPayments()
            loanDao.clearAllLoans()
            otDao.clearAll()
            monthDao.clearAllMisc()
            monthDao.clearAllMonths()
            configDao.clearAll()

            configDao.upsertConfig(config.copy(id = 1, onboardingCompleted = true))
            val insertedMonthIds = HashSet<String>()
            months.distinctBy { it.month.monthId }.forEach { mwm ->
                monthDao.upsertMonth(mwm.month)
                insertedMonthIds.add(mwm.month.monthId)
                mwm.miscExpenses.forEachIndexed { idx, misc ->
                    monthDao.insertMisc(
                        misc.copy(id = 0, monthId = mwm.month.monthId, sortOrder = idx)
                    )
                }
            }
            otEntries.distinctBy { it.date }.forEach { ot ->
                otDao.upsert(ot.copy(id = 0))
                val otMonthId = ot.date.take(7)
                if (otMonthId.length == 7 && otMonthId !in insertedMonthIds) {
                    monthDao.insertMonthIfAbsent(MonthRecordEntity(monthId = otMonthId))
                    insertedMonthIds.add(otMonthId)
                }
            }
            loans.forEach { lwp ->
                val newLoanId = loanDao.insertLoan(lwp.loan.copy(id = 0))
                if (newLoanId > 0L) {
                    lwp.payments.forEach { p ->
                        loanDao.insertPayment(p.copy(id = 0, loanId = newLoanId))
                    }
                }
            }
        }
    }

    suspend fun resetAllData(currentMonthId: String) {
        db.withTransaction {
            val current = configDao.getConfigOnce()
            loanDao.clearAllPayments()
            loanDao.clearAllLoans()
            otDao.clearAll()
            monthDao.clearAllMisc()
            monthDao.clearAllMonths()
            configDao.upsertConfig(
                UserConfigEntity(
                    id = 1,
                    name = current?.name.orEmpty(),
                    employeeId = current?.employeeId.orEmpty(),
                    section = current?.section.orEmpty(),
                    company = current?.company.orEmpty(),
                    languageCode = current?.languageCode ?: "en",
                    onboardingCompleted = true
                )
            )
            monthDao.insertMonthIfAbsent(MonthRecordEntity(monthId = currentMonthId))
        }
    }
}

data class DatabaseSnapshot(
    val config: UserConfigEntity,
    val months: List<MonthWithMisc>,
    val otEntries: List<OtEntryEntity>,
    val loans: List<LoanWithPayments>
)
