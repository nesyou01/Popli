package com.nesyou.popli.data.product.repositories

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.auth.AuthDataSource
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.product.mappers.toDomain
import com.nesyou.popli.data.product.responses.ProductResultResponse
import com.nesyou.popli.domain.product.models.ProductDetails
import com.nesyou.popli.domain.product.repositories.ProductRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class ProductRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val authDataSource: AuthDataSource,
) : ProductRepository {

    override suspend fun getProduct(productId: Long): ProductDetails =
        withContext(appDispatchers.io) {
            val response = httpClient.get("products/$productId") {
                authDataSource.addAuthorization(this)
            }.body<Api<ProductResultResponse>>()
            requireNotNull(response.data).product.toDomain()
        }
}
