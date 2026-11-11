package com.nesyou.popli.ui.profile.shop

import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.game_controller
import com.nesyou.popli.resources.nike_air_sneakers
import com.nesyou.popli.resources.sample_controller
import com.nesyou.popli.resources.sample_headphones
import com.nesyou.popli.resources.sample_sneakers
import com.nesyou.popli.resources.sample_watch
import com.nesyou.popli.resources.smartwatch_series
import com.nesyou.popli.resources.wireless_headphones

internal val sampleShopProducts = ImmutableList(
    ShopProduct(
        id = 1,
        title = Res.string.wireless_headphones,
        image = Res.drawable.sample_headphones,
        priceMinor = 49900,
        status = ShopProductStatus.Active,
        views = 128,
        favorites = 24,
    ),
    ShopProduct(
        id = 2,
        title = Res.string.game_controller,
        image = Res.drawable.sample_controller,
        priceMinor = 34900,
        status = ShopProductStatus.Active,
        views = 96,
        favorites = 18,
    ),
    ShopProduct(
        id = 3,
        title = Res.string.nike_air_sneakers,
        image = Res.drawable.sample_sneakers,
        priceMinor = 89900,
        status = ShopProductStatus.Active,
        views = 204,
        favorites = 37,
    ),
    ShopProduct(
        id = 4,
        title = Res.string.smartwatch_series,
        image = Res.drawable.sample_watch,
        priceMinor = 129900,
        status = ShopProductStatus.Sold,
        views = 310,
        favorites = 56,
    ),
    ShopProduct(
        id = 5,
        title = Res.string.wireless_headphones,
        image = Res.drawable.sample_headphones,
        priceMinor = 44900,
        status = ShopProductStatus.Draft,
        views = 0,
        favorites = 0,
    ),
    ShopProduct(
        id = 6,
        title = Res.string.game_controller,
        image = Res.drawable.sample_controller,
        priceMinor = 29900,
        status = ShopProductStatus.Draft,
        views = 0,
        favorites = 0,
    ),
    ShopProduct(
        id = 7,
        title = Res.string.nike_air_sneakers,
        image = Res.drawable.sample_sneakers,
        priceMinor = 110000,
        status = ShopProductStatus.Active,
        views = 178,
        favorites = 29,
        isAuction = true,
    ),
    ShopProduct(
        id = 8,
        title = Res.string.smartwatch_series,
        image = Res.drawable.sample_watch,
        priceMinor = 150000,
        status = ShopProductStatus.Sold,
        views = 240,
        favorites = 42,
        isAuction = true,
    ),
)
