package com.example.test_project.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.test_project.data.models.OpportunityStatus
import com.example.test_project.viewmodel.OpportunityUiState

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
fun FilterBottomSheetContent(
    uiState: OpportunityUiState,
    onCategoryFilterChanged: (String?) -> Unit,
    onStatusFilterChanged: (OpportunityStatus?) -> Unit,
    onDeadlineSortChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Filter Options",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        CategoryFilter(
            categories = uiState.categorySummaries.map { it.name },
            selectedCategory = uiState.selectedCategory,
            onCategorySelected = onCategoryFilterChanged
        )
        
        StatusFilterRow(
            selected = uiState.statusFilter,
            onSelected = onStatusFilterChanged
        )
        
        DeadlineSortRow(
            ascending = uiState.deadlineAscending,
            onAscendingChanged = onDeadlineSortChanged
        )
        
        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Apply Filters")
        }
    }
}

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
private fun CategoryFilter(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit
) {
    val options = listOf<String?>(null) + categories
    var expanded by rememberSaveable { mutableStateOf(false) }
    val currentLabel = selectedCategory ?: "All categories"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            value = currentLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text("Filter by category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option ?: "All categories") },
                    onClick = {
                        onCategorySelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun StatusFilterRow(
    selected: OpportunityStatus?,
    onSelected: (OpportunityStatus?) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Status:", style = MaterialTheme.typography.bodyMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = { onSelected(null) },
                label = { Text("All") }
            )
            AssistChip(
                onClick = { onSelected(OpportunityStatus.Saved) },
                label = { Text("Not Applied") }
            )
            AssistChip(
                onClick = { onSelected(OpportunityStatus.Applied) },
                label = { Text("Applied") }
            )
        }
    }
}

@Composable
private fun DeadlineSortRow(
    ascending: Boolean,
    onAscendingChanged: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Deadline order", style = MaterialTheme.typography.bodyMedium)
        Button(
            onClick = { onAscendingChanged(!ascending) },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFC8E6C9), // Light green
                contentColor = Color(0xFF1B5E20) // Dark green text
            )
        ) {
            Text(
                if (ascending) "↑ Ascending" else "↓ Descending"
            )
        }
    }
}

