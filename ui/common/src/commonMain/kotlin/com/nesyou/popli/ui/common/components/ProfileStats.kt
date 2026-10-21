package com.nesyou.popli.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.followers
import com.nesyou.popli.resources.following
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.ic_users
import com.nesyou.popli.resources.items_for_sale
import com.nesyou.popli.resources.items_sold
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProfileStats(profile: Profile) {
    val stats = listOf(
        Triple(Res.drawable.ic_package, profile.itemsForSaleCount.toString(), Res.string.items_for_sale),
        Triple(Res.drawable.ic_tag, profile.itemsSoldCount.toString(), Res.string.items_sold),
        Triple(Res.drawable.ic_heart, profile.followersCount.toString(), Res.string.followers),
        Triple(Res.drawable.ic_users, profile.followingCount.toString(), Res.string.following),
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stats.forEachIndexed { index, (icon, value, label) ->
                if (index != 0)
                    VerticalDivider(modifier = Modifier.height(40.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconLabel(
                        icon = icon,
                        label = label,
                        size = 22.dp
                    )

                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
