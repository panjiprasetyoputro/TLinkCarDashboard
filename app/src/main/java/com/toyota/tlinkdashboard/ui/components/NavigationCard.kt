package com.toyota.tlinkdashboard.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.toyota.tlinkdashboard.data.model.NavAppPreference
import com.toyota.tlinkdashboard.data.model.SpeedState
import com.toyota.tlinkdashboard.ui.theme.CoolwalkColors

@Composable
fun NavigationCard(
    homeDestination: String,
    workDestination: String,
    preferredNavApp: NavAppPreference,
    useLiveMapWebView: Boolean,
    speedState: SpeedState,
    onNavigateHome: () -> Unit,
    onNavigateWork: () -> Unit,
    onOpenSearch: () -> Unit,
    onToggleLiveMap: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(CoolwalkColors.CardSurface)
            .border(1.dp, CoolwalkColors.CardBorder, RoundedCornerShape(24.dp))
    ) {
        if (useLiveMapWebView) {
            LiveMapWebView(
                latitude = speedState.latitude ?: -6.2088,
                longitude = speedState.longitude ?: 106.8456,
                modifier = Modifier.fillMaxSize()
            )
            // Scrim agar tombol navigasi selalu jelas terbaca
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xAA0D1117),
                                Color.Transparent,
                                Color(0xDD121212)
                            )
                        )
                    )
            )
        } else {
            StylizedDarkMapCanvas(modifier = Modifier.fillMaxSize())
        }

        // Header status navigasi & tombol pengaturan / toggle WebView
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xCC1E1E1E))
                    .border(1.dp, CoolwalkColors.CardBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (speedState.isGpsActive) CoolwalkColors.AccentGreenBright else CoolwalkColors.AccentAmber)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Navigasi • ${preferredNavApp.label}",
                    color = CoolwalkColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (useLiveMapWebView) CoolwalkColors.AccentBlue else Color(0xCC262626))
                        .border(1.dp, CoolwalkColors.CardBorder, RoundedCornerShape(16.dp))
                        .clickable(onClick = onToggleLiveMap)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = "Mode Peta",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (useLiveMapWebView) "Peta Live" else "Peta Cepat",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xCC262626))
                        .border(1.dp, CoolwalkColors.CardBorder, RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Pengaturan",
                        tint = CoolwalkColors.TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        // Panel bawah: Tombol Navigasi Cepat (Rumah, Kantor, Cari Tujuan)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xEE121212), Color(0xFF121212))
                    )
                )
                .padding(16.dp)
        ) {
            Text(
                text = "Buka Navigasi Cepat",
                color = CoolwalkColors.TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NavQuickButton(
                    icon = Icons.Rounded.Home,
                    title = "Rumah",
                    subtitle = homeDestination,
                    accent = CoolwalkColors.AccentBlue,
                    onClick = onNavigateHome,
                    modifier = Modifier.weight(1f)
                )
                NavQuickButton(
                    icon = Icons.Rounded.Work,
                    title = "Kantor",
                    subtitle = workDestination,
                    accent = CoolwalkColors.AccentGreen,
                    onClick = onNavigateWork,
                    modifier = Modifier.weight(1f)
                )
                NavQuickButton(
                    icon = Icons.Rounded.Search,
                    title = "Cari",
                    subtitle = "Tujuan",
                    accent = CoolwalkColors.AccentAmber,
                    onClick = onOpenSearch,
                    modifier = Modifier.weight(0.85f)
                )
            }
        }
    }
}

@Composable
private fun NavQuickButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CoolwalkColors.CardSurfaceElevated)
            .border(1.dp, CoolwalkColors.CardBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = CoolwalkColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = CoolwalkColors.TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StylizedDarkMapCanvas(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(Color(0xFF101824), Color(0xFF141B26), Color(0xFF12161E))
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Grid jalan raya gelap bergaya Coolwalk Night Mode
            val roadColor = Color(0xFF222C3C)
            val secondaryRoad = Color(0xFF1A2230)

            for (i in 1..6) {
                val y = h * (i / 7f)
                drawLine(secondaryRoad, Offset(0f, y), Offset(w, y + 18f), strokeWidth = 6f)
            }
            for (i in 1..7) {
                val x = w * (i / 8f)
                drawLine(secondaryRoad, Offset(x, 0f), Offset(x - 24f, h), strokeWidth = 6f)
            }

            // Jalan arteri utama
            drawLine(roadColor, Offset(0f, h * 0.62f), Offset(w, h * 0.30f), strokeWidth = 20f)
            drawLine(roadColor, Offset(w * 0.25f, 0f), Offset(w * 0.72f, h), strokeWidth = 18f)

            // Garis rute aktif biru menyala
            val routePath = Path().apply {
                moveTo(w * 0.18f, h * 0.72f)
                cubicTo(w * 0.32f, h * 0.56f, w * 0.38f, h * 0.42f, w * 0.52f, h * 0.44f)
                cubicTo(w * 0.66f, h * 0.46f, w * 0.72f, h * 0.31f, w * 0.84f, h * 0.24f)
            }

            drawPath(
                path = routePath,
                color = CoolwalkColors.AccentBlue.copy(alpha = 0.28f),
                style = Stroke(width = 28f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = routePath,
                color = CoolwalkColors.AccentBlue,
                style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Marker posisi mobil (panah/lingkaran biru terang)
            val carPos = Offset(w * 0.52f, h * 0.44f)
            drawCircle(
                color = CoolwalkColors.AccentBlue.copy(alpha = 0.22f),
                radius = 44f,
                center = carPos
            )
            drawCircle(
                color = Color.White,
                radius = 18f,
                center = carPos
            )
            drawCircle(
                color = CoolwalkColors.AccentBlue,
                radius = 13f,
                center = carPos
            )

            // Marker tujuan (hijau)
            val destPos = Offset(w * 0.84f, h * 0.24f)
            drawCircle(
                color = CoolwalkColors.AccentGreenBright.copy(alpha = 0.25f),
                radius = 28f,
                center = destPos
            )
            drawCircle(
                color = CoolwalkColors.AccentGreenBright,
                radius = 10f,
                center = destPos
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LiveMapWebView(
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier
) {
    val mapUrl = "https://www.openstreetmap.org/export/embed.html?bbox=${longitude - 0.02}%2C${latitude - 0.012}%2C${longitude + 0.02}%2C${latitude + 0.012}&layer=mapnik&marker=$latitude%2C$longitude"
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = WebViewClient()
                loadUrl(mapUrl)
            }
        },
        update = { webView ->
            if (webView.url != mapUrl) {
                webView.loadUrl(mapUrl)
            }
        },
        modifier = modifier
    )
}
