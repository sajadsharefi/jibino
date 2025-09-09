package com.example.jibino.utils

import com.example.jibino.data.entity.Transaction
import com.example.jibino.data.entity.TransactionType
import java.text.SimpleDateFormat
import java.util.*

/**
 * کلاس تجزیه پیامک‌های بانکی
 * الگوی پیامک: شماره حساب، مبلغ، تاریخ/زمان، مانده
 */
object SmsParser {
    
    // الگوهای مختلف پیامک‌های بانکی
    private val bankSmsPatterns = listOf(
        // الگوی اصلی: 10.9350270.1 -12,200 06/08 11:07 20,008,000 :مانده
        Regex("""(\d+\.\d+\.\d+)\s+([+-]?[\d,]+)\s+(\d{2}/\d{2})\s+(\d{2}:\d{2})\s+([\d,]+)\s*:مانده"""),
        
        // الگوی جایگزین: شماره حساب، مبلغ، تاریخ، مانده
        Regex("""(\d+\.\d+\.\d+)\s+([+-]?[\d,]+)\s+(\d{2}/\d{2})\s+([\d,]+)\s*:مانده"""),
        
        // الگوی ساده‌تر: مبلغ، تاریخ، مانده
        Regex("""([+-]?[\d,]+)\s+(\d{2}/\d{2})\s+([\d,]+)\s*:مانده"""),
        
        // الگوی جدید: شماره حساب طولانی، مبلغ با منفی در انتها، تاریخ شمسی، مانده
        Regex("""(\d{15,})\s+([\d,]+[+-])\s+(\d{4}/\d{1,2}/\d{1,2})-(\d{2}:\d{2})\s+([\d,]+):مانده"""),
        
        // الگوی جدید بدون زمان: شماره حساب طولانی، مبلغ، تاریخ شمسی، مانده
        Regex("""(\d{15,})\s+([\d,]+[+-])\s+(\d{4}/\d{1,2}/\d{1,2})\s+([\d,]+):مانده""")
    )
    
    /**
     * بررسی می‌کند که آیا پیامک یک تراکنش بانکی است یا نه
     */
    fun isBankTransaction(smsBody: String): Boolean {
        return bankSmsPatterns.any { pattern ->
            pattern.containsMatchIn(smsBody)
        }
    }
    
    /**
     * تجزیه پیامک و استخراج اطلاعات تراکنش
     */
    fun parseTransaction(smsBody: String): Transaction? {
        for (pattern in bankSmsPatterns) {
            val matchResult = pattern.find(smsBody)
            if (matchResult != null) {
                return try {
                    parseTransactionFromMatch(matchResult, smsBody)
                } catch (e: Exception) {
                    null
                }
            }
        }
        return null
    }
    
    private fun parseTransactionFromMatch(matchResult: MatchResult, smsBody: String): Transaction? {
        val groups = matchResult.groupValues
        
        return when (groups.size) {
            // الگوی کامل: شماره حساب، مبلغ، تاریخ، زمان، مانده
            6 -> {
                val accountNumber = groups[1]
                val amountStr = groups[2].replace(",", "")
                val dateStr = groups[3]
                val timeStr = groups[4]
                val balanceStr = groups[5].replace(",", "")
                
                val amount = parseAmount(amountStr) ?: return null
                val date = parseDate(dateStr, timeStr) ?: return null
                
                Transaction(
                    description = "تراکنش خودکار - حساب: $accountNumber",
                    amount = kotlin.math.abs(amount),
                    type = if (amount < 0) TransactionType.EXPENSE else TransactionType.INCOME,
                    category = "بانک",
                    date = date
                )
            }
            
            // الگوی بدون زمان: شماره حساب، مبلغ، تاریخ، مانده
            5 -> {
                val accountNumber = groups[1]
                val amountStr = groups[2].replace(",", "")
                val dateStr = groups[3]
                val balanceStr = groups[4].replace(",", "")
                
                val amount = parseAmount(amountStr) ?: return null
                val date = parseDate(dateStr) ?: return null
                
                Transaction(
                    description = "تراکنش خودکار - حساب: $accountNumber",
                    amount = kotlin.math.abs(amount),
                    type = if (amount < 0) TransactionType.EXPENSE else TransactionType.INCOME,
                    category = "بانک",
                    date = date
                )
            }
            
            // الگوی ساده: مبلغ، تاریخ، مانده
            4 -> {
                val amountStr = groups[1].replace(",", "")
                val dateStr = groups[2]
                val balanceStr = groups[3].replace(",", "")
                
                val amount = parseAmount(amountStr) ?: return null
                val date = parseDate(dateStr) ?: return null
                
                Transaction(
                    description = "تراکنش خودکار از پیامک",
                    amount = kotlin.math.abs(amount),
                    type = if (amount < 0) TransactionType.EXPENSE else TransactionType.INCOME,
                    category = "بانک",
                    date = date
                )
            }
            
            else -> null
        }
    }
    
    /**
     * تجزیه مبلغ از رشته (پشتیبانی از علامت منفی در ابتدا یا انتها)
     */
    private fun parseAmount(amountStr: String): Double? {
        return try {
            val cleanAmount = amountStr.replace(",", "")
            val isNegative = cleanAmount.endsWith("-") || cleanAmount.startsWith("-")
            val numericAmount = cleanAmount.replace("+", "").replace("-", "")
            val amount = numericAmount.toDoubleOrNull() ?: return null
            
            if (isNegative) -amount else amount
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * تجزیه تاریخ از رشته (پشتیبانی از تقویم شمسی و میلادی)
     */
    private fun parseDate(dateStr: String, timeStr: String? = null): Long? {
        return try {
            // بررسی اینکه آیا تاریخ شمسی است (4 رقم سال)
            if (dateStr.matches(Regex("""\d{4}/\d{1,2}/\d{1,2}"""))) {
                parsePersianDate(dateStr, timeStr)
            } else {
                parseGregorianDate(dateStr, timeStr)
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * تجزیه تاریخ میلادی
     */
    private fun parseGregorianDate(dateStr: String, timeStr: String? = null): Long? {
        return try {
            val currentYear = Calendar.getInstance().get(Calendar.YEAR)
            val fullDateStr = if (timeStr != null) {
                "$dateStr/$currentYear $timeStr"
            } else {
                "$dateStr/$currentYear"
            }
            
            val format = if (timeStr != null) {
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            } else {
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            }
            
            format.parse(fullDateStr)?.time
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * تجزیه تاریخ شمسی (تبدیل تقریبی به میلادی)
     */
    private fun parsePersianDate(dateStr: String, timeStr: String? = null): Long? {
        return try {
            // تبدیل تقریبی تاریخ شمسی به میلادی
            // این یک تبدیل ساده است و ممکن است دقیق نباشد
            val parts = dateStr.split("/")
            if (parts.size != 3) return null
            
            val persianYear = parts[0].toIntOrNull() ?: return null
            val persianMonth = parts[1].toIntOrNull() ?: return null
            val persianDay = parts[2].toIntOrNull() ?: return null
            
            // تبدیل تقریبی: سال شمسی - 621 = سال میلادی
            val gregorianYear = persianYear - 621
            val gregorianMonth = persianMonth
            val gregorianDay = persianDay
            
            val fullDateStr = if (timeStr != null) {
                "$gregorianYear/$gregorianMonth/$gregorianDay $timeStr"
            } else {
                "$gregorianYear/$gregorianMonth/$gregorianDay"
            }
            
            val format = if (timeStr != null) {
                SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
            } else {
                SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
            }
            
            format.parse(fullDateStr)?.time
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * استخراج شماره حساب از پیامک
     */
    fun extractAccountNumber(smsBody: String): String? {
        // الگوی شماره حساب با نقطه
        val dottedAccountPattern = Regex("""(\d+\.\d+\.\d+)""")
        val dottedMatch = dottedAccountPattern.find(smsBody)
        if (dottedMatch != null) {
            return dottedMatch.value
        }
        
        // الگوی شماره حساب طولانی بدون نقطه
        val longAccountPattern = Regex("""(\d{15,})""")
        val longMatch = longAccountPattern.find(smsBody)
        if (longMatch != null) {
            return longMatch.value
        }
        
        return null
    }
    
    /**
     * استخراج مبلغ از پیامک
     */
    fun extractAmount(smsBody: String): Double? {
        // الگوی مبلغ با علامت در ابتدا یا انتها
        val amountPattern = Regex("""([\d,]+[+-]|[+-]?[\d,]+)""")
        val match = amountPattern.find(smsBody)
        return match?.value?.let { parseAmount(it) }
    }
}
