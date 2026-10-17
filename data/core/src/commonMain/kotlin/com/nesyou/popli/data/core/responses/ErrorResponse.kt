package com.nesyou.popli.data.core.responses

import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 9/11/26.
//

@Serializable
data class ErrorResponse(
    val detail: String,
    val title: String
)
