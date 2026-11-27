package com.nesyou.popli.data.user.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.user.models.BidCounts
import com.nesyou.popli.domain.user.models.BidsFilter
import com.nesyou.popli.domain.user.models.MyBid
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import me.tatarka.inject.annotations.Inject

@Inject
class MyBidsPager(
    private val repository: ProfileRepository,
) {

    operator fun invoke(
        filter: BidsFilter = BidsFilter.All,
        onCountsChanged: (BidCounts) -> Unit = {},
    ): Pager<Int, MyBid> =
        pagePager { page, perPage ->
            repository.getBids(
                page = page,
                perPage = perPage,
                filter = filter,
            ).also { onCountsChanged(it.counts) }.page
        }

}
