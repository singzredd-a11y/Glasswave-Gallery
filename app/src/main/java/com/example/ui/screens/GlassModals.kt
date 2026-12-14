package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AlbumFolder
import com.example.ui.theme.GlassColors
import com.example.ui.theme.PlusJakartaSansFamily

@Composable
fun GlassModalBackdrop(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GlassColors.ScrimDark)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 336.dp)
                .fillMaxWidth()
                .shadow(30.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.linearGradient(
                        listOf(GlassColors.GlassModalTop, GlassColors.GlassModalBottom)
                    )
                )
                .border(1.dp, GlassColors.GlassBorderSubtle, RoundedCornerShape(30.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(24.dp)
        ) {
            content()
        }
    }
}

@Composable
fun DeleteConfirmModal(
    count: Int,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    GlassModalBackdrop(onDismiss = onCancel) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(GlassColors.DangerIconBg)
                    .border(1.dp, GlassColors.DangerIconBorder, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = GlassColors.DangerRed,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(15.dp))
            Text(
                text = if (count > 1) "Delete $count photos?" else stringResource(R.string.delete_dialog_title),
                color = GlassColors.TextPrimary,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.delete_dialog_message),
                color = Color(0xFF9AA1A5),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("confirm_delete_button")
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(GlassColors.DangerGradientTop, GlassColors.DangerGradientBottom)
                        )
                    )
                    .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(15.dp))
                    .clickable(onClick = onConfirm),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.delete_confirm_button),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("cancel_delete_button")
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0x0FFFFFFF))
                    .border(1.dp, Color(0x1EFFFFFF), RoundedCornerShape(15.dp))
                    .clickable(onClick = onCancel),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.cancel_button),
                    color = GlassColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun HiddenUnlockModal(
    passwordMode: Boolean,
    onUnlockWithBiometrics: () -> Unit,
    onUnlockWithPassword: (String) -> Unit,
    onTogglePasswordMode: () -> Unit,
    onCancel: () -> Unit
) {
    var password by remember { mutableStateOf("") }

    GlassModalBackdrop(onDismiss = onCancel) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0x2288D1FF), Color(0x0855A9EB))
                        )
                    )
                    .border(1.dp, Color(0x6B78BFF0), RoundedCornerShape(25.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (passwordMode) Icons.Outlined.Lock else Icons.Rounded.Fingerprint,
                    contentDescription = null,
                    tint = Color(0xFF84CCFF),
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.hidden_eyebrow),
                style = MaterialTheme.typography.labelSmall,
                color = GlassColors.TextEyebrow
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (passwordMode) "Enter password" else stringResource(R.string.title_hidden_folder),
                color = GlassColors.TextPrimary,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (passwordMode) {
                    stringResource(R.string.hidden_prompt_password)
                } else {
                    stringResource(R.string.hidden_prompt_fingerprint)
                },
                color = Color(0xFF9AA1A5),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (passwordMode) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x10FFFFFF))
                        .border(1.dp, Color(0x24FFFFFF), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (password.isEmpty()) {
                        Text(
                            text = "Device password",
                            color = Color(0xFF777F83),
                            fontSize = 13.sp
                        )
                    }
                    BasicTextField(
                        value = password,
                        onValueChange = { password = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        cursorBrush = SolidColor(GlassColors.AccentBlue),
                        textStyle = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            color = Color.White,
                            fontSize = 13.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hidden_password_input")
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("hidden_unlock_primary_button")
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(GlassColors.AccentBlueLight, GlassColors.AccentBlueDeep)
                        )
                    )
                    .border(1.dp, Color(0x77FFFFFF), RoundedCornerShape(16.dp))
                    .clickable {
                        if (passwordMode) onUnlockWithPassword(password) else onUnlockWithBiometrics()
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (passwordMode) Icons.Outlined.Lock else Icons.Rounded.Fingerprint,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (passwordMode) {
                        stringResource(R.string.hidden_unlock_password)
                    } else {
                        stringResource(R.string.hidden_unlock_fingerprint)
                    },
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (passwordMode) {
                    stringResource(R.string.hidden_switch_to_fingerprint)
                } else {
                    stringResource(R.string.hidden_switch_to_password)
                },
                color = Color(0xFF77BFFF),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .testTag("hidden_toggle_auth_mode")
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onTogglePasswordMode)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.cancel_button),
                color = Color(0xFF92999D),
                fontSize = 12.sp,
                modifier = Modifier
                    .testTag("hidden_cancel_button")
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onCancel)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun MoveToAlbumModal(
    albums: List<AlbumFolder>,
    onSelectAlbum: (String) -> Unit,
    onDismiss: () -> Unit
) {
    GlassModalBackdrop(onDismiss = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.viewer_move_album),
                color = GlassColors.TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x0DFFFFFF))
                    .border(1.dp, Color(0x18FFFFFF), RoundedCornerShape(16.dp))
            ) {
                albums.forEachIndexed { idx, album ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectAlbum(album.id) }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Folder,
                                contentDescription = null,
                                tint = GlassColors.AccentBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = album.title,
                                color = GlassColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = GlassColors.TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (idx < albums.lastIndex) {
                        HorizontalDivider(color = Color(0x14FFFFFF))
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x0FFFFFFF))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.cancel_button),
                    color = GlassColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun CreateAlbumModal(
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }

    GlassModalBackdrop(onDismiss = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.menu_create_album),
                color = GlassColors.TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Enter a name for your new collection.",
                color = GlassColors.TextEyebrow,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x10FFFFFF))
                    .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (title.isEmpty()) {
                    Text(
                        text = "Album name",
                        color = Color(0xFF777F83),
                        fontSize = 13.sp
                    )
                }
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    cursorBrush = SolidColor(GlassColors.AccentBlue),
                    textStyle = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        color = Color.White,
                        fontSize = 13.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x0FFFFFFF))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.cancel_button),
                        color = GlassColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(GlassColors.AccentBlueLight, GlassColors.AccentBlueDeep)
                            )
                        )
                        .clickable { if (title.isNotBlank()) onCreate(title) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Create",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
