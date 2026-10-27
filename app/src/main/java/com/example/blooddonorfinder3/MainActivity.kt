package com.example.blooddonorfinder3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blooddonorfinder3.ui.navigation.AppNavGraph
import com.example.blooddonorfinder3.ui.theme.Blooddonorfinder3Theme
import com.example.blooddonorfinder3.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Blooddonorfinder3Theme {
                val appViewModel: AppViewModel = viewModel()
                AppNavGraph(viewModel = appViewModel)
            }
        }
    }
}
