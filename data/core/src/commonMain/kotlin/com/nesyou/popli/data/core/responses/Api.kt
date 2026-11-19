package com.nesyou.popli.data.core.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 10/17/26.
//

@Serializable
data class Api<T>(
    @SerialName("success")
    val success: Boolean,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: T?
)
