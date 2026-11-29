package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class ExpenseRepository(
    private val context: Context,
    private val dao: ExpenseDao
) {
    val allExpenses: Flow<List<ExpenseEntity>> = dao.getAllExpenses()

    suspend fun insertExpense(imagePath: String, amountVnd: Long): Long {
        val entity = ExpenseEntity(
            imagePath = imagePath,
            amountVnd = amountVnd,
            createdAtMillis = System.currentTimeMillis(),
            rating = ExpenseRating.UNRATED.name
        )
        return dao.insertExpense(entity)
    }

    suspend fun updateRating(id: Long, rating: ExpenseRating) {
        dao.updateRating(id, rating.name)
    }

    suspend fun resetRatings(ids: List<Long>) {
        if (ids.isNotEmpty()) {
            dao.updateRatingsForIds(ids, ExpenseRating.UNRATED.name)
        }
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        dao.deleteById(expense.id)
        ImageProcessor.deleteImageFile(expense.imagePath)
    }

    suspend fun clearAllExpenses() {
        dao.deleteAll()
        ImageProcessor.clearAllExpenseImages(context)
    }

    suspend fun removeLegacySamplesIfPresent() {
        dao.deleteLegacySamples()
        ImageProcessor.deleteLegacySampleImages(context)
    }

    companion object {
        fun currentWeekBoundsMillis(): Pair<Long, Long> {
            val cal = Calendar.getInstance()
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            val daysFromMonday = (dayOfWeek - Calendar.MONDAY + 7) % 7
            cal.add(Calendar.DAY_OF_YEAR, -daysFromMonday)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val start = cal.timeInMillis
            cal.add(Calendar.DAY_OF_YEAR, 6)
            cal.set(Calendar.HOUR_OF_DAY, 23)
            cal.set(Calendar.MINUTE, 59)
            cal.set(Calendar.SECOND, 59)
            cal.set(Calendar.MILLISECOND, 999)
            val end = cal.timeInMillis
            return start to end
        }
    }
}
