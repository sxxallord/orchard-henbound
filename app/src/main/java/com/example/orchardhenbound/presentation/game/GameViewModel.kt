package com.example.orchardhenbound.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.orchardhenbound.domain.repository.RecordsRepository
import kotlinx.coroutines.launch

class GameViewModel(
    private val recordsRepository: RecordsRepository
) : ViewModel() {

    fun saveScoreValue(score: Int) {
        if (score > 0) {
            viewModelScope.launch {
                recordsRepository.addScore(score)
            }
        }
    }
}
