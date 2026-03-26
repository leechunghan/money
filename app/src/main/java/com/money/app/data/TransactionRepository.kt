package com.money.app.data

import com.money.app.model.Transaction
import kotlinx.coroutines.flow.StateFlow

interface TransactionRepository {
    val transactions: StateFlow<List<Transaction>>
    fun addTransaction(transaction: Transaction)
}
