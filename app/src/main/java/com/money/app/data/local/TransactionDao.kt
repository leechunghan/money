package com.money.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.money.app.model.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TransactionEntity)

    @Query("UPDATE transactions SET category = :category, customCategoryId = :customCategoryId WHERE id = :id")
    suspend fun updateCategory(id: String, category: Category, customCategoryId: String?)

    @Query("UPDATE transactions SET customCategoryId = :customCategoryId WHERE id = :id")
    suspend fun updateCategoryCustomOnly(id: String, customCategoryId: String?)

    @Query("UPDATE transactions SET customCategoryId = NULL WHERE customCategoryId = :customCategoryId")
    suspend fun clearCustomCategory(customCategoryId: String)
}
