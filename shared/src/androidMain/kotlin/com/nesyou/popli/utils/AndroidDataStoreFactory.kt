package com.nesyou.popli.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import com.google.crypto.tink.integration.android.AndroidKeystore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.utils.DataStoreFactory
import kotlinx.coroutines.SupervisorJob
import me.tatarka.inject.annotations.Inject
import okio.FileSystem
import okio.Path.Companion.toPath
import java.io.IOException
import java.security.GeneralSecurityException

//
// Created by Youness Lagmah on 10/17/26.
//

@Inject
class AndroidDataStoreFactory(
    private val appContext: Context,
    private val appDispatchers: AppDispatchers,
) : DataStoreFactory {

    override fun <T> createSecure(
        serializer: OkioSerializer<T>,
        fileName: String,
    ): DataStore<T> {
        val encryptedSerializer = TinkSessionSerializer(serializer) {
            val alias = "popli.datastore.$fileName"
            try {
                if (!AndroidKeystore.hasKey(alias)) AndroidKeystore.generateNewAes256GcmKey(alias)
                AndroidKeystore.getAead(alias)
            } catch (exception: GeneralSecurityException) {
                throw IOException("Could not load Android session key", exception)
            }
        }
        val storage = OkioStorage(
            fileSystem = FileSystem.SYSTEM,
            serializer = encryptedSerializer,
            producePath = { appContext.filesDir.resolve(fileName).absolutePath.toPath() },
        )
        return DataStore.Builder(storage = storage, context = appDispatchers.io + SupervisorJob())
            .build()
    }
}
