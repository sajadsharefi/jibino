package com.example.jibino.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jibino.data.DatabaseManager
import com.example.jibino.data.entity.Transaction
import com.example.jibino.data.entity.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TransactionViewModel : ViewModel() {
    private val transactionRepository = DatabaseManager.getTransactionRepository()
    
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()
    
    private val _totalIncome = MutableStateFlow(0.0)
    val totalIncome: StateFlow<Double> = _totalIncome.asStateFlow()
    
    private val _totalExpense = MutableStateFlow(0.0)
    val totalExpense: StateFlow<Double> = _totalExpense.asStateFlow()
    
    init {
        loadTransactions()
        loadTotals()
    }
    
    private fun loadTransactions() {
        viewModelScope.launch {
            transactionRepository.getAllTransactions().collect { transactionList ->
                _transactions.value = transactionList
            }
        }
    }
    
    private fun loadTotals() {
        viewModelScope.launch {
            val income = transactionRepository.getTotalAmountByType(TransactionType.INCOME)
            val expense = transactionRepository.getTotalAmountByType(TransactionType.EXPENSE)
            _totalIncome.value = income
            _totalExpense.value = expense
        }
    }
    
    fun addTransaction(
        description: String?,
        amount: Double,
        type: TransactionType,
        category: String,
        date: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val transaction = Transaction(
                description = description,
                amount = amount,
                type = type,
                category = category,
                date = date
            )
            transactionRepository.insertTransaction(transaction)
            loadTotals() // Refresh totals after adding
        }
    }
    
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction)
            loadTotals() // Refresh totals after deleting
        }
    }
    
    fun searchTransactions(query: String) {
        viewModelScope.launch {
            transactionRepository.searchTransactions(query).collect { transactionList ->
                _transactions.value = transactionList
            }
        }
    }
    
    fun getTransactionsByType(type: TransactionType) {
        viewModelScope.launch {
            transactionRepository.getTransactionsByType(type).collect { transactionList ->
                _transactions.value = transactionList
            }
        }
    }
    
    fun getTransactionsByCategory(category: String) {
        viewModelScope.launch {
            transactionRepository.getTransactionsByCategory(category).collect { transactionList ->
                _transactions.value = transactionList
            }
        }
    }
}
