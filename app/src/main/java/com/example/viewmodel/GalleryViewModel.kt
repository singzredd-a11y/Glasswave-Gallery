package com.example.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.data.GallerySeedData
import com.example.model.AlbumFolder
import com.example.model.GalleryTab
import com.example.model.GalleryUiState
import com.example.model.LibraryFilter
import com.example.model.PhotoEditPreset
import com.example.model.PhotoFormat
import com.example.model.PhotoItem
import com.example.model.PhotoSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GalleryViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(
        GalleryUiState(
            photos = GallerySeedData.initialPhotos,
            albums = GallerySeedData.initialAlbums
        )
    )
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    private var nextId = 100

    fun selectTab(tab: GalleryTab) {
        _uiState.update { state ->
            state.copy(
                previousTab = if (state.activeTab != GalleryTab.DELETED && state.activeTab != GalleryTab.HIDDEN && state.activeTab != GalleryTab.ALBUM_DETAIL) {
                    state.activeTab
                } else {
                    state.previousTab
                },
                activeTab = tab,
                libraryMenuOpen = false,
                isSelectionMode = false,
                selectedBatchIds = emptySet()
            )
        }
    }

    fun navigateBackFromSubscreen() {
        _uiState.update { state ->
            val target = when (state.activeTab) {
                GalleryTab.DELETED, GalleryTab.HIDDEN, GalleryTab.ALBUM_DETAIL -> GalleryTab.ALBUMS
                else -> GalleryTab.PHOTOS
            }
            state.copy(
                activeTab = target,
                selectedAlbumId = null,
                hiddenUnlocked = if (state.activeTab == GalleryTab.HIDDEN) false else state.hiddenUnlocked
            )
        }
    }

    fun selectLibraryFilter(filter: LibraryFilter) {
        _uiState.update { it.copy(libraryFilter = filter, libraryMenuOpen = false) }
    }

    fun toggleLibraryMenu() {
        _uiState.update { it.copy(libraryMenuOpen = !it.libraryMenuOpen) }
    }

    fun closeLibraryMenu() {
        _uiState.update { it.copy(libraryMenuOpen = false) }
    }

    fun toggleCompactGrid() {
        _uiState.update {
            val next = !it.compactGrid
            it.copy(
                compactGrid = next,
                libraryMenuOpen = false,
                statusMessage = if (next) "Switched to compact square grid" else "Switched to asymmetric bento grid"
            )
        }
    }

    fun toggleSelectionMode(forceOn: Boolean? = null) {
        _uiState.update { state ->
            val enabled = forceOn ?: !state.isSelectionMode
            state.copy(
                isSelectionMode = enabled,
                selectedBatchIds = if (enabled) state.selectedBatchIds else emptySet(),
                libraryMenuOpen = false
            )
        }
    }

    fun onPhotoTapped(photo: PhotoItem) {
        val current = _uiState.value
        if (current.isSelectionMode) {
            _uiState.update { state ->
                val updated = if (photo.id in state.selectedBatchIds) {
                    state.selectedBatchIds - photo.id
                } else {
                    state.selectedBatchIds + photo.id
                }
                state.copy(selectedBatchIds = updated)
            }
        } else {
            openPhoto(photo)
        }
    }

    fun openPhoto(photo: PhotoItem) {
        _uiState.update {
            it.copy(
                selectedPhoto = photo,
                viewerMoreOpen = false,
                viewerEditOpen = false,
                libraryMenuOpen = false
            )
        }
    }

    fun closeViewer() {
        _uiState.update {
            it.copy(
                selectedPhoto = null,
                viewerMoreOpen = false,
                viewerEditOpen = false,
                moveAlbumPickerOpen = false
            )
        }
    }

    fun toggleFavorite(photoId: Int) {
        _uiState.update { state ->
            val updated = if (photoId in state.favoriteIds) {
                state.favoriteIds - photoId
            } else {
                state.favoriteIds + photoId
            }
            state.copy(favoriteIds = updated)
        }
    }

    fun toggleViewerMore() {
        _uiState.update { it.copy(viewerMoreOpen = !it.viewerMoreOpen, viewerEditOpen = false) }
    }

    fun closeViewerMore() {
        _uiState.update { it.copy(viewerMoreOpen = false) }
    }

    fun toggleViewerEdit() {
        _uiState.update { it.copy(viewerEditOpen = !it.viewerEditOpen, viewerMoreOpen = false) }
    }

    fun applyEditPreset(photoId: Int, preset: PhotoEditPreset) {
        _uiState.update { state ->
            state.copy(
                photoPresets = state.photoPresets + (photoId to preset),
                statusMessage = "Applied ${preset.label} look"
            )
        }
    }

    fun requestDeleteSelectedPhoto() {
        _uiState.update { it.copy(deleteDialogOpen = true, viewerMoreOpen = false) }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(deleteDialogOpen = false) }
    }

    fun confirmDelete() {
        _uiState.update { state ->
            val targetIds = when {
                state.selectedPhoto != null -> setOf(state.selectedPhoto.id)
                state.selectedBatchIds.isNotEmpty() -> state.selectedBatchIds
                else -> emptySet()
            }
            state.copy(
                deletedIds = state.deletedIds + targetIds,
                selectedPhoto = null,
                deleteDialogOpen = false,
                viewerMoreOpen = false,
                viewerEditOpen = false,
                isSelectionMode = false,
                selectedBatchIds = emptySet(),
                statusMessage = if (targetIds.size > 1) "${targetIds.size} photos moved to Recently Deleted" else "Moved to Recently Deleted"
            )
        }
    }

    fun batchFavorite() {
        _uiState.update { state ->
            if (state.selectedBatchIds.isEmpty()) return@update state
            state.copy(
                favoriteIds = state.favoriteIds + state.selectedBatchIds,
                isSelectionMode = false,
                selectedBatchIds = emptySet(),
                statusMessage = "Added ${state.selectedBatchIds.size} to Favorites"
            )
        }
    }

    fun batchDelete() {
        if (_uiState.value.selectedBatchIds.isNotEmpty()) {
            _uiState.update { it.copy(deleteDialogOpen = true) }
        }
    }

    fun restoreDeletedPhoto(photoId: Int) {
        _uiState.update { state ->
            state.copy(
                deletedIds = state.deletedIds - photoId,
                statusMessage = "Photo restored to Library"
            )
        }
    }

    fun permanentlyDeletePhoto(photoId: Int) {
        _uiState.update { state ->
            state.copy(
                photos = state.photos.filterNot { it.id == photoId },
                deletedIds = state.deletedIds - photoId,
                hiddenIds = state.hiddenIds - photoId,
                favoriteIds = state.favoriteIds - photoId,
                statusMessage = "Photo permanently deleted"
            )
        }
    }

    fun hideSelectedPhoto() {
        _uiState.update { state ->
            val photo = state.selectedPhoto ?: return@update state
            state.copy(
                hiddenIds = state.hiddenIds + photo.id,
                selectedPhoto = null,
                viewerMoreOpen = false,
                viewerEditOpen = false,
                statusMessage = "Moved to Hidden folder"
            )
        }
    }

    fun unhidePhoto(photoId: Int) {
        _uiState.update { state ->
            state.copy(
                hiddenIds = state.hiddenIds - photoId,
                statusMessage = "Photo unhidden"
            )
        }
    }

    fun openMoveToAlbumPicker() {
        _uiState.update { it.copy(moveAlbumPickerOpen = true, viewerMoreOpen = false) }
    }

    fun closeMoveToAlbumPicker() {
        _uiState.update { it.copy(moveAlbumPickerOpen = false) }
    }

    fun moveSelectedPhotoToAlbum(albumId: String) {
        _uiState.update { state ->
            val photo = state.selectedPhoto ?: return@update state
            val albumTitle = state.albums.find { it.id == albumId }?.title ?: "Album"
            val updatedPhotos = state.photos.map {
                if (it.id == photo.id) it.copy(albumId = albumId) else it
            }
            state.copy(
                photos = updatedPhotos,
                selectedPhoto = photo.copy(albumId = albumId),
                moveAlbumPickerOpen = false,
                statusMessage = "Moved to $albumTitle"
            )
        }
    }

    fun openCreateAlbumDialog() {
        _uiState.update { it.copy(createAlbumDialogOpen = true, libraryMenuOpen = false) }
    }

    fun closeCreateAlbumDialog() {
        _uiState.update { it.copy(createAlbumDialogOpen = false) }
    }

    fun createAlbum(title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val id = "custom_${System.currentTimeMillis()}"
            val cover = state.visiblePhotos.firstOrNull()?.source ?: GallerySeedData.initialPhotos.first().source
            val newAlbum = AlbumFolder(id = id, title = clean, coverSource = cover, baseCount = 0)
            state.copy(
                albums = state.albums + newAlbum,
                createAlbumDialogOpen = false,
                statusMessage = "Album “$clean” created"
            )
        }
    }

    fun openAlbum(albumId: String) {
        _uiState.update {
            it.copy(
                selectedAlbumId = albumId,
                previousTab = GalleryTab.ALBUMS,
                activeTab = GalleryTab.ALBUM_DETAIL
            )
        }
    }

    fun openHiddenUnlock() {
        _uiState.update {
            if (it.hiddenUnlocked) {
                it.copy(activeTab = GalleryTab.HIDDEN)
            } else {
                it.copy(hiddenUnlockOpen = true, passwordMode = false)
            }
        }
    }

    fun closeHiddenUnlock() {
        _uiState.update { it.copy(hiddenUnlockOpen = false, passwordMode = false) }
    }

    fun togglePasswordMode() {
        _uiState.update { it.copy(passwordMode = !it.passwordMode) }
    }

    fun unlockHiddenFolder() {
        _uiState.update {
            it.copy(
                hiddenUnlockOpen = false,
                passwordMode = false,
                hiddenUnlocked = true,
                previousTab = GalleryTab.ALBUMS,
                activeTab = GalleryTab.HIDDEN
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun addPickedPhotos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        _uiState.update { state ->
            val added = uris.mapIndexed { idx, uri ->
                PhotoItem(
                    id = nextId++,
                    source = PhotoSource.LocalUri(uri.toString()),
                    alt = "Added photo ${idx + 1}",
                    format = PhotoFormat.JPEG,
                    place = "Device Library",
                    date = "Just now",
                    category = "Places",
                    albumId = "camera",
                    filterTag = LibraryFilter.DAYS
                )
            }
            state.copy(
                photos = listOf(state.photos.first()) + added + state.photos.drop(1),
                libraryMenuOpen = false,
                statusMessage = if (added.size == 1) "Added 1 photo to Library" else "Added ${added.size} photos to Library"
            )
        }
    }

    fun showStatus(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
