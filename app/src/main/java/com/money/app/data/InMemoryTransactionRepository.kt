package com.money.app.data

import com.money.app.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryTransactionRepository : TransactionRepository {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    override val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    override fun addTransaction(transaction: Transaction) {
        _transactions.value = (_transactions.value + transaction)
            .sortedByDescending { it.createdAt }
    }
}
