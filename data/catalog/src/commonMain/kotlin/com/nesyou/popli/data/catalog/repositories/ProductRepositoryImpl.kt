package com.nesyou.popli.data.catalog.repositories

import com.nesyou.popli.data.catalog.mappers.toDomain
import com.nesyou.popli.data.catalog.responses.ProductResultResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.utils.getBody
import com.nesyou.popli.domain.product.models.ProductDetails
import com.nesyou.popli.domain.product.repositories.ProductRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class ProductRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
) : ProductRepository {

    override suspend fun getProduct(productId: Long): ProductDetails =
        withContext(appDispatchers.io) {
            val response = httpClient.getBody<Api<ProductResultResponse>>("products/$productId")
            requireNotNull(response.data).product.toDomain()
        }
}
