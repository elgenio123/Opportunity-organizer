package com.example.OpportunityOrg.ui.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.OpportunityOrg.data.models.Opportunity
import com.example.OpportunityOrg.data.models.OpportunityStatus
import com.example.OpportunityOrg.ui.components.EmptyState

@Composable
fun OpportunityDetailScreen(
    opportunity: Opportunity?,
    onToggleStatus: (Opportunity) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    if (opportunity == null) {
        EmptyState()
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    opportunity.title, 
                    style = MaterialTheme.typography.headlineSmall, 
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = opportunity.category,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                val deadlineText = opportunity.deadline?.takeIf { it.isNotBlank() } ?: "No deadline"
                Text("Deadline: $deadlineText", style = MaterialTheme.typography.bodyMedium)
                Text("Status: ${opportunity.status.name}", style = MaterialTheme.typography.bodyMedium)
                if (opportunity.link.isNotBlank()) {
                    val context = LocalContext.current
                    Text(
                        "Link: ${opportunity.link}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(opportunity.link))
                            context.startActivity(intent)
                        }
                    )
                }
                if (opportunity.notes.isNotBlank()) {
                    Text("Notes: ${opportunity.notes}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.elevatedCardColors(),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Quick actions", 
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilledTonalButton(onClick = { onToggleStatus(opportunity) }) {
                        val next = if (opportunity.status == OpportunityStatus.Saved) "Mark Applied" else "Mark Not Applied"
                        Text(next)
                    }
                    Button(
                        onClick = onDelete, 
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                }
                TextButton(onClick = onBack) { Text("Back to list") }
            }
        }
    }
}

