package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 10/21/26.
//

@Serializable
internal data class CollectionResponse<T>(
    @SerialName("data")
    val data: List<T>,
)
