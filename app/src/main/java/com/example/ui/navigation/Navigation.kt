package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Templates : Screen("templates")
    object Projects : Screen("projects")
    object Assets : Screen("assets")
    object Editor : Screen("editor/{projectId}") {
        fun createRoute(projectId: String) = "editor/$projectId"
    }
    object Keyframes : Screen("keyframes/{projectId}/{layerId}") {
        fun createRoute(projectId: String, layerId: String) = "keyframes/$projectId/$layerId"
    }
}

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : BottomNavItem(Screen.Home.route, "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object Templates : BottomNavItem(Screen.Templates.route, "Templates", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
    object Projects : BottomNavItem(Screen.Projects.route, "Projects", Icons.Filled.Folder, Icons.Outlined.Folder)
    object Assets : BottomNavItem(Screen.Assets.route, "Assets", Icons.Filled.Category, Icons.Outlined.Category)
}

@Composable
fun MoshiBottomNavigationBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onQuickCreate: () -> Unit
) {
    Surface(
        color = MoshiSurface,
        tonalElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("moshi_bottom_nav_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home
            MoshiNavTab(
                item = BottomNavItem.Home,
                isSelected = currentRoute == Screen.Home.route,
                onClick = { onNavigate(Screen.Home.route) }
            )

            // Templates
            MoshiNavTab(
                item = BottomNavItem.Templates,
                isSelected = currentRoute == Screen.Templates.route,
                onClick = { onNavigate(Screen.Templates.route) }
            )

            // Quick Create Floating Button in center
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                FloatingActionButton(
                    onClick = onQuickCreate,
                    containerColor = MoshiPrimary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("quick_create_fab")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "New Project",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Projects
            MoshiNavTab(
                item = BottomNavItem.Projects,
                isSelected = currentRoute == Screen.Projects.route,
                onClick = { onNavigate(Screen.Projects.route) }
            )

            // Assets
            MoshiNavTab(
                item = BottomNavItem.Assets,
                isSelected = currentRoute == Screen.Assets.route,
                onClick = { onNavigate(Screen.Assets.route) }
            )
        }
    }
}

@Composable
private fun MoshiNavTab(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("nav_${item.route}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.title,
                tint = if (isSelected) MoshiPrimary else MoshiTextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.title,
                color = if (isSelected) MoshiPrimary else MoshiTextSecondary,
                fontSize = 10.sp
            )
        }
    }
}
