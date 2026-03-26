package com.money.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.money.app.data.TransactionRepository
import com.money.app.model.Category
import com.money.app.model.CustomCategory
import com.money.app.model.Transaction
import com.money.app.model.TransactionType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class BookkeepingUiState(
    val transactions: List<Transaction> = emptyList(),
    val customCategories: List<CustomCategory> = emptyList(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val categoryTotals: Map<Category, Long> = emptyMap(),
    val customCategoryTotals: Map<String, Long> = emptyMap(),
    val weeklyRows: List<PeriodSummaryRow> = emptyList(),
    val monthlyRows: List<PeriodSummaryRow> = emptyList()
) {
    val balance: Long = totalIncome - totalExpense
}

class BookkeepingViewModel(
    private val repository: TransactionRepository
) : ViewModel() {
    val uiState: StateFlow<BookkeepingUiState> = combine(
        repository.transactions,
        repository.customCategories
    ) { transactions, customCategories ->
            val income = transactions
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
            val expense = transactions
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }
            val categoryMap = transactions
                .groupBy { it.category }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
            val customCategoryMap = transactions
                .filter { it.customCategoryId != null }
                .groupBy { it.customCategoryId.orEmpty() }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
            val weeklyRows = buildDailyRows(transactions, 7)
            val monthlyRows = buildWeeklyRows(transactions, 4)

            BookkeepingUiState(
                transactions = transactions,
                customCategories = customCategories,
                totalIncome = income,
                totalExpense = expense,
                categoryTotals = categoryMap,
                customCategoryTotals = customCategoryMap,
                weeklyRows = weeklyRows,
                monthlyRows = monthlyRows
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BookkeepingUiState()
        )

    fun updateCategory(transactionId: String, category: Category) {
        viewModelScope.launch {
            repository.updateTransactionCategory(transactionId, category)
        }
    }

    fun updateCustomCategory(
        transactionId: String,
        customCategoryId: String?
    ) {
        viewModelScope.launch {
            repository.updateTransactionCustomCategory(
                id = transactionId,
                customCategoryId = customCategoryId
            )
        }
    }

    fun addCustomCategory(name: String, type: TransactionType) {
        viewModelScope.launch {
            repository.addCustomCategory(name, type)
        }
    }

    fun deleteCustomCategory(id: String) {
        viewModelScope.launch {
            repository.deleteCustomCategory(id)
        }
    }

    private fun buildDailyRows(
        transactions: List<Transaction>,
        dayCount: Int
    ): List<PeriodSummaryRow> {
        val rows = mutableListOf<PeriodSummaryRow>()
        val todayStart = startOfDayMillis(System.currentTimeMillis())
        val oneDayMillis = 24 * 60 * 60 * 1000L

        for (offset in dayCount - 1 downTo 0) {
            val dayStart = todayStart - (offset * oneDayMillis)
            val dayEnd = dayStart + oneDayMillis
            val dayTransactions = transactions.filter { it.createdAt in dayStart until dayEnd }

            rows += PeriodSummaryRow(
                label = dayLabel(dayStart),
                income = dayTransactions
                    .filter { it.type == TransactionType.INCOME }
                    .sumOf { it.amount },
                expense = dayTransactions
                    .filter { it.type == TransactionType.EXPENSE }
                    .sumOf { it.amount }
            )
        }
        return rows
    }

    private fun buildWeeklyRows(
        transactions: List<Transaction>,
        weekCount: Int
    ): List<PeriodSummaryRow> {
        val rows = mutableListOf<PeriodSummaryRow>()
        val currentWeekStart = startOfCurrentWeekMillis(System.currentTimeMillis())
        val oneWeekMillis = 7 * 24 * 60 * 60 * 1000L

        for (offset in weekCount - 1 downTo 0) {
            val weekStart = currentWeekStart - (offset * oneWeekMillis)
            val weekEnd = weekStart + oneWeekMillis
            val weekTransactions = transactions.filter { it.createdAt in weekStart until weekEnd }

            rows += PeriodSummaryRow(
                label = weekLabel(weekStart),
                income = weekTransactions
                    .filter { it.type == TransactionType.INCOME }
                    .sumOf { it.amount },
                expense = weekTransactions
                    .filter { it.type == TransactionType.EXPENSE }
                    .sumOf { it.amount }
            )
        }
        return rows
    }

    private fun startOfCurrentWeekMillis(now: Long): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = now
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    private fun startOfDayMillis(now: Long): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    private fun dayLabel(dayStartMillis: Long): String {
        val calendar = Calendar.getInstance().apply { timeInMillis = dayStartMillis }
        val dayOfWeek = when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "월"
            Calendar.TUESDAY -> "화"
            Calendar.WEDNESDAY -> "수"
            Calendar.THURSDAY -> "목"
            Calendar.FRIDAY -> "금"
            Calendar.SATURDAY -> "토"
            else -> "일"
        }
        return "${calendar.get(Calendar.MONTH) + 1}/${calendar.get(Calendar.DAY_OF_MONTH)}($dayOfWeek)"
    }

    private fun weekLabel(weekStartMillis: Long): String {
        val start = Calendar.getInstance().apply { timeInMillis = weekStartMillis }
        val end = Calendar.getInstance().apply { timeInMillis = weekStartMillis + (6 * 24 * 60 * 60 * 1000L) }
        return "${start.get(Calendar.MONTH) + 1}/${start.get(Calendar.DAY_OF_MONTH)}~${end.get(Calendar.MONTH) + 1}/${end.get(Calendar.DAY_OF_MONTH)}"
    }
}

class BookkeepingViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookkeepingViewModel::class.java)) {
            return BookkeepingViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
