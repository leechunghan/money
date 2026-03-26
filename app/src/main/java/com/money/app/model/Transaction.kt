package com.money.app.model

import java.util.UUID

data class Transaction(
    val id: String = UUID.randomUUID().toString(),
    val amount: Long,
    val type: TransactionType,
    val category: Category,
    val customCategoryId: String? = null,
    val memo: String,
    val source: String,
    val sender: String?,
    val createdAt: Long = System.currentTimeMillis()
)
