package com.nesyou.popli.data.core.exceptions

import kotlinx.serialization.json.JsonElement

//
// Created by Youness Lagmah on 9/11/26.
//

class ApiException(
    override val message: String?,
    val details: JsonElement? = null,
    val statusCode: Int? = null,
) : Exception()
