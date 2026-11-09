package com.nesyou.popli.domain.support.models

import com.nesyou.popli.domain.models.ImmutableList

data class SupportHome(
    val email: String?,
    val topics: ImmutableList<SupportTopic>,
)
