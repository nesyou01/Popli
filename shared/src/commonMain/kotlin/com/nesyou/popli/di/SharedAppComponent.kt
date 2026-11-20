package com.nesyou.popli.di

import androidx.room.RoomDatabase
import com.nesyou.popli.data.catalog.di.DataCatalogComponent
import com.nesyou.popli.data.catalog.local.daos.CartDao
import com.nesyou.popli.data.catalog.local.daos.ProductDao
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.constants.NetworkConstants.BASE_API_URL
import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.core.utils.throwOnError
import com.nesyou.popli.data.explore.di.DataExploreComponent
import com.nesyou.popli.data.home.di.DataHomeComponent
import com.nesyou.popli.data.notifications.di.DataNotificationsComponent
import com.nesyou.popli.data.reels.di.DataReelsComponent
import com.nesyou.popli.data.support.di.DataSupportComponent
import com.nesyou.popli.data.user.di.DataUserComponent
import com.nesyou.popli.data.user.session.AuthSessionManager
import com.nesyou.popli.database.PopliDatabase
import com.nesyou.popli.database.createPopliDatabase
import com.nesyou.popli.utils.NetworkEngineFactory
import com.nesyou.popli.utils.installApiAuth
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.accept
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import me.tatarka.inject.annotations.Provides

//
// Created by Youness Lagmah on 9/7/26.
//

interface SharedAppComponent :
    DataCatalogComponent,
    DataNotificationsComponent,
    DataReelsComponent,
    DataExploreComponent,
    DataSupportComponent,
    DataUserComponent,
    DataHomeComponent,
    PlatformSharedAppComponent,
    DaoComponent {

    val database: PopliDatabase
    val cartDao: CartDao
    val productDao: ProductDao

    @Singleton
    @Provides
    fun providePopliDatabase(builder: RoomDatabase.Builder<PopliDatabase>): PopliDatabase =
        createPopliDatabase(builder)

    @Singleton
    @Provides
    fun provideAppDispatchers(): AppDispatchers = AppDispatchers()


    @Singleton
    @Provides
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }


    @Provides
    @Singleton
    fun providesHttpClient(
        json: Json,
        sessionManager: AuthSessionManager,
    ): HttpClient =
        HttpClient(NetworkEngineFactory) {
            defaultRequest {
                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)
                url(BASE_API_URL)
            }

            install(ContentNegotiation) {
                json(json)
            }

            install(HttpTimeout)

            HttpResponseValidator {
                validateResponse { response ->
                    response.throwOnError()
                }
            }

            installApiAuth(loadSession = sessionManager::current, refresh = sessionManager::refresh)

            install(Logging) {
                level = LogLevel.INFO
                logger = object : Logger {
                    override fun log(message: String) {
                        // TODO: add a custom logger
                        println("HTTP $message")
                    }
                }
            }
        }

}
