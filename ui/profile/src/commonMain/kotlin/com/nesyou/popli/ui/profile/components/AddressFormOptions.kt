package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.address_label
import com.nesyou.popli.resources.address_on_map
import com.nesyou.popli.resources.address_on_map_description
import com.nesyou.popli.resources.country
import com.nesyou.popli.resources.default_address_description
import com.nesyou.popli.resources.family
import com.nesyou.popli.resources.france
import com.nesyou.popli.resources.friends
import com.nesyou.popli.resources.home
import com.nesyou.popli.resources.ic_chevron_down
import com.nesyou.popli.resources.ic_globe
import com.nesyou.popli.resources.ic_map
import com.nesyou.popli.resources.ic_map_pin
import com.nesyou.popli.resources.ic_star
import com.nesyou.popli.resources.morocco
import com.nesyou.popli.resources.open_map
import com.nesyou.popli.resources.other
import com.nesyou.popli.resources.set_default_address
import com.nesyou.popli.resources.spain
import com.nesyou.popli.resources.vacation
import com.nesyou.popli.resources.work
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.core.components.AppDropdownMenu
import com.nesyou.popli.ui.core.components.AppDropdownMenuItem
import com.nesyou.popli.ui.core.components.AppFieldLabel
import com.nesyou.popli.ui.profile.addresses.add.AddressCountry
import com.nesyou.popli.ui.profile.addresses.add.AddressLabel
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AddressMapCard(
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    ListingFrame(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AddressAccentIcon(icon = Res.drawable.ic_map_pin)

            Column(
                modifier = Modifier.weight(1f).padding(end = 5.dp),
            ) {
                Text(
                    text = stringResource(Res.string.address_on_map),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = stringResource(Res.string.address_on_map_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }

            TextButton(
                onClick = onOpenMap,
                modifier = Modifier.align(Alignment.CenterVertically),
                shape = MaterialTheme.shapes.extraLarge,
                colors = ButtonDefaults.textButtonColors(
                    containerColor = colors.primaryContainer,
                    contentColor = colors.primary,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_map),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(Res.string.open_map),
                    modifier = Modifier.padding(start = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
internal fun AddressLabelSelector(
    selected: AddressLabel,
    onSelect: (AddressLabel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppFieldLabel(text = stringResource(Res.string.address_label))

        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AddressLabel.entries.forEach { label ->
                val isSelected = selected == label

                Surface(
                    selected = isSelected,
                    onClick = { onSelect(label) },
                    modifier = Modifier.widthIn(min = 76.dp).heightIn(min = 48.dp)
                        .semantics { role = Role.RadioButton },
                    shape = MaterialTheme.shapes.extraLarge,
                    color = if (isSelected) colors.primaryContainer else colors.surface,
                    contentColor = if (isSelected) colors.primary else colors.onSurfaceVariant,
                    border = if (isSelected) null else BorderStroke(
                        width = 1.dp,
                        color = colors.outlineVariant
                    ),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(
                                when (label) {
                                    AddressLabel.Home -> Res.string.home
                                    AddressLabel.Work -> Res.string.work
                                    AddressLabel.Family -> Res.string.family
                                    AddressLabel.Friends -> Res.string.friends
                                    AddressLabel.Vacation -> Res.string.vacation
                                    AddressLabel.Other -> Res.string.other
                                }
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AddressCountryField(
    selected: AddressCountry,
    onSelect: (AddressCountry) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AppFieldLabel(
            text = stringResource(Res.string.country),
        )
        Box {
            OutlinedCard(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_globe),
                        contentDescription = null
                    )
                    Text(
                        text = stringResource(countryLabel(selected)),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Icon(
                        painter = painterResource(Res.drawable.ic_chevron_down),
                        contentDescription = null
                    )
                }
            }
            AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                AddressCountry.entries.forEach { country ->
                    AppDropdownMenuItem(
                        text = stringResource(countryLabel(country)),
                        selected = selected == country,
                        onClick = {
                            onSelect(country)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

private fun countryLabel(country: AddressCountry) = when (country) {
    AddressCountry.Morocco -> Res.string.morocco
    AddressCountry.France -> Res.string.france
    AddressCountry.Spain -> Res.string.spain
}

@Composable
internal fun DefaultAddressCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    ListingFrame(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AddressAccentIcon(icon = Res.drawable.ic_star)
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    stringResource(Res.string.set_default_address),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = stringResource(Res.string.default_address_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }

            Switch(checked = checked, onCheckedChange = null)
        }
    }
}

@Composable
private fun AddressAccentIcon(icon: DrawableResource) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.primary,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.padding(12.dp).size(24.dp),
        )
    }
}
