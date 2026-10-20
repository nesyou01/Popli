package com.nesyou.popli.data.user.mappers

import com.nesyou.popli.data.user.responses.UserResponse
import com.nesyou.popli.domain.user.models.User

internal fun UserResponse.toDomain(): User = User(id = id)
