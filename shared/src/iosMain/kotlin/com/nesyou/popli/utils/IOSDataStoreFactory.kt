package com.nesyou.popli.utils

import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import com.nesyou.popli.data.core.utils.DataStoreFactory
import kotlinx.cinterop.ExperimentalForeignApi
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
class IOSDataStoreFactory : DataStoreFactory {

    @OptIn(ExperimentalForeignApi::class)
    override fun <T> create(
        serializer: OkioSerializer<T>,
        fileName: String
    ): DataStore<T> =
        androidx.datastore.core.DataStoreFactory.create(
            storage =
                OkioStorage(
                    fileSystem = FileSystem.SYSTEM,
                    serializer = serializer,
                    producePath = {
                        val documentDirectory: NSURL? =
                            NSFileManager.defaultManager.URLForDirectory(
                                directory = NSDocumentDirectory,
                                inDomain = NSUserDomainMask,
                                appropriateForURL = null,
                                create = false,
                                error = null,
                            )
                        (requireNotNull(documentDirectory).path + "/${fileName}").toPath()
                    },
                ),
        )

}
