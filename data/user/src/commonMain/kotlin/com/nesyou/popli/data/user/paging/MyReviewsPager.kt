package com.nesyou.popli.data.user.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.user.models.MyReview
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import me.tatarka.inject.annotations.Inject

@Inject
class MyReviewsPager(
    private val repository: ProfileRepository,
) {
    operator fun invoke(filter: MyReviewsFilter = MyReviewsFilter.All): Pager<Int, MyReview> =
        pagePager { page, perPage ->
            repository.getMyReviews(page = page, perPage = perPage, filter = filter)
        }
}
