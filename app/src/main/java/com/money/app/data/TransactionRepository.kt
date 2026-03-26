package com.money.app.data

import com.money.app.model.Category
import com.money.app.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    val transactions: Flow<List<Transaction>>
    suspend fun addTransaction(transaction: Transaction)
    suspend fun updateTransactionCategory(id: String, category: Category)
}
