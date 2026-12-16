package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.KeyboardArrowDown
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
import com.example.data.AssetEntity
import com.example.ui.components.AssetCard
import com.example.ui.theme.*

@Composable
fun AssetsScreen(
    assets: List<AssetEntity>,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onAssetClick: (AssetEntity) -> Unit,
    onImportAsset: (String, String, String) -> Unit
) {
    val categories = listOf("All", "Shapes", "Graphics", "SFX & Audio", "Overlays & FX", "Lower Thirds", "Stickers")
    var showCategoryMenu by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Imported Asset"
            onImportAsset(fileName, selectedCategory, uri.toString())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MoshiBackground)
            .statusBarsPadding()
            .testTag("assets_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header: "Shapes · 412 items" matching screenshot 06
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showCategoryMenu = true }
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = "$selectedCategory · ${assets.size} items",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Select Category",
                            tint = MoshiTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = { showCategoryMenu = false },
                        containerColor = MoshiSurfaceElevated
                    ) {
                        for (cat in categories) {
                            DropdownMenuItem(
                                text = { Text(cat, color = Color.White) },
                                onClick = {
                                    onCategoryChange(cat)
                                    showCategoryMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // Category selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (cat in categories) {
                    val isSelected = selectedCategory == cat
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) MoshiPrimary else MoshiSurface)
                            .clickable { onCategoryChange(cat) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.White else MoshiTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3-Column Asset Grid matching screenshot 06
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(assets, key = { it.id }) { asset ->
                    AssetCard(
                        asset = asset,
                        onClick = { onAssetClick(asset) },
                        onToggleFavorite = { onToggleFavorite(asset.id, asset.isFavorite) }
                    )
                }
            }
        }

        // Floating Action Button: "+ Import" matching screenshot 06
        Button(
            onClick = {
                filePickerLauncher.launch(arrayOf("*/*"))
            },
            colors = ButtonDefaults.buttonColors(containerColor = MoshiPrimary),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 90.dp)
                .height(48.dp)
                .testTag("assets_import_fab")
        ) {
            Icon(
                imageVector = Icons.Default.FileDownload,
                contentDescription = "Import",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Import",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
