package com.nesyou.popli.data.core.utils

import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.OkioSerializer

//
// Created by Youness Lagmah on 10/17/26.
//

interface DataStoreFactory {

    fun <T> createSecure(
        serializer: OkioSerializer<T>,
        fileName: String,
    ): DataStore<T>

}
