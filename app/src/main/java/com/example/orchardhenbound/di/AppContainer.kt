package com.example.orchardhenbound.di

import android.content.Context
import com.example.orchardhenbound.data.local.AppDatabase
import com.example.orchardhenbound.data.local.RecordsRepositoryImpl
import com.example.orchardhenbound.domain.repository.RecordsRepository
import com.example.orchardhenbound.presentation.game.GameViewModel
import com.example.orchardhenbound.presentation.records.RecordsViewModel

object AppContainer {
    private var recordsRepository: RecordsRepository? = null
    
    fun provideRecordsRepository(context: Context): RecordsRepository {
        return recordsRepository ?: synchronized(this) {
            recordsRepository ?: run {
                val db = AppDatabase.get(context)
                RecordsRepositoryImpl(db.recordDao()).also {
                    recordsRepository = it
                }
            }
        }
    }
    
    fun provideGameViewModel(context: Context): GameViewModel {
        return GameViewModel(provideRecordsRepository(context))
    }
    
    fun provideRecordsViewModel(context: Context): RecordsViewModel {
        return RecordsViewModel(provideRecordsRepository(context))
    }
}
