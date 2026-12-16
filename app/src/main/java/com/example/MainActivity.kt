package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.model.PropertyType
import com.example.ui.components.ExportDialog
import com.example.ui.components.NewProjectDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.navigation.MoshiBottomNavigationBar
import com.example.ui.navigation.Screen
import com.example.ui.screens.*
import com.example.ui.theme.MoshiBackground
import com.example.ui.theme.MoshiTheme
import com.example.viewmodel.EditorViewModel
import com.example.viewmodel.MoshiViewModel

class MainActivity : ComponentActivity() {

    private val moshiViewModel: MoshiViewModel by viewModels()
    private val editorViewModel: EditorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MoshiTheme(darkTheme = true) {
                MoshiAppRoot(
                    moshiViewModel = moshiViewModel,
                    editorViewModel = editorViewModel
                )
            }
        }
    }
}

@Composable
fun MoshiAppRoot(
    moshiViewModel: MoshiViewModel,
    editorViewModel: EditorViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var showNewProjectDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    val projects by moshiViewModel.projects.collectAsState()
    val templates by moshiViewModel.templates.collectAsState()
    val assets by moshiViewModel.assets.collectAsState()

    val projectSearchQuery by moshiViewModel.projectSearchQuery.collectAsState()
    val projectSortOrder by moshiViewModel.projectSortOrder.collectAsState()

    val templateSearchQuery by moshiViewModel.templateSearchQuery.collectAsState()
    val templateFilterTab by moshiViewModel.templateFilterTab.collectAsState()
    val selectedTemplateCategory by moshiViewModel.selectedTemplateCategory.collectAsState()
    val selectedAssetCategory by moshiViewModel.selectedAssetCategory.collectAsState()

    val composition by editorViewModel.composition.collectAsState()

    // Determine if bottom bar should be visible (only on main screens)
    val isMainTab = currentRoute in listOf(
        Screen.Home.route,
        Screen.Templates.route,
        Screen.Projects.route,
        Screen.Assets.route
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MoshiBackground),
        bottomBar = {
            if (isMainTab) {
                MoshiBottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onQuickCreate = { showNewProjectDialog = true }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isMainTab) innerPadding.calculateBottomPadding() else androidx.compose.ui.unit.Dp.Unspecified)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
                // Home Screen
                composable(Screen.Home.route) {
                    HomeScreen(
                        projects = projects,
                        templates = templates,
                        onOpenProject = { projectId ->
                            navController.navigate(Screen.Editor.createRoute(projectId))
                        },
                        onOpenTemplate = { template ->
                            moshiViewModel.createProjectFromTemplate(template) { newProjId ->
                                navController.navigate(Screen.Editor.createRoute(newProjId))
                            }
                        },
                        onNewProjectClick = { showNewProjectDialog = true },
                        onSeeAllProjects = {
                            navController.navigate(Screen.Projects.route)
                        },
                        onBrowseTemplates = {
                            navController.navigate(Screen.Templates.route)
                        },
                        onDeleteProject = { moshiViewModel.deleteProject(it) },
                        onToggleTemplateFavorite = { id, fav -> moshiViewModel.toggleTemplateFavorite(id, fav) },
                        onProfileClick = { showSettingsDialog = true }
                    )
                }

                // Templates Screen
                composable(Screen.Templates.route) {
                    TemplatesScreen(
                        templates = templates,
                        searchQuery = templateSearchQuery,
                        onSearchChange = { moshiViewModel.setTemplateSearchQuery(it) },
                        activeTab = templateFilterTab,
                        onTabSelect = { moshiViewModel.setTemplateFilterTab(it) },
                        selectedCategory = selectedTemplateCategory,
                        onCategorySelect = { moshiViewModel.setSelectedTemplateCategory(it) },
                        onOpenTemplate = { template ->
                            moshiViewModel.createProjectFromTemplate(template) { newProjId ->
                                navController.navigate(Screen.Editor.createRoute(newProjId))
                            }
                        },
                        onToggleFavorite = { id, fav -> moshiViewModel.toggleTemplateFavorite(id, fav) }
                    )
                }

                // Projects Screen
                composable(Screen.Projects.route) {
                    ProjectsScreen(
                        projects = projects,
                        searchQuery = projectSearchQuery,
                        onSearchChange = { moshiViewModel.setProjectSearchQuery(it) },
                        sortOrder = projectSortOrder,
                        onSortChange = { moshiViewModel.setProjectSortOrder(it) },
                        onOpenProject = { projectId ->
                            navController.navigate(Screen.Editor.createRoute(projectId))
                        },
                        onDeleteProject = { moshiViewModel.deleteProject(it) },
                        onDuplicateProject = { proj ->
                            moshiViewModel.createProject("${proj.name} Copy", proj.aspectRatio, proj.durationSeconds) {}
                        }
                    )
                }

                // Assets Screen
                composable(Screen.Assets.route) {
                    AssetsScreen(
                        assets = assets,
                        selectedCategory = selectedAssetCategory,
                        onCategoryChange = { moshiViewModel.setSelectedAssetCategory(it) },
                        onToggleFavorite = { id, fav -> moshiViewModel.toggleAssetFavorite(id, fav) },
                        onAssetClick = { asset ->
                            // Open editor or preview
                            val firstProj = projects.firstOrNull()
                            if (firstProj != null) {
                                navController.navigate(Screen.Editor.createRoute(firstProj.id))
                            }
                        },
                        onImportAsset = { name, cat, uri ->
                            moshiViewModel.importAsset(name, cat, uri)
                        }
                    )
                }

                // Editor Screen
                composable(
                    route = Screen.Editor.route,
                    arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                ) { backStack ->
                    val projectId = backStack.arguments?.getString("projectId") ?: ""
                    BackHandler {
                        navController.popBackStack()
                    }
                    EditorScreen(
                        viewModel = editorViewModel,
                        projectId = projectId,
                        onBack = { navController.popBackStack() },
                        onOpenKeyframes = { layerId, prop ->
                            editorViewModel.selectProperty(prop)
                            navController.navigate(Screen.Keyframes.createRoute(projectId, layerId))
                        },
                        onExportClick = { showExportDialog = true }
                    )
                }

                // Keyframes Screen
                composable(
                    route = Screen.Keyframes.route,
                    arguments = listOf(
                        navArgument("projectId") { type = NavType.StringType },
                        navArgument("layerId") { type = NavType.StringType }
                    )
                ) { backStack ->
                    val projectId = backStack.arguments?.getString("projectId") ?: ""
                    val layerId = backStack.arguments?.getString("layerId") ?: ""
                    BackHandler {
                        navController.popBackStack()
                    }
                    KeyframesScreen(
                        viewModel = editorViewModel,
                        projectId = projectId,
                        layerId = layerId,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }

    if (showNewProjectDialog) {
        NewProjectDialog(
            onDismiss = { showNewProjectDialog = false },
            onCreate = { name, ratio, duration ->
                showNewProjectDialog = false
                moshiViewModel.createProject(name, ratio, duration) { createdId ->
                    navController.navigate(Screen.Editor.createRoute(createdId))
                }
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showExportDialog && composition != null) {
        ExportDialog(
            composition = composition!!,
            onDismiss = { showExportDialog = false }
        )
    }
}
