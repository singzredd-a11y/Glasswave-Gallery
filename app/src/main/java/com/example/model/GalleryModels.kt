package com.example.model

import androidx.annotation.DrawableRes

sealed interface PhotoSource {
    data class Drawable(@DrawableRes val resId: Int) : PhotoSource
    data class Remote(val url: String) : PhotoSource
    data class LocalUri(val uriString: String) : PhotoSource
}

enum class PhotoFormat(val label: String) {
    RAW("RAW"),
    HEIC("HEIC"),
    JPEG("JPEG"),
    PNG("PNG")
}

enum class PhotoEditPreset(val label: String) {
    ORIGINAL("Original"),
    VIVID("Vivid"),
    WARM("Golden"),
    NOIR("Noir"),
    COOL("Glacier")
}

data class PhotoItem(
    val id: Int,
    val source: PhotoSource,
    val alt: String,
    val format: PhotoFormat,
    val place: String,
    val date: String,
    val tall: Boolean = false,
    val videoDuration: String? = null,
    val category: String = "Nature",
    val resolutionText: String = "24 MP • 4032 × 3024",
    val albumId: String = "camera",
    val filterTag: LibraryFilter = LibraryFilter.DAYS
)

data class AlbumFolder(
    val id: String,
    val title: String,
    val coverSource: PhotoSource,
    val baseCount: Int
)

enum class GalleryTab {
    PHOTOS,
    FOR_YOU,
    ALBUMS,
    SEARCH,
    DELETED,
    HIDDEN,
    ALBUM_DETAIL
}

enum class LibraryFilter(val label: String) {
    ALL("All"),
    YEARS("Years"),
    MONTHS("Months"),
    DAYS("Days")
}

data class SearchCategory(
    val title: String,
    val coverSource: PhotoSource,
    val matchCategory: String
)

data class GalleryUiState(
    val activeTab: GalleryTab = GalleryTab.PHOTOS,
    val previousTab: GalleryTab = GalleryTab.ALBUMS,
    val libraryFilter: LibraryFilter = LibraryFilter.ALL,
    val compactGrid: Boolean = false,
    val photos: List<PhotoItem> = emptyList(),
    val albums: List<AlbumFolder> = emptyList(),
    val selectedAlbumId: String? = null,
    val favoriteIds: Set<Int> = setOf(2, 7),
    val deletedIds: Set<Int> = emptySet(),
    val hiddenIds: Set<Int> = emptySet(),
    val photoPresets: Map<Int, PhotoEditPreset> = emptyMap(),
    val selectedPhoto: PhotoItem? = null,
    val isSelectionMode: Boolean = false,
    val selectedBatchIds: Set<Int> = emptySet(),
    val libraryMenuOpen: Boolean = false,
    val viewerMoreOpen: Boolean = false,
    val viewerEditOpen: Boolean = false,
    val moveAlbumPickerOpen: Boolean = false,
    val createAlbumDialogOpen: Boolean = false,
    val deleteDialogOpen: Boolean = false,
    val hiddenUnlockOpen: Boolean = false,
    val passwordMode: Boolean = false,
    val hiddenUnlocked: Boolean = false,
    val searchQuery: String = "",
    val statusMessage: String? = null
) {
    val visiblePhotos: List<PhotoItem>
        get() = photos.filter { it.id !in deletedIds && it.id !in hiddenIds }

    val filteredLibraryPhotos: List<PhotoItem>
        get() {
            val visible = visiblePhotos
            return when (libraryFilter) {
                LibraryFilter.ALL -> visible
                LibraryFilter.YEARS -> visible.filter { it.id != 1 }.reversed()
                LibraryFilter.MONTHS -> visible.filter { it.filterTag == LibraryFilter.MONTHS || it.id == 1 }
                LibraryFilter.DAYS -> visible.filter { it.filterTag == LibraryFilter.DAYS || it.id == 1 }
            }
        }

    val deletedPhotos: List<PhotoItem>
        get() = photos.filter { it.id in deletedIds }

    val hiddenPhotos: List<PhotoItem>
        get() = photos.filter { it.id in hiddenIds && it.id !in deletedIds }

    val searchResults: List<PhotoItem>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return emptyList()
            return visiblePhotos.filter { photo ->
                photo.place.lowercase().contains(q) ||
                    photo.alt.lowercase().contains(q) ||
                    photo.date.lowercase().contains(q) ||
                    photo.format.label.lowercase().contains(q) ||
                    photo.category.lowercase().contains(q)
            }
        }
}
