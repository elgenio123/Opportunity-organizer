package com.example.test_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.test_project.data.Opportunity
import com.example.test_project.data.OpportunityStatus
import com.example.test_project.ui.theme.TestprojectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TestprojectTheme {
                OpportunityOrganizerApp()
            }
        }
    }
}

enum class ThemeMode {
    Light, Dark, System
}

private enum class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Home("home", "Home", Icons.Filled.Home),
    Categories("categories", "Categories", Icons.Filled.Star),
    Profile("profile", "Profile", Icons.Filled.Person)
}

private const val DETAIL_ROUTE = "detail"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunityOrganizerApp(
    viewModel: OpportunityViewModel = viewModel(factory = OpportunityViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showCreateCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var showFilterBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirmation by rememberSaveable { mutableStateOf<Long?>(null) }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentTab = BottomDestination.entries.firstOrNull { it.route == currentRoute } ?: BottomDestination.Home
    val inDetails = currentRoute?.startsWith(DETAIL_ROUTE) == true

    val topBarTitle = when (currentTab) {
        BottomDestination.Home -> "Opportunity Organizer"
        BottomDestination.Categories -> "Categories"
        BottomDestination.Profile -> "Profile"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(if (inDetails) "Opportunity Details" else topBarTitle)
                },
                navigationIcon = {
                    if (inDetails) {
                        TextButton(onClick = { navController.popBackStack() }) {
                            Text("Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFB3E5FC) // Light blue background
                ),
                scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
            )
        },
        floatingActionButton = {
            if (!inDetails) {
                FloatingActionButton(
                    onClick = {
                        when (currentTab) {
                            BottomDestination.Home -> showAddDialog = true
                            BottomDestination.Categories -> showCreateCategoryDialog = true
                            else -> {}
                        }
                    },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                ) {
                        Icon(
                        Icons.Default.Add,
                        contentDescription = if (currentTab == BottomDestination.Home) "Add opportunity" else "Create category"
                    )
                }
            }
        },
        bottomBar = {
            if (!inDetails) {
                NavigationBar {
                    BottomDestination.entries.forEach { destination ->
                        val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == destination.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) },
                            colors = NavigationBarItemDefaults.colors()
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomDestination.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(BottomDestination.Home.route) {
                HomeScreen(
                    uiState = uiState,
                    onToggleStatus = viewModel::toggleStatus,
                    onOpenDetails = { id ->
                        navController.navigate("$DETAIL_ROUTE/$id")
                    },
                    onShowFilter = { showFilterBottomSheet = true }
                )
            }
            composable(BottomDestination.Categories.route) {
                CategoriesScreen(
                    uiState = uiState,
                    onCategorySelected = {
                        viewModel.setFilter(it)
                        navController.navigate(BottomDestination.Home.route) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onResetFilter = { viewModel.setFilter(null) }
                )
            }
            composable(BottomDestination.Profile.route) {
                SettingsScreen(
                    uiState = uiState,
                    onClearAllData = {
                        viewModel.clearAllData()
                    },
                    onCategoryCreated = { categoryName ->
                        // Category will appear when used in an opportunity
                    }
                )
            }
            composable(
                route = "$DETAIL_ROUTE/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: -1L
                OpportunityDetailScreen(
                    opportunity = uiState.allOpportunities.firstOrNull { it.id == id },
                    onToggleStatus = { opp -> viewModel.toggleStatus(opp) },
                    onDelete = {
                        showDeleteConfirmation = id
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }

    if (showAddDialog) {
        AddOpportunityDialog(
            categories = uiState.categories,
            onDismiss = { showAddDialog = false },
            onSave = { input ->
                viewModel.addOpportunity(input)
                showAddDialog = false
            }
        )
    }
    
    if (showCreateCategoryDialog) {
        CreateCategoryDialog(
            existingCategories = uiState.categories,
            onDismiss = { showCreateCategoryDialog = false },
            onSave = { categoryName ->
                // Category is now standalone - it will appear when an opportunity uses it
                showCreateCategoryDialog = false
            }
                )
            }
    
    if (showFilterBottomSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterBottomSheet = false },
            sheetState = sheetState
        ) {
            FilterBottomSheetContent(
                uiState = uiState,
                onCategoryFilterChanged = viewModel::setFilter,
                onStatusFilterChanged = viewModel::setStatusFilter,
                onDeadlineSortChanged = viewModel::setDeadlineAscending,
                onDismiss = { showFilterBottomSheet = false }
            )
        }
    }
    
    showDeleteConfirmation?.let { id ->
        DeleteConfirmationDialog(
            onConfirm = {
                viewModel.deleteOpportunity(id)
                showDeleteConfirmation = null
                if (inDetails) {
                    navController.popBackStack()
                }
            },
            onDismiss = { showDeleteConfirmation = null }
        )
    }
}

@Composable
private fun HomeScreen(
    uiState: OpportunityUiState,
    onToggleStatus: (Opportunity) -> Unit,
    onOpenDetails: (Long) -> Unit,
    onShowFilter: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Filter button directly below header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    "Filter",
                    style = MaterialTheme.typography.bodyMedium
                )
                IconButton(onClick = onShowFilter) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Filter options"
                    )
                }
            }
        }
        
        Text(
            text = "Track your opportunities",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Stay organized across internships, scholarships, and jobs.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.alpha(0.75f)
        )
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

@Composable
private fun OpportunityListItem(
    opportunity: Opportunity,
    onToggleStatus: () -> Unit,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .padding(bottom = 2.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val deadlineText = opportunity.deadline?.takeIf { it.isNotBlank() } ?: "No deadline"
                    Text(
                        "Deadline: $deadlineText",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.alpha(0.95f),
                        color = Color(0xFF81C784) // Light green
                    )
                }
                StatusPill(status = opportunity.status, onToggle = onToggleStatus)
            }
        }
    }
}

@Composable
private fun StatusPill(status: OpportunityStatus, onToggle: () -> Unit) {
    val (bg, text) = when (status) {
        OpportunityStatus.Saved -> Color(0xFFB9F6CA) to Color(0xFF1B5E20)
        OpportunityStatus.Applied -> Color(0xFFFFCDD2) to Color(0xFFB71C1C)
    }
    Button(
        onClick = onToggle,
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = text
        )
    ) {
        Text(if (status == OpportunityStatus.Saved) "Saved" else "Applied")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.textFieldColors()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                val label = option ?: "All categories"
                DropdownMenuItem(
                    text = { Text(label) },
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Status:", style = MaterialTheme.typography.bodyMedium)
        AssistChip(
            onClick = { onSelected(null) },
            label = { Text("All") }
        )
        AssistChip(
            onClick = { onSelected(OpportunityStatus.Saved) },
            label = { Text("Saved") }
        )
        AssistChip(
            onClick = { onSelected(OpportunityStatus.Applied) },
            label = { Text("Applied") }
        )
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
                containerColor = Color(0xFF90CAF9) // Light blue for better visibility
            )
        ) {
            Text(
                if (ascending) "↑ Ascending" else "↓ Descending",
                color = Color(0xFF0D47A1) // Dark blue text for contrast
            )
        }
    }
}

@Composable
private fun CategoriesScreen(
    uiState: OpportunityUiState,
    onCategorySelected: (String?) -> Unit,
    onResetFilter: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Categories",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tap a category to jump into the filtered list.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.alpha(0.75f)
            )
        }
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "All opportunities",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${uiState.allOpportunities.size} saved",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.alpha(0.8f)
                    )
                    Button(onClick = onResetFilter) { Text("View all") }
                }
            }
        }
        items(uiState.categorySummaries, key = { it.name }) { summary ->
            CategoryCard(
                summary = summary,
                onClick = { onCategorySelected(summary.name) }
            )
        }
    }
}

@Composable
private fun CategoryCard(
    summary: CategorySummary,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SuggestionChip(onClick = {}, label = { Text("Total: ${summary.total}") })
                SuggestionChip(onClick = {}, label = { Text("Saved: ${summary.saved}") })
                SuggestionChip(onClick = {}, label = { Text("Applied: ${summary.applied}") })
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    uiState: OpportunityUiState,
    onClearAllData: () -> Unit,
    onCategoryCreated: (String) -> Unit
) {
    var showClearDataConfirmation by rememberSaveable { mutableStateOf(false) }
    var showCategoryManagement by rememberSaveable { mutableStateOf(false) }
    var showCreateCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteCategoryConfirmation by rememberSaveable { mutableStateOf<String?>(null) }
    var themeMode by rememberSaveable { mutableStateOf(ThemeMode.System) }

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
                        onClick = { themeMode = ThemeMode.Light }
                    )
                    ThemeOption(
                        label = "Dark",
                        selected = themeMode == ThemeMode.Dark,
                        onClick = { themeMode = ThemeMode.Dark }
                    )
                    ThemeOption(
                        label = "System Default",
                        selected = themeMode == ThemeMode.System,
                        onClick = { themeMode = ThemeMode.System }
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
                    shape = MaterialTheme.shapes.medium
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
                        )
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
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Export / Backup",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                "Coming Soon",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.alpha(0.6f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCategoryManagement) {
        CategoryManagementDialog(
            categories = uiState.categories,
            onDismiss = { showCategoryManagement = false },
            onCreateCategory = { showCreateCategoryDialog = true },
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
                onCategoryCreated(categoryName)
                showCreateCategoryDialog = false
            }
        )
    }

    if (showClearDataConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearDataConfirmation = false },
            title = { Text("Clear All Data") },
            text = { Text("Are you sure you want to delete all opportunities? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllData()
                        showClearDataConfirmation = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    showDeleteCategoryConfirmation?.let { category ->
        AlertDialog(
            onDismissRequest = { showDeleteCategoryConfirmation = null },
            title = { Text("Delete Category") },
            text = { Text("Are you sure you want to delete the category \"$category\"? All opportunities in this category will also be deleted.") },
            confirmButton = {
                Button(
                    onClick = {
                        // TODO: Implement category deletion
                        showDeleteCategoryConfirmation = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCategoryConfirmation = null }) {
                    Text("Cancel")
                }
            }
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
        shape = MaterialTheme.shapes.large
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

@Composable
private fun CategoryManagementDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onCreateCategory: () -> Unit,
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
                            Text(category, style = MaterialTheme.typography.bodyLarge)
                            IconButton(onClick = { onDeleteCategory(category) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete category",
                                    tint = MaterialTheme.colorScheme.error
                                )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddOpportunityDialog(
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
        
        // Title validation
        titleError = when {
            title.isBlank() -> "Title is required"
            title.length > 100 -> "Title must be 100 characters or less"
            else -> null
        }
        if (titleError != null) isValid = false
        
        // Link validation
        linkError = when {
            link.isBlank() -> "Link is required"
            !android.util.Patterns.WEB_URL.matcher(link).matches() -> "Please enter a valid URL"
            else -> null
        }
        if (linkError != null) isValid = false
        
        // Notes validation
        notesError = when {
            notes.isBlank() -> "Notes are required"
            else -> null
        }
        if (notesError != null) isValid = false
        
        // Category validation
        val finalCategory = selectedCategory ?: categoryInput.trim()
        categoryError = when {
            finalCategory.isBlank() -> "Category is required"
            finalCategory.length > 50 -> "Category name must be 50 characters or less"
            else -> null
        }
        if (categoryError != null) isValid = false
        
        // Deadline validation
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
        
        // Time validation (optional)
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

    AlertDialog(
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
                    supportingText = titleError?.let { { Text(it) } }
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
                    supportingText = linkError?.let { { Text(it) } }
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
                    supportingText = notesError?.let { { Text(it) } }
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
                        placeholder = { Text("Select or type new category") },
                        colors = ExposedDropdownMenuDefaults.textFieldColors()
                    )
                    ExposedDropdownMenu(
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
                    Text("Status:", style = MaterialTheme.typography.bodyMedium)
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
                        onSave(
                            OpportunityInput(
                                title = title.trim(),
                                link = link.trim(),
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
private fun CreateCategoryDialog(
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
                    placeholder = { Text("e.g., Internship, Scholarship, Job") }
                )
                if (existingCategories.isNotEmpty()) {
                    Text(
                        "Existing categories: ${existingCategories.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBottomSheetContent(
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

@Composable
private fun DeleteConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Opportunity") },
        text = { Text("Are you sure you want to delete this opportunity? This action cannot be undone.") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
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
private fun StatusToggle(
    status: OpportunityStatus,
    onStatusSelected: (OpportunityStatus) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(
            onClick = { onStatusSelected(OpportunityStatus.Saved) },
            enabled = status != OpportunityStatus.Saved
        ) {
            Text("Saved")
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
private fun OpportunityDetailScreen(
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
                )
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
                    style = MaterialTheme.typography.titleMedium
                )
                val deadlineText = opportunity.deadline?.takeIf { it.isNotBlank() } ?: "No deadline"
                Text("Deadline: $deadlineText", style = MaterialTheme.typography.bodyMedium)
                Text("Status: ${opportunity.status.name}", style = MaterialTheme.typography.bodyMedium)
                if (opportunity.link.isNotBlank()) {
                    Text("Link: ${opportunity.link}", style = MaterialTheme.typography.bodyMedium)
                }
                if (opportunity.notes.isNotBlank()) {
                    Text("Notes: ${opportunity.notes}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large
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
                        val next = if (opportunity.status == OpportunityStatus.Saved) "Mark Applied" else "Mark Saved"
                        Text(next)
                    }
                    Button(onClick = onDelete, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                        Text("Delete")
                    }
                }
                TextButton(onClick = onBack) { Text("Back to list") }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "No opportunities yet",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Tap the + button to add internships, scholarships, or jobs you find.",
            modifier = Modifier.alpha(0.7f),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OpportunityContentPreview() {
    TestprojectTheme {
        HomeScreen(
            uiState = OpportunityUiState(
                allOpportunities = listOf(
                    Opportunity(
                        id = 1,
                        title = "Android Internship",
                        link = "https://example.com",
                        notes = "Remote friendly",
                        category = "Internship",
                        deadline = "2025-12-31",
                        status = OpportunityStatus.Saved
                    ),
                    Opportunity(
                        id = 2,
                        title = "Scholarship Program",
                        link = "https://example.com/scholarship",
                        notes = "Requires transcript",
                        category = "Scholarship",
                        deadline = null,
                        status = OpportunityStatus.Applied
                    )
                ),
                visibleOpportunities = listOf(
                    Opportunity(
                        id = 1,
                        title = "Android Internship",
                        link = "https://example.com",
                        notes = "Remote friendly",
                        category = "Internship",
                        deadline = "2025-12-31",
                        status = OpportunityStatus.Saved
                    )
                ),
                categories = listOf("Internship", "Scholarship"),
                categorySummaries = listOf(
                    CategorySummary("Internship", total = 1, saved = 1, applied = 0),
                    CategorySummary("Scholarship", total = 1, saved = 0, applied = 1)
                ),
                selectedCategory = null,
                statusFilter = null,
                deadlineAscending = true
            ),
            onToggleStatus = {},
            onOpenDetails = {},
            onShowFilter = {}
        )
    }
}

