package com.nesyou.popli.ui.navigation

import com.nesyou.popli.domain.home.models.AuctionFeed
import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 10/11/26.
//

@Serializable
data object WelcomeScreen : AppScreen


@Serializable
data object RegisterScreen : AppScreen

@Serializable
data object OTPScreen : AppScreen

@Serializable
data object LoginScreen : AppScreen

@Serializable
data object MainScreen : AppScreen


@Serializable
data object HomeScreen : AppScreen


@Serializable
data object ExploreScreen : AppScreen


@Serializable
data object NotificationsScreen : AppScreen

@Serializable
data object ReelsScreen : AppScreen


@Serializable
data object ProfileScreen : AppScreen


@Serializable
data class AuctionListingsScreen(
    val category: String? = null,
    val categoryId: String? = null,
    val feed: AuctionFeed = AuctionFeed.ForYou,
) : AppScreen

@Serializable
data class AuctionDetailsScreen(val auctionId: String) : AppScreen


@Serializable
data object ProductDetailsScreen : AppScreen

@Serializable
data object SellScreen : AppScreen

@Serializable
data object SavedItemsScreen : AppScreen


@Serializable
data object CartScreen : AppScreen

@Serializable
data object MyBidsScreen : AppScreen

@Serializable
data object MyOrdersScreen : AppScreen

@Serializable
data object AddressesScreen : AppScreen

@Serializable
data object AddAddressScreen : AppScreen

@Serializable
data object MyReviewsScreen : AppScreen

@Serializable
data object HelpSupportScreen : AppScreen

@Serializable
data class SupportTopicScreen(
    val slug: String,
    val title: String = "",
    val description: String = "",
    val email: String? = null,
) : AppScreen

@Serializable
data object TermsPoliciesScreen : AppScreen

@Serializable
data class PolicyScreen(val id: Long, val title: String = "") : AppScreen

@Serializable
data object EditProfileScreen : AppScreen

@Serializable
data object MyShopScreen : AppScreen
