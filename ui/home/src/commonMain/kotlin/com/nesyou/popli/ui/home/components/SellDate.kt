package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.cancel
import com.nesyou.popli.resources.confirm
import com.nesyou.popli.resources.ic_chevron_down
import com.nesyou.popli.resources.ic_document
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SellDate(label: StringResource, value: Long, onSelect: (Long) -> Unit) {
    val zone = TimeZone.currentSystemDefault()
    val local = Instant.fromEpochMilliseconds(value).toLocalDateTime(zone)
    var show by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableLongStateOf(value) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = stringResource(label) + " *", style = MaterialTheme.typography.labelLarge)
        OutlinedCard(onClick = { show = true }, shape = MaterialTheme.shapes.small) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(painter = painterResource(Res.drawable.ic_document), contentDescription = null)
                Text(
                    text = sellDateText(value),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_chevron_down),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
    if (show) {
        val picker = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis(value = value, zone = zone))
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        picker.selectedDateMillis?.let { selectedDate = it }
                        show = false
                        showTime = true
                    }
                ) {
                    Text(stringResource(Res.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { show = false }) { Text(stringResource(Res.string.cancel)) }
            },
        ) {
            DatePicker(state = picker)
        }
    }
    if (showTime) {
        val time =
            rememberTimePickerState(
                initialHour = local.hour,
                initialMinute = local.minute,
            )
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelect(
                            selectedDateInstant(dateMillis = selectedDate, hour = time.hour, minute = time.minute, zone = zone)
                        )
                        showTime = false
                    }
                ) {
                    Text(stringResource(Res.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTime = false }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
            text = { TimeInput(state = time) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun sellDateText(value: Long): String {
    val zone = TimeZone.currentSystemDefault()
    val local = Instant.fromEpochMilliseconds(value).toLocalDateTime(zone)
    val hours = local.hour
    val minutes = local.minute.toString().padStart(length = 2, padChar = '0')
    val time =
        "${if (hours % 12 == 0) 12 else hours % 12}:$minutes ${if (hours < 12) "AM" else "PM"}"
    return (DatePickerDefaults.dateFormatter()
        .formatDate(
            dateMillis = selectedDateMillis(value = value, zone = zone),
            locale = rememberDatePickerState().locale,
            forContentDescription = false,
        ) ?: "") + " · $time"
}
