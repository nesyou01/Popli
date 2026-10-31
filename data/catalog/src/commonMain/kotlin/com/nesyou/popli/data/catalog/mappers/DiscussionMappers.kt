package com.nesyou.popli.data.catalog.mappers

import com.nesyou.popli.data.catalog.responses.ProductQuestionResponse
import com.nesyou.popli.data.catalog.responses.ProductReplyResponse
import com.nesyou.popli.domain.discussions.models.ProductQuestion
import com.nesyou.popli.domain.discussions.models.ProductReply

internal fun ProductQuestionResponse.toDomain(): ProductQuestion = ProductQuestion(
    id = id,
    productId = productId,
    repliesCount = repliesCount,
    body = body,
    createdAt = createdAt,
    user = user.toDomain(),
    isSeller = isSeller,
    canDelete = canDelete,
)

internal fun ProductReplyResponse.toDomain(): ProductReply = ProductReply(
    id = id,
    questionId = questionId,
    body = body,
    createdAt = createdAt,
    user = user.toDomain(),
    isSeller = isSeller,
    canDelete = canDelete,
)
