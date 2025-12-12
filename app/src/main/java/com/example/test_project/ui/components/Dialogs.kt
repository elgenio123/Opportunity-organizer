package com.example.test_project.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.example.test_project.data.models.OpportunityStatus
import com.example.test_project.ui.components.StatusToggle
import com.example.test_project.viewmodel.OpportunityInput

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
fun AddOpportunityDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onSave: (OpportunityInput) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var link by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var deadline by rememberSaveable { mutableStateOf("") }
    var deadlineTime by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(OpportunityStatus.Saved) }
    
    var titleError by rememberSaveable { mutableStateOf<String?>(null) }
    var linkError by rememberSaveable { mutableStateOf<String?>(null) }
    var notesError by rememberSaveable { mutableStateOf<String?>(null) }
    var categoryError by rememberSaveable { mutableStateOf<String?>(null) }
    var deadlineError by rememberSaveable { mutableStateOf<String?>(null) }
    var deadlineTimeError by rememberSaveable { mutableStateOf<String?>(null) }
    
    var categoryExpanded by rememberSaveable { mutableStateOf(false) }
    var categoryInput by rememberSaveable { mutableStateOf("") }
    val categoryOptions = listOf<String?>(null) + categories.sorted()

    fun validateForm(): Boolean {
        var isValid = true
        
        titleError = when {
            title.isBlank() -> "Title is required"
            title.length > 100 -> "Title must be 100 characters or less"
            else -> null
        }
        if (titleError != null) isValid = false
        
        linkError = when {
            link.isBlank() -> "Link is required"
            else -> {
                val trimmedLink = link.trim()
                val normalizedLink = if (!trimmedLink.startsWith("http://") && !trimmedLink.startsWith("https://")) {
                    "https://$trimmedLink"
                } else trimmedLink
                if (!android.util.Patterns.WEB_URL.matcher(normalizedLink).matches()) {
                    "Please enter a valid URL"
                } else null
            }
        }
        if (linkError != null) isValid = false
        
        notesError = when {
            notes.isBlank() -> "Notes are required"
            else -> null
        }
        if (notesError != null) isValid = false
        
        val finalCategory = selectedCategory ?: categoryInput.trim()
        categoryError = when {
            finalCategory.isBlank() -> "Category is required"
            finalCategory.length > 50 -> "Category name must be 50 characters or less"
            else -> null
        }
        if (categoryError != null) isValid = false
        
        deadlineError = when {
            deadline.isBlank() -> "Deadline is required"
            else -> {
                try {
                    val dateFormatter = java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
                    val deadlineDate = java.time.LocalDate.parse(deadline.trim(), dateFormatter)
                    val today = java.time.LocalDate.now()
                    if (deadlineDate.isBefore(today) || deadlineDate.isEqual(today)) {
                        "Deadline must be after today"
                    } else null
                } catch (e: Exception) {
                    "Please enter a valid date (YYYY-MM-DD)"
                }
            }
        }
        if (deadlineError != null) isValid = false
        
        deadlineTimeError = if (deadlineTime.isNotBlank()) {
            try {
                val timeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm")
                java.time.LocalTime.parse(deadlineTime.trim(), timeFormatter)
                null
            } catch (e: Exception) {
                "Please enter a valid time (HH:mm)"
            }
        } else null
        if (deadlineTimeError != null) isValid = false
        
        return isValid
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Opportunity") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { 
                        title = it
                        titleError = null
                    },
                    label = { Text("Title *") },
                    singleLine = true,
                    isError = titleError != null,
                    supportingText = titleError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = link,
                    onValueChange = { 
                        link = it
                        linkError = null
                    },
                    label = { Text("Link *") },
                    singleLine = true,
                    isError = linkError != null,
                    supportingText = linkError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = notes,
                    onValueChange = { 
                        notes = it
                        notesError = null
                    },
                    label = { Text("Notes *") },
                    minLines = 2,
                    maxLines = 4,
                    isError = notesError != null,
                    supportingText = notesError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        value = selectedCategory ?: categoryInput,
                        onValueChange = { 
                            categoryInput = it
                            selectedCategory = it.takeIf { it.isNotBlank() }
                            categoryError = null
                        },
                        readOnly = false,
                        label = { Text("Category *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        isError = categoryError != null,
                        supportingText = categoryError?.let { { Text(it) } },
                        placeholder = { Text("Select or type new category") }
                    )
                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categoryOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option ?: "Select category") },
                                onClick = {
                                    selectedCategory = option
                                    categoryInput = option ?: ""
                                    categoryExpanded = false
                                    categoryError = null
                                }
                            )
                        }
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = deadline,
                        onValueChange = { 
                            deadline = it
                            deadlineError = null
                        },
                        label = { Text("Deadline (YYYY-MM-DD) *") },
                        placeholder = { Text("2025-12-31") },
                        singleLine = true,
                        isError = deadlineError != null,
                        supportingText = deadlineError?.let { { Text(it) } }
                    )
                    
                    OutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = deadlineTime,
                        onValueChange = { 
                            deadlineTime = it
                            deadlineTimeError = null
                        },
                        label = { Text("Time (HH:mm)") },
                        placeholder = { Text("14:30") },
                        singleLine = true,
                        isError = deadlineTimeError != null,
                        supportingText = deadlineTimeError?.let { { Text(it) } }
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Status:", modifier = Modifier.padding(end = 8.dp))
                    StatusToggle(
                        status = status,
                        onStatusSelected = { status = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (validateForm()) {
                        val finalCategory = (selectedCategory ?: categoryInput.trim()).takeIf { it.isNotBlank() } ?: ""
                        val trimmedLink = link.trim()
                        val normalizedLink = if (!trimmedLink.startsWith("http://") && !trimmedLink.startsWith("https://")) {
                            "https://$trimmedLink"
                        } else trimmedLink
                        onSave(
                            OpportunityInput(
                                title = title.trim(),
                                link = normalizedLink,
                                notes = notes.trim(),
                                category = finalCategory,
                                deadline = deadline.trim(),
                                deadlineTime = deadlineTime.trim().takeUnless { it.isBlank() },
                                status = status
                            )
                        )
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CreateCategoryDialog(
    existingCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var categoryName by rememberSaveable { mutableStateOf("") }
    var categoryError by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Category") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = categoryName,
                    onValueChange = { 
                        categoryName = it
                        categoryError = null
                    },
                    label = { Text("Category Name *") },
                    singleLine = true,
                    isError = categoryError != null,
                    supportingText = categoryError?.let { { Text(it) } },
                    placeholder = { Text("e.g., Internship, Scholarship, Job") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (existingCategories.isNotEmpty()) {
                    Text(
                        "Existing categories: ${existingCategories.joinToString(", ")}",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        modifier = Modifier.alpha(0.7f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = categoryName.trim()
                    when {
                        trimmed.isBlank() -> {
                            categoryError = "Category name is required"
                        }
                        trimmed.length > 50 -> {
                            categoryError = "Category name must be 50 characters or less"
                        }
                        existingCategories.any { it.equals(trimmed, ignoreCase = true) } -> {
                            categoryError = "This category already exists"
                        }
                        else -> {
                            onSave(trimmed)
                        }
                    }
                }
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DeleteConfirmationDialog(
    title: String = "Delete",
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.error
                )
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CategoryManagementDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onCreateCategory: () -> Unit,
    onRenameCategory: (String) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage Categories") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (categories.isEmpty()) {
                    Text("No categories yet. Create one to get started!")
                } else {
                    categories.forEach { category ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(category, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = { onRenameCategory(category) }) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Rename category",
                                        tint = androidx.compose.material3.MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onDeleteCategory(category) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete category",
                                        tint = androidx.compose.material3.MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
                Button(
                    onClick = onCreateCategory,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Create New Category")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun RenameCategoryDialog(
    currentName: String,
    existingCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var categoryName by rememberSaveable { mutableStateOf(currentName) }
    var categoryError by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename Category") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = categoryName,
                    onValueChange = { 
                        categoryName = it
                        categoryError = null
                    },
                    label = { Text("Category Name *") },
                    singleLine = true,
                    isError = categoryError != null,
                    supportingText = categoryError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = categoryName.trim()
                    when {
                        trimmed.isBlank() -> {
                            categoryError = "Category name is required"
                        }
                        trimmed.length > 50 -> {
                            categoryError = "Category name must be 50 characters or less"
                        }
                        trimmed != currentName && existingCategories.any { it.equals(trimmed, ignoreCase = true) } -> {
                            categoryError = "This category already exists"
                        }
                        else -> {
                            onSave(trimmed)
                        }
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

