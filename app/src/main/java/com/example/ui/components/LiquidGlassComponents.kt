package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.GalleryTab
import com.example.model.PhotoEditPreset
import com.example.model.PhotoSource
import com.example.ui.theme.GlassColors

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        GlassColors.StageTop,
                        GlassColors.StageMid,
                        GlassColors.StageBottom
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 2200f)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GlassColors.AmbientTeal.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.04f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.12f, size.height * 0.04f),
                radius = size.width * 0.65f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GlassColors.AmbientAmber.copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.92f),
                    radius = size.width * 0.6f
                ),
                center = Offset(size.width * 0.92f, size.height * 0.92f),
                radius = size.width * 0.6f
            )
        }
        content()
    }
}

fun presetColorFilter(preset: PhotoEditPreset?): ColorFilter? {
    return when (preset) {
        null, PhotoEditPreset.ORIGINAL -> null
        PhotoEditPreset.VIVID -> {
            val matrix = ColorMatrix().apply { setToSaturation(1.38f) }
            ColorFilter.colorMatrix(matrix)
        }
        PhotoEditPreset.WARM -> {
            val matrix = ColorMatrix(
                floatArrayOf(
                    1.14f, 0f, 0f, 0f, 10f,
                    0f, 1.03f, 0f, 0f, 4f,
                    0f, 0f, 0.86f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            ColorFilter.colorMatrix(matrix)
        }
        PhotoEditPreset.NOIR -> {
            val matrix = ColorMatrix().apply { setToSaturation(0f) }
            ColorFilter.colorMatrix(matrix)
        }
        PhotoEditPreset.COOL -> {
            val matrix = ColorMatrix(
                floatArrayOf(
                    0.90f, 0f, 0f, 0f, -4f,
                    0f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 1.16f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            ColorFilter.colorMatrix(matrix)
        }
    }
}

@Composable
fun PhotoSourceImage(
    source: PhotoSource,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    preset: PhotoEditPreset? = null
) {
    val colorFilter = remember(preset) { presetColorFilter(preset) }
    when (source) {
        is PhotoSource.Drawable -> {
            Image(
                painter = painterResource(id = source.resId),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale,
                colorFilter = colorFilter
            )
        }
        is PhotoSource.Remote -> {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(source.url)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale,
                colorFilter = colorFilter
            )
        }
        is PhotoSource.LocalUri -> {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(Uri.parse(source.uriString))
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale,
                colorFilter = colorFilter
            )
        }
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    active: Boolean = false,
    danger: Boolean = false,
    size: Dp = 44.dp
) {
    val width by animateDpAsState(
        targetValue = if (label != null) 88.dp else size,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glass_btn_width"
    )
    val shape = if (label != null) RoundedCornerShape(22.dp) else CircleShape
    val tint by animateColorAsState(
        targetValue = when {
            danger -> GlassColors.DangerRed
            active -> GlassColors.FavoritePink
            else -> GlassColors.TextPrimary
        },
        label = "glass_btn_tint"
    )
    val bgBrush = if (active) {
        Brush.linearGradient(
            listOf(GlassColors.FavoritePinkTint, Color(0x18FF6C8B))
        )
    } else {
        Brush.linearGradient(
            listOf(GlassColors.GlassSurfaceBright, Color(0x12FFFFFF))
        )
    }

    Box(
        modifier = modifier
            .size(width = width, height = size)
            .shadow(elevation = 8.dp, shape = shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(GlassColors.GlassSpecularTop, Color(0x18FFFFFF)),
                    start = Offset.Zero,
                    end = Offset(120f, 120f)
                ),
                shape = shape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = if (label != null) 12.dp else 0.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
            if (label != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    color = tint,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun FloatingLiquidNav(
    activeTab: GalleryTab,
    onSelectTab: (GalleryTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left 3-tab frosted glass capsule
        Row(
            modifier = Modifier
                .weight(1f)
                .height(60.dp)
                .shadow(16.dp, RoundedCornerShape(999.dp))
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xD91E2628),
                            Color(0xE00C1315)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            GlassColors.GlassSpecularTop.copy(alpha = 0.45f),
                            GlassColors.GlassBorderSoft
                        )
                    ),
                    shape = RoundedCornerShape(999.dp)
                )
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavCapsuleTab(
                label = stringResource(R.string.nav_library),
                selectedIcon = Icons.Rounded.PhotoLibrary,
                unselectedIcon = Icons.Outlined.PhotoLibrary,
                selected = activeTab == GalleryTab.PHOTOS,
                onClick = { onSelectTab(GalleryTab.PHOTOS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_photos")
            )
            NavCapsuleTab(
                label = stringResource(R.string.nav_memories),
                selectedIcon = Icons.Rounded.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome,
                selected = activeTab == GalleryTab.FOR_YOU,
                onClick = { onSelectTab(GalleryTab.FOR_YOU) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_memories")
            )
            NavCapsuleTab(
                label = stringResource(R.string.nav_collections),
                selectedIcon = Icons.Rounded.Folder,
                unselectedIcon = Icons.Outlined.Folder,
                selected = activeTab == GalleryTab.ALBUMS,
                onClick = { onSelectTab(GalleryTab.ALBUMS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_albums")
            )
        }

        // Right detached Search orb
        val searchSelected = activeTab == GalleryTab.SEARCH
        val orbTint by animateColorAsState(
            targetValue = if (searchSelected) GlassColors.AccentBlueOrb else GlassColors.TextPrimary,
            label = "search_orb_tint"
        )
        Box(
            modifier = Modifier
                .size(60.dp)
                .testTag("nav_tab_search")
                .shadow(16.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        if (searchSelected) {
                            listOf(Color(0xE025333A), Color(0xE60B1418))
                        } else {
                            listOf(Color(0xD91E2628), Color(0xE00C1315))
                        }
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            GlassColors.GlassSpecularTop.copy(alpha = 0.48f),
                            GlassColors.GlassBorderSoft
                        )
                    ),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = GlassColors.AccentBlueBright),
                    onClick = { onSelectTab(GalleryTab.SEARCH) }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (searchSelected) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x18FFFFFF))
                        .border(1.dp, Color(0x48FFFFFF), CircleShape)
                )
            }
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.nav_search),
                tint = orbTint,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun NavCapsuleTab(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) GlassColors.AccentBlueBright else Color(0xFF91999D),
        label = "nav_tab_color"
    )
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(999.dp))
            .then(
                if (selected) {
                    Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0x30FFFFFF), Color(0x12FFFFFF), Color(0x1080C9FF))
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color(0x66FFFFFF), Color(0x14FFFFFF))
                            ),
                            shape = RoundedCornerShape(999.dp)
                        )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = GlassColors.AccentBlueBright),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = contentColor,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GlassStatusBanner(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        if (message != null) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .shadow(14.dp, RoundedCornerShape(999.dp))
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(GlassColors.GlassMenuTop, GlassColors.GlassMenuBottom)
                        )
                    )
                    .border(1.dp, GlassColors.GlassBorderSubtle, RoundedCornerShape(999.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message,
                    color = GlassColors.TextPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
