package com.money.app.model

import java.util.UUID

data class CustomCategory(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val type: TransactionType,
    val createdAt: Long = System.currentTimeMillis()
)
