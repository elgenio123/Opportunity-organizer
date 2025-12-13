package com.example.OpportunityOrg.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.OpportunityOrg.ui.categories.CategoriesScreen
import com.example.OpportunityOrg.ui.components.AddOpportunityDialog
import com.example.OpportunityOrg.ui.components.CreateCategoryDialog
import com.example.OpportunityOrg.ui.components.DeleteConfirmationDialog
import com.example.OpportunityOrg.ui.detail.OpportunityDetailScreen
import com.example.OpportunityOrg.ui.home.FilterBottomSheetContent
import com.example.OpportunityOrg.ui.home.HomeScreen
import com.example.OpportunityOrg.ui.settings.SettingsScreen
import com.example.OpportunityOrg.viewmodel.OpportunityViewModel
import com.example.OpportunityOrg.viewmodel.ThemeViewModel

private enum class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Home("home", "Home", Icons.Filled.Home),
    Categories("categories", "Categories", Icons.Filled.Star),
    Profile("profile", "Settings", Icons.Filled.Settings)
}

private const val DETAIL_ROUTE = "detail"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    themeViewModel: ThemeViewModel,
    opportunityViewModel: OpportunityViewModel = viewModel(factory = OpportunityViewModel.Factory)
) {
    val uiState by opportunityViewModel.uiState.collectAsState()
    
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showCreateCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var showFilterBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirmation by rememberSaveable { mutableStateOf<Long?>(null) }
    
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentTab = BottomDestination.entries.firstOrNull { it.route == currentRoute } ?: BottomDestination.Home
    val inDetails = currentRoute?.startsWith(DETAIL_ROUTE) == true
    val inSettings = currentTab == BottomDestination.Profile


    val topBarTitle = when (currentTab) {
        BottomDestination.Home -> "Opportunity Organizer"
        BottomDestination.Categories -> "Categories"
        BottomDestination.Profile -> "Settings"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(if (inDetails) "Opportunity Details" else topBarTitle)
                },
                navigationIcon = {
                    if (inDetails) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
            )
        },
        floatingActionButton = {
            if (!inDetails && !inSettings) {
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
                    onToggleStatus = opportunityViewModel::toggleStatus,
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
                        opportunityViewModel.setFilter(it)
                        navController.navigate(BottomDestination.Home.route) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onResetFilter = { opportunityViewModel.setFilter(null) }
                )
            }
            composable(BottomDestination.Profile.route) {
                SettingsScreen(
                    uiState = uiState,
                    opportunityViewModel = opportunityViewModel,
                    themeViewModel = themeViewModel,
                    onNavigateToCategories = {
                        navController.navigate(BottomDestination.Categories.route)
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
                    onToggleStatus = { opp -> opportunityViewModel.toggleStatus(opp) },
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
                opportunityViewModel.addOpportunity(input)
                showAddDialog = false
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
    
    if (showFilterBottomSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterBottomSheet = false },
            sheetState = sheetState
        ) {
            FilterBottomSheetContent(
                uiState = uiState,
                onCategoryFilterChanged = opportunityViewModel::setFilter,
                onStatusFilterChanged = opportunityViewModel::setStatusFilter,
                onDeadlineSortChanged = opportunityViewModel::setDeadlineAscending,
                onDismiss = { showFilterBottomSheet = false }
            )
        }
    }
    
    showDeleteConfirmation?.let { id ->
        DeleteConfirmationDialog(
            title = "Delete Opportunity",
            message = "Are you sure you want to delete this opportunity? This action cannot be undone.",
            onConfirm = {
                opportunityViewModel.deleteOpportunity(id)
                showDeleteConfirmation = null
                if (inDetails) {
                    navController.popBackStack()
                }
            },
            onDismiss = { showDeleteConfirmation = null }
        )
    }
}

