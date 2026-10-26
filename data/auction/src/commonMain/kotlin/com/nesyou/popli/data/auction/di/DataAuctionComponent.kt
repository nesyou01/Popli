package com.nesyou.popli.data.auction.di

import com.nesyou.popli.data.auction.repositories.AuctionRepositoryImpl
import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.domain.auction.repositories.AuctionRepository
import me.tatarka.inject.annotations.Provides

interface DataAuctionComponent {
    @Singleton
    @Provides
    fun provideAuctionRepository(impl: AuctionRepositoryImpl): AuctionRepository = impl
}
