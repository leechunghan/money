package com.money.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.money.app.data.TransactionRepository
import com.money.app.model.Category
import com.money.app.model.Transaction
import com.money.app.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class BookkeepingUiState(
    val transactions: List<Transaction> = emptyList(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val categoryTotals: Map<Category, Long> = emptyMap()
) {
    val balance: Long = totalIncome - totalExpense
}

class BookkeepingViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookkeepingUiState())
    val uiState: StateFlow<BookkeepingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.transactions.collectLatest { transactions ->
                val income = transactions
                    .filter { it.type == TransactionType.INCOME }
                    .sumOf { it.amount }
                val expense = transactions
                    .filter { it.type == TransactionType.EXPENSE }
                    .sumOf { it.amount }
                val categoryMap = transactions
                    .groupBy { it.category }
                    .mapValues { (_, list) -> list.sumOf { it.amount } }

                _uiState.value = BookkeepingUiState(
                    transactions = transactions,
                    totalIncome = income,
                    totalExpense = expense,
                    categoryTotals = categoryMap
                )
            }
        }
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
