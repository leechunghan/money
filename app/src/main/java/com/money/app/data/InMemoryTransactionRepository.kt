package com.money.app.data

import com.money.app.model.Category
import com.money.app.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class InMemoryTransactionRepository : TransactionRepository {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    override val transactions: Flow<List<Transaction>> = _transactions

    override suspend fun addTransaction(transaction: Transaction) {
        _transactions.value = (_transactions.value + transaction)
            .sortedByDescending { it.createdAt }
    }

    override suspend fun updateTransactionCategory(id: String, category: Category) {
        _transactions.value = _transactions.value.map { transaction ->
            if (transaction.id == id) transaction.copy(category = category) else transaction
        }
    }
}
