package com.banglatrac.tmss.presentation.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.banglatrac.tmss.R
import com.banglatrac.tmss.ui.theme.TmsBorder
import com.banglatrac.tmss.ui.theme.TmsInputBackground
import com.banglatrac.tmss.ui.theme.TmsTextDark
import com.banglatrac.tmss.ui.theme.TmsTextSubtle
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val displayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")

/** Pickup Date & Time on both forms: tap opens a date picker, then a time picker, combined into one LocalDateTime. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimeField(
    label: String,
    value: LocalDateTime?,
    onValueChange: (LocalDateTime) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var pendingDate by remember { mutableStateOf<LocalDate?>(null) }

    Box(modifier = modifier.fillMaxWidth()) {
        TextField(
            value = value?.format(displayFormatter) ?: "",
            onValueChange = {},
            readOnly = true,
            placeholder = { Text(label) },
            trailingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = TmsTextSubtle) },
            isError = isError,
            supportingText = if (isError && errorText != null) {
                { Text(errorText, color = MaterialTheme.colorScheme.error) }
            } else null,
            shape = MaterialTheme.shapes.small,
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = TmsInputBackground,
                focusedContainerColor = TmsInputBackground,
                unfocusedIndicatorColor = TmsBorder,
                focusedIndicatorColor = TmsBorder,
                unfocusedTextColor = TmsTextDark,
                focusedTextColor = TmsTextDark,
                disabledTextColor = TmsTextDark,
                disabledContainerColor = TmsInputBackground,
                disabledIndicatorColor = TmsBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
        // Invisible tap target on top: TextField(readOnly = true) still shows a cursor/keyboard
        // on tap, which we don't want for a picker-only field. This intercepts the tap first.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(onClick = { showDatePicker = true })
        )
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = value?.toLocalDate()?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = dateState.selectedDateMillis
                    if (millis != null) {
                        pendingDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.dialog_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.dialog_cancel)) }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    val date = pendingDate
    if (date != null) {
        val initialTime = value?.toLocalTime() ?: LocalTime.now()
        val timeState = rememberTimePickerState(initialHour = initialTime.hour, initialMinute = initialTime.minute)
        TimePickerDialog(
            state = timeState,
            onDismissRequest = { pendingDate = null },
            onConfirm = {
                onValueChange(LocalDateTime.of(date, LocalTime.of(timeState.hour, timeState.minute)))
                pendingDate = null
            }
        )
    }
}
