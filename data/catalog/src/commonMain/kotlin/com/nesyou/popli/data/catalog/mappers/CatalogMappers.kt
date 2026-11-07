package com.nesyou.popli.data.catalog.mappers

import com.nesyou.popli.data.catalog.responses.ProductImageResponse
import com.nesyou.popli.data.catalog.responses.ProductSellerResponse
import com.nesyou.popli.data.core.responses.PublicUserResponse
import com.nesyou.popli.domain.catalog.models.ProductImage
import com.nesyou.popli.domain.catalog.models.ProductSeller
import com.nesyou.popli.domain.user.models.PublicUser

fun ProductImageResponse.toDomain(): ProductImage = ProductImage(
    id = id,
    url = url,
    sortOrder = sortOrder,
)

fun ProductSellerResponse.toDomain(): ProductSeller = ProductSeller(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
    isVerified = isVerified,
    rating = rating,
    reviewCount = reviewCount,
    createdAt = createdAt,
)

internal fun PublicUserResponse.toDomain(): PublicUser = PublicUser(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
)
