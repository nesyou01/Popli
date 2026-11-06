package com.nesyou.popli.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.nesyou.popli.data.core.database.PopliDatabase
import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.core.utils.DataStoreFactory
import com.nesyou.popli.utils.IOSDataStoreFactory
import kotlinx.cinterop.ExperimentalForeignApi
import me.tatarka.inject.annotations.Provides
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual interface PlatformSharedAppComponent {

    @OptIn(ExperimentalForeignApi::class)
    @Provides
    fun provideDatabaseBuilder(): RoomDatabase.Builder<PopliDatabase> {
        val directory = NSFileManager.defaultManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
        val path = requireNotNull(directory?.path) {
            "Unable to create Application Support directory for the database"
        }
        return Room.databaseBuilder<PopliDatabase>(name = "$path/${PopliDatabase.FILE_NAME}")
    }

    @Singleton
    @Provides
    fun provideDataStoreFactory(impl: IOSDataStoreFactory): DataStoreFactory = impl

}
