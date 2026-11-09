package com.nesyou.popli.domain.support.models

import com.nesyou.popli.domain.models.ImmutableList

data class SupportTopicDetails(
    val topic: SupportTopic,
    val articles: ImmutableList<SupportArticleSummary>,
)
