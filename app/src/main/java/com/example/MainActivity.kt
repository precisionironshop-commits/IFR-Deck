package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.IfrDeckApp
import com.example.ui.MainViewModel
import com.example.ui.theme.IfrDeckTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        val container = (application as IfrApplication).container
        MainViewModel.Factory(
            repository = container.repository,
            preferencesManager = container.preferencesManager,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dashboard by viewModel.dashboardState.collectAsStateWithLifecycle()
            val targetOrientation = dashboard.preferences.rotationMode.orientationConst
            LaunchedEffect(targetOrientation) {
                if (requestedOrientation != targetOrientation) {
                    requestedOrientation = targetOrientation
                }
            }
            IfrDeckTheme(themeMode = dashboard.preferences.themeMode) {
                IfrDeckApp(
                    viewModel = viewModel,
                    dashboard = dashboard,
                )
            }
        }
    }
}
