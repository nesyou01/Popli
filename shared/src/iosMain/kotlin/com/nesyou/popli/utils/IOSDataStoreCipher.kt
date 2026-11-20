package com.nesyou.popli.utils

import androidx.datastore.core.CorruptionException
import kotlinx.cinterop.COpaquePointer
import kotlinx.cinterop.COpaquePointerVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.IntVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import okio.IOException
import platform.CoreFoundation.CFDataCreate
import platform.CoreFoundation.CFDataGetBytePtr
import platform.CoreFoundation.CFDataGetLength
import platform.CoreFoundation.CFDataRef
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFDictionarySetValue
import platform.CoreFoundation.CFNumberCreate
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFNumberIntType
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Security.SecItemCopyMatching
import platform.Security.SecKeyCopyPublicKey
import platform.Security.SecKeyCreateDecryptedData
import platform.Security.SecKeyCreateEncryptedData
import platform.Security.SecKeyCreateRandomKey
import platform.Security.SecKeyRef
import platform.Security.errSecItemNotFound
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrApplicationTag
import platform.Security.kSecAttrIsPermanent
import platform.Security.kSecAttrKeyClass
import platform.Security.kSecAttrKeyClassPrivate
import platform.Security.kSecAttrKeySizeInBits
import platform.Security.kSecAttrKeyType
import platform.Security.kSecAttrKeyTypeECSECPrimeRandom
import platform.Security.kSecClass
import platform.Security.kSecClassKey
import platform.Security.kSecKeyAlgorithmECIESEncryptionCofactorVariableIVX963SHA256AESGCM
import platform.Security.kSecPrivateKeyAttrs
import platform.Security.kSecReturnRef

@OptIn(ExperimentalForeignApi::class)
internal class IOSDataStoreCipher(fileName: String) {
    private val tag = "com.nesyou.popli.datastore.$fileName".encodeToByteArray()

    fun encrypt(bytes: ByteArray): ByteArray =
        withReference(findPrivateKey() ?: createPrivateKey()) { privateKey ->
            val publicKey = SecKeyCopyPublicKey(privateKey) ?: throw IOException("Session public key unavailable")
            withReference(publicKey) {
                withReference(bytes.toCFData()) { plaintext ->
                    val encrypted = SecKeyCreateEncryptedData(
                        publicKey, kSecKeyAlgorithmECIESEncryptionCofactorVariableIVX963SHA256AESGCM, plaintext, null,
                    ) ?: throw IOException("Could not encrypt session data")
                    withReference(encrypted, ::readData)
                }
            }
        }

    fun decrypt(bytes: ByteArray): ByteArray {
        if (bytes.isEmpty()) throw CorruptionException("Incomplete encrypted session")
        val privateKey = findPrivateKey() ?: throw CorruptionException("Session key is unavailable")
        return withReference(privateKey) {
            withReference(bytes.toCFData()) { encrypted ->
                val plaintext = SecKeyCreateDecryptedData(
                    privateKey, kSecKeyAlgorithmECIESEncryptionCofactorVariableIVX963SHA256AESGCM, encrypted, null,
                ) ?: throw CorruptionException("Session authentication failed")
                withReference(plaintext, ::readData)
            }
        }
    }

    private fun findPrivateKey(): SecKeyRef? = memScoped {
        withReference(tag.toCFData()) { applicationTag ->
            withReference(
                dictionary(
                    kSecClass to kSecClassKey,
                    kSecAttrApplicationTag to applicationTag,
                    kSecAttrKeyClass to kSecAttrKeyClassPrivate,
                    kSecReturnRef to kCFBooleanTrue,
                )
            ) { query ->
                val result = alloc<COpaquePointerVar>()
                when (val status = SecItemCopyMatching(query, result.ptr)) {
                    errSecSuccess -> result.value?.reinterpret()
                    errSecItemNotFound -> null
                    else -> throw IOException("Could not read session key from Keychain ($status)")
                }
            }
        }
    }

    private fun createPrivateKey(): SecKeyRef = memScoped {
        val bits = alloc<IntVar>().apply { value = 256 }
        val keySize = requireNotNull(CFNumberCreate(null, kCFNumberIntType, bits.ptr))
        withReference(keySize) {
            withReference(tag.toCFData()) { applicationTag ->
                withReference(
                    dictionary(
                        kSecAttrApplicationTag to applicationTag,
                        kSecAttrIsPermanent to kCFBooleanTrue,
                        kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
                    )
                ) { privateAttributes ->
                    withReference(
                        dictionary(
                            kSecAttrKeyType to kSecAttrKeyTypeECSECPrimeRandom,
                            kSecAttrKeySizeInBits to keySize,
                            kSecPrivateKeyAttrs to privateAttributes,
                        )
                    ) { attributes ->
                        SecKeyCreateRandomKey(attributes, null)
                            ?: throw IOException("Could not create session key in Keychain")
                    }
                }
            }
        }
    }

    private fun dictionary(vararg entries: Pair<COpaquePointer?, COpaquePointer?>): CFDictionaryRef {
        val dictionary = requireNotNull(
            CFDictionaryCreateMutable(null, 0, kCFTypeDictionaryKeyCallBacks.ptr, kCFTypeDictionaryValueCallBacks.ptr)
        )
        for ((key, value) in entries) {
            CFDictionarySetValue(dictionary, key, value)
        }
        return dictionary
    }

    private fun ByteArray.toCFData(): CFDataRef = usePinned {
        requireNotNull(CFDataCreate(null, it.addressOf(0).reinterpret(), size.toLong()))
    }

    private fun readData(data: CFDataRef): ByteArray =
        requireNotNull(CFDataGetBytePtr(data)).readBytes(CFDataGetLength(data).toInt())

    private inline fun <T : COpaquePointer, R> withReference(reference: T, block: (T) -> R): R =
        try {
            block(reference)
        } finally {
            CFRelease(reference)
        }
}
