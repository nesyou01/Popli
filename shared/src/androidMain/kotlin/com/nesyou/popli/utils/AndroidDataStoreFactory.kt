package com.nesyou.popli.utils

import android.content.Context
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import com.nesyou.popli.data.core.utils.DataStoreFactory
import me.tatarka.inject.annotations.Inject
import okio.FileSystem
import okio.Path.Companion.toPath

//
// Created by Youness Lagmah on 10/17/26.
//

@Inject
class AndroidDataStoreFactory(
    private val appContext: Context
) : DataStoreFactory {

    override fun <T> create(serializer: OkioSerializer<T>, fileName: String) =
        androidx.datastore.core.DataStoreFactory.create(
            storage =
                OkioStorage(
                    fileSystem = FileSystem.SYSTEM,
                    serializer = serializer,
                    producePath = {
                        appContext.filesDir.resolve(fileName).absolutePath.toPath()
                    },
                ),
        )

}