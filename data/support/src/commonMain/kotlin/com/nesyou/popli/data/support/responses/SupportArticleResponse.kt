package com.nesyou.popli.data.support.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SupportArticleResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("title")
    val title: String,
    @SerialName("slug")
    val slug: String,
    @SerialName("summary")
    val summary: String,
    @SerialName("body")
    val body: String,
    @SerialName("body_format")
    val bodyFormat: String,
    @SerialName("topic")
    val topic: SupportTopicResponse,
)
