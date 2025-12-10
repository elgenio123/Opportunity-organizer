package com.example.test_project.data

import kotlinx.coroutines.flow.Flow

class OpportunityRepository(private val dao: OpportunityDao) {

    val opportunities: Flow<List<Opportunity>> = dao.observeOpportunities()

    suspend fun addOpportunity(opportunity: Opportunity) {
        dao.insert(opportunity)
    }

    suspend fun updateStatus(id: Long, status: OpportunityStatus) {
        dao.updateStatus(id, status)
    }

    suspend fun update(opportunity: Opportunity) {
        dao.update(opportunity)
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }
}

