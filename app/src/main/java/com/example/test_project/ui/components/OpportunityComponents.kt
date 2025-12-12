package com.example.test_project.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.test_project.data.models.Opportunity
import com.example.test_project.data.models.OpportunityStatus
import com.example.test_project.viewmodel.CategorySummary

@Composable
fun OpportunityListItem(
    opportunity: Opportunity,
    onToggleStatus: () -> Unit,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        opportunity.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        opportunity.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                StatusPill(status = opportunity.status, onToggle = onToggleStatus)
            }
            val deadlineText = opportunity.deadline?.takeIf { it.isNotBlank() } ?: "No deadline"
            Text(
                "Deadline: $deadlineText",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF81C784) // Light green color
            )
        }
    }
}

@Composable
fun StatusPill(status: OpportunityStatus, onToggle: () -> Unit) {
    val (bg, text) = when (status) {
        OpportunityStatus.Saved -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        OpportunityStatus.Applied -> Color(0xFFC8E6C9) to Color(0xFF1B5E20) // Light green for Applied
    }
    Button(
        onClick = onToggle,
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = text
        ),
        modifier = Modifier.padding(start = 8.dp)
    ) {
        Text(if (status == OpportunityStatus.Saved) "Not Applied" else "Applied", style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun CategoryCard(
    summary: CategorySummary,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = summary.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                AssistChip(onClick = onClick, label = { Text("Open") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SuggestionChip(onClick = {}, label = { Text("Total: ${summary.total}") })
                SuggestionChip(onClick = {}, label = { Text("Not Applied: ${summary.saved}") })
                SuggestionChip(onClick = {}, label = { Text("Applied: ${summary.applied}") })
            }
        }
    }
}

@Composable
fun StatusToggle(
    status: OpportunityStatus,
    onStatusSelected: (OpportunityStatus) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(
            onClick = { onStatusSelected(OpportunityStatus.Saved) },
            enabled = status != OpportunityStatus.Saved
        ) {
            Text("Not Applied")
        }
        FilledTonalButton(
            onClick = { onStatusSelected(OpportunityStatus.Applied) },
            enabled = status != OpportunityStatus.Applied
        ) {
            Text("Applied")
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "No opportunities yet",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Tap the + button to add internships, scholarships, or jobs you find.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

