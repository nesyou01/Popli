package com.nesyou.popli.data.core.responses

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

//
// Created by Youness Lagmah on 9/11/26.
//

@Serializable
data class ErrorResponse(
    val error: Error,
) {
    @Serializable
    data class Error(
        val message: String,
        val details: JsonElement? = null,
    )
}
