package com.nesyou.popli.data.auction.requests

import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 10/26/26.
//

@Serializable
internal data class DiscussionReportRequest(val reason: String, val details: String?)
