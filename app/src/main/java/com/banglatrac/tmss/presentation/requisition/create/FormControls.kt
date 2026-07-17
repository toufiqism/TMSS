package com.banglatrac.tmss.presentation.requisition.create

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.banglatrac.tmss.ui.theme.PillShape
import com.banglatrac.tmss.ui.theme.TmsBorder
import com.banglatrac.tmss.ui.theme.TmsGreen
import com.banglatrac.tmss.ui.theme.TmsGreenLight
import com.banglatrac.tmss.ui.theme.TmsInputBackground
import com.banglatrac.tmss.ui.theme.TmsPlaceholder
import com.banglatrac.tmss.ui.theme.TmsTextDark
import com.banglatrac.tmss.ui.theme.TmsTextMutedAlt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownField(
    label: String,
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier.fillMaxWidth()) {
        TextField(
            value = labelFor(selected),
            onValueChange = {},
            readOnly = true,
            placeholder = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = MaterialTheme.shapes.small,
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = TmsInputBackground,
                focusedContainerColor = TmsInputBackground,
                unfocusedIndicatorColor = TmsBorder,
                focusedIndicatorColor = TmsBorder,
                unfocusedTextColor = TmsTextDark,
                focusedTextColor = TmsTextDark
            ),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(labelFor(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Pill chips with a dot indicator, matching the redesign mock's Vehicle Type control. */
@Composable
fun <T> RadioRow(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(start = if (index > 0) 10.dp else 0.dp)
                    .background(if (isSelected) TmsGreenLight else Color.Transparent, PillShape)
                    .border(width = 1.5.dp, color = if (isSelected) TmsGreen else TmsBorder, shape = PillShape)
                    .clickable(onClick = { onSelect(option) })
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .border(
                            width = if (isSelected) 5.dp else 1.5.dp,
                            color = if (isSelected) TmsGreen else TmsPlaceholder,
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = labelFor(option),
                    color = if (isSelected) TmsTextDark else TmsTextMutedAlt,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                )
            }
        }
    }
}
