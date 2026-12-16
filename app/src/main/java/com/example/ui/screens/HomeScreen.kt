package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.example.data.TemplateEntity
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    projects: List<ProjectEntity>,
    templates: List<TemplateEntity>,
    onOpenProject: (String) -> Unit,
    onOpenTemplate: (TemplateEntity) -> Unit,
    onNewProjectClick: () -> Unit,
    onSeeAllProjects: () -> Unit,
    onBrowseTemplates: () -> Unit,
    onDeleteProject: (String) -> Unit,
    onToggleTemplateFavorite: (String, Boolean) -> Unit,
    onProfileClick: () -> Unit = {}
) {
    val continueProject = projects.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MoshiBackground)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Top Brand Header
        item {
            MoshiBrandHeader(
                onSearchClick = onSeeAllProjects,
                onNotificationsClick = {},
                onProfileClick = onProfileClick
            )
        }

        // Greeting and Headline
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Good evening, Marothekids",
                    color = MoshiTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "What will you animate today?",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // "+ New Project" High Emphasis Button
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = onNewProjectClick,
                    colors = ButtonDefaults.buttonColors(containerColor = MoshiPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("home_new_project_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New Project",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "New Project",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // "Continue editing" Section
        if (continueProject != null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Continue editing",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Open",
                            color = MoshiPrimaryVariant,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { onOpenProject(continueProject.id) }
                                .padding(4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Continue editing card matching screenshot 01
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MoshiSurface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenProject(continueProject.id) }
                            .testTag("continue_editing_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MotionThumbnail(
                                primaryColorHex = continueProject.primaryColorHex,
                                secondaryColorHex = continueProject.secondaryColorHex,
                                aspectRatioText = continueProject.aspectRatio,
                                modifier = Modifier
                                    .width(110.dp)
                                    .height(72.dp)
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = continueProject.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Edited 2 hours ago · 00:12",
                                    color = MoshiTextSecondary,
                                    fontSize = 12.sp
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Progress bar: 62% of the timeline
                                LinearProgressIndicator(
                                    progress = { 0.62f },
                                    color = MoshiPrimary,
                                    trackColor = MoshiSurfaceLight,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "62% of the timeline",
                                    color = MoshiTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // "Recent projects" Horizontal Carousel
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent projects",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "See all",
                        color = MoshiPrimaryVariant,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { onSeeAllProjects() }
                            .padding(4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(projects, key = { it.id }) { proj ->
                        ProjectCard(
                            project = proj,
                            onClick = { onOpenProject(proj.id) },
                            onDelete = { onDeleteProject(proj.id) },
                            onDuplicate = {},
                            modifier = Modifier.width(180.dp)
                        )
                    }
                }
            }
        }

        // "Featured templates" Horizontal Carousel
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Featured templates",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Browse",
                        color = MoshiPrimaryVariant,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { onBrowseTemplates() }
                            .padding(4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(templates, key = { it.id }) { tmpl ->
                        TemplateCard(
                            template = tmpl,
                            onClick = { onOpenTemplate(tmpl) },
                            onToggleFavorite = { onToggleTemplateFavorite(tmpl.id, tmpl.isFavorite) },
                            modifier = Modifier.width(220.dp)
                        )
                    }
                }
            }
        }
    }
}
