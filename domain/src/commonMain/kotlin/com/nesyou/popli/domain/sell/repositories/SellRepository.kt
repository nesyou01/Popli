package com.nesyou.popli.domain.sell.repositories

import com.nesyou.popli.domain.sell.models.CreateListing
import com.nesyou.popli.domain.sell.models.CreatedListing

interface SellRepository {
    /** Creates a listing; validation, authorization and network errors propagate to the caller. */
    suspend fun createListing(listing: CreateListing): CreatedListing
}
