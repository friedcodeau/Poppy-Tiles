package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.PolyphonicSoundEngine
import com.example.data.GameProgressRepository
import com.example.data.local.PoppyTilesDatabase
import com.example.ui.PoppyTilesApp
import com.example.ui.theme.PoppyTilesTheme
import com.example.viewmodel.AppProgressViewModel

class MainActivity : ComponentActivity() {

    private lateinit var soundEngine: PolyphonicSoundEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        soundEngine = PolyphonicSoundEngine().also { it.start() }
        val database = PoppyTilesDatabase.getInstance(applicationContext)
        val repository = GameProgressRepository(database.poppyTilesDao())

        setContent {
            PoppyTilesTheme {
                val progressViewModel: AppProgressViewModel = viewModel(
                    factory = AppProgressViewModel.Factory(
                        repository = repository,
                        soundEngine = soundEngine
                    )
                )
                PoppyTilesApp(progressViewModel = progressViewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (::soundEngine.isInitialized) {
            soundEngine.pauseKpopBgm()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::soundEngine.isInitialized) {
            soundEngine.release()
        }
    }
}
