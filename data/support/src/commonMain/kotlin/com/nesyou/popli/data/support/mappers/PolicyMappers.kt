package com.nesyou.popli.data.support.mappers

import com.nesyou.popli.data.support.responses.PolicyDetailsResponse
import com.nesyou.popli.data.support.responses.PolicyResponse
import com.nesyou.popli.domain.policies.models.Policy
import com.nesyou.popli.domain.policies.models.PolicyDetails

internal fun PolicyResponse.toDomain(): Policy = Policy(
    id = id,
    title = title,
    slug = slug,
    description = description,
    icon = icon,
    iconUrl = iconUrl,
    effectiveAt = effectiveAt,
)

internal fun PolicyDetailsResponse.toDomain(): PolicyDetails = PolicyDetails(
    policy = Policy(
        id = id,
        title = title,
        slug = slug,
        description = description,
        icon = icon,
        iconUrl = iconUrl,
        effectiveAt = effectiveAt,
    ),
    body = body,
    bodyFormat = bodyFormat,
    updatedAt = updatedAt,
)
