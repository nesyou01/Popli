package com.nesyou.popli.domain.user.repositories

import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.user.models.BidsFilter
import com.nesyou.popli.domain.user.models.BidsPage
import com.nesyou.popli.domain.user.models.MyReview
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.domain.user.models.MyReviewsSummary
import com.nesyou.popli.domain.user.models.ProfileListing
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.domain.user.models.PublicUser
import com.nesyou.popli.domain.user.models.Review
import com.nesyou.popli.domain.user.models.User

interface ProfileRepository {
    suspend fun getProfile(): ProfileOverview

    suspend fun getListings(page: Int = 1, perPage: Int = 20): Page<ProfileListing>

    suspend fun getBids(
        page: Int = 1,
        perPage: Int = 20,
        filter: BidsFilter = BidsFilter.All,
    ): BidsPage

    suspend fun getSoldListings(page: Int = 1, perPage: Int = 20): Page<ProfileListing>

    suspend fun getReviews(page: Int = 1, perPage: Int = 20): ImmutableList<Review>

    suspend fun getMyReviews(
        page: Int = 1,
        perPage: Int = 20,
        filter: MyReviewsFilter = MyReviewsFilter.All,
    ): Page<MyReview>

    suspend fun getMyReviewsSummary(): MyReviewsSummary

    suspend fun updateMyReview(reviewId: Long, rating: Int, comment: String?): MyReview

    suspend fun deleteMyReview(reviewId: Long)

    suspend fun getFollowers(page: Int = 1, perPage: Int = 20): ImmutableList<PublicUser>

    suspend fun getFollowing(page: Int = 1, perPage: Int = 20): ImmutableList<PublicUser>

    suspend fun updateProfile(name: String? = null, username: String? = null, email: String? = null): User

    suspend fun updatePassword(currentPassword: String, password: String, passwordConfirmation: String): Unit

    suspend fun uploadAvatar(bytes: ByteArray, fileName: String, contentType: String): User

}
