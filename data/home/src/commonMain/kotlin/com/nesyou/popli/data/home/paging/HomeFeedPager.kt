package com.nesyou.popli.data.home.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.home.repositories.HomeRepository
import me.tatarka.inject.annotations.Inject

@Inject
class HomeFeedPager(
    private val repository: HomeRepository,
) {
    operator fun invoke(): Pager<Int, HomeFeedItem> =
        pagePager { page, perPage ->
            repository.getHomeFeed(page = page, perPage = perPage)
        }
}
