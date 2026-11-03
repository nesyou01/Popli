@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package com.nesyou.popli.ui.common.media

import androidx.compose.runtime.Composable
import androidx.compose.ui.uikit.LocalUIViewController
import io.github.vinceglb.filekit.dialogs.FileKitAssetRepresentationMode
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIImage

@Composable
internal actual fun imagePickerDialogSettings(): FileKitDialogSettings = FileKitDialogSettings(
    assetRepresentationMode = FileKitAssetRepresentationMode.Compatible,
    presenter = LocalUIViewController.current,
)

internal actual fun hasValidImageDimensions(bytes: ByteArray): Boolean {
    if (bytes.isEmpty()) return false
    val data = bytes.usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.toULong()) }
    val image = UIImage.imageWithData(data) ?: return false
    return image.size.useContents {
        width * image.scale in 1.0..4096.0 && height * image.scale in 1.0..4096.0
    }
}
