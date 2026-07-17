package com.banglatrac.tmss.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.banglatrac.tmss.domain.model.RequisitionStatus
import com.banglatrac.tmss.ui.theme.PillShape
import com.banglatrac.tmss.ui.theme.TmsStatusApprovedGreen
import com.banglatrac.tmss.ui.theme.TmsStatusApprovedGreenBg
import com.banglatrac.tmss.ui.theme.TmsStatusAssignedTeal
import com.banglatrac.tmss.ui.theme.TmsStatusAssignedTealBg
import com.banglatrac.tmss.ui.theme.TmsStatusPendingOrangeBg
import com.banglatrac.tmss.ui.theme.TmsStatusPendingOrangeText
import com.banglatrac.tmss.ui.theme.TmsStatusRejectedRed
import com.banglatrac.tmss.ui.theme.TmsStatusRejectedRedBg

private data class StatusColors(val text: Color, val background: Color)

private fun colorsFor(status: RequisitionStatus): StatusColors = when (status) {
    RequisitionStatus.PENDING -> StatusColors(TmsStatusPendingOrangeText, TmsStatusPendingOrangeBg)
    RequisitionStatus.APPROVED -> StatusColors(TmsStatusApprovedGreen, TmsStatusApprovedGreenBg)
    RequisitionStatus.ASSIGNED -> StatusColors(TmsStatusAssignedTeal, TmsStatusAssignedTealBg)
    RequisitionStatus.REJECTED -> StatusColors(TmsStatusRejectedRed, TmsStatusRejectedRedBg)
}

@Composable
fun StatusChip(status: RequisitionStatus, modifier: Modifier = Modifier) {
    val colors = colorsFor(status)
    Text(
        text = status.label,
        color = colors.text,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            .background(color = colors.background, shape = PillShape)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    )
}
