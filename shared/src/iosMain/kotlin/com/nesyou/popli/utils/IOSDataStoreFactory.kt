package com.nesyou.popli.utils

import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.utils.DataStoreFactory
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.SupervisorJob
import me.tatarka.inject.annotations.Inject
import okio.FileSystem
import okio.Path.Companion.toPath
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

//
// Created by Youness Lagmah on 10/17/26.
//

@Inject
class IOSDataStoreFactory(
    private val appDispatchers: AppDispatchers,
) : DataStoreFactory {

    @OptIn(ExperimentalForeignApi::class)
    override fun <T> createSecure(
        serializer: OkioSerializer<T>,
        fileName: String,
    ): DataStore<T> {
        val cipher = IOSDataStoreCipher(fileName)
        val storage = OkioStorage(
            fileSystem = FileSystem.SYSTEM,
            serializer = SecureSerializer(
                serializer = serializer,
                encrypt = cipher::encrypt,
                decrypt = cipher::decrypt,
            ),
            producePath = {
                val directory: NSURL? = NSFileManager.defaultManager.URLForDirectory(
                    directory = NSDocumentDirectory,
                    inDomain = NSUserDomainMask,
                    appropriateForURL = null,
                    create = false,
                    error = null,
                )
                requireNotNull(directory?.path).toPath() / fileName
            },
        )
        return DataStore.Builder(storage = storage, context = appDispatchers.io + SupervisorJob())
            .build()
    }
}
