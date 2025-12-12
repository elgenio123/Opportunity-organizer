package com.example.OpportunityOrg.data.repository

import com.example.OpportunityOrg.data.CategoryDao
import com.example.OpportunityOrg.data.OpportunityDao
import com.example.OpportunityOrg.data.models.Category
import com.example.OpportunityOrg.data.models.Opportunity
import com.example.OpportunityOrg.data.models.OpportunityStatus
import kotlinx.coroutines.flow.Flow

class OpportunityRepository(
    private val opportunityDao: OpportunityDao,
    private val categoryDao: CategoryDao
) {

    val opportunities: Flow<List<Opportunity>> = opportunityDao.observeOpportunities()
    val categories: Flow<List<Category>> = categoryDao.observeCategories()

    suspend fun addOpportunity(opportunity: Opportunity) {
        opportunityDao.insert(opportunity)
        categoryDao.insert(Category(name = opportunity.category))
    }

    suspend fun updateStatus(id: Long, status: OpportunityStatus) {
        opportunityDao.updateStatus(id, status)
    }

    suspend fun update(opportunity: Opportunity) {
        opportunityDao.update(opportunity)
        categoryDao.insert(Category(name = opportunity.category))
    }

    suspend fun delete(id: Long) {
        opportunityDao.deleteById(id)
    }

    suspend fun deleteAll() {
        opportunityDao.deleteAll()
        categoryDao.deleteAll()
    }
    
    suspend fun updateCategoryName(oldCategory: String, newCategory: String) {
        opportunityDao.updateCategoryName(oldCategory, newCategory)
        categoryDao.updateName(oldCategory, newCategory)
    }
    
    suspend fun deleteByCategory(category: String) {
        opportunityDao.deleteByCategory(category)
        categoryDao.delete(category)
    }
    
    suspend fun createCategory(categoryName: String) {
        categoryDao.insert(Category(name = categoryName))
    }
}

