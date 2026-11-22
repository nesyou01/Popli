package com.nesyou.popli.data.home.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.domain.home.models.AuctionFilters
import com.nesyou.popli.domain.home.repositories.HomeRepository
import me.tatarka.inject.annotations.Inject

@Inject
class AuctionPager(
    private val repository: HomeRepository,
) {

    operator fun invoke(
        feed: AuctionFeed,
        categoryId: String? = null,
        filters: AuctionFilters = AuctionFilters(),
    ): Pager<Int, Auction> =
        pagePager { page, perPage ->
            repository.getAuctions(
                feed = feed,
                categoryId = categoryId,
                filters = filters,
                page = page,
                perPage = perPage,
            )
        }

}
