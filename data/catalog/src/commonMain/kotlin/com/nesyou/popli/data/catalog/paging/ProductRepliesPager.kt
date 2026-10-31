package com.nesyou.popli.data.catalog.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.discussions.models.ProductReply
import com.nesyou.popli.domain.discussions.repositories.DiscussionsRepository
import me.tatarka.inject.annotations.Inject

@Inject
class ProductRepliesPager(
    private val repository: DiscussionsRepository,
) {

    operator fun invoke(productId: Long, questionId: Long): Pager<Int, ProductReply> =
        pagePager { page, perPage ->
            repository.getReplies(
                productId = productId,
                questionId = questionId,
                page = page,
                perPage = perPage,
            )
        }

}
