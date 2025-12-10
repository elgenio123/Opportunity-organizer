package com.example.test_project.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OpportunityDao {

    @Query("SELECT * FROM opportunities ORDER BY status DESC, deadline IS NULL, deadline ASC, createdAt DESC")
    fun observeOpportunities(): Flow<List<Opportunity>>

    @Insert
    suspend fun insert(opportunity: Opportunity)

    @Update
    suspend fun update(opportunity: Opportunity)

    @Query("UPDATE opportunities SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: OpportunityStatus)

    @Query("DELETE FROM opportunities WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM opportunities")
    suspend fun deleteAll()
}

