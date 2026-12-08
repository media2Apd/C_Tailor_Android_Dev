//@file:Suppress("unused")
//package com.cuso.tailor.view.composable
////
////import android.content.Context
////import android.net.Uri
////import android.provider.OpenableColumns
////import androidx.compose.animation.core.Animatable
////import androidx.compose.animation.core.LinearEasing
////import androidx.compose.animation.core.tween
////import androidx.compose.foundation.BorderStroke
////import androidx.compose.foundation.background
////import androidx.compose.foundation.border
////import androidx.compose.foundation.clickable
////import androidx.compose.foundation.layout.Arrangement
////import androidx.compose.foundation.layout.Box
////import androidx.compose.foundation.layout.Column
////import androidx.compose.foundation.layout.PaddingValues
////import androidx.compose.foundation.layout.Row
////import androidx.compose.foundation.layout.Spacer
////import androidx.compose.foundation.layout.fillMaxWidth
////import androidx.compose.foundation.layout.height
////import androidx.compose.foundation.layout.padding
////import androidx.compose.foundation.layout.size
////import androidx.compose.foundation.layout.width
////import androidx.compose.foundation.shape.CircleShape
////import androidx.compose.foundation.shape.RoundedCornerShape
////import androidx.compose.material.icons.Icons
////import androidx.compose.material.icons.filled.Close
////import androidx.compose.material.icons.filled.Folder
////import androidx.compose.material.icons.filled.Pause
////import androidx.compose.material.icons.filled.PlayArrow
////import androidx.compose.material3.ButtonDefaults
////import androidx.compose.material3.HorizontalDivider
////import androidx.compose.material3.Icon
////import androidx.compose.material3.IconButton
////import androidx.compose.material3.LinearProgressIndicator
////import androidx.compose.material3.OutlinedButton
////import androidx.compose.material3.Text
////import androidx.compose.runtime.Composable
////import androidx.compose.runtime.LaunchedEffect
////import androidx.compose.runtime.mutableStateMapOf
////import androidx.compose.runtime.remember
////import androidx.compose.runtime.rememberCoroutineScope
////import androidx.compose.ui.Alignment
////import androidx.compose.ui.Modifier
////import androidx.compose.ui.draw.clip
////import androidx.compose.ui.platform.LocalContext
////import androidx.compose.ui.text.font.FontWeight
////import androidx.compose.ui.text.style.TextAlign
////import androidx.compose.ui.text.style.TextOverflow
////import androidx.compose.ui.unit.Dp
////import androidx.compose.ui.unit.dp
////import com.cuso.tailor.adaptive_screen.LocalAppTokens
////import com.cuso.tailor.ui.theme.BorderGray
////import com.cuso.tailor.ui.theme.Primary
////import com.cuso.tailor.ui.theme.TextPrimary
////import com.cuso.tailor.ui.theme.TextSecondary
////import com.cuso.tailor.ui.theme.chartAmber
////import com.cuso.tailor.ui.theme.close_color
////import com.cuso.tailor.ui.theme.grey_border
////import com.cuso.tailor.ui.theme.mutedText
////import com.cuso.tailor.ui.theme.orangeBg
////import com.cuso.tailor.ui.theme.primary_light
////import com.cuso.tailor.ui.theme.redBg
////import com.cuso.tailor.ui.theme.redText
////import com.cuso.tailor.ui.theme.whiteBg
////import kotlinx.coroutines.delay
////import kotlinx.coroutines.launch
////import java.util.Locale
////
////@Composable
////fun <T> ImageUploadSection(
////    modifier: Modifier = Modifier,
////    selectedImages: List<T>,
////    onBrowseClick: () -> Unit,
////    onRemoveImage: (T) -> Unit,
////    maxFiles: Int = 5,
////    title: String = "Media Upload",
////    subtitle: String = "Add your reference files or sketches here (up to $maxFiles files max)",
////    supportedFormatsText: String = "Only support .jpg, .png, .pdf and .svg files",
////    onClose: (() -> Unit)? = null,
////    isImage: Boolean = true,
////    browseText: String? = null,
////    onCameraClick: (() -> Unit)? = null,
////    documentUploadText: String? = null,
////    uploadBoxHeight: Dp? = null,
////    imagePreviewSize: Dp? = null,
////    previewHeaderTitle: String? = null
////) {
////    val tokens = LocalAppTokens.current
////    val context = LocalContext.current
////    val coroutineScope = rememberCoroutineScope()
////
////    val buttonText = browseText ?: "Browse files"
////
////    // Track simulated upload progress for newly picked items
////    val uploadProgressMap = remember { mutableStateMapOf<T, Float>() }
////    val pausedItems = remember { mutableStateMapOf<T, Boolean>() }
////
////    // Start progress simulation for newly added items
////    LaunchedEffect(selectedImages) {
////        selectedImages.forEach { item ->
////            if (!uploadProgressMap.containsKey(item)) {
////                uploadProgressMap[item] = 0f
////                coroutineScope.launch {
////                    val progressAnim = Animatable(0f)
////                    while (progressAnim.value < 1f) {
////                        if (pausedItems[item] != true) {
////                            progressAnim.animateTo(
////                                targetValue = (progressAnim.value + 0.15f).coerceAtMost(1f),
////                                animationSpec = tween(durationMillis = 300, easing = LinearEasing)
////                            )
////                            uploadProgressMap[item] = progressAnim.value
////                        }
////                        delay(200)
////                    }
////                    uploadProgressMap[item] = 1f
////                }
////            }
////        }
////    }
////
////    Column(
////        modifier = modifier
////            .fillMaxWidth()
////            .background(whiteBg, RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
////    ) {
////        // Header Row: Top Subtitle and Optional Close Action
////        Row(
////            modifier = Modifier.fillMaxWidth(),
////            horizontalArrangement = Arrangement.SpaceBetween,
////            verticalAlignment = Alignment.CenterVertically
////        ) {
////            Text(
////                text = subtitle,
////                fontSize = tokens.bodySmall,
////                color = close_color,
////                fontWeight = FontWeight.Normal,
////                modifier = Modifier.weight(1f)
////            )
////
////            if (onClose != null) {
////                IconButton(
////                    onClick = onClose,
////                    modifier = Modifier.size(tokens.fieldHeight * 0.7f)
////                ) {
////                    Icon(
////                        imageVector = Icons.Default.Close,
////                        contentDescription = "Close",
////                        tint = TextPrimary,
////                        modifier = Modifier.size(tokens.iconSize)
////                    )
////                }
////            }
////        }
////
////        Spacer(Modifier.height(tokens.extraPadding * 0.6f))
////
////        // Dashed Upload Box Container
////        Box(
////            modifier = Modifier
////                .fillMaxWidth()
////                .dashedBorder(
////                    color = Primary,
////                    strokeWidth = 1.2.dp,
////                    cornerRadius = tokens.cardCornerRadius * 0.45f
////                )
////                .background(
////                    color = primary_light.copy(alpha = 0.25f),
////                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
////                )
////                .then(
////                    if (uploadBoxHeight != null && uploadBoxHeight > 0.dp) Modifier.height(uploadBoxHeight)
////                    else Modifier.padding(vertical = tokens.extraPadding * 1.8f, horizontal = tokens.screenPadding)
////                ),
////            contentAlignment = Alignment.Center
////        ) {
////            Column(
////                horizontalAlignment = Alignment.CenterHorizontally,
////                verticalArrangement = Arrangement.Center
////            ) {
////                // Folder upload icon container
////                Box(
////                    modifier = Modifier
////                        .size(tokens.iconSize * 2.2f)
////                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.35f))
////                        .background(Primary),
////                    contentAlignment = Alignment.Center
////                ) {
////                    Icon(
////                        imageVector = Icons.Default.Folder,
////                        contentDescription = null,
////                        tint = whiteBg,
////                        modifier = Modifier.size(tokens.iconSize * 1.25f)
////                    )
////                }
////
////                Spacer(Modifier.height(tokens.extraPadding * 0.8f))
////
////                // Primary Drag Instruction Text
////                Text(
////                    text = "Drag your file(s) to start uploading",
////                    fontSize = tokens.bodyMedium,
////                    fontWeight = FontWeight.Medium,
////                    color = TextPrimary,
////                    textAlign = TextAlign.Center
////                )
////
////                Spacer(Modifier.height(tokens.extraPadding * 0.6f))
////
////                // OR Divider Row
////                Row(
////                    verticalAlignment = Alignment.CenterVertically,
////                    modifier = Modifier.width(tokens.fieldHeight * 3.5f),
////                    horizontalArrangement = Arrangement.Center
////                ) {
////                    HorizontalDivider(
////                        modifier = Modifier.weight(1f),
////                        color = grey_border,
////                        thickness = 1.dp
////                    )
////                    Text(
////                        text = "OR",
////                        fontSize = tokens.caption,
////                        color = mutedText,
////                        fontWeight = FontWeight.Normal,
////                        modifier = Modifier.padding(horizontal = tokens.extraPadding * 0.5f)
////                    )
////                    HorizontalDivider(
////                        modifier = Modifier.weight(1f),
////                        color = grey_border,
////                        thickness = 1.dp
////                    )
////                }
////
////                Spacer(Modifier.height(tokens.extraPadding * 0.8f))
////
////                // Browse Files Action Button
////                OutlinedButton(
////                    onClick = onBrowseClick,
////                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.35f),
////                    border = BorderStroke(1.dp, Primary),
////                    colors = ButtonDefaults.outlinedButtonColors(
////                        containerColor = whiteBg,
////                        contentColor = Primary
////                    ),
////                    contentPadding = PaddingValues(
////                        horizontal = tokens.cardPadding,
////                        vertical = tokens.extraPadding * 0.4f
////                    )
////                ) {
////                    Text(
////                        text = buttonText,
////                        fontSize = tokens.bodySmall,
////                        fontWeight = FontWeight.Medium,
////                        color = Primary
////                    )
////                }
////            }
////        }
////
////        Spacer(Modifier.height(tokens.extraPadding * 0.6f))
////
////        // Supported Formats Footer Label
////        Text(
////            text = supportedFormatsText,
////            fontSize = tokens.caption,
////            color = mutedText,
////            fontWeight = FontWeight.Normal,
////            modifier = Modifier.padding(start = 2.dp)
////        )
////
////        // Uploaded and In-Progress Files List
////        if (selectedImages.isNotEmpty()) {
////            Spacer(Modifier.height(tokens.extraPadding))
////            Column(
////                verticalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.6f),
////                modifier = Modifier.fillMaxWidth()
////            ) {
////                selectedImages.forEach { item ->
////                    val progress = uploadProgressMap[item] ?: 1f
////                    val (fileName, fileSize) = getFileDetails(context, item)
////
////                    if (progress < 1f) {
////                        UploadingProgressCard(
////                            progress = progress,
////                            isPaused = pausedItems[item] == true,
////                            onTogglePause = {
////                                pausedItems[item] = !(pausedItems[item] ?: false)
////                            },
////                            onCancel = {
////                                uploadProgressMap.remove(item)
////                                onRemoveImage(item)
////                            }
////                        )
////                    } else {
////                        CompletedFileCard(
////                            fileName = fileName,
////                            fileSize = fileSize,
////                            onRemove = {
////                                uploadProgressMap.remove(item)
////                                onRemoveImage(item)
////                            }
////                        )
////                    }
////                }
////            }
////        }
////    }
////}
////
/////**
//// * Card displayed while file upload is in progress.
//// */
////@Composable
////private fun UploadingProgressCard(
////    progress: Float,
////    isPaused: Boolean,
////    onTogglePause: () -> Unit,
////    onCancel: () -> Unit
////) {
////    val tokens = LocalAppTokens.current
////    val progressPercent = (progress * 100).toInt()
////    val secondsRemaining = ((1f - progress) * 30).toInt().coerceAtLeast(1)
////
////    Column(
////        modifier = Modifier
////            .fillMaxWidth()
////            .border(1.dp, BorderGray, RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
////            .background(whiteBg, RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
////            .padding(tokens.screenPadding * 0.75f)
////    ) {
////        Row(
////            modifier = Modifier.fillMaxWidth(),
////            horizontalArrangement = Arrangement.SpaceBetween,
////            verticalAlignment = Alignment.CenterVertically
////        ) {
////            Column {
////                Text(
////                    text = if (isPaused) "Paused" else "Uploading...",
////                    fontSize = tokens.bodySmall,
////                    fontWeight = FontWeight.Medium,
////                    color = TextPrimary
////                )
////                Spacer(Modifier.height(2.dp))
////                Text(
////                    text = "$progressPercent% • $secondsRemaining seconds remaining",
////                    fontSize = tokens.caption,
////                    color = mutedText
////                )
////            }
////
////            // Pause and Cancel action icons
////            Row(
////                horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding * 0.5f),
////                verticalAlignment = Alignment.CenterVertically
////            ) {
////                // Pause / Resume Button
////                Box(
////                    modifier = Modifier
////                        .size(tokens.fieldHeight * 0.65f)
////                        .clip(CircleShape)
////                        .border(1.dp, BorderGray, CircleShape)
////                        .clickable { onTogglePause() },
////                    contentAlignment = Alignment.Center
////                ) {
////                    Icon(
////                        imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
////                        contentDescription = "Pause",
////                        tint = TextSecondary,
////                        modifier = Modifier.size(tokens.iconSize * 0.8f)
////                    )
////                }
////
////                // Cancel Button
////                Box(
////                    modifier = Modifier
////                        .size(tokens.fieldHeight * 0.65f)
////                        .clip(CircleShape)
////                        .background(redBg)
////                        .clickable { onCancel() },
////                    contentAlignment = Alignment.Center
////                ) {
////                    Icon(
////                        imageVector = Icons.Default.Close,
////                        contentDescription = "Cancel",
////                        tint = redText,
////                        modifier = Modifier.size(tokens.iconSize * 0.8f)
////                    )
////                }
////            }
////        }
////
////        Spacer(Modifier.height(tokens.extraPadding * 0.6f))
////
////        // Progress Bar
////        LinearProgressIndicator(
////            progress = { progress },
////            modifier = Modifier
////                .fillMaxWidth()
////                .height(tokens.extraPadding * 0.4f)
////                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.2f)),
////            color = Primary,
////            trackColor = grey_border
////        )
////    }
////}
////
/////**
//// * Card displayed once the file upload is complete.
//// */
////@Composable
////private fun CompletedFileCard(
////    fileName: String,
////    fileSize: String,
////    onRemove: () -> Unit
////) {
////    val tokens = LocalAppTokens.current
////    val extension = fileName.substringAfterLast('.', "").uppercase()
////
////    Row(
////        modifier = Modifier
////            .fillMaxWidth()
////            .border(1.dp, BorderGray, RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
////            .background(whiteBg, RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
////            .padding(
////                horizontal = tokens.screenPadding * 0.75f,
////                vertical = tokens.extraPadding * 0.6f
////            ),
////        horizontalArrangement = Arrangement.SpaceBetween,
////        verticalAlignment = Alignment.CenterVertically
////    ) {
////        Row(
////            verticalAlignment = Alignment.CenterVertically,
////            modifier = Modifier.weight(1f)
////        ) {
////            // File type badge container
////            Box(
////                modifier = Modifier
////                    .size(tokens.fieldHeight)
////                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.35f))
////                    .background(orangeBg),
////                contentAlignment = Alignment.Center
////            ) {
////                Column(horizontalAlignment = Alignment.CenterHorizontally) {
////                    Icon(
////                        imageVector = Icons.Default.Folder,
////                        contentDescription = null,
////                        tint = chartAmber,
////                        modifier = Modifier.size(tokens.iconSize * 1.1f)
////                    )
////                    if (extension.isNotBlank()) {
////                        Text(
////                            text = extension.take(4),
////                            fontSize = tokens.label,
////                            fontWeight = FontWeight.Medium,
////                            color = Primary
////                        )
////                    }
////                }
////            }
////
////            Spacer(Modifier.width(tokens.extraPadding * 0.6f))
////
////            Column {
////                Text(
////                    text = fileName,
////                    fontSize = tokens.bodySmall,
////                    fontWeight = FontWeight.Medium,
////                    color = TextPrimary,
////                    maxLines = 1,
////                    overflow = TextOverflow.Ellipsis
////                )
////                Spacer(Modifier.height(2.dp))
////                Text(
////                    text = fileSize,
////                    fontSize = tokens.caption,
////                    color = mutedText
////                )
////            }
////        }
////
////        // Circular Remove Button
////        Box(
////            modifier = Modifier
////                .size(tokens.fieldHeight * 0.6f)
////                .clip(CircleShape)
////                .border(1.dp, BorderGray, CircleShape)
////                .clickable { onRemove() },
////            contentAlignment = Alignment.Center
////        ) {
////            Icon(
////                imageVector = Icons.Default.Close,
////                contentDescription = "Remove File",
////                tint = mutedText,
////                modifier = Modifier.size(tokens.iconSize * 0.8f)
////            )
////        }
////    }
////}
////
/////**
//// * Extracts display name and size details from Uri.
//// */
////private fun getFileDetails(context: Context, item: Any?): Pair<String, String> {
////    var name = "file"
////    var size = "Unknown size"
////    if (item is Uri) {
////        try {
////            context.contentResolver.query(item, null, null, null, null)?.use { cursor ->
////                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
////                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
////                if (cursor.moveToFirst()) {
////                    if (nameIndex >= 0) name = cursor.getString(nameIndex) ?: "file"
////                    if (sizeIndex >= 0) {
////                        val bytes = cursor.getLong(sizeIndex)
////                        size = formatBytes(bytes)
////                    }
////                }
////            }
////        } catch (_: Exception) {
////            name = item.lastPathSegment ?: "file"
////        }
////    } else {
////        name = item?.toString()?.substringAfterLast("/") ?: "file"
////    }
////    return Pair(name, size)
////}
////
/////**
//// * Formats byte values into human-readable strings.
//// */
////private fun formatBytes(bytes: Long): String {
////    if (bytes <= 0) return "0 KB"
////    val kb = bytes / 1024.0
////    val mb = kb / 1024.0
////    return when {
////        mb >= 1.0 -> String.format(Locale.US, "%.1fMB", mb)
////        else -> String.format(Locale.US, "%.0fKB", kb)
////    }
////}

@file:Suppress("unused", "UNUSED_PARAMETER")

package com.cuso.tailor.view.composable

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun <T> ImageUploadSection(
    modifier: Modifier = Modifier,
    selectedImages: List<T>,
    onBrowseClick: () -> Unit,
    onRemoveImage: (T) -> Unit,
    maxFiles: Int = 5,
    title: String = "Media Upload",
    subtitle: String = "Add your reference files or sketches here (up to $maxFiles files max)",
    supportedFormatsText: String = "Only support .jpg, .png, .pdf and .svg files",
    onClose: (() -> Unit)? = null,
    isImage: Boolean = true,
    browseText: String? = null,
    onCameraClick: (() -> Unit)? = null,
    documentUploadText: String? = null,
    uploadBoxHeight: Dp? = null,
    imagePreviewSize: Dp? = null,
    previewHeaderTitle: String? = null
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val space = tokens.extraPadding
    val shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)

    // Simulated progress and pause state for each file
    val progressMap = remember { mutableStateMapOf<T, Float>() }
    val pausedMap = remember { mutableStateMapOf<T, Boolean>() }

    // One padding on the parent keeps every child on the same left and right edge
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(whiteBg, shape)
            .padding(tokens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(space)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(space),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = subtitle,
                fontSize = tokens.bodySmall,
                color = close_color,
                modifier = Modifier.weight(1f)
            )
            if (onClose != null) {
                CircleIconButton(Icons.Default.Close, "Close", TextPrimary, onClick = onClose)
            }
        }

        // Dashed upload area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(primary_light.copy(alpha = 0.25f), shape)
                .dashedBorder(
                    color = Primary,
                    strokeWidth = 1.dp,
                    cornerRadius = tokens.cardCornerRadius * 0.5f
                )
                // Minimum height, so content is never clipped on small screens
                .heightIn(min = uploadBoxHeight ?: 0.dp)
                .padding(horizontal = tokens.screenPadding, vertical = tokens.cardPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(space)
            ) {
                Box(
                    modifier = Modifier
                        .size(tokens.fieldHeight)
                        .background(Primary, RoundedCornerShape(tokens.cardCornerRadius * 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = whiteBg,
                        modifier = Modifier.size(tokens.iconSize * 1.25f)
                    )
                }

                Text(
                    text = "Drag your file(s) to start uploading",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                // "OR" divider
                Row(
                    modifier = Modifier
                        .widthIn(max = tokens.fieldHeight * 4.5f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(space),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(Modifier.weight(1f), thickness = 1.dp, color = BorderGray)
                    Text(text = "OR", fontSize = tokens.caption, color = mutedText)
                    HorizontalDivider(Modifier.weight(1f), thickness = 1.dp, color = BorderGray)
                }

                OutlinedButton(
                    onClick = onBrowseClick,
                    modifier = Modifier.height(tokens.buttonHeight),
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.35f),
                    border = BorderStroke(1.dp, Primary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = whiteBg,
                        contentColor = Primary
                    ),
                    contentPadding = PaddingValues(horizontal = tokens.cardPadding)
                ) {
                    Text(
                        text = browseText ?: "Browse files",
                        fontSize = tokens.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Supported formats
        Text(text = supportedFormatsText, fontSize = tokens.caption, color = mutedText)

        // File list
        selectedImages.forEach { item ->
            key(item) {
                // Runs once per file and is cancelled when the file is removed
                LaunchedEffect(item) {
                    var progress = progressMap[item] ?: 0f
                    while (progress < 1f) {
                        delay(300)
                        if (pausedMap[item] != true) {
                            progress = (progress + 0.15f).coerceAtMost(1f)
                            progressMap[item] = progress
                        }
                    }
                }

                val remove = {
                    progressMap.remove(item)
                    pausedMap.remove(item)
                    onRemoveImage(item)
                }
                val progress = progressMap[item] ?: 0f

                if (progress < 1f) {
                    UploadingProgressCard(
                        progress = progress,
                        isPaused = pausedMap[item] == true,
                        onTogglePause = { pausedMap[item] = pausedMap[item] != true },
                        onCancel = remove
                    )
                } else {
                    val (name, size) = remember(item) { getFileDetails(context, item) }
                    CompletedFileCard(fileName = name, fileSize = size, onRemove = remove)
                }
            }
        }
    }
}

/** Round icon button shared by the header and the file cards. */
@Composable
private fun CircleIconButton(
    icon: ImageVector,
    description: String,
    tint: Color,
    background: Color = whiteBg,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    Box(
        modifier = Modifier
            .size(tokens.fieldHeight * 0.7f)
            .clip(CircleShape)
            .background(background)
            .border(1.dp, BorderGray, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, description, Modifier.size(tokens.iconSize * 0.85f), tint)
    }
}

/** Card shown while a file is uploading. */
@Composable
private fun UploadingProgressCard(
    progress: Float,
    isPaused: Boolean,
    onTogglePause: () -> Unit,
    onCancel: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val space = tokens.extraPadding
    val shape = RoundedCornerShape(tokens.cardCornerRadius * 0.5f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, shape)
            .padding(space),
        verticalArrangement = Arrangement.spacedBy(space)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(space),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (isPaused) "Paused" else "Uploading...",
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Text(
                    text = "${(progress * 100).toInt()}% completed",
                    fontSize = tokens.caption,
                    color = mutedText
                )
            }
            CircleIconButton(
                icon = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                description = if (isPaused) "Resume" else "Pause",
                tint = TextSecondary,
                onClick = onTogglePause
            )
            CircleIconButton(Icons.Default.Close, "Cancel", redText, redBg, onCancel)
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(space * 0.4f)
                .clip(CircleShape),
            color = Primary,
            trackColor = grey_border
        )
    }
}

/** Card shown after a file has uploaded. */
@Composable
private fun CompletedFileCard(fileName: String, fileSize: String, onRemove: () -> Unit) {
    val tokens = LocalAppTokens.current
    val space = tokens.extraPadding
    val extension = fileName.substringAfterLast('.', "").uppercase()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGray, RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
            .padding(space),
        horizontalArrangement = Arrangement.spacedBy(space),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // File type badge
        Column(
            modifier = Modifier
                .size(tokens.fieldHeight)
                .background(orangeBg, RoundedCornerShape(tokens.cardCornerRadius * 0.35f)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Folder, null, Modifier.size(tokens.iconSize), chartAmber)
            if (extension.isNotBlank()) {
                Text(
                    text = extension.take(4),
                    fontSize = tokens.label,
                    lineHeight = tokens.label,
                    color = Primary
                )
            }
        }

        Column(Modifier.weight(1f)) {
            Text(
                text = fileName,
                fontSize = tokens.bodySmall,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = fileSize, fontSize = tokens.caption, color = mutedText)
        }

        CircleIconButton(Icons.Default.Close, "Remove file", mutedText, onClick = onRemove)
    }
}

/** Reads the display name and size of a file. */
private fun getFileDetails(context: Context, item: Any?): Pair<String, String> {
    if (item !is Uri) {
        return (item?.toString()?.substringAfterLast("/") ?: "file") to "Unknown size"
    }
    var name = item.lastPathSegment ?: "file"
    var size = "Unknown size"
    try {
        context.contentResolver.query(item, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) name = cursor.getString(nameIndex) ?: name
                if (sizeIndex >= 0) size = formatBytes(cursor.getLong(sizeIndex))
            }
        }
    } catch (_: Exception) {
        // Keep the fallback values
    }
    return name to size
}

/** Converts bytes to a readable KB or MB value. */
private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = bytes / 1024.0
    return if (kb >= 1024) String.format(Locale.US, "%.1f MB", kb / 1024)
    else String.format(Locale.US, "%.0f KB", kb)
}