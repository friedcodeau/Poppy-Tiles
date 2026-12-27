package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GameProgressRepository
import com.example.data.local.PoppyTilesDatabase
import com.example.ui.PoppyTilesApp
import com.example.ui.theme.PoppyTilesTheme
import com.example.viewmodel.AppProgressViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = PoppyTilesDatabase.getInstance(applicationContext)
        val repository = GameProgressRepository(database.poppyTilesDao())

        setContent {
            PoppyTilesTheme {
                val progressViewModel: AppProgressViewModel = viewModel(
                    factory = AppProgressViewModel.Factory(repository = repository)
                )
                PoppyTilesApp(progressViewModel = progressViewModel)
            }
        }
    }
}
