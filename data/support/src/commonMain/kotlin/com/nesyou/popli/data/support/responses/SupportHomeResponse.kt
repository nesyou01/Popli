package com.nesyou.popli.data.support.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SupportHomeResponse(
    @SerialName("email")
    val email: String?,
    @SerialName("topics")
    val topics: List<SupportTopicResponse>,
)
