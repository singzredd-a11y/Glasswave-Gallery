package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.data.GallerySeedData
import com.example.model.GalleryUiState
import com.example.model.LibraryFilter
import com.example.model.PhotoEditPreset
import com.example.model.PhotoFormat
import com.example.model.PhotoItem
import com.example.model.PhotoSource
import com.example.ui.components.GlassIconButton
import com.example.ui.components.PhotoSourceImage
import com.example.ui.theme.GlassColors

@Composable
fun PhotosScreen(
    state: GalleryUiState,
    onToggleMenu: () -> Unit,
    onCloseMenu: () -> Unit,
    onToggleCompactGrid: () -> Unit,
    onToggleSelectionMode: () -> Unit,
    onAddPhotosClick: () -> Unit,
    onCreateAlbumClick: () -> Unit,
    onSelectFilter: (LibraryFilter) -> Unit,
    onPhotoClick: (PhotoItem) -> Unit,
    onBatchFavorite: () -> Unit,
    onBatchDelete: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photos = state.filteredLibraryPhotos
    val heroPhoto = state.photos.firstOrNull()
    val gridPhotos = if (heroPhoto != null) photos.filterNot { it.id == heroPhoto.id } else photos

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 128.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.eyebrow_library),
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassColors.TextEyebrow
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(R.string.title_photos),
                            style = MaterialTheme.typography.displayLarge,
                            color = GlassColors.TextPrimary
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassIconButton(
                            icon = Icons.Rounded.MoreHoriz,
                            contentDescription = "Library options",
                            active = state.libraryMenuOpen,
                            onClick = onToggleMenu,
                            modifier = Modifier.testTag("library_more_button")
                        )
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("profile_avatar_button")
                                .shadow(8.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color(0xFF31423E))
                                .border(1.dp, Color(0x99FFFFFF), CircleShape)
                                .clickable(onClick = onProfileClick)
                        ) {
                            PhotoSourceImage(
                                source = PhotoSource.Remote(GallerySeedData.PROFILE_AVATAR_URL),
                                contentDescription = "Profile",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(LibraryFilter.entries) { filter ->
                        val selected = state.libraryFilter == filter
                        Box(
                            modifier = Modifier
                                .testTag("filter_chip_${filter.name.lowercase()}")
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (selected) {
                                        Brush.linearGradient(
                                            listOf(Color(0x45FFFFFF), Color(0x14FFFFFF))
                                        )
                                    } else {
                                        Brush.linearGradient(
                                            listOf(Color(0x14FFFFFF), Color(0x0AFFFFFF))
                                        )
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) Color(0x40FFFFFF) else Color(0x17FFFFFF),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { onSelectFilter(filter) }
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = filter.label,
                                color = if (selected) Color.White else GlassColors.TextSubtle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (heroPhoto != null && heroPhoto.id !in state.deletedIds && heroPhoto.id !in state.hiddenIds) {
                item {
                    FeaturedMemoryCard(
                        photo = heroPhoto,
                        preset = state.photoPresets[heroPhoto.id],
                        onClick = { onPhotoClick(heroPhoto) },
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .testTag("featured_memory_card")
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.section_recent),
                            style = MaterialTheme.typography.titleLarge,
                            color = GlassColors.TextPrimary
                        )
                        val countLabel = if (state.photos.size > 8) {
                            "${2846 + state.photos.size - 8} photos, 128 videos"
                        } else {
                            "2,846 photos, 128 videos"
                        }
                        Text(
                            text = countLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassColors.TextMuted
                        )
                    }
                    Box(
                        modifier = Modifier
                            .testTag("recent_select_button")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleSelectionMode)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (state.isSelectionMode) {
                                stringResource(R.string.action_done)
                            } else {
                                stringResource(R.string.action_select)
                            },
                            color = GlassColors.AccentBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                AnimatedVisibility(
                    visible = state.isSelectionMode,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    SelectionActionBar(
                        selectedCount = state.selectedBatchIds.size,
                        onFavorite = onBatchFavorite,
                        onDelete = onBatchDelete,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                if (state.compactGrid) {
                    SquarePhotoGrid(
                        photos = gridPhotos,
                        presets = state.photoPresets,
                        selectionMode = state.isSelectionMode,
                        selectedIds = state.selectedBatchIds,
                        onPhotoClick = onPhotoClick,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                } else {
                    BentoPhotoGrid(
                        photos = gridPhotos,
                        presets = state.photoPresets,
                        selectionMode = state.isSelectionMode,
                        selectedIds = state.selectedBatchIds,
                        onPhotoClick = onPhotoClick,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }

        // Morphing Library Dropdown Menu
        AnimatedVisibility(
            visible = state.libraryMenuOpen,
            enter = fadeIn() + scaleIn(
                initialScale = 0.78f,
                transformOrigin = TransformOrigin(1f, 0f),
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut() + scaleOut(
                targetScale = 0.85f,
                transformOrigin = TransformOrigin(1f, 0f)
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 74.dp, end = 20.dp)
        ) {
            LibraryDropdownMenu(
                compactGrid = state.compactGrid,
                onViewOptions = onToggleCompactGrid,
                onSelectPhotos = {
                    onCloseMenu()
                    onToggleSelectionMode()
                },
                onAddPhotos = onAddPhotosClick,
                onCreateAlbum = onCreateAlbumClick
            )
        }
    }
}

@Composable
private fun FeaturedMemoryCard(
    photo: PhotoItem,
    preset: PhotoEditPreset?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(238.dp)
            .shadow(18.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .border(1.dp, Color(0x5CFFFFFF), RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
    ) {
        PhotoSourceImage(
            source = photo.source,
            contentDescription = photo.alt,
            preset = preset,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x28000000),
                        0.38f to Color.Transparent,
                        1.0f to Color(0xDC030606)
                    )
                )
        )
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0x99101919))
                .border(1.dp, Color(0x61FFFFFF), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = GlassColors.TextPrimary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = stringResource(R.string.featured_memory_tag),
                color = GlassColors.TextPrimary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp)
        ) {
            Text(
                text = stringResource(R.string.featured_memory_title),
                color = GlassColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp
            )
            Text(
                text = stringResource(R.string.featured_memory_subtitle),
                color = GlassColors.TextSecondary,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp
            )
        }
        Text(
            text = stringResource(R.string.featured_memory_count),
            color = GlassColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

@Composable
private fun SelectionActionBar(
    selectedCount: Int,
    onFavorite: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x16FFFFFF))
            .border(1.dp, GlassColors.GlassBorderSoft, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (selectedCount == 0) "Tap photos to select" else "$selectedCount selected",
            color = GlassColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassIconButton(
                icon = Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite selected",
                onClick = onFavorite,
                size = 40.dp
            )
            GlassIconButton(
                icon = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete selected",
                danger = true,
                onClick = onDelete,
                size = 40.dp
            )
        }
    }
}

@Composable
private fun BentoPhotoGrid(
    photos: List<PhotoItem>,
    presets: Map<Int, PhotoEditPreset>,
    selectionMode: Boolean,
    selectedIds: Set<Int>,
    onPhotoClick: (PhotoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val cellHeight = 118.dp
    val gap = 3.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        if (photos.isEmpty()) return@Column

        // First bento block matches CSS: cell-0 spans 2 rows on left, cell-1 & cell-2 stacked center/right,
        // cell-3 spans 2 columns on row 2 right!
        val p0 = photos.getOrNull(0)
        val p1 = photos.getOrNull(1)
        val p2 = photos.getOrNull(2)
        val p3 = photos.getOrNull(3)

        if (p0 != null && photos.size >= 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                // Left column: p0 spans 2 rows
                PhotoGridCell(
                    photo = p0,
                    preset = presets[p0.id],
                    selectionMode = selectionMode,
                    selected = p0.id in selectedIds,
                    onClick = { onPhotoClick(p0) },
                    modifier = Modifier
                        .weight(1f)
                        .height(cellHeight * 2 + gap)
                )
                // Right 2 columns: top has p1 & p2, bottom has p3 spanning 2 cols
                Column(
                    modifier = Modifier.weight(2f),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        if (p1 != null) {
                            PhotoGridCell(
                                photo = p1,
                                preset = presets[p1.id],
                                selectionMode = selectionMode,
                                selected = p1.id in selectedIds,
                                onClick = { onPhotoClick(p1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cellHeight)
                            )
                        }
                        if (p2 != null) {
                            PhotoGridCell(
                                photo = p2,
                                preset = presets[p2.id],
                                selectionMode = selectionMode,
                                selected = p2.id in selectedIds,
                                onClick = { onPhotoClick(p2) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cellHeight)
                            )
                        }
                    }
                    if (p3 != null) {
                        PhotoGridCell(
                            photo = p3,
                            preset = presets[p3.id],
                            selectionMode = selectionMode,
                            selected = p3.id in selectedIds,
                            onClick = { onPhotoClick(p3) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(cellHeight)
                        )
                    }
                }
            }
            val remaining = photos.drop(4)
            remaining.chunked(3).forEach { rowPhotos ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    rowPhotos.forEach { photo ->
                        PhotoGridCell(
                            photo = photo,
                            preset = presets[photo.id],
                            selectionMode = selectionMode,
                            selected = photo.id in selectedIds,
                            onClick = { onPhotoClick(photo) },
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                        )
                    }
                    repeat(3 - rowPhotos.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            SquarePhotoGrid(
                photos = photos,
                presets = presets,
                selectionMode = selectionMode,
                selectedIds = selectedIds,
                onPhotoClick = onPhotoClick
            )
        }
    }
}

@Composable
private fun SquarePhotoGrid(
    photos: List<PhotoItem>,
    presets: Map<Int, PhotoEditPreset>,
    selectionMode: Boolean,
    selectedIds: Set<Int>,
    onPhotoClick: (PhotoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = 3.dp
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        photos.chunked(3).forEach { rowPhotos ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                rowPhotos.forEach { photo ->
                    PhotoGridCell(
                        photo = photo,
                        preset = presets[photo.id],
                        selectionMode = selectionMode,
                        selected = photo.id in selectedIds,
                        onClick = { onPhotoClick(photo) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                }
                repeat(3 - rowPhotos.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun PhotoGridCell(
    photo: PhotoItem,
    preset: PhotoEditPreset?,
    selectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag("photo_cell_${photo.id}")
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF202426))
            .then(
                if (selected) Modifier.border(2.dp, GlassColors.AccentBlue, RoundedCornerShape(6.dp))
                else Modifier
            )
            .clickable(onClick = onClick)
    ) {
        PhotoSourceImage(
            source = photo.source,
            contentDescription = photo.alt,
            preset = preset,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (photo.videoDuration != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(GlassColors.BadgeBg)
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
                Text(
                    text = photo.videoDuration,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (photo.format == PhotoFormat.RAW || photo.format == PhotoFormat.PNG) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(GlassColors.BadgeBg)
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = photo.format.label,
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
        if (selectionMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (selected) GlassColors.AccentBlue else Color(0x66000000))
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = Color.Black,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryDropdownMenu(
    compactGrid: Boolean,
    onViewOptions: () -> Unit,
    onSelectPhotos: () -> Unit,
    onAddPhotos: () -> Unit,
    onCreateAlbum: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(214.dp)
            .shadow(24.dp, RoundedCornerShape(21.dp))
            .clip(RoundedCornerShape(21.dp))
            .background(
                Brush.linearGradient(
                    listOf(GlassColors.GlassMenuTop, GlassColors.GlassMenuBottom)
                )
            )
            .border(1.dp, GlassColors.GlassBorderSubtle, RoundedCornerShape(21.dp))
    ) {
        DropdownMenuRow(
            icon = Icons.Outlined.Tune,
            label = if (compactGrid) "Bento Grid" else stringResource(R.string.menu_view_options),
            showChevron = true,
            onClick = onViewOptions,
            modifier = Modifier.testTag("menu_view_options")
        )
        HorizontalDivider(color = Color(0x14FFFFFF))
        DropdownMenuRow(
            icon = Icons.Outlined.CheckCircle,
            label = stringResource(R.string.menu_select_photos),
            onClick = onSelectPhotos,
            modifier = Modifier.testTag("menu_select_photos")
        )
        HorizontalDivider(color = Color(0x14FFFFFF))
        DropdownMenuRow(
            icon = Icons.Outlined.AddAPhoto,
            label = stringResource(R.string.menu_add_photos),
            onClick = onAddPhotos,
            modifier = Modifier.testTag("menu_add_photos")
        )
        HorizontalDivider(color = Color(0x14FFFFFF))
        DropdownMenuRow(
            icon = Icons.Outlined.CreateNewFolder,
            label = stringResource(R.string.menu_create_album),
            onClick = onCreateAlbum,
            modifier = Modifier.testTag("menu_create_album")
        )
    }
}

@Composable
private fun DropdownMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showChevron: Boolean = false
) {
    Row(
        modifier = modifier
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
                tint = GlassColors.AccentBlueMenu,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = GlassColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = GlassColors.AccentBlueMenu,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
