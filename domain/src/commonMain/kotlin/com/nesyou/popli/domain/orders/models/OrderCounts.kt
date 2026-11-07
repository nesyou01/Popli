package com.nesyou.popli.domain.orders.models

data class OrderCounts(
    val all: Long,
    val active: Long,
    val completed: Long,
)
