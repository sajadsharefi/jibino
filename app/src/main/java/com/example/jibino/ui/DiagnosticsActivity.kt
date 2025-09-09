package com.example.jibino.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.text.method.ScrollingMovementMethod
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.jibino.R
import com.example.jibino.utils.SmsParser

class DiagnosticsActivity : AppCompatActivity() {

    private lateinit var statusTextView: TextView
    private lateinit var logTextView: TextView

    private val requestPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            val granted = results.values.all { it }
            appendLog(
                if (granted) "مجوزها اعطا شد." else "بعضی مجوزها رد شد."
            )
            refreshStatus()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diagnostics)

        statusTextView = findViewById(R.id.txtStatus)
        logTextView = findViewById(R.id.txtLog)
        logTextView.movementMethod = ScrollingMovementMethod()

        findViewById<Button>(R.id.btnRequestPermissions).setOnClickListener { requestSmsPermissions() }
        findViewById<Button>(R.id.btnBatteryIgnore).setOnClickListener { requestBatteryIgnore() }
        findViewById<Button>(R.id.btnShowInbox).setOnClickListener { showRecentInbox() }
        findViewById<Button>(R.id.btnTestParse).setOnClickListener { showParseDialog() }

        findViewById<View>(R.id.btnReceiverStatus).setOnClickListener { checkReceiverStatus() }

        refreshStatus()
    }

    private fun refreshStatus() {
        val permsOk = hasPermission(Manifest.permission.RECEIVE_SMS) && hasPermission(Manifest.permission.READ_SMS)
        val batteryOk = isIgnoringBatteryOptimizations()
        val status = buildString {
            appendLine("وضعیت مجوزها: ${if (permsOk) "اوکی" else "نیاز به مجوز"}")
            appendLine("بهینه‌سازی باتری: ${if (batteryOk) "غیرفعال برای اپ" else "فعال (پیشنهاد: استثنا کنید)"}")
        }
        statusTextView.text = status
    }

    private fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestSmsPermissions() {
        val needed = mutableListOf<String>()
        if (!hasPermission(Manifest.permission.RECEIVE_SMS)) needed += Manifest.permission.RECEIVE_SMS
        if (!hasPermission(Manifest.permission.READ_SMS)) needed += Manifest.permission.READ_SMS
        if (needed.isEmpty()) {
            appendLog("مجوزهای پیامک قبلا اعطا شده‌اند.")
            return
        }
        requestPermissionsLauncher.launch(needed.toTypedArray())
    }

    private fun isIgnoringBatteryOptimizations(): Boolean {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(packageName)
    }

    private fun requestBatteryIgnore() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            } else {
                appendLog("این گزینه برای نسخه اندروید شما لازم نیست.")
            }
        } catch (e: Exception) {
            appendLog("خطا در باز کردن تنظیمات باتری: ${e.message}")
        }
    }

    private fun showParseDialog() {
        val input = EditText(this).apply { setLines(6) }
        AlertDialog.Builder(this)
            .setTitle("تست پارس پیامک")
            .setMessage("متن پیامک بانکی را وارد کنید:")
            .setView(input)
            .setPositiveButton("پارس") { _, _ ->
                val body = input.text?.toString().orEmpty()
                if (body.isBlank()) {
                    appendLog("متن خالی است.")
                    return@setPositiveButton
                }
                val isTxn = SmsParser.isBankTransaction(body)
                val txn = SmsParser.parseTransaction(body)
                appendLog(
                    buildString {
                        appendLine("شناخته شد: $isTxn")
                        if (txn != null) {
                            appendLine("مبلغ: ${txn.amount}")
                            appendLine("نوع: ${txn.type}")
                            appendLine("توضیح: ${txn.description}")
                            appendLine("تاریخ(ms): ${txn.date}")
                        } else {
                            appendLine("نتوانست پارس کند.")
                        }
                    }
                )
            }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun checkReceiverStatus() {
        try {
            val receiver = ComponentName(this, Class.forName("com.example.jibino.receiver.SmsReceiver"))
            val state = packageManager.getComponentEnabledSetting(receiver)
            val stateText = when (state) {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> "غیرفعال"
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> "فعال"
                PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> "پیش‌فرض (معمولا فعال)"
                else -> state.toString()
            }
            appendLog("وضعیت Receiver: $stateText")
        } catch (e: Exception) {
            appendLog("وضعیت Receiver قابل بررسی نیست: ${e.message}")
        }
    }

    @SuppressLint("Range")
    private fun showRecentInbox() {
        if (!hasPermission(Manifest.permission.READ_SMS)) {
            appendLog("مجوز خواندن پیامک لازم است.")
            return
        }
        try {
            val uri = Uri.parse("content://sms/inbox")
            val cursor = contentResolver.query(
                uri,
                arrayOf("address", "body", "date"),
                null,
                null,
                "date DESC"
            )

            val sb = StringBuilder()
            var count = 0
            cursor?.use {
                while (it.moveToNext() && count < 10) {
                    val address = it.getString(it.getColumnIndex("address"))
                    val body = it.getString(it.getColumnIndex("body"))
                    val ts = it.getLong(it.getColumnIndex("date"))
                    val isTxn = SmsParser.isBankTransaction(body ?: "")
                    sb.appendLine("از: $address | تراکنشی: $isTxn")
                    sb.appendLine(body)
                    sb.appendLine("— ${ts}")
                    sb.appendLine("———————")
                    count++
                }
            }
            if (count == 0) sb.append("هیچ پیامکی پیدا نشد.")
            logTextView.text = sb.toString()
        } catch (e: SecurityException) {
            appendLog("مجوز کافی نیست: ${e.message}")
        } catch (e: Exception) {
            appendLog("خطا در خواندن اینباکس: ${e.message}")
        }
    }

    private fun appendLog(message: String) {
        val current = logTextView.text?.toString().orEmpty()
        val newText = if (current.isBlank()) message else "$current\n$message"
        logTextView.text = newText
        scrollLogToBottom()
    }

    private fun scrollLogToBottom() {
        val layout = logTextView.layout ?: return
        val scrollAmount = layout.getLineTop(logTextView.lineCount) - logTextView.height
        if (scrollAmount > 0) {
            logTextView.scrollTo(0, scrollAmount)
        } else {
            logTextView.scrollTo(0, 0)
        }
    }
}


