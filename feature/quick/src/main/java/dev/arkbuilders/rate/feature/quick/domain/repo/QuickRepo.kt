package dev.arkbuilders.rate.feature.quick.domain.repo

import dev.arkbuilders.rate.feature.quick.domain.model.QuickCalculation
import kotlinx.coroutines.flow.Flow

interface QuickRepo {
    suspend fun insert(quick: QuickCalculation): Long

    suspend fun getById(id: Long): QuickCalculation?

    suspend fun getAll(): List<QuickCalculation>

    fun allFlow(): Flow<List<QuickCalculation>>

    suspend fun delete(id: Long): Boolean
}
