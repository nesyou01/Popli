package com.nesyou.popli.data.auction.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class AuctionResultResponse(val auction: AuctionDetailsResponse)

@Serializable
internal data class QuestionResultResponse(val question: ProductQuestionResponse)

@Serializable
internal data class ReplyResultResponse(val reply: ProductReplyResponse)
