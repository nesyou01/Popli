package com.nesyou.popli.data.user.repositories


//
// Created by Youness Lagmah on 9/11/26.
//

interface AuthRepository {


    suspend fun logout()


    /**
     *
     * @return true on successful registrations
     * @throws Exception will be thrown on failure
     */
    suspend fun register(
        email: String,
        name: String,
        password: String,
        passwordConfirmation: String
    ): Boolean


    suspend fun login(id: String, password: String): Boolean

}
