package com.nesyou.popli.data.auction.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.auction.models.ProductQuestion
import com.nesyou.popli.domain.auction.repositories.AuctionRepository
import me.tatarka.inject.annotations.Inject

@Inject
class ProductQuestionsPager(
    private val repository: AuctionRepository,
) {

    operator fun invoke(productId: Long): Pager<Int, ProductQuestion> =
        pagePager { page, perPage ->
            repository.getQuestions(
                productId = productId,
                page = page,
                perPage = perPage,
            )
        }

}
