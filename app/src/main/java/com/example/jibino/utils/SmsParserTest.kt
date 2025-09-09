package com.example.jibino.utils

import com.example.jibino.data.entity.TransactionType

/**
 * کلاس تست برای SmsParser
 * این کلاس برای تست الگوهای مختلف پیامک‌های بانکی استفاده می‌شود
 */
object SmsParserTest {
    
    /**
     * تست الگوهای مختلف پیامک‌های بانکی
     */
    fun testSmsPatterns() {
        println("=== تست الگوهای پیامک‌های بانکی ===")
        
        // تست الگوی اصلی
        val sms1 = "10.9350270.1 -12,200 06/08 11:07 20,008,000 :مانده"
        testSms(sms1)
        
        // تست الگوی بدون زمان
        val sms2 = "10.9350270.1 +50,000 06/08 20,008,000 :مانده"
        testSms(sms2)
        
        // تست الگوی ساده
        val sms3 = "-12,200 06/08 20,008,000 :مانده"
        testSms(sms3)
        
        // تست الگوی جدید: شماره حساب طولانی، مبلغ با منفی در انتها، تاریخ شمسی
        val sms4 = "500870005385707003 4,059,000- 1404/6/14-11:55 3,880,697:مانده"
        testSms(sms4)
        
        // تست الگوی جدید بدون زمان
        val sms5 = "500870005385707003 4,059,000- 1404/6/14 3,880,697:مانده"
        testSms(sms5)
        
        // تست پیامک غیربانکی
        val sms6 = "سلام، چطوری؟"
        testSms(sms6)
        
        println("=== پایان تست ===")
    }
    
    private fun testSms(smsBody: String) {
        println("\nپیامک: $smsBody")
        
        if (SmsParser.isBankTransaction(smsBody)) {
            println("✅ پیامک بانکی شناسایی شد")
            
            val transaction = SmsParser.parseTransaction(smsBody)
            if (transaction != null) {
                println("✅ تراکنش تجزیه شد:")
                println("   - توضیحات: ${transaction.description}")
                println("   - مبلغ: ${transaction.amount}")
                println("   - نوع: ${if (transaction.type == TransactionType.INCOME) "درآمد" else "هزینه"}")
                println("   - دسته‌بندی: ${transaction.category}")
                println("   - تاریخ: ${java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(transaction.date))}")
            } else {
                println("❌ نتوانست تراکنش را تجزیه کند")
            }
        } else {
            println("❌ پیامک بانکی نیست")
        }
    }
    
    /**
     * تست استخراج شماره حساب
     */
    fun testAccountNumberExtraction() {
        println("\n=== تست استخراج شماره حساب ===")
        
        val sms = "10.9350270.1 -12,200 06/08 11:07 20,008,000 :مانده"
        val accountNumber = SmsParser.extractAccountNumber(sms)
        println("شماره حساب استخراج شده: $accountNumber")
    }
    
    /**
     * تست استخراج مبلغ
     */
    fun testAmountExtraction() {
        println("\n=== تست استخراج مبلغ ===")
        
        val sms = "10.9350270.1 -12,200 06/08 11:07 20,008,000 :مانده"
        val amount = SmsParser.extractAmount(sms)
        println("مبلغ استخراج شده: $amount")
    }
}
