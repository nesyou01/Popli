package com.nesyou.popli.domain.policies.repositories

import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.policies.models.Policy
import com.nesyou.popli.domain.policies.models.PolicyDetails

interface PoliciesRepository {
    suspend fun getPolicies(): ImmutableList<Policy>
    suspend fun getPolicy(id: Long): PolicyDetails
}
