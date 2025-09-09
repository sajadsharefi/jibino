package com.example.jibino.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * کلاس مدیریت تنظیمات اپلیکیشن
 */
class SharedPreferencesManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "jibino_prefs", 
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_AUTO_IMPORT_SMS = "auto_import_sms"
        private const val KEY_SMS_ENABLED = "sms_enabled"
        private const val KEY_LAST_SMS_CHECK = "last_sms_check"
    }
    
    /**
     * فعال/غیرفعال کردن import خودکار SMS
     */
    fun setAutoImportSmsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_IMPORT_SMS, enabled).apply()
    }
    
    fun isAutoImportSmsEnabled(): Boolean {
        return prefs.getBoolean(KEY_AUTO_IMPORT_SMS, true) // پیش‌فرض: فعال
    }
    
    /**
     * فعال/غیرفعال کردن SMS receiver
     */
    fun setSmsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SMS_ENABLED, enabled).apply()
    }
    
    fun isSmsEnabled(): Boolean {
        return prefs.getBoolean(KEY_SMS_ENABLED, true) // پیش‌فرض: فعال
    }
    
    /**
     * ذخیره زمان آخرین بررسی SMS
     */
    fun setLastSmsCheckTime(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_SMS_CHECK, timestamp).apply()
    }
    
    fun getLastSmsCheckTime(): Long {
        return prefs.getLong(KEY_LAST_SMS_CHECK, 0L)
    }
}
