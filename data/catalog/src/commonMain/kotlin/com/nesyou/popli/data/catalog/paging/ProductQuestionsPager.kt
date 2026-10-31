package com.nesyou.popli.data.catalog.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.discussions.models.ProductQuestion
import com.nesyou.popli.domain.discussions.repositories.DiscussionsRepository
import me.tatarka.inject.annotations.Inject

@Inject
class ProductQuestionsPager(
    private val repository: DiscussionsRepository,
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
