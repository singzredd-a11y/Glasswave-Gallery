package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GallerySeedData
import com.example.model.AlbumFolder
import com.example.model.GalleryUiState
import com.example.model.PhotoEditPreset
import com.example.model.PhotoItem
import com.example.ui.components.GlassIconButton
import com.example.ui.components.PhotoSourceImage
import com.example.ui.theme.GlassColors
import com.example.ui.theme.PlusJakartaSansFamily

@Composable
fun ForYouScreen(
    state: GalleryUiState,
    onPhotoClick: (PhotoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = state.visiblePhotos
    val storyPhoto = visible.find { it.id == 4 } ?: visible.firstOrNull()
    val momentPhotos = visible.filter { it.id in listOf(5, 6, 7) }.ifEmpty { visible.take(3) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 128.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 16.dp)) {
                Text(
                    text = stringResource(R.string.eyebrow_curated),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassColors.TextEyebrow
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.title_memories),
                    style = MaterialTheme.typography.displayLarge,
                    color = GlassColors.TextPrimary
                )
            }
        }

        if (storyPhoto != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(450.dp)
                        .testTag("memory_story_card")
                        .shadow(20.dp, RoundedCornerShape(30.dp))
                        .clip(RoundedCornerShape(30.dp))
                        .clickable { onPhotoClick(storyPhoto) }
                ) {
                    PhotoSourceImage(
                        source = storyPhoto.source,
                        contentDescription = storyPhoto.alt,
                        preset = state.photoPresets[storyPhoto.id],
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color(0x28000000),
                                    0.4f to Color.Transparent,
                                    1.0f to Color(0xDC030606)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(22.dp)
                    ) {
                        Text(
                            text = "ONE YEAR AGO",
                            color = GlassColors.TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Into the quiet",
                            style = MaterialTheme.typography.headlineMedium,
                            color = GlassColors.TextPrimary
                        )
                        Text(
                            text = storyPhoto.place,
                            color = Color(0xFFD8DCDA),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Featured moments",
                style = MaterialTheme.typography.titleMedium,
                color = GlassColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                momentPhotos.forEach { photo ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("featured_moment_${photo.id}")
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onPhotoClick(photo) }
                    ) {
                        PhotoSourceImage(
                            source = photo.source,
                            contentDescription = photo.alt,
                            preset = state.photoPresets[photo.id],
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Text(
                            text = photo.place.substringBefore(","),
                            color = GlassColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AlbumsScreen(
    state: GalleryUiState,
    onOpenAlbum: (String) -> Unit,
    onOpenHidden: () -> Unit,
    onOpenDeleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 128.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 16.dp)) {
                Text(
                    text = stringResource(R.string.eyebrow_on_device),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassColors.TextEyebrow
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.title_collections),
                    style = MaterialTheme.typography.displayLarge,
                    color = GlassColors.TextPrimary
                )
            }
        }

        item {
            Text(
                text = "Local folders",
                style = MaterialTheme.typography.titleMedium,
                color = GlassColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
            )
        }

        val albumRows = state.albums.chunked(2)
        items(albumRows.size) { rowIndex ->
            val rowAlbums = albumRows[rowIndex]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowAlbums.forEach { album ->
                    val dynamicCount = album.baseCount +
                        state.visiblePhotos.count { it.albumId == album.id && it.id >= 100 }
                    AlbumFolderCard(
                        album = album,
                        countText = if (dynamicCount == 1) "1 item" else "${"%,d".format(dynamicCount)} items",
                        onClick = { onOpenAlbum(album.id) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("album_card_${album.id}")
                    )
                }
                if (rowAlbums.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Utilities",
                style = MaterialTheme.typography.titleMedium,
                color = GlassColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0x0FFFFFFF))
                    .border(1.dp, Color(0x1EFFFFFF), RoundedCornerShape(22.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("utility_hidden_button")
                        .clickable(onClick = onOpenHidden)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassColors.UtilityPurpleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = GlassColors.UtilityPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.title_hidden_folder),
                            color = GlassColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (state.hiddenIds.isEmpty()) "Fingerprint or password required"
                            else "${state.hiddenIds.size} hidden • Fingerprint or password required",
                            color = GlassColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = GlassColors.TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                HorizontalDivider(color = Color(0x14FFFFFF))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("utility_deleted_button")
                        .clickable(onClick = onOpenDeleted)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassColors.UtilityBlueBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = GlassColors.AccentBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.title_recently_deleted),
                            color = GlassColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${state.deletedIds.size} items",
                            color = GlassColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = GlassColors.TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumFolderCard(
    album: AlbumFolder,
    countText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.18f)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(18.dp))
        ) {
            PhotoSourceImage(
                source = album.coverSource,
                contentDescription = album.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.45f to Color.Transparent,
                            1.0f to Color(0x99000000)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(9.dp)
                    .size(width = 28.dp, height = 24.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x38FFFFFF))
                    .border(1.dp, Color(0x45FFFFFF), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Folder,
                    contentDescription = null,
                    tint = Color(0xFFDDECFF),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = album.title,
            color = GlassColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 3.dp)
        )
        Text(
            text = countText,
            color = GlassColors.TextMuted,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 3.dp)
        )
    }
}

@Composable
fun SearchScreen(
    state: GalleryUiState,
    onQueryChange: (String) -> Unit,
    onPhotoClick: (PhotoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val results = state.searchResults

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 128.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 16.dp)) {
                Text(
                    text = stringResource(R.string.eyebrow_discover),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassColors.TextEyebrow
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.title_search),
                    style = MaterialTheme.typography.displayLarge,
                    color = GlassColors.TextPrimary
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x14FFFFFF))
                    .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = Color(0xFF8E969A),
                    modifier = Modifier.size(19.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (state.searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            color = Color(0xFF777F83),
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = state.searchQuery,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        cursorBrush = SolidColor(GlassColors.AccentBlue),
                        textStyle = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            color = Color.White,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input_field")
                    )
                }
                if (state.searchQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { onQueryChange("") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = GlassColors.TextEyebrow,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = if (state.searchQuery.isNotBlank()) "Results for “${state.searchQuery}”" else "Browse by category",
                style = MaterialTheme.typography.titleMedium,
                color = GlassColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
            )
        }

        if (state.searchQuery.isBlank()) {
            val categoryRows = GallerySeedData.searchCategories.chunked(2)
            items(categoryRows.size) { rowIndex ->
                val row = categoryRows[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { category ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(180.dp)
                                .testTag("search_category_${category.title.lowercase()}")
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    val match = state.visiblePhotos.find {
                                        it.category.equals(category.matchCategory, ignoreCase = true)
                                    } ?: state.visiblePhotos.firstOrNull()
                                    if (match != null) onPhotoClick(match)
                                }
                        ) {
                            PhotoSourceImage(
                                source = category.coverSource,
                                contentDescription = category.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.5f to Color.Transparent,
                                            1.0f to Color(0xBF000000)
                                        )
                                    )
                            )
                            Text(
                                text = category.title,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            )
                        }
                    }
                }
            }
        } else if (results.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = GlassColors.TextMuted,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No matching photos",
                        color = GlassColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Try searching Big Sur, RAW, Alps, or People.",
                        color = GlassColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            val resultRows = results.chunked(3)
            items(resultRows.size) { rowIndex ->
                val row = resultRows[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    row.forEach { photo ->
                        PhotoGridCell(
                            photo = photo,
                            preset = state.photoPresets[photo.id],
                            selectionMode = false,
                            selected = false,
                            onClick = { onPhotoClick(photo) },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        )
                    }
                    repeat(3 - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun DeletedScreen(
    state: GalleryUiState,
    onBack: () -> Unit,
    onRestore: (Int) -> Unit,
    onPermanentlyDelete: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val deletedPhotos = state.deletedPhotos
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        SubScreenBackHeader(
            backLabel = "Albums",
            title = stringResource(R.string.title_recently_deleted),
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0x11FFFFFF))
                .border(1.dp, Color(0x1CFFFFFF), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = null,
                tint = Color(0xFFB9BEC0),
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = stringResource(R.string.deleted_banner_info),
                color = Color(0xFFB9BEC0),
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (deletedPhotos.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 110.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0x12FFFFFF))
                        .border(1.dp, Color(0x1AFFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = GlassColors.TextMuted,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.deleted_empty_title),
                    color = Color(0xFFE7EAEB),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.deleted_empty_subtitle),
                    color = GlassColors.TextMuted,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                val rows = deletedPhotos.chunked(3)
                items(rows.size) { rowIndex ->
                    val row = rows[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        row.forEach { photo ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF202426))
                            ) {
                                PhotoSourceImage(
                                    source = photo.source,
                                    contentDescription = photo.alt,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(5.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(GlassColors.BadgeBg)
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "29 days",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xB3000000))
                                            .clickable { onRestore(photo.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.RestoreFromTrash,
                                            contentDescription = "Restore photo",
                                            tint = GlassColors.AccentBlue,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xB3000000))
                                            .clickable { onPermanentlyDelete(photo.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteForever,
                                            contentDescription = "Permanently delete",
                                            tint = GlassColors.DangerRed,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HiddenVaultScreen(
    state: GalleryUiState,
    onBack: () -> Unit,
    onPhotoClick: (PhotoItem) -> Unit,
    onUnhide: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val hiddenPhotos = state.hiddenPhotos
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        SubScreenBackHeader(
            backLabel = "Albums",
            title = stringResource(R.string.title_hidden_folder),
            onBack = onBack
        )

        if (hiddenPhotos.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 120.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(GlassColors.UtilityPurpleBg)
                        .border(1.dp, Color(0x33A98DFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = GlassColors.UtilityPurple,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Hidden Photos",
                    color = Color(0xFFE7EAEB),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Use Hide Photo in the viewer menu to protect photos here.",
                    color = GlassColors.TextMuted,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                val rows = hiddenPhotos.chunked(3)
                items(rows.size) { rowIndex ->
                    val row = rows[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        row.forEach { photo ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onPhotoClick(photo) }
                            ) {
                                PhotoSourceImage(
                                    source = photo.source,
                                    contentDescription = photo.alt,
                                    preset = state.photoPresets[photo.id],
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xB3000000))
                                        .clickable { onUnhide(photo.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Visibility,
                                        contentDescription = "Unhide photo",
                                        tint = GlassColors.AccentBlue,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlbumDetailScreen(
    state: GalleryUiState,
    onBack: () -> Unit,
    onPhotoClick: (PhotoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val album = state.albums.find { it.id == state.selectedAlbumId }
    val albumPhotos = state.visiblePhotos.filter { it.albumId == state.selectedAlbumId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        SubScreenBackHeader(
            backLabel = "Albums",
            title = album?.title ?: "Album",
            onBack = onBack
        )

        if (albumPhotos.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 120.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Folder,
                    contentDescription = null,
                    tint = GlassColors.TextMuted,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No Photos Yet",
                    color = GlassColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Move photos to this album from the photo viewer menu.",
                    color = GlassColors.TextMuted,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                val rows = albumPhotos.chunked(3)
                items(rows.size) { rowIndex ->
                    val row = rows[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        row.forEach { photo ->
                            PhotoGridCell(
                                photo = photo,
                                preset = state.photoPresets[photo.id],
                                selectionMode = false,
                                selected = false,
                                onClick = { onPhotoClick(photo) },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubScreenBackHeader(
    backLabel: String,
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .width(96.dp)
                .testTag("subscreen_back_button")
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onBack)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Back to $backLabel",
                tint = GlassColors.AccentBlue,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = backLabel,
                color = GlassColors.AccentBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = title,
            color = GlassColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(96.dp))
    }
}
