package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProjectEntity
import com.example.ui.components.ProjectCard
import com.example.ui.theme.*
import com.example.viewmodel.ProjectSortOrder

@Composable
fun ProjectsScreen(
    projects: List<ProjectEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    sortOrder: ProjectSortOrder,
    onSortChange: (ProjectSortOrder) -> Unit,
    onOpenProject: (String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onDuplicateProject: (ProjectEntity) -> Unit
) {
    var isGridView by remember { mutableStateOf(true) }

    val filteredAndSortedProjects = remember(projects, searchQuery, sortOrder) {
        val filtered = if (searchQuery.isBlank()) {
            projects
        } else {
            projects.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
        when (sortOrder) {
            ProjectSortOrder.LAST_MODIFIED -> filtered.sortedByDescending { it.lastEditedTimestamp }
            ProjectSortOrder.NAME -> filtered.sortedBy { it.name.lowercase() }
            ProjectSortOrder.CREATED -> filtered.sortedByDescending { it.createdAtTimestamp }
            ProjectSortOrder.DURATION -> filtered.sortedByDescending { it.durationSeconds }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MoshiBackground)
            .statusBarsPadding()
            .testTag("projects_screen")
    ) {
        // Top Header matching screenshot 03
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Projects",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { isGridView = !isGridView },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MoshiSurfaceElevated)
                ) {
                    Icon(
                        imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                        contentDescription = "Toggle View",
                        tint = MoshiTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = {
                        val next = when (sortOrder) {
                            ProjectSortOrder.LAST_MODIFIED -> ProjectSortOrder.NAME
                            ProjectSortOrder.NAME -> ProjectSortOrder.DURATION
                            ProjectSortOrder.DURATION -> ProjectSortOrder.CREATED
                            ProjectSortOrder.CREATED -> ProjectSortOrder.LAST_MODIFIED
                        }
                        onSortChange(next)
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MoshiSurfaceElevated)
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Sort",
                        tint = MoshiTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Search Input matching screenshot 03: "Search 24 projects"
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search ${projects.size} projects", color = MoshiTextMuted, fontSize = 14.sp) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = MoshiTextMuted)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MoshiSurface,
                unfocusedContainerColor = MoshiSurface,
                focusedBorderColor = MoshiPrimary,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("projects_search_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Sorting Criteria Pills matching screenshot 03:
        // "Last modified", "Name", "Created", "Duration"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SortPill(
                title = "Last modified",
                isSelected = sortOrder == ProjectSortOrder.LAST_MODIFIED,
                onClick = { onSortChange(ProjectSortOrder.LAST_MODIFIED) }
            )
            SortPill(
                title = "Name",
                isSelected = sortOrder == ProjectSortOrder.NAME,
                onClick = { onSortChange(ProjectSortOrder.NAME) }
            )
            SortPill(
                title = "Created",
                isSelected = sortOrder == ProjectSortOrder.CREATED,
                onClick = { onSortChange(ProjectSortOrder.CREATED) }
            )
            SortPill(
                title = "Duration",
                isSelected = sortOrder == ProjectSortOrder.DURATION,
                onClick = { onSortChange(ProjectSortOrder.DURATION) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2-Column Responsive Grid or 1-Column List
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isGridView) 2 else 1),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = 90.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filteredAndSortedProjects, key = { it.id }) { project ->
                ProjectCard(
                    project = project,
                    onClick = { onOpenProject(project.id) },
                    onDelete = { onDeleteProject(project.id) },
                    onDuplicate = { onDuplicateProject(project) }
                )
            }
        }
    }
}

@Composable
private fun SortPill(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) MoshiPrimary else MoshiSurface)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            color = if (isSelected) Color.White else MoshiTextSecondary,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
