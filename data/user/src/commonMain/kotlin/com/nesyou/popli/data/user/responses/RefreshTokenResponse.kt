package com.nesyou.popli.data.user.responses

import kotlinx.serialization.Serializable

@Serializable
internal class RefreshTokenResponse(val accessToken: String, val refreshToken: String)
