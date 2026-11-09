package com.nesyou.popli.data.support.mappers

import com.nesyou.popli.data.support.responses.SupportArticleResponse
import com.nesyou.popli.data.support.responses.SupportArticleSummaryResponse
import com.nesyou.popli.data.support.responses.SupportHomeResponse
import com.nesyou.popli.data.support.responses.SupportTopicResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.support.models.SupportArticle
import com.nesyou.popli.domain.support.models.SupportArticleSummary
import com.nesyou.popli.domain.support.models.SupportHome
import com.nesyou.popli.domain.support.models.SupportTopic
import com.nesyou.popli.domain.support.models.SupportTopicDetails

internal fun SupportHomeResponse.toDomain(): SupportHome = SupportHome(
    email = email,
    topics = ImmutableList(topics.map { it.toDomain() }),
)

internal fun SupportTopicResponse.toDomain(): SupportTopic = SupportTopic(
    id = id,
    title = title,
    slug = slug,
    description = description,
    icon = icon,
    iconUrl = iconUrl,
)

internal fun SupportTopicResponse.toDetails(): SupportTopicDetails = SupportTopicDetails(
    topic = toDomain(),
    articles = ImmutableList(requireNotNull(articles).map { it.toDomain() }),
)

internal fun SupportArticleSummaryResponse.toDomain(): SupportArticleSummary = SupportArticleSummary(
    id = id,
    title = title,
    slug = slug,
    summary = summary,
)

internal fun SupportArticleResponse.toDomain(): SupportArticle = SupportArticle(
    id = id,
    title = title,
    slug = slug,
    summary = summary,
    body = body,
    bodyFormat = bodyFormat,
    topic = topic.toDomain(),
)
