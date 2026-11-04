package com.nesyou.popli.data.home.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.repositories.HomeRepository
import me.tatarka.inject.annotations.Inject

@Inject
class CategoryPager(private val repository: HomeRepository) {
    operator fun invoke(): Pager<Int, Category> = pagePager(pageSize = 8) { page, perPage ->
        repository.getCategories(page = page, perPage = perPage)
    }
}
