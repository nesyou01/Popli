package com.nesyou.popli.domain.home.repositories

import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.models.ImmutableList

interface HomeRepository {

    suspend fun getCategories(): ImmutableList<Category>

    suspend fun getHome(categoryId: Long? = null): Home

}
