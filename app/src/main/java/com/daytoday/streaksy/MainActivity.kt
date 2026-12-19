package com.daytoday.streaksy

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.daytoday.streaksy.ui.StreaksyApp
import com.daytoday.streaksy.ui.StreaksyTheme
import com.daytoday.streaksy.ui.StreaksyViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: StreaksyViewModel by viewModels()

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            StreaksyTheme { StreaksyApp(viewModel, onRequestNotifications = ::requestNotifications) }
        }
    }

    override fun onResume() {
        super.onResume()
        // Roll "today" over if the app was left open past midnight.
        viewModel.refreshDay()
    }
}
