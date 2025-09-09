package com.example.jibino

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.jibino.data.DatabaseManager
import com.example.jibino.ui.theme.JibinoTheme
import com.example.jibino.ui.screen.TransactionScreen
import com.example.jibino.utils.PermissionManager

class MainActivity : ComponentActivity() {
    
    // Launcher برای درخواست مجوزها
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            // مجوزها اعطا شدند
            // SMS Receiver فعال خواهد شد
        } else {
            // برخی مجوزها رد شدند
            // کاربر باید مجوزها را از تنظیمات فعال کند
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize database
        DatabaseManager.initialize(this)
        
        // درخواست مجوزهای SMS
        requestSmsPermissions()
        
        setContent {
            JibinoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TransactionScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
    
    /**
     * درخواست مجوزهای SMS
     */
    private fun requestSmsPermissions() {
        if (!PermissionManager.hasSmsPermission(this)) {
            requestPermissionLauncher.launch(PermissionManager.getSmsPermissions())
        }
    }
}
