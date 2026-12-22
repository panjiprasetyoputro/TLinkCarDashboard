package com.toyota.tlinkdashboard.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toyota.tlinkdashboard.data.model.AppCategory
import com.toyota.tlinkdashboard.data.model.InstalledApp
import com.toyota.tlinkdashboard.ui.theme.CoolwalkColors

@Composable
fun AppDrawerScreen(
    apps: List<InstalledApp>,
    isLoading: Boolean,
    floatingButtonEnabled: Boolean,
    onLaunchApp: (InstalledApp) -> Unit,
    onRefreshApps: () -> Unit,
    onToggleFloatingButton: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(AppCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(apps, selectedCategory, searchQuery) {
        apps.filter { app ->
            val matchCat = selectedCategory == AppCategory.ALL || app.category == selectedCategory
            val matchQuery = searchQuery.isBlank() ||
                app.label.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header: Judul + Pencarian + Refresh + Toggle Floating Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Semua Aplikasi",
                color = CoolwalkColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari aplikasi...", color = CoolwalkColors.TextTertiary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = CoolwalkColors.TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CoolwalkColors.CardSurface,
                    unfocusedContainerColor = CoolwalkColors.CardSurface,
                    focusedBorderColor = CoolwalkColors.AccentBlue,
                    unfocusedBorderColor = CoolwalkColors.CardBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (floatingButtonEnabled) CoolwalkColors.AccentGreenDim else CoolwalkColors.CardSurfaceElevated)
                    .border(
                        1.dp,
                        if (floatingButtonEnabled) CoolwalkColors.AccentGreen else CoolwalkColors.CardBorder,
                        RoundedCornerShape(16.dp)
                    )
                    .clickable(onClick = onToggleFloatingButton)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = if (floatingButtonEnabled) CoolwalkColors.AccentGreenBright else CoolwalkColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (floatingButtonEnabled) "Floating: ON" else "Floating: OFF",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CoolwalkColors.CardSurfaceElevated)
                    .border(1.dp, CoolwalkColors.CardBorder, RoundedCornerShape(16.dp))
                    .clickable(onClick = onRefreshApps),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Muat Ulang", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filter Kategori
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppCategory.entries.forEach { category ->
                val selected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) CoolwalkColors.AccentBlue else CoolwalkColors.CardSurface)
                        .border(1.dp, if (selected) CoolwalkColors.AccentBlue else CoolwalkColors.CardBorder, RoundedCornerShape(14.dp))
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category.label,
                        color = if (selected) Color.White else CoolwalkColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Grid 5 kolom ikon aplikasi besar
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CoolwalkColors.AccentBlue)
            }
        } else if (filteredApps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Tidak ada aplikasi ditemukan",
                    color = CoolwalkColors.TextSecondary,
                    fontSize = 16.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    AppGridItem(app = app, onClick = { onLaunchApp(app) })
                }
            }
        }
    }
}

@Composable
private fun AppGridItem(
    app: InstalledApp,
    onClick: () -> Unit
) {
    val iconBitmap = remember(app.packageName) {
        app.icon?.toBitmapSafely()
    }

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(CoolwalkColors.CardSurface)
            .border(1.dp, CoolwalkColors.CardBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap.asImageBitmap(),
                contentDescription = app.label,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Android,
                contentDescription = app.label,
                tint = CoolwalkColors.AccentGreen,
                modifier = Modifier.size(56.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = app.label,
            color = CoolwalkColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

private fun Drawable.toBitmapSafely(): Bitmap? {
    return runCatching {
        if (this is BitmapDrawable && bitmap != null) {
            return bitmap
        }
        val width = if (intrinsicWidth > 0) intrinsicWidth else 96
        val height = if (intrinsicHeight > 0) intrinsicHeight else 96
        val bmp = Bitmap.createBitmap(width.coerceAtMost(192), height.coerceAtMost(192), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bmp
    }.getOrNull()
}
