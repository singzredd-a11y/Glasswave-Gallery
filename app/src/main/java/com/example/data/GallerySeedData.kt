package com.example.data

import com.example.R
import com.example.model.AlbumFolder
import com.example.model.LibraryFilter
import com.example.model.PhotoFormat
import com.example.model.PhotoItem
import com.example.model.PhotoSource
import com.example.model.SearchCategory

object GallerySeedData {
    const val PROFILE_AVATAR_URL =
        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=240&q=85"

    val initialPhotos: List<PhotoItem> = listOf(
        PhotoItem(
            id = 1,
            source = PhotoSource.Drawable(R.drawable.coastal_memory),
            alt = "Golden hour on a coastal cliff",
            format = PhotoFormat.RAW,
            place = "Big Sur, California",
            date = "Today, 6:42 PM",
            tall = true,
            category = "Places",
            albumId = "camera",
            filterTag = LibraryFilter.DAYS
        ),
        PhotoItem(
            id = 2,
            source = PhotoSource.Remote("https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=900&q=85"),
            alt = "Mountain lake",
            format = PhotoFormat.HEIC,
            place = "Alberta, Canada",
            date = "Yesterday, 4:18 PM",
            category = "Nature",
            albumId = "camera",
            filterTag = LibraryFilter.DAYS
        ),
        PhotoItem(
            id = 3,
            source = PhotoSource.Remote("https://images.unsplash.com/photo-1470770841072-f978cf4d019e?auto=format&fit=crop&w=900&q=85"),
            alt = "Cabin by a lake",
            format = PhotoFormat.JPEG,
            place = "Bavaria, Germany",
            date = "May 28, 9:12 AM",
            videoDuration = "0:14",
            category = "Places",
            albumId = "pictures",
            filterTag = LibraryFilter.MONTHS
        ),
        PhotoItem(
            id = 4,
            source = PhotoSource.Remote("https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&w=900&q=85"),
            alt = "Sunlit forest",
            format = PhotoFormat.JPEG,
            place = "Olympic National Park",
            date = "May 24, 1:09 PM",
            category = "Nature",
            albumId = "pictures",
            filterTag = LibraryFilter.MONTHS
        ),
        PhotoItem(
            id = 5,
            source = PhotoSource.Remote("https://images.unsplash.com/photo-1511818966892-d7d671e672a2?auto=format&fit=crop&w=900&q=85"),
            alt = "Modern architecture",
            format = PhotoFormat.PNG,
            place = "Copenhagen, Denmark",
            date = "May 18, 11:30 AM",
            category = "Architecture",
            albumId = "screenshots",
            filterTag = LibraryFilter.MONTHS
        ),
        PhotoItem(
            id = 6,
            source = PhotoSource.Remote("https://images.unsplash.com/photo-1493246507139-91e8fad9978e?auto=format&fit=crop&w=900&q=85"),
            alt = "Foggy mountain",
            format = PhotoFormat.HEIC,
            place = "Swiss Alps",
            date = "May 12, 7:05 AM",
            category = "Places",
            albumId = "downloads",
            filterTag = LibraryFilter.MONTHS
        ),
        PhotoItem(
            id = 7,
            source = PhotoSource.Remote("https://images.unsplash.com/photo-1527631746610-bca00a040d60?auto=format&fit=crop&w=900&q=85"),
            alt = "Friends outdoors",
            format = PhotoFormat.JPEG,
            place = "Lisbon, Portugal",
            date = "April 30, 8:22 PM",
            category = "People",
            albumId = "whatsapp",
            filterTag = LibraryFilter.YEARS
        ),
        PhotoItem(
            id = 8,
            source = PhotoSource.Remote("https://images.unsplash.com/photo-1500534314209-a25ddb2bd429?auto=format&fit=crop&w=900&q=85"),
            alt = "Desert road",
            format = PhotoFormat.RAW,
            place = "Utah, USA",
            date = "April 22, 5:51 PM",
            category = "Places",
            albumId = "videos",
            filterTag = LibraryFilter.YEARS
        )
    )

    val initialAlbums: List<AlbumFolder> = listOf(
        AlbumFolder("camera", "Camera", initialPhotos[0].source, 1284),
        AlbumFolder("screenshots", "Screenshots", initialPhotos[4].source, 216),
        AlbumFolder("pictures", "Pictures", initialPhotos[2].source, 483),
        AlbumFolder("whatsapp", "WhatsApp Images", initialPhotos[6].source, 972),
        AlbumFolder("downloads", "Downloads", initialPhotos[5].source, 84),
        AlbumFolder("videos", "Videos", initialPhotos[7].source, 128)
    )

    val searchCategories: List<SearchCategory> = listOf(
        SearchCategory("Places", initialPhotos[5].source, "Places"),
        SearchCategory("People", initialPhotos[6].source, "People"),
        SearchCategory("Nature", initialPhotos[3].source, "Nature"),
        SearchCategory("Architecture", initialPhotos[4].source, "Architecture")
    )
}
