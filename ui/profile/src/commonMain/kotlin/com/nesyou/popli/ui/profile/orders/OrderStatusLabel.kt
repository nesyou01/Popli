package com.nesyou.popli.ui.profile.orders

import androidx.compose.runtime.Composable
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.status_cancelled
import com.nesyou.popli.resources.status_delivered
import com.nesyou.popli.resources.status_pending_payment
import com.nesyou.popli.resources.status_processing
import com.nesyou.popli.resources.status_shipped
import com.nesyou.popli.resources.status_unknown
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OrderStatus.label(): String = stringResource(
    when (this) {
        OrderStatus.PendingPayment -> Res.string.status_pending_payment
        OrderStatus.Processing -> Res.string.status_processing
        OrderStatus.Shipped -> Res.string.status_shipped
        OrderStatus.Delivered -> Res.string.status_delivered
        OrderStatus.Cancelled -> Res.string.status_cancelled
        OrderStatus.Unknown -> Res.string.status_unknown
    }
)
