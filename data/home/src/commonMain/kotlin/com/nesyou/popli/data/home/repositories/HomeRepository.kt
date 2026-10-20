package com.nesyou.popli.data.home.repositories

import com.nesyou.popli.data.home.responses.HomeResponse

interface HomeRepository {
    suspend fun getHome(categoryId: Long? = null): HomeResponse

}
