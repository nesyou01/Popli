package com.nesyou.popli.ui.profile.support

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.account_security
import com.nesyou.popli.resources.account_security_description
import com.nesyou.popli.resources.buying_selling
import com.nesyou.popli.resources.buying_selling_description
import com.nesyou.popli.resources.chat_with_us
import com.nesyou.popli.resources.email_us
import com.nesyou.popli.resources.ic_card
import com.nesyou.popli.resources.ic_email
import com.nesyou.popli.resources.ic_info
import com.nesyou.popli.resources.ic_message_circle
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_shield_check
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.orders_delivery
import com.nesyou.popli.resources.orders_delivery_description
import com.nesyou.popli.resources.payments_refunds
import com.nesyou.popli.resources.payments_refunds_description
import com.nesyou.popli.resources.policies_terms
import com.nesyou.popli.resources.policies_terms_description
import com.nesyou.popli.resources.support_account_sample
import com.nesyou.popli.resources.support_buying_sample
import com.nesyou.popli.resources.support_chat_sample
import com.nesyou.popli.resources.support_email_sample
import com.nesyou.popli.resources.support_orders_sample
import com.nesyou.popli.resources.support_payments_sample
import com.nesyou.popli.resources.support_policies_sample
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

enum class SupportArticle(
    val title: StringResource,
    val body: StringResource,
    val icon: DrawableResource,
    val description: StringResource? = null,
) {
    Chat(Res.string.chat_with_us, Res.string.support_chat_sample, Res.drawable.ic_message_circle),
    Email(Res.string.email_us, Res.string.support_email_sample, Res.drawable.ic_email),
    Orders(Res.string.orders_delivery, Res.string.support_orders_sample, Res.drawable.ic_package, Res.string.orders_delivery_description),
    Payments(Res.string.payments_refunds, Res.string.support_payments_sample, Res.drawable.ic_card, Res.string.payments_refunds_description),
    Account(Res.string.account_security, Res.string.support_account_sample, Res.drawable.ic_shield_check, Res.string.account_security_description),
    Buying(Res.string.buying_selling, Res.string.support_buying_sample, Res.drawable.ic_tag, Res.string.buying_selling_description),
    Policies(Res.string.policies_terms, Res.string.support_policies_sample, Res.drawable.ic_info, Res.string.policies_terms_description),
}

@Stable
data class HelpSupportState(
    val selectedArticle: SupportArticle? = null,
    val eventSink: (HelpSupportEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface HelpSupportEvent : CircuitUiEvent {
    data object Back : HelpSupportEvent
    data class OpenArticle(val article: SupportArticle) : HelpSupportEvent
    data object DismissArticle : HelpSupportEvent
}
