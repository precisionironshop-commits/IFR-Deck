package com.example.di

import android.content.Context
import com.example.data.local.IfrDatabase
import com.example.data.preferences.PreferencesManager
import com.example.data.repository.IfrRepository

class AppContainer(context: Context) {
    val database: IfrDatabase = IfrDatabase.getInstance(context)
    val preferencesManager: PreferencesManager = PreferencesManager(context)
    val repository: IfrRepository = IfrRepository(
        questionDao = database.questionDao(),
        flashcardDao = database.flashcardDao(),
        quizSessionDao = database.quizSessionDao(),
        studyPackDao = database.studyPackDao(),
        studyActivityDao = database.studyActivityDao(),
        plateProgressDao = database.plateProgressDao(),
    )
}
