package com.example.test_project.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.test_project.data.models.Opportunity
import com.example.test_project.data.models.OpportunityStatus
import com.example.test_project.ui.components.EmptyState
import com.example.test_project.ui.components.OpportunityListItem
import com.example.test_project.viewmodel.OpportunityUiState

@Composable
fun HomeScreen(
    uiState: OpportunityUiState,
    onToggleStatus: (Opportunity) -> Unit,
    onOpenDetails: (Long) -> Unit,
    onShowFilter: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Filter row - left-aligned text, right-aligned icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Filter",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            IconButton(onClick = onShowFilter) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Filter options",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        // Header section
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Track your opportunities",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Stay organized across internships, scholarships, and jobs.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.alpha(0.7f)
            )
        }
        
        // Opportunities list
        AnimatedContent(
            targetState = uiState.visibleOpportunities,
            label = "opportunityListAnimation",
            transitionSpec = {
                fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
            }
        ) { opportunities ->
            if (opportunities.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(opportunities, key = { it.id }) { opportunity ->
                        OpportunityListItem(
                            opportunity = opportunity,
                            onToggleStatus = { onToggleStatus(opportunity) },
                            onClick = { onOpenDetails(opportunity.id) }
                        )
                    }
                }
            }
        }
    }
}

