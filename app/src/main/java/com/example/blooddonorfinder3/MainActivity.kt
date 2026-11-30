package com.example.blooddonorfinder3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blooddonorfinder3.ui.navigation.AppNavGraph
import com.example.blooddonorfinder3.ui.theme.Blooddonorfinder3Theme
import com.example.blooddonorfinder3.ui.theme.SurfaceBackground
import com.example.blooddonorfinder3.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            org.maplibre.android.MapLibre.getInstance(this)
        } catch (_: Exception) {}
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
        val initialRoute = intent?.getStringExtra("navigate_to")
        val initialDonorId = intent?.getIntExtra("donor_id", 0) ?: 0
        val lightBarColor = SurfaceBackground.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(lightBarColor, lightBarColor),
            navigationBarStyle = SystemBarStyle.light(lightBarColor, lightBarColor)
        )
        setContent {
            Blooddonorfinder3Theme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val appViewModel: AppViewModel = viewModel()
                    AppNavGraph(
                        viewModel = appViewModel,
                        initialNavRoute = initialRoute,
                        initialFocusDonorId = initialDonorId
                    )
                }
            }
        }
    }
}
