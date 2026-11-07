package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.addresses
import com.nesyou.popli.resources.edit_profile
import com.nesyou.popli.resources.help_support
import com.nesyou.popli.resources.ic_arrow_back
import com.nesyou.popli.resources.ic_card
import com.nesyou.popli.resources.ic_chevron_right
import com.nesyou.popli.resources.ic_document
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.resources.ic_help
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_profile
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.log_out
import com.nesyou.popli.resources.my_bids
import com.nesyou.popli.resources.my_orders
import com.nesyou.popli.resources.my_reviews
import com.nesyou.popli.resources.payments_payouts
import com.nesyou.popli.resources.returns_disputes
import com.nesyou.popli.resources.saved_items
import com.nesyou.popli.resources.terms_policies
import com.nesyou.popli.ui.common.components.IconLabel
import com.nesyou.popli.ui.profile.me.ProfileEvent
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProfileMenus(
    eventSink: (ProfileEvent) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ProfileMenuItems.forEach { group ->
            OutlinedCard(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                group.forEachIndexed { index, item ->
                    val contentColor =
                        if (item.isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface

                    Surface(
                        onClick = { eventSink(item.event) },
                        color = MaterialTheme.colorScheme.surface,
                        contentColor = contentColor
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            IconLabel(
                                icon = item.icon,
                                label = item.label
                            )

                            Text(
                                text = stringResource(item.label),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.SemiBold
                            )

                            if (item.withArrow) {
                                IconLabel(
                                    icon = Res.drawable.ic_chevron_right,
                                    label = item.label,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (index < group.lastIndex) {
                        HorizontalDivider(Modifier.padding(start = 50.dp, end = 12.dp))
                    }
                }
            }
        }
    }
}

private data class ProfileMenuItem(
    val icon: DrawableResource,
    val label: StringResource,
    val isDanger: Boolean = false,
    val withArrow: Boolean = true,
    val event: ProfileEvent
)

private val ProfileMenuItems = ImmutableList(
    ImmutableList(
        ProfileMenuItem(
            icon = Res.drawable.ic_profile,
            label = Res.string.edit_profile,
            event = ProfileEvent.EditProfile,
        ),
        ProfileMenuItem(
            icon = Res.drawable.ic_tag,
            label = Res.string.my_reviews,
            event = ProfileEvent.MyReviews,
        ),
    ),
    ImmutableList(
        ProfileMenuItem(
            icon = Res.drawable.ic_package,
            label = Res.string.my_orders,
            event = ProfileEvent.MyOrders,
        ),
        ProfileMenuItem(
            icon = Res.drawable.ic_gavel,
            label = Res.string.my_bids,
            event = ProfileEvent.MyBids,
        ),
        ProfileMenuItem(
            icon = Res.drawable.ic_heart,
            label = Res.string.saved_items,
            event = ProfileEvent.SavedItems,
        ),
        ProfileMenuItem(
            icon = Res.drawable.ic_package,
            label = Res.string.returns_disputes,
            event = ProfileEvent.ReturnsDisputes,
        ),
        ProfileMenuItem(
            icon = Res.drawable.ic_profile,
            label = Res.string.addresses,
            event = ProfileEvent.Addresses,
        ),
        ProfileMenuItem(
            icon = Res.drawable.ic_card,
            label = Res.string.payments_payouts,
            event = ProfileEvent.PaymentsPayouts,
        ),
    ),
    ImmutableList(
        ProfileMenuItem(
            icon = Res.drawable.ic_help,
            label = Res.string.help_support,
            event = ProfileEvent.HelpSupport,
        ),
        ProfileMenuItem(
            icon = Res.drawable.ic_document,
            label = Res.string.terms_policies,
            event = ProfileEvent.TermsPolicies,
        ),
    ),
    ImmutableList(
        ProfileMenuItem(
            icon = Res.drawable.ic_arrow_back,
            label = Res.string.log_out,
            isDanger = true,
            withArrow = false,
            event = ProfileEvent.LogOut,
        ),
    ),
)
