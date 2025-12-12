package com.example.OpportunityOrg.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.OpportunityOrg.data.repository.ThemeMode
import com.example.OpportunityOrg.ui.components.CategoryManagementDialog
import com.example.OpportunityOrg.ui.components.CreateCategoryDialog
import com.example.OpportunityOrg.ui.components.DeleteConfirmationDialog
import com.example.OpportunityOrg.ui.components.RenameCategoryDialog
import com.example.OpportunityOrg.viewmodel.OpportunityUiState
import com.example.OpportunityOrg.viewmodel.OpportunityViewModel
import com.example.OpportunityOrg.viewmodel.ThemeViewModel

@Composable
fun SettingsScreen(
    uiState: OpportunityUiState,
    opportunityViewModel: OpportunityViewModel = viewModel(factory = OpportunityViewModel.Factory),
    themeViewModel: ThemeViewModel = viewModel(factory = ThemeViewModel.Factory),
    onNavigateToCategories: () -> Unit
) {
    val themeMode by themeViewModel.themeMode.collectAsState()
    var showClearDataConfirmation by rememberSaveable { mutableStateOf(false) }
    var showCategoryManagement by rememberSaveable { mutableStateOf(false) }
    var showCreateCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var showRenameCategoryDialog by rememberSaveable { mutableStateOf<String?>(null) }
    var showDeleteCategoryConfirmation by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Appearance / Theme Section
        item {
            SettingsSection(
                title = "Appearance",
                icon = Icons.Default.Settings
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeOption(
                        label = "Light",
                        selected = themeMode == ThemeMode.Light,
                        onClick = { themeViewModel.setThemeMode(ThemeMode.Light) }
                    )
                    ThemeOption(
                        label = "Dark",
                        selected = themeMode == ThemeMode.Dark,
                        onClick = { themeViewModel.setThemeMode(ThemeMode.Dark) }
                    )
                    ThemeOption(
                        label = "System Default",
                        selected = themeMode == ThemeMode.System,
                        onClick = { themeViewModel.setThemeMode(ThemeMode.System) }
                    )
                }
            }
        }

        // Category Management Section
        item {
            SettingsSection(
                title = "Category Management",
                icon = Icons.Default.Star
            ) {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCategoryManagement = true },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.elevatedCardColors(),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Manage Categories",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Icon(Icons.Default.Edit, contentDescription = null)
                    }
                }
            }
        }

        // App Information Section
        item {
            SettingsSection(
                title = "App Information",
                icon = Icons.Default.Info
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoRow("App Name", "Opportunity Organizer")
                    InfoRow("Version", "1.0.0")
                    InfoRow(
                        "Description",
                        "Organize and track your opportunities including internships, scholarships, and jobs."
                    )
                }
            }
        }

        // Data & Storage Section
        item {
            SettingsSection(
                title = "Data & Storage",
                icon = Icons.Default.Info
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showClearDataConfirmation = true },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Clear All Data",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showCategoryManagement) {
        CategoryManagementDialog(
            categories = uiState.categories,
            onDismiss = { showCategoryManagement = false },
            onCreateCategory = { showCreateCategoryDialog = true },
            onRenameCategory = { category ->
                showRenameCategoryDialog = category
            },
            onDeleteCategory = { category ->
                showDeleteCategoryConfirmation = category
            }
        )
    }

    if (showCreateCategoryDialog) {
        CreateCategoryDialog(
            existingCategories = uiState.categories,
            onDismiss = { showCreateCategoryDialog = false },
            onSave = { categoryName ->
                opportunityViewModel.createCategory(categoryName)
                showCreateCategoryDialog = false
            }
        )
    }

    showRenameCategoryDialog?.let { category ->
        RenameCategoryDialog(
            currentName = category,
            existingCategories = uiState.categories.filter { it != category },
            onDismiss = { showRenameCategoryDialog = null },
            onSave = { newName ->
                opportunityViewModel.renameCategory(category, newName)
                showRenameCategoryDialog = null
            }
        )
    }

    if (showClearDataConfirmation) {
        DeleteConfirmationDialog(
            title = "Clear All Data",
            message = "Are you sure you want to delete all opportunities and categories? This action cannot be undone.",
            onConfirm = {
                opportunityViewModel.clearAllData()
                showClearDataConfirmation = false
            },
            onDismiss = { showClearDataConfirmation = false }
        )
    }

    showDeleteCategoryConfirmation?.let { category ->
        DeleteConfirmationDialog(
            title = "Delete Category",
            message = "Are you sure you want to delete the category \"$category\"? All opportunities in this category will also be deleted.",
            onConfirm = {
                opportunityViewModel.deleteCategory(category)
                showDeleteCategoryConfirmation = null
            },
            onDismiss = { showDeleteCategoryConfirmation = null }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            content()
        }
    }
}

@Composable
private fun ThemeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        RadioButton(selected = selected, onClick = onClick)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.alpha(0.7f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

