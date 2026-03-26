package com.money.app.data

import com.money.app.data.local.CustomCategoryDao
import com.money.app.data.local.TransactionDao
import com.money.app.data.local.toDomain
import com.money.app.data.local.toEntity
import com.money.app.model.Category
import com.money.app.model.CustomCategory
import com.money.app.model.Transaction
import com.money.app.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTransactionRepository(
    private val transactionDao: TransactionDao,
    private val customCategoryDao: CustomCategoryDao
) : TransactionRepository {
    override val transactions: Flow<List<Transaction>> =
        transactionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override val customCategories: Flow<List<CustomCategory>> =
        customCategoryDao.observeAll().map { list ->
            list.map {
                CustomCategory(
                    id = it.id,
                    label = it.label,
                    type = it.type
                )
            }
        }

    override suspend fun addTransaction(transaction: Transaction) {
        transactionDao.insert(transaction.toEntity())
    }

    override suspend fun updateTransactionCategory(id: String, category: Category) {
        transactionDao.updateCategory(
            id = id,
            category = category,
            customCategoryId = null
        )
    }

    override suspend fun updateTransactionCustomCategory(id: String, customCategoryId: String?) {
        transactionDao.updateCategoryCustomOnly(
            id = id,
            customCategoryId = customCategoryId
        )
    }

    override suspend fun addCustomCategory(name: String, type: TransactionType) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        customCategoryDao.insert(
            CustomCategory(
                label = trimmed,
                type = type
            ).toEntity()
        )
    }

    override suspend fun deleteCustomCategory(id: String) {
        transactionDao.clearCustomCategory(id)
        customCategoryDao.deleteById(id)
    }
}
