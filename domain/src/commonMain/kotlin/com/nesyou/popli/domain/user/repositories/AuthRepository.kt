package com.nesyou.popli.domain.user.repositories

interface AuthRepository {

    suspend fun logout()

    suspend fun register(
        email: String,
        name: String,
        password: String,
        passwordConfirmation: String,
    ): Boolean

    suspend fun login(id: String, password: String): Boolean

}
