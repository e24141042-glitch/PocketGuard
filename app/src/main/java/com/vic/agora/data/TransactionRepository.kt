package com.vic.agora.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class TransactionRepository private constructor(context: Context) {
    private val dao: TransactionDao = AppDatabase.getInstance(context).transactionDao()

    val allTransactions: Flow<List<TransactionEntity>> = dao.getAll()

    suspend fun addTransaction(amount: Double, type: TransactionType, category: String, note: String?) {
        val entity = TransactionEntity(
            amount = amount,
            type = type,
            category = category,
            note = note
        )
        dao.insert(entity)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        dao.delete(transaction)
    }

    companion object {
        @Volatile private var INSTANCE: TransactionRepository? = null
        fun getInstance(context: Context): TransactionRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = TransactionRepository(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}