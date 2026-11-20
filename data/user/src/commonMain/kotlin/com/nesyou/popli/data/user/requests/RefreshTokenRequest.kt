package com.nesyou.popli.data.user.requests

import kotlinx.serialization.Serializable

@Serializable
internal class RefreshTokenRequest(val refreshToken: String)
