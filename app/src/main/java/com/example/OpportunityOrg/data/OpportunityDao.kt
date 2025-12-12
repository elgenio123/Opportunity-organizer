package com.example.OpportunityOrg.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import com.example.OpportunityOrg.data.models.Opportunity
import com.example.OpportunityOrg.data.models.OpportunityStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface OpportunityDao {

    @Query("SELECT * FROM opportunities ORDER BY status DESC, deadline IS NULL, deadline ASC, createdAt DESC")
    fun observeOpportunities(): Flow<List<Opportunity>>

    @androidx.room.Insert
    suspend fun insert(opportunity: Opportunity)

    @Update
    suspend fun update(opportunity: Opportunity)

    @Query("UPDATE opportunities SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: OpportunityStatus)

    @Query("DELETE FROM opportunities WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM opportunities")
    suspend fun deleteAll()
    
    @Query("UPDATE opportunities SET category = :newCategory WHERE category = :oldCategory")
    suspend fun updateCategoryName(oldCategory: String, newCategory: String)
    
    @Query("DELETE FROM opportunities WHERE category = :category")
    suspend fun deleteByCategory(category: String)
}
