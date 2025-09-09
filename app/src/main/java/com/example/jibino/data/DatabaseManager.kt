package com.example.jibino.data

import android.content.Context
import com.example.jibino.data.database.AppDatabase
import com.example.jibino.data.repository.TransactionRepository

object DatabaseManager {
    private var database: AppDatabase? = null
    private var transactionRepository: TransactionRepository? = null
    
    fun initialize(context: Context) {
        if (database == null) {
            database = AppDatabase.getDatabase(context)
            transactionRepository = TransactionRepository(database!!.transactionDao())
        }
    }
    
    fun getTransactionRepository(): TransactionRepository {
        return transactionRepository ?: throw IllegalStateException("Database not initialized. Call initialize() first.")
    }
}
