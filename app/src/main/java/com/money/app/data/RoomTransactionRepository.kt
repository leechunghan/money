package com.money.app.data

import com.money.app.data.local.TransactionDao
import com.money.app.data.local.toDomain
import com.money.app.data.local.toEntity
import com.money.app.model.Category
import com.money.app.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTransactionRepository(
    private val dao: TransactionDao
) : TransactionRepository {
    override val transactions: Flow<List<Transaction>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun addTransaction(transaction: Transaction) {
        dao.insert(transaction.toEntity())
    }

    override suspend fun updateTransactionCategory(id: String, category: Category) {
        dao.updateCategory(id, category)
    }
}
