package com.nesyou.popli.ui.common.utils

import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.network_issue
import com.nesyou.popli.resources.unknown_issue
import org.jetbrains.compose.resources.getString

suspend fun Throwable.localizedMessage(): String = when (this) {
    is ApiException -> message?.takeIf { it.isNotBlank() }
        ?: getString(Res.string.unknown_issue)
    is kotlinx.io.IOException -> getString(Res.string.network_issue)
    else -> getString(Res.string.unknown_issue)
}
