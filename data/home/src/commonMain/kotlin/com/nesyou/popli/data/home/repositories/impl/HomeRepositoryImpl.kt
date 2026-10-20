package com.nesyou.popli.data.home.repositories.impl

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.auth.AuthDataSource
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.home.repositories.HomeRepository
import com.nesyou.popli.data.home.responses.HomeResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class HomeRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val authDataSource: AuthDataSource
) : HomeRepository {

    override suspend fun getHome(categoryId: Long?): HomeResponse =
        withContext(appDispatchers.io) {
            val body = httpClient.get("home") {
                authDataSource.addAuthorization(this)

                if (categoryId != null)
                    parameter(key = "category_id", value = categoryId)
            }.body<Api<HomeResponse>>()

            body.data ?: error("Missing home data")
        }
}
