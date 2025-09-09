package com.example.jibino.data.repository

import com.example.jibino.data.dao.TransactionDao
import com.example.jibino.data.entity.Transaction
import com.example.jibino.data.entity.TransactionType
import kotlinx.coroutines.flow.Flow

class TransactionRepository(
    private val transactionDao: TransactionDao
) {
    
    fun getAllTransactions(): Flow<List<Transaction>> = transactionDao.getAllTransactions()
    
    suspend fun getTransactionById(id: Long): Transaction? = transactionDao.getTransactionById(id)
    
    fun getTransactionsByType(type: TransactionType): Flow<List<Transaction>> = 
        transactionDao.getTransactionsByType(type)
    
    fun getTransactionsByCategory(category: String): Flow<List<Transaction>> = 
        transactionDao.getTransactionsByCategory(category)
    
    fun searchTransactions(query: String): Flow<List<Transaction>> = 
        transactionDao.searchTransactions("%$query%")
    
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>> = 
        transactionDao.getTransactionsByDateRange(startDate, endDate)
    
    suspend fun getTotalAmountByType(type: TransactionType): Double = 
        transactionDao.getTotalAmountByType(type) ?: 0.0
    
    suspend fun getTotalAmountByTypeAndDateRange(type: TransactionType, startDate: Long, endDate: Long): Double = 
        transactionDao.getTotalAmountByTypeAndDateRange(type, startDate, endDate) ?: 0.0
    
    fun getAllCategories(): Flow<List<String>> = transactionDao.getAllCategories()
    
    suspend fun insertTransaction(transaction: Transaction): Long = 
        transactionDao.insertTransaction(transaction)
    
    suspend fun insertTransactions(transactions: List<Transaction>) = 
        transactionDao.insertTransactions(transactions)
    
    suspend fun updateTransaction(transaction: Transaction) = 
        transactionDao.updateTransaction(transaction)
    
    suspend fun deleteTransaction(transaction: Transaction) = 
        transactionDao.deleteTransaction(transaction)
    
    suspend fun deleteTransactionById(id: Long) = 
        transactionDao.deleteTransactionById(id)
    
    suspend fun deleteAllTransactions() = 
        transactionDao.deleteAllTransactions()
}
