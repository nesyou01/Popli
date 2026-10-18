package com.nesyou.popli.data.core.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 9/11/26.
//

@Serializable
data class ErrorResponse(
    @SerialName("message")
    val message: String
)
