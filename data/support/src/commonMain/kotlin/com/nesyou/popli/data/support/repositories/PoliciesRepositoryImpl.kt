package com.nesyou.popli.data.support.repositories

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.utils.getApiData
import com.nesyou.popli.data.support.mappers.toDomain
import com.nesyou.popli.data.support.responses.PolicyDetailsResponse
import com.nesyou.popli.data.support.responses.PolicyResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.policies.models.Policy
import com.nesyou.popli.domain.policies.models.PolicyDetails
import com.nesyou.popli.domain.policies.repositories.PoliciesRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class PoliciesRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
) : PoliciesRepository {
    override suspend fun getPolicies(): ImmutableList<Policy> = withContext(appDispatchers.io) {
        ImmutableList(httpClient.getApiData<List<PolicyResponse>>("policies").map { it.toDomain() })
    }

    override suspend fun getPolicy(id: Long): PolicyDetails = withContext(appDispatchers.io) {
        httpClient.getApiData<PolicyDetailsResponse>("policies/$id").toDomain()
    }
}
