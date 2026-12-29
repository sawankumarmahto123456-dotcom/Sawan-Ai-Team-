package com.example.data

import android.content.Context
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.db.SawanDatabase

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: SawanDatabase = SawanDatabase.getInstance(appContext)
    val studioRepository: StudioRepository = StudioRepository(database.studioDao())
    val settingsRepository: SettingsRepository = SettingsRepository(appContext)
    val aiRepository: AiRepository = PlaceholderAiRepository()
}
