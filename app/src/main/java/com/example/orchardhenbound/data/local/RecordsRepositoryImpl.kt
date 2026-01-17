package com.example.orchardhenbound.data.local

import com.example.orchardhenbound.domain.model.Record
import com.example.orchardhenbound.domain.repository.RecordsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecordsRepositoryImpl(
    private val dao: RecordDao
) : RecordsRepository {

    override fun observeTopRecords(limit: Int): Flow<List<Record>> =
        dao.observeTop(limit).map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun addScore(score: Int) {
        val dateFormat = SimpleDateFormat("dd.MM", Locale.getDefault())
        val date = dateFormat.format(Date())
        
        val record = RecordEntity(
            date = date,
            score = score
        )
        dao.insert(record)
    }

    override suspend fun clearAllRecords() {
        dao.clear()
    }
}
