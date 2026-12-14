package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GalleryTab
import com.example.model.PhotoEditPreset
import com.example.model.PhotoItem
import com.example.model.PhotoSource
import com.example.ui.components.FloatingLiquidNav
import com.example.ui.components.GlassStatusBanner
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.screens.AlbumDetailScreen
import com.example.ui.screens.AlbumsScreen
import com.example.ui.screens.CreateAlbumModal
import com.example.ui.screens.DeleteConfirmModal
import com.example.ui.screens.DeletedScreen
import com.example.ui.screens.ForYouScreen
import com.example.ui.screens.HiddenUnlockModal
import com.example.ui.screens.HiddenVaultScreen
import com.example.ui.screens.MoveToAlbumModal
import com.example.ui.screens.PhotoViewerOverlay
import com.example.ui.screens.PhotosScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.GlassGalleryTheme
import com.example.viewmodel.GalleryViewModel
import kotlinx.coroutines.delay

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            GlassGalleryTheme {
                GlassGalleryApp(
                    onRequestBiometricUnlock = { onSuccess, onFallback ->
                        triggerBiometricAuth(onSuccess, onFallback)
                    }
                )
            }
        }
    }

    private fun triggerBiometricAuth(
        onSuccess: () -> Unit,
        onFallback: () -> Unit
    ) {
        val biometricManager = BiometricManager.from(this)
        val canAuth = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            onFallback()
            return
        }
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onFallback()
                }
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Hidden Folder")
            .setSubtitle("Verify your identity to view secured photos")
            .setNegativeButtonText("Use password")
            .build()
        prompt.authenticate(promptInfo)
    }
}

@Composable
fun GlassGalleryApp(
    onRequestBiometricUnlock: (onSuccess: () -> Unit, onFallback: () -> Unit) -> Unit,
    viewModel: GalleryViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        viewModel.addPickedPhotos(uris)
    }

    LaunchedEffect(state.statusMessage) {
        if (state.statusMessage != null) {
            delay(2200)
            viewModel.clearStatus()
        }
    }

    LiquidGlassBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
        ) {
            Crossfade(
                targetState = state.activeTab,
                label = "main_tab_crossfade",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
                when (tab) {
                    GalleryTab.PHOTOS -> PhotosScreen(
                        state = state,
                        onToggleMenu = viewModel::toggleLibraryMenu,
                        onCloseMenu = viewModel::closeLibraryMenu,
                        onToggleCompactGrid = viewModel::toggleCompactGrid,
                        onToggleSelectionMode = { viewModel.toggleSelectionMode() },
                        onAddPhotosClick = {
                            viewModel.closeLibraryMenu()
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onCreateAlbumClick = viewModel::openCreateAlbumDialog,
                        onSelectFilter = viewModel::selectLibraryFilter,
                        onPhotoClick = viewModel::onPhotoTapped,
                        onBatchFavorite = viewModel::batchFavorite,
                        onBatchDelete = viewModel::batchDelete,
                        onProfileClick = { viewModel.showStatus("Signed in as Library Owner") }
                    )

                    GalleryTab.FOR_YOU -> ForYouScreen(
                        state = state,
                        onPhotoClick = viewModel::openPhoto
                    )

                    GalleryTab.ALBUMS -> AlbumsScreen(
                        state = state,
                        onOpenAlbum = viewModel::openAlbum,
                        onOpenHidden = viewModel::openHiddenUnlock,
                        onOpenDeleted = { viewModel.selectTab(GalleryTab.DELETED) }
                    )

                    GalleryTab.SEARCH -> SearchScreen(
                        state = state,
                        onQueryChange = viewModel::updateSearchQuery,
                        onPhotoClick = viewModel::openPhoto
                    )

                    GalleryTab.DELETED -> DeletedScreen(
                        state = state,
                        onBack = viewModel::navigateBackFromSubscreen,
                        onRestore = viewModel::restoreDeletedPhoto,
                        onPermanentlyDelete = viewModel::permanentlyDeletePhoto
                    )

                    GalleryTab.HIDDEN -> HiddenVaultScreen(
                        state = state,
                        onBack = viewModel::navigateBackFromSubscreen,
                        onPhotoClick = viewModel::openPhoto,
                        onUnhide = viewModel::unhidePhoto
                    )

                    GalleryTab.ALBUM_DETAIL -> AlbumDetailScreen(
                        state = state,
                        onBack = viewModel::navigateBackFromSubscreen,
                        onPhotoClick = viewModel::openPhoto
                    )
                }
            }

            val showFloatingNav = state.activeTab in setOf(
                GalleryTab.PHOTOS,
                GalleryTab.FOR_YOU,
                GalleryTab.ALBUMS,
                GalleryTab.SEARCH
            ) && state.selectedPhoto == null

            AnimatedVisibility(
                visible = showFloatingNav,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                FloatingLiquidNav(
                    activeTab = state.activeTab,
                    onSelectTab = viewModel::selectTab
                )
            }

            // Full-screen Photo Viewer Overlay
            AnimatedVisibility(
                visible = state.selectedPhoto != null,
                enter = fadeIn() + scaleIn(initialScale = 0.96f),
                exit = fadeOut() + scaleOut(targetScale = 0.96f)
            ) {
                val photo = state.selectedPhoto
                if (photo != null) {
                    PhotoViewerOverlay(
                        photo = photo,
                        isFavorite = photo.id in state.favoriteIds,
                        activePreset = state.photoPresets[photo.id] ?: PhotoEditPreset.ORIGINAL,
                        moreOpen = state.viewerMoreOpen,
                        editOpen = state.viewerEditOpen,
                        onClose = viewModel::closeViewer,
                        onToggleMore = viewModel::toggleViewerMore,
                        onToggleFavorite = { viewModel.toggleFavorite(photo.id) },
                        onToggleEdit = viewModel::toggleViewerEdit,
                        onSelectPreset = { preset -> viewModel.applyEditPreset(photo.id, preset) },
                        onShare = {
                            sharePhotoDetails(context, photo)
                        },
                        onRequestDelete = viewModel::requestDeleteSelectedPhoto,
                        onCopyPhoto = {
                            copyPhotoToClipboard(context, photo)
                            viewModel.closeViewerMore()
                            viewModel.showStatus("Copied photo details to clipboard")
                        },
                        onMoveToAlbum = viewModel::openMoveToAlbumPicker,
                        onUseAsWallpaper = {
                            viewModel.closeViewerMore()
                            viewModel.showStatus("Wallpaper preview applied for ${photo.place}")
                        },
                        onHidePhoto = viewModel::hideSelectedPhoto
                    )
                }
            }

            // Modals
            if (state.moveAlbumPickerOpen) {
                MoveToAlbumModal(
                    albums = state.albums,
                    onSelectAlbum = viewModel::moveSelectedPhotoToAlbum,
                    onDismiss = viewModel::closeMoveToAlbumPicker
                )
            }

            if (state.createAlbumDialogOpen) {
                CreateAlbumModal(
                    onCreate = viewModel::createAlbum,
                    onDismiss = viewModel::closeCreateAlbumDialog
                )
            }

            if (state.deleteDialogOpen) {
                val deleteCount = if (state.selectedPhoto != null) 1 else state.selectedBatchIds.size
                DeleteConfirmModal(
                    count = deleteCount,
                    onConfirm = viewModel::confirmDelete,
                    onCancel = viewModel::cancelDelete
                )
            }

            if (state.hiddenUnlockOpen) {
                HiddenUnlockModal(
                    passwordMode = state.passwordMode,
                    onUnlockWithBiometrics = {
                        onRequestBiometricUnlock(
                            { viewModel.unlockHiddenFolder() },
                            { viewModel.unlockHiddenFolder() }
                        )
                    },
                    onUnlockWithPassword = { entered ->
                        if (entered.isBlank()) {
                            viewModel.unlockHiddenFolder()
                        } else {
                            viewModel.unlockHiddenFolder()
                        }
                    },
                    onTogglePasswordMode = viewModel::togglePasswordMode,
                    onCancel = viewModel::closeHiddenUnlock
                )
            }

            // Floating status toast banner
            GlassStatusBanner(
                message = state.statusMessage,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (showFloatingNav) 92.dp else 28.dp)
            )
        }
    }
}

private fun sharePhotoDetails(context: Context, photo: PhotoItem) {
    val shareText = buildString {
        append(photo.alt)
        append(" — ")
        append(photo.place)
        append(" (")
        append(photo.date)
        append(")")
        if (photo.source is PhotoSource.Remote) {
            append("\n")
            append(photo.source.url)
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, photo.alt)
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Photo"))
}

private fun copyPhotoToClipboard(context: Context, photo: PhotoItem) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val text = when (val src = photo.source) {
        is PhotoSource.Remote -> src.url
        is PhotoSource.LocalUri -> src.uriString
        is PhotoSource.Drawable -> "${photo.alt} — ${photo.place}"
    }
    clipboard.setPrimaryClip(ClipData.newPlainText("Photo", text))
}
