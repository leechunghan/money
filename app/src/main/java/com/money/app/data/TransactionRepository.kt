package com.money.app.data

import com.money.app.model.Category
import com.money.app.model.CustomCategory
import com.money.app.model.Transaction
import com.money.app.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    val transactions: Flow<List<Transaction>>
    val customCategories: Flow<List<CustomCategory>>

    suspend fun addTransaction(transaction: Transaction)
    suspend fun updateTransactionCategory(id: String, category: Category)
    suspend fun updateTransactionCustomCategory(id: String, customCategoryId: String?)
    suspend fun addCustomCategory(name: String, type: TransactionType)
    suspend fun deleteCustomCategory(id: String)
}
