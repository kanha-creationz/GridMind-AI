package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.db.AppDatabase
import com.example.data.repository.AiRepository
import com.example.data.repository.EnergyRepository
import com.example.ui.navigation.MainAppScaffold
import com.example.ui.theme.GridMindTheme
import com.example.viewmodel.AiViewModel
import com.example.viewmodel.AiViewModelFactory
import com.example.viewmodel.EnergyViewModel
import com.example.viewmodel.EnergyViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database
        val database = AppDatabase.getDatabase(applicationContext)

        // Initialize Repositories
        val energyRepository = EnergyRepository(
            energyDao = database.energyDao(),
            alertDao = database.alertDao(),
            transactionDao = database.transactionDao()
        )
        val aiRepository = AiRepository(
            aiChatDao = database.aiChatDao()
        )

        // Initialize ViewModels
        val energyViewModel: EnergyViewModel by viewModels {
            EnergyViewModelFactory(energyRepository)
        }
        val aiViewModel: AiViewModel by viewModels {
            AiViewModelFactory(aiRepository)
        }

        setContent {
            GridMindTheme {
                MainAppScaffold(
                    energyViewModel = energyViewModel,
                    aiViewModel = aiViewModel
                )
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun Greeting(name: String, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    androidx.compose.material3.Text(text = "GridMind AI: $name", modifier = modifier)
}

