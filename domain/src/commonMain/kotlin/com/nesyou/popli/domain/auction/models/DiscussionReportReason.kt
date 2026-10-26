package com.nesyou.popli.domain.auction.models

enum class DiscussionReportReason(val value: String) {
    Spam("spam"),
    Scam("scam"),
    Inappropriate("inappropriate"),
    Counterfeit("counterfeit"),
    Other("other"),
}
