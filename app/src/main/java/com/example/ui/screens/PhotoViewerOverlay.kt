package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PhotoEditPreset
import com.example.model.PhotoItem
import com.example.ui.components.GlassIconButton
import com.example.ui.components.PhotoSourceImage
import com.example.ui.theme.GlassColors

@Composable
fun PhotoViewerOverlay(
    photo: PhotoItem,
    isFavorite: Boolean,
    activePreset: PhotoEditPreset,
    moreOpen: Boolean,
    editOpen: Boolean,
    onClose: () -> Unit,
    onToggleMore: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleEdit: () -> Unit,
    onSelectPreset: (PhotoEditPreset) -> Unit,
    onShare: () -> Unit,
    onRequestDelete: () -> Unit,
    onCopyPhoto: () -> Unit,
    onMoveToAlbum: () -> Unit,
    onUseAsWallpaper: () -> Unit,
    onHidePhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        if (moreOpen) onToggleMore() else onClose()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlassColors.ViewerBg)
    ) {
        // Blurred atmospheric photo backdrop
        PhotoSourceImage(
            source = photo.source,
            contentDescription = null,
            preset = activePreset,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f)
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(55.dp)
                    else Modifier
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xCF050607),
                        0.22f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.0f to Color(0xEC050607)
                    )
                )
        )

        // Centered photo canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 74.dp, bottom = 152.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                PhotoSourceImage(
                    source = photo.source,
                    contentDescription = photo.alt,
                    preset = activePreset,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(GlassColors.BadgeBg)
                        .border(1.dp, Color(0x4DFFFFFF), RoundedCornerShape(7.dp))
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = photo.format.label,
                        color = GlassColors.TextPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }

        // Top viewer bar
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close viewer",
                onClick = onClose,
                modifier = Modifier.testTag("viewer_close_button")
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = photo.date.substringBefore(","),
                    color = GlassColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = photo.date,
                    color = Color(0xFFA3A9AC),
                    fontSize = 10.sp
                )
            }
            GlassIconButton(
                icon = Icons.Rounded.MoreHoriz,
                contentDescription = "Photo actions",
                active = moreOpen,
                onClick = onToggleMore,
                modifier = Modifier.testTag("viewer_more_button")
            )
        }

        // Bottom metadata & action bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = editOpen,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(PhotoEditPreset.entries) { preset ->
                        val selected = preset == activePreset
                        Box(
                            modifier = Modifier
                                .testTag("edit_preset_${preset.name.lowercase()}")
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) Color(0x4571B8FF) else Color(0x22FFFFFF)
                                )
                                .border(
                                    1.dp,
                                    if (selected) GlassColors.AccentBlue else Color(0x28FFFFFF),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectPreset(preset) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = preset.label,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = photo.place,
                    color = GlassColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${photo.format.label} • ${photo.resolutionText}",
                    color = Color(0xFF969DA1),
                    fontSize = 10.sp
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(
                    icon = Icons.Outlined.IosShare,
                    contentDescription = "Share photo",
                    onClick = onShare,
                    modifier = Modifier.testTag("viewer_share_button")
                )
                GlassIconButton(
                    icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite photo",
                    active = isFavorite,
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("viewer_favorite_button")
                )
                GlassIconButton(
                    icon = Icons.Outlined.Tune,
                    contentDescription = "Edit photo",
                    label = stringResource(R.string.viewer_edit),
                    active = editOpen,
                    onClick = onToggleEdit,
                    modifier = Modifier.testTag("viewer_edit_button")
                )
                GlassIconButton(
                    icon = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete photo",
                    danger = true,
                    onClick = onRequestDelete,
                    modifier = Modifier.testTag("viewer_delete_button")
                )
            }
        }

        // Morphing More Menu
        AnimatedVisibility(
            visible = moreOpen,
            enter = fadeIn() + scaleIn(
                initialScale = 0.72f,
                transformOrigin = TransformOrigin(1f, 0f),
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut() + scaleOut(
                targetScale = 0.8f,
                transformOrigin = TransformOrigin(1f, 0f)
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 68.dp, end = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(226.dp)
                    .shadow(24.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(GlassColors.GlassModalTop, GlassColors.GlassModalBottom)
                        )
                    )
                    .border(1.dp, GlassColors.GlassBorderSubtle, RoundedCornerShape(22.dp))
            ) {
                ViewerMenuItem(
                    icon = Icons.Outlined.ContentCopy,
                    label = stringResource(R.string.viewer_copy_photo),
                    trailingText = "⌘C",
                    onClick = onCopyPhoto
                )
                HorizontalDivider(color = Color(0x14FFFFFF))
                ViewerMenuItem(
                    icon = Icons.Outlined.Folder,
                    label = stringResource(R.string.viewer_move_album),
                    showChevron = true,
                    onClick = onMoveToAlbum
                )
                HorizontalDivider(color = Color(0x14FFFFFF))
                ViewerMenuItem(
                    icon = Icons.Outlined.Wallpaper,
                    label = stringResource(R.string.viewer_use_wallpaper),
                    onClick = onUseAsWallpaper
                )
                HorizontalDivider(color = Color(0x14FFFFFF))
                ViewerMenuItem(
                    icon = Icons.Outlined.VisibilityOff,
                    label = stringResource(R.string.viewer_hide_photo),
                    onClick = onHidePhoto
                )
                HorizontalDivider(color = Color(0x14FFFFFF))
                ViewerMenuItem(
                    icon = Icons.Outlined.Delete,
                    label = stringResource(R.string.viewer_delete_photo),
                    danger = true,
                    onClick = onRequestDelete
                )
            }
        }
    }
}

@Composable
private fun ViewerMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    trailingText: String? = null,
    showChevron: Boolean = false,
    danger: Boolean = false
) {
    val tint = if (danger) GlassColors.DangerRed else GlassColors.TextPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = tint,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        when {
            trailingText != null -> Text(
                text = trailingText,
                color = GlassColors.TextMuted,
                fontSize = 11.sp
            )
            showChevron -> Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = GlassColors.TextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
