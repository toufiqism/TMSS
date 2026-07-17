package com.banglatrac.tmss.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.banglatrac.tmss.domain.model.Requisition
import com.banglatrac.tmss.domain.model.RequisitionDetails
import com.banglatrac.tmss.ui.theme.TmsDivider
import com.banglatrac.tmss.ui.theme.TmsTextDark
import com.banglatrac.tmss.ui.theme.TmsTextMutedAlt
import java.time.format.DateTimeFormatter

private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")

fun Requisition.purposeText(): String = when (val d = details) {
    is RequisitionDetails.Passenger -> d.purpose
    is RequisitionDetails.Logistics -> d.goodsDetails
}

@Composable
fun RequisitionRow(
    requisition: Requisition,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, TmsDivider),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = requisition.pickupDateTime.format(dateTimeFormatter),
                    style = MaterialTheme.typography.bodySmall,
                    color = TmsTextMutedAlt
                )
                StatusChip(status = requisition.status)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${requisition.pickupLocation} → ${requisition.dropLocation}",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = TmsTextDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = requisition.purposeText(),
                style = MaterialTheme.typography.bodyMedium,
                color = TmsTextMutedAlt,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingAction != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    trailingAction()
                }
            }
        }
    }
}
