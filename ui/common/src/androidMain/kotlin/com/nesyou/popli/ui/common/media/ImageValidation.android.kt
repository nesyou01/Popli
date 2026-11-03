package com.nesyou.popli.ui.common.media

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings

@Composable
internal actual fun imagePickerDialogSettings(): FileKitDialogSettings = FileKitDialogSettings.createDefault()

internal actual fun hasValidImageDimensions(bytes: ByteArray): Boolean {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    return options.outWidth in 1..4096 && options.outHeight in 1..4096
}
