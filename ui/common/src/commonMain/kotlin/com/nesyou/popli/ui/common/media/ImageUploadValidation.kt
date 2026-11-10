package com.nesyou.popli.ui.common.media

import com.nesyou.popli.domain.sell.models.ListingMedia

fun ListingMedia.isValidImageUpload(maxBytes: Int = 5 * 1024 * 1024): Boolean = bytes.isNotEmpty() && bytes.size <= maxBytes &&
    contentType in setOf("image/jpeg", "image/png", "image/webp") &&
    fileName.isNotBlank() && fileName.none { it in "\"\r\n\\/" }
