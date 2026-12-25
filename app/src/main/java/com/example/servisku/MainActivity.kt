package com.example.servisku

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.servisku.ui.navigation.AppNavGraph
import com.example.servisku.ui.theme.ServisKuTheme
import com.example.servisku.utils.SessionManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        val openNotaPolice = intent?.getStringExtra("OPEN_NOTA_POLICE")
        val sessionManager = SessionManager(this)
        setContent {
            ServisKuTheme {
                AppNavGraph(sessionManager = sessionManager, openNotaPolice = openNotaPolice)
            }
        }
    }
}
