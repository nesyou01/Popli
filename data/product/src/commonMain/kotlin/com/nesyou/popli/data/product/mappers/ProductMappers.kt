package com.nesyou.popli.data.product.mappers

import com.nesyou.popli.data.product.responses.ProductAuthenticityResponse
import com.nesyou.popli.data.product.responses.ProductDetailsResponse
import com.nesyou.popli.data.product.responses.ProductImageResponse
import com.nesyou.popli.data.product.responses.ProductOfferResponse
import com.nesyou.popli.data.product.responses.ProductReviewsResponse
import com.nesyou.popli.data.product.responses.ProductSellerResponse
import com.nesyou.popli.data.product.responses.ProductShippingResponse
import com.nesyou.popli.data.product.responses.ProductVariantResponse
import com.nesyou.popli.domain.home.models.ProductCondition
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.product.models.ProductAuthenticity
import com.nesyou.popli.domain.product.models.ProductDetails
import com.nesyou.popli.domain.product.models.ProductImage
import com.nesyou.popli.domain.product.models.ProductOffer
import com.nesyou.popli.domain.product.models.ProductReviews
import com.nesyou.popli.domain.product.models.ProductSeller
import com.nesyou.popli.domain.product.models.ProductShipping
import com.nesyou.popli.domain.product.models.ProductVariant

internal fun ProductDetailsResponse.toDomain(): ProductDetails = ProductDetails(
    id = id,
    categoryId = categoryId,
    title = title,
    description = description,
    condition = ProductCondition.entries.first { it.value == condition },
    conditionLabel = conditionLabel,
    attributes = attributes.toMap(),
    imageUrl = imageUrl,
    images = ImmutableList(images.map { it.toDomain() }),
    offer = offer?.toDomain(),
    seller = seller.toDomain(),
    reviews = reviews.toDomain(),
    questionsCount = questionsCount,
    shipping = shipping.toDomain(),
    authenticity = authenticity.toDomain(),
    isFavorited = isFavorited,
    favoritesSupported = favoritesSupported,
)

internal fun ProductImageResponse.toDomain(): ProductImage = ProductImage(
    id = id,
    url = url,
    sortOrder = sortOrder,
)

internal fun ProductOfferResponse.toDomain(): ProductOffer = ProductOffer(
    id = id,
    priceMinor = priceMinor,
    currency = currency,
    isActive = isActive,
    availableQuantity = availableQuantity,
    isInStock = isInStock,
    canPurchase = canPurchase,
    variants = ImmutableList(variants.map { it.toDomain() }),
)

internal fun ProductVariantResponse.toDomain(): ProductVariant = ProductVariant(
    id = id,
    name = name,
    attributes = attributes.toMap(),
    availableQuantity = availableQuantity,
    isAvailable = isAvailable,
)

internal fun ProductSellerResponse.toDomain(): ProductSeller = ProductSeller(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
    isVerified = isVerified,
    rating = rating,
    reviewCount = reviewCount,
    createdAt = createdAt,
)

internal fun ProductReviewsResponse.toDomain(): ProductReviews = ProductReviews(
    scope = scope,
    count = count,
    rating = rating,
)

internal fun ProductShippingResponse.toDomain(): ProductShipping = ProductShipping(
    shipsFromCity = shipsFromCity,
    shipsFromCountry = shipsFromCountry,
    deliveryMinBusinessDays = deliveryMinBusinessDays,
    deliveryMaxBusinessDays = deliveryMaxBusinessDays,
)

internal fun ProductAuthenticityResponse.toDomain(): ProductAuthenticity = ProductAuthenticity(
    isVerified = isVerified,
    verifiedAt = verifiedAt,
)
