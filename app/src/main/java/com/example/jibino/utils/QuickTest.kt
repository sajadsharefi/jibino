package com.example.jibino.utils

/**
 * تست سریع برای الگوی جدید پیامک
 */
fun main() {
    println("=== تست سریع الگوی جدید ===")
    
    val newSmsPattern = "500870005385707003 4,059,000- 1404/6/14-11:55 3,880,697:مانده"
    
    println("پیامک: $newSmsPattern")
    
    if (SmsParser.isBankTransaction(newSmsPattern)) {
        println("✅ پیامک بانکی شناسایی شد")
        
        val transaction = SmsParser.parseTransaction(newSmsPattern)
        if (transaction != null) {
            println("✅ تراکنش تجزیه شد:")
            println("   - توضیحات: ${transaction.description}")
            println("   - مبلغ: ${transaction.amount}")
            println("   - نوع: ${if (transaction.type == com.example.jibino.data.entity.TransactionType.INCOME) "درآمد" else "هزینه"}")
            println("   - دسته‌بندی: ${transaction.category}")
            
            val accountNumber = SmsParser.extractAccountNumber(newSmsPattern)
            println("   - شماره حساب: $accountNumber")
            
            val amount = SmsParser.extractAmount(newSmsPattern)
            println("   - مبلغ استخراج شده: $amount")
        } else {
            println("❌ نتوانست تراکنش را تجزیه کند")
        }
    } else {
        println("❌ پیامک بانکی نیست")
    }
    
    println("=== پایان تست ===")
}
