package com.money.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.money.app.model.CustomCategory
import com.money.app.model.TransactionType

@Entity(tableName = "custom_categories")
data class CustomCategoryEntity(
    @PrimaryKey val id: String,
    val label: String,
    val type: TransactionType,
    val createdAt: Long
)

fun CustomCategoryEntity.toDomain(): CustomCategory {
    return CustomCategory(
        id = id,
        label = label,
        type = type,
        createdAt = createdAt
    )
}

fun CustomCategory.toEntity(): CustomCategoryEntity {
    return CustomCategoryEntity(
        id = id,
        label = label,
        type = type,
        createdAt = createdAt
    )
}
