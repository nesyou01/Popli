package com.nesyou.popli.ui.profile.reviews

import com.nesyou.popli.domain.models.ImmutableList

internal val sampleReviews = ImmutableList(
    WrittenReview(
        id = 1,
        title = "Air Jordan 4 Retro White Thunder",
        seller = "Sneaker Studio",
        imageUrl = "https://images.stockx.com/360/Air-Jordan-4-Retro-White-Thunder/Images/Air-Jordan-4-Retro-White-Thunder/Lv2/img07.jpg?w=240&q=80",
        rating = 5,
        comment = "Great product, exactly as described. Fast shipping and very responsive seller. Highly recommended!",
        dateLabel = "Nov 6, 2026",
    ),
    WrittenReview(
        id = 2,
        title = "New Balance 550",
        seller = "The Sole Room",
        imageUrl = "https://images.stockx.com/360/New-Balance-550-White-Green/Images/New-Balance-550-White-Green/Lv2/img01.jpg?w=240&q=80",
        rating = 4,
        comment = "Good quality and authentic product. Shipping took a bit longer than expected, but overall a good experience.",
        dateLabel = "Nov 4, 2026",
    ),
    WrittenReview(
        id = 3,
        title = "Nike Dunk Low Retro",
        seller = "Urban Kicks",
        imageUrl = "https://images.stockx.com/360/Nike-Dunk-Low-Retro-White-Black-2021/Images/Nike-Dunk-Low-Retro-White-Black-2021/Lv2/img01.jpg?w=240&q=80",
        rating = 5,
        comment = "Excellent service! The item was in perfect condition and delivered on time.",
        dateLabel = "Oct 28, 2026",
    ),
)
