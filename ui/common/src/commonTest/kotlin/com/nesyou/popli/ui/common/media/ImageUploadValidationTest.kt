package com.nesyou.popli.ui.common.media

import com.nesyou.popli.domain.sell.models.ListingMedia
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ImageUploadValidationTest {
    @Test
    fun supportsListingAndAvatarSizeLimits() {
        val avatarLimit = 2 * 1024 * 1024
        val listingLimit = 5 * 1024 * 1024
        val avatar = ListingMedia(fileName = "avatar.jpg", contentType = "image/jpeg", bytes = ByteArray(avatarLimit))
        assertTrue(avatar.isValidImageUpload(maxBytes = avatarLimit))
        val largerPhoto = avatar.copy(bytes = ByteArray(avatarLimit + 1))
        assertFalse(largerPhoto.isValidImageUpload(maxBytes = avatarLimit))
        assertTrue(largerPhoto.isValidImageUpload())
        assertTrue(avatar.copy(bytes = ByteArray(listingLimit)).isValidImageUpload())
        assertFalse(avatar.copy(bytes = ByteArray(listingLimit + 1)).isValidImageUpload())
        assertFalse(avatar.copy(bytes = byteArrayOf()).isValidImageUpload())
    }

    @Test
    fun rejectsUnsafeOrMissingFilenames() {
        val photo = ListingMedia(fileName = "photo.png", contentType = "image/png", bytes = byteArrayOf(1))
        for (fileName in listOf("", " ", "bad\".png", "bad\r.png", "bad\n.png", "folder/photo.png", "folder\\photo.png")) {
            assertFalse(photo.copy(fileName = fileName).isValidImageUpload(), fileName)
        }
        assertTrue(photo.isValidImageUpload())
    }

    @Test
    fun acceptsOnlySupportedImageContentTypes() {
        val photo = ListingMedia(fileName = "photo.jpg", contentType = "image/jpeg", bytes = byteArrayOf(1))
        for (contentType in listOf("image/jpeg", "image/png", "image/webp")) {
            assertTrue(photo.copy(contentType = contentType).isValidImageUpload())
        }
        assertFalse(photo.copy(contentType = "image/gif").isValidImageUpload())
    }
}
