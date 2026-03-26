package com.money.app.data

import com.money.app.model.Category
import com.money.app.model.CustomCategory
import com.money.app.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class InMemoryTransactionRepository : TransactionRepository {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    private val _customCategories = MutableStateFlow<List<CustomCategory>>(emptyList())
    override val transactions: Flow<List<Transaction>> = _transactions
    override val customCategories: Flow<List<CustomCategory>> = _customCategories

    override suspend fun addTransaction(transaction: Transaction) {
        _transactions.value = (_transactions.value + transaction)
            .sortedByDescending { it.createdAt }
    }

    override suspend fun updateTransactionCategory(id: String, category: Category) {
        _transactions.value = _transactions.value.map { transaction ->
            if (transaction.id == id) {
                transaction.copy(
                    category = category,
                    customCategoryId = null
                )
            } else {
                transaction
            }
        }
    }

    override suspend fun updateTransactionCustomCategory(
        id: String,
        customCategoryId: String?
    ) {
        _transactions.value = _transactions.value.map { transaction ->
            if (transaction.id == id) {
                transaction.copy(
                    customCategoryId = customCategoryId
                )
            } else {
                transaction
            }
        }
    }

    override suspend fun addCustomCategory(name: String, type: com.money.app.model.TransactionType) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        _customCategories.value = _customCategories.value + CustomCategory(
            label = trimmed,
            type = type
        )
    }

    override suspend fun deleteCustomCategory(id: String) {
        _customCategories.value = _customCategories.value.filterNot { it.id == id }
        _transactions.value = _transactions.value.map { tx ->
            if (tx.customCategoryId == id) tx.copy(customCategoryId = null) else tx
        }
    }
}
