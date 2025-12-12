package com.example.OpportunityOrg.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.example.OpportunityOrg.data.models.Opportunity
import com.example.OpportunityOrg.data.OpportunityDatabase
import com.example.OpportunityOrg.data.repository.OpportunityRepository
import com.example.OpportunityOrg.data.models.OpportunityStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class OpportunityInput(
    val title: String,
    val link: String,
    val notes: String,
    val category: String,
    val deadline: String?,
    val deadlineTime: String?,
    val status: OpportunityStatus = OpportunityStatus.Saved
)

data class OpportunityUiState(
    val allOpportunities: List<Opportunity> = emptyList(),
    val visibleOpportunities: List<Opportunity> = emptyList(),
    val categories: List<String> = emptyList(),
    val categorySummaries: List<CategorySummary> = emptyList(),
    val selectedCategory: String? = null,
    val statusFilter: OpportunityStatus? = null,
    val deadlineAscending: Boolean = true
)

data class CategorySummary(
    val name: String,
    val total: Int,
    val saved: Int,
    val applied: Int
)

class OpportunityViewModel(
    private val repository: OpportunityRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<String?>(null)
    private val selectedStatus = MutableStateFlow<OpportunityStatus?>(null)
    private val deadlineAscending = MutableStateFlow(true)

    val uiState: StateFlow<OpportunityUiState> = combine(
        repository.opportunities,
        repository.categories,
        selectedCategory,
        selectedStatus,
        deadlineAscending
    ) { opportunities, standaloneCategories, categoryFilter, statusFilter, isDeadlineAscending ->
        val opportunityCategories = opportunities.map { it.category }.distinct()
        val allCategoryNames = (standaloneCategories.map { it.name } + opportunityCategories).distinct().sorted()
        
        val categorySummaries = allCategoryNames.map { category ->
            val items = opportunities.filter { it.category == category }
            CategorySummary(
                name = category,
                total = items.size,
                saved = items.count { it.status == OpportunityStatus.Saved },
                applied = items.count { it.status == OpportunityStatus.Applied }
            )
        }
        val filteredByCategory = categoryFilter?.let { filter ->
            opportunities.filter { it.category == filter }
        } ?: opportunities

        val filteredByStatus = statusFilter?.let { status ->
            filteredByCategory.filter { it.status == status }
        } ?: filteredByCategory

        val sorted = filteredByStatus.sortedWith(compareBy(
            { deadlineComparable(it.deadline, isDeadlineAscending) },
            { it.createdAt }
        ))

        OpportunityUiState(
            allOpportunities = opportunities,
            visibleOpportunities = sorted,
            categories = allCategoryNames,
            categorySummaries = categorySummaries,
            selectedCategory = categoryFilter,
            statusFilter = statusFilter,
            deadlineAscending = isDeadlineAscending
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        OpportunityUiState()
    )

    fun addOpportunity(input: OpportunityInput) {
        viewModelScope.launch {
            val deadlineStr = if (!input.deadline.isNullOrBlank()) {
                val datePart = input.deadline.trim()
                val timePart = input.deadlineTime?.trim()?.takeUnless { it.isBlank() }
                if (timePart != null) "$datePart $timePart" else datePart
            } else null
            
            val trimmedLink = input.link.trim()
            val normalizedLink = if (!trimmedLink.startsWith("http://") && !trimmedLink.startsWith("https://")) {
                "https://$trimmedLink"
            } else trimmedLink
            
            val opportunity = Opportunity(
                title = input.title.trim(),
                link = normalizedLink,
                notes = input.notes.trim(),
                category = input.category.trim(),
                deadline = deadlineStr,
                status = input.status
            )
            repository.addOpportunity(opportunity)
        }
    }

    fun toggleStatus(opportunity: Opportunity) {
        val newStatus = when (opportunity.status) {
            OpportunityStatus.Saved -> OpportunityStatus.Applied
            OpportunityStatus.Applied -> OpportunityStatus.Saved
        }
        viewModelScope.launch {
            repository.updateStatus(opportunity.id, newStatus)
        }
    }

    fun deleteOpportunity(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun setFilter(category: String?) {
        selectedCategory.value = category
    }

    fun setStatusFilter(status: OpportunityStatus?) {
        selectedStatus.value = status
    }

    fun setDeadlineAscending(ascending: Boolean) {
        deadlineAscending.value = ascending
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }
    
    fun createCategory(categoryName: String) {
        viewModelScope.launch {
            repository.createCategory(categoryName.trim())
        }
    }
    
    fun renameCategory(oldName: String, newName: String) {
        viewModelScope.launch {
            repository.updateCategoryName(oldName, newName)
        }
    }
    
    fun deleteCategory(category: String) {
        viewModelScope.launch {
            repository.deleteByCategory(category)
        }
    }

    private fun deadlineComparable(deadline: String?, asc: Boolean): Long {
        val parsed = deadline?.let {
            runCatching { LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()
        }
        val epochDay = parsed?.toEpochDay() ?: Long.MAX_VALUE
        return if (asc) epochDay else -epochDay
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                )
                val database = OpportunityDatabase.getInstance(application.applicationContext)
                OpportunityViewModel(
                    OpportunityRepository(database.opportunityDao(), database.categoryDao())
                )
            }
        }
    }
}

