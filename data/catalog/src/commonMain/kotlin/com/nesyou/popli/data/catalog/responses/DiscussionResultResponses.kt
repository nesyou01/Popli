package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class QuestionResultResponse(val question: ProductQuestionResponse)

@Serializable
internal data class ReplyResultResponse(val reply: ProductReplyResponse)
