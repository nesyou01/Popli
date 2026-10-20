package com.nesyou.popli.domain.home.repositories

import com.nesyou.popli.domain.home.models.Home

interface HomeRepository {

    suspend fun getHome(categoryId: Long? = null): Home

}
