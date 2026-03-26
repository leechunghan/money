package com.money.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.money.app.model.Category
import com.money.app.model.Transaction
import com.money.app.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val amount: Long,
    val type: TransactionType,
    val category: Category,
    val customCategoryId: String?,
    val memo: String,
    val source: String,
    val sender: String?,
    val createdAt: Long
)

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        amount = amount,
        type = type,
        category = category,
        customCategoryId = customCategoryId,
        memo = memo,
        source = source,
        sender = sender,
        createdAt = createdAt
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        amount = amount,
        type = type,
        category = category,
        customCategoryId = customCategoryId,
        memo = memo,
        source = source,
        sender = sender,
        createdAt = createdAt
    )
}
