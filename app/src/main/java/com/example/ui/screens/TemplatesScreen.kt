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
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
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
import com.example.data.TemplateEntity
import com.example.ui.components.TemplateCard
import com.example.ui.theme.*
import com.example.viewmodel.TemplateFilterTab

@Composable
fun TemplatesScreen(
    templates: List<TemplateEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    activeTab: TemplateFilterTab,
    onTabSelect: (TemplateFilterTab) -> Unit,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit,
    onOpenTemplate: (TemplateEntity) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit
) {
    val categories = listOf(
        "All",
        "YouTube Intros",
        "Documentary",
        "Cinematic Titles",
        "Kinetic Typography",
        "Commercial Ads",
        "Social Media",
        "Lower Thirds",
        "Logo Reveals"
    )

    val filteredTemplates = remember(templates, searchQuery, activeTab, selectedCategory) {
        templates.filter { tmpl ->
            val matchesSearch = searchQuery.isBlank() || tmpl.title.contains(searchQuery, ignoreCase = true) || tmpl.category.contains(searchQuery, ignoreCase = true)
            val matchesTab = when (activeTab) {
                TemplateFilterTab.ALL -> true
                TemplateFilterTab.FAVORITES -> tmpl.isFavorite
                TemplateFilterTab.RECENTLY_VIEWED -> true
            }
            val matchesCategory = selectedCategory == "All" || tmpl.category.equals(selectedCategory, ignoreCase = true)
            matchesSearch && matchesTab && matchesCategory
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MoshiBackground)
            .statusBarsPadding()
            .testTag("templates_screen")
    ) {
        // Screen Header matching screenshot 02
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Templates",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { /* Sort */ },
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

                IconButton(
                    onClick = { /* Filter */ },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MoshiSurfaceElevated)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filter",
                        tint = MoshiTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Search Input matching screenshot 02: "Search 1,200+ templates"
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search 1,200+ templates", color = MoshiTextMuted, fontSize = 14.sp) },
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
                .testTag("templates_search_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Filter Tabs: "All templates", "Favorites", "Recently viewed"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterTabButton(
                text = "All templates",
                isSelected = activeTab == TemplateFilterTab.ALL,
                onClick = { onTabSelect(TemplateFilterTab.ALL) }
            )
            FilterTabButton(
                text = "Favorites",
                isSelected = activeTab == TemplateFilterTab.FAVORITES,
                onClick = { onTabSelect(TemplateFilterTab.FAVORITES) }
            )
            FilterTabButton(
                text = "Recently viewed",
                isSelected = activeTab == TemplateFilterTab.RECENTLY_VIEWED,
                onClick = { onTabSelect(TemplateFilterTab.RECENTLY_VIEWED) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Category Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (category in categories) {
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { onCategorySelect(category) },
                    label = {
                        Text(
                            text = category,
                            fontSize = 13.sp,
                            color = if (isSelected) Color.White else MoshiTextSecondary
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MoshiSurface,
                        selectedContainerColor = MoshiPrimary,
                        labelColor = MoshiTextSecondary,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(20.dp),
                    border = null
                )
            }
        }

        // Stats row: "17 templates", "Sort: Popular"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filteredTemplates.size} templates",
                color = MoshiTextMuted,
                fontSize = 13.sp
            )
            Text(
                text = "Sort: Popular",
                color = MoshiTextMuted,
                fontSize = 13.sp
            )
        }

        // 2-Column Responsive Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = 90.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filteredTemplates, key = { it.id }) { template ->
                TemplateCard(
                    template = template,
                    onClick = { onOpenTemplate(template) },
                    onToggleFavorite = { onToggleFavorite(template.id, template.isFavorite) }
                )
            }
        }
    }
}

@Composable
private fun FilterTabButton(
    text: String,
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
            text = text,
            color = if (isSelected) Color.White else MoshiTextSecondary,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
