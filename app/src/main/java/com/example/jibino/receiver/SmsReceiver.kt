package com.example.jibino.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SmsMessage
import android.util.Log
import com.example.jibino.data.DatabaseManager
import com.example.jibino.utils.SmsParser
import com.example.jibino.utils.SharedPreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver برای دریافت پیامک‌های بانکی
 * و اضافه کردن خودکار تراکنش‌ها به دیتابیس
 */
class SmsReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "SmsReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val prefsManager = SharedPreferencesManager(context)
            
            // بررسی اینکه آیا SMS import فعال است
            if (!prefsManager.isSmsEnabled() || !prefsManager.isAutoImportSmsEnabled()) {
                Log.d(TAG, "SMS import غیرفعال است")
                return
            }
            
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            
            for (message in messages) {
                val smsBody = message.messageBody ?: continue
                val sender = message.originatingAddress ?: continue
                
                Log.d(TAG, "پیامک دریافت شد از: $sender")
                Log.d(TAG, "متن پیامک: $smsBody")
                
                // بررسی اینکه آیا پیامک یک تراکنش بانکی است
                if (SmsParser.isBankTransaction(smsBody)) {
                    Log.d(TAG, "پیامک بانکی شناسایی شد")
                    
                    // تجزیه پیامک و استخراج اطلاعات تراکنش
                    val transaction = SmsParser.parseTransaction(smsBody)
                    
                    if (transaction != null) {
                        Log.d(TAG, "تراکنش تجزیه شد: ${transaction.description}, مبلغ: ${transaction.amount}")
                        
                        // اضافه کردن تراکنش به دیتابیس
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val repository = DatabaseManager.getTransactionRepository()
                                val transactionId = repository.insertTransaction(transaction)
                                Log.d(TAG, "تراکنش با موفقیت اضافه شد. ID: $transactionId")
                                
                                // به‌روزرسانی زمان آخرین بررسی
                                prefsManager.setLastSmsCheckTime(System.currentTimeMillis())
                                
                                // ارسال notification (اختیاری)
                                // sendNotification(context, transaction)
                                
                            } catch (e: Exception) {
                                Log.e(TAG, "خطا در اضافه کردن تراکنش", e)
                            }
                        }
                    } else {
                        Log.w(TAG, "نتوانست تراکنش را تجزیه کند")
                    }
                } else {
                    Log.d(TAG, "پیامک بانکی نیست")
                }
            }
        }
    }
    
    /**
     * ارسال notification برای تراکنش جدید (اختیاری)
     */
    private fun sendNotification(context: Context, transaction: com.example.jibino.data.entity.Transaction) {
        // TODO: پیاده‌سازی notification
        // می‌توانید از NotificationManager استفاده کنید
    }
}
