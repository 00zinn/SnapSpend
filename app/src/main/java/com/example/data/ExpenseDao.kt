package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY createdAtMillis DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Query("UPDATE expenses SET rating = :rating WHERE id = :id")
    suspend fun updateRating(id: Long, rating: String)

    @Query("UPDATE expenses SET rating = :rating WHERE id IN (:ids)")
    suspend fun updateRatingsForIds(ids: List<Long>, rating: String)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM expenses WHERE imagePath LIKE '%/sample_%.jpg'")
    suspend fun deleteLegacySamples()

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}
