package com.nesyou.popli.ui.common.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import com.nesyou.popli.domain.sell.models.ListingMedia
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitPickerState
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.source
import io.github.vinceglb.filekit.startAccessingSecurityScopedResource
import io.github.vinceglb.filekit.stopAccessingSecurityScopedResource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun rememberImagePicker(
    maxItems: Int,
    onResult: (List<ListingMedia>) -> Unit,
    onError: () -> Unit,
    onLoading: (Boolean) -> Unit,
): () -> Unit {
    val scope = rememberCoroutineScope()
    val resultCallback by rememberUpdatedState(onResult)
    val errorCallback by rememberUpdatedState(onError)
    val loadingCallback by rememberUpdatedState(onLoading)
    val launcher = rememberFilePickerLauncher(
        type = FileKitType.Image,
        mode = FileKitMode.MultipleWithState(maxItems = maxItems.coerceIn(1, 10)),
        dialogSettings = imagePickerDialogSettings(),
        onError = {
            errorCallback()
            loadingCallback(false)
        },
        onResult = { selection ->
            when (selection) {
                is FileKitPickerState.Started -> loadingCallback(true)
                is FileKitPickerState.Progress -> Unit
                is FileKitPickerState.Failed -> {
                    errorCallback()
                    loadingCallback(false)
                }

                FileKitPickerState.Cancelled -> loadingCallback(false)
                is FileKitPickerState.Completed -> scope.launch {
                    try {
                        val images = withContext(Dispatchers.IO) {
                            selection.result.mapIndexed { index, file ->
                                val accessGranted = file.startAccessingSecurityScopedResource()
                                val bytes = try {
                                    readImageBytes(file.source())
                                } finally {
                                    if (accessGranted)
                                        file.stopAccessingSecurityScopedResource()
                                }
                                val type = requireNotNull(imageContentType(bytes))
                                require(hasValidImageDimensions(bytes))
                                ListingMedia(
                                    fileName = imageFileName(index = index, contentType = type),
                                    contentType = type,
                                    bytes = bytes,
                                )
                            }
                        }
                        if (images.isNotEmpty()) resultCallback(images)
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        errorCallback()
                    } finally {
                        loadingCallback(false)
                    }
                }
            }
        },
    )
    DisposableEffect(Unit) {
        onDispose { loadingCallback(false) }
    }
    return { if (maxItems > 0) launcher.launch() }
}

@Composable
internal expect fun imagePickerDialogSettings(): FileKitDialogSettings

internal expect fun hasValidImageDimensions(bytes: ByteArray): Boolean

internal fun imageContentType(bytes: ByteArray): String? = when {
    bytes.size >= 3 && bytes[0] == 0xff.toByte() && bytes[1] == 0xd8.toByte() && bytes[2] == 0xff.toByte() -> "image/jpeg"
    bytes.size >= 8 && bytes.take(8) == listOf(
        137,
        80,
        78,
        71,
        13,
        10,
        26,
        10
    ).map { it.toByte() } -> "image/png"

    bytes.size >= 12 && bytes.decodeToString(0, 4) == "RIFF" && bytes.decodeToString(
        8,
        12
    ) == "WEBP" -> "image/webp"

    else -> null
}

internal fun imageFileName(index: Int, contentType: String): String =
    "photo_${index}.${
        when (contentType) {
            "image/png" -> "png"; "image/webp" -> "webp"; else -> "jpg"
        }
    }"
