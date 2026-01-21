package com.epn.expensetracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.epn.expensetracker.data.local.AppDatabase
import com.epn.expensetracker.ui.MedicationScreen
import com.epn.expensetracker.ui.MedicationViewModel
import com.epn.expensetracker.ui.MedicationViewModelFactory
import com.epn.expensetracker.ui.SplashScreen
import com.epn.expensetracker.ui.theme.ExpenseTrackerTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Permisos para notificaciones en Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Base de datos y ViewModel
        val database = AppDatabase.getInstance(applicationContext)
        val viewModelFactory = MedicationViewModelFactory(database.medicationDao(), applicationContext)

        setContent {
            ExpenseTrackerTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    var showSplash by remember { mutableStateOf(true) }

                    if (showSplash) {
                        SplashScreen(onAnimationFinished = { showSplash = false })
                    } else {
                        val viewModel: MedicationViewModel = viewModel(factory = viewModelFactory)
                        MedicationScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}