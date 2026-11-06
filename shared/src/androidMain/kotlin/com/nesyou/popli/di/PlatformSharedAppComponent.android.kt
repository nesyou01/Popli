package com.nesyou.popli.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nesyou.popli.data.core.database.PopliDatabase
import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.core.utils.DataStoreFactory
import com.nesyou.popli.utils.AndroidDataStoreFactory
import me.tatarka.inject.annotations.Provides

actual interface PlatformSharedAppComponent {

    @Provides
    fun provideDatabaseBuilder(context: Context): RoomDatabase.Builder<PopliDatabase> {
        val appContext = context.applicationContext
        return Room.databaseBuilder<PopliDatabase>(
            context = appContext,
            name = appContext.getDatabasePath(PopliDatabase.FILE_NAME).absolutePath,
        )
    }

    @Singleton
    @Provides
    fun provideDataStoreFactory(impl: AndroidDataStoreFactory): DataStoreFactory = impl

}
