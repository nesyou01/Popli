package com.nesyou.popli.domain.support.repositories

import com.nesyou.popli.domain.support.models.SupportArticle
import com.nesyou.popli.domain.support.models.SupportHome
import com.nesyou.popli.domain.support.models.SupportTopicDetails

interface SupportRepository {
    suspend fun getSupport(): SupportHome

    suspend fun getTopic(slug: String): SupportTopicDetails

    suspend fun getArticle(slug: String): SupportArticle
}
