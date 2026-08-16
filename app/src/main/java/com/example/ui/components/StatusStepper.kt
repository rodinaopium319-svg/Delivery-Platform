package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.OrderStatus
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.StatusGreen

@Composable
fun StatusStepper(
    currentStatus: OrderStatus,
    modifier: Modifier = Modifier
) {
    // Key milestones for clean visual step representation
    val milestones = listOf(
        OrderStatus.WAITING_FOR_ASSIGNMENT to "طلب جديد",
        OrderStatus.DRIVER_ACCEPTED to "قبول الطيار",
        OrderStatus.ORDER_PICKED_UP to "استلام الطلب",
        OrderStatus.DRIVER_GOING_TO_CUSTOMER to "في الطريق",
        OrderStatus.DELIVERED to "تم التسليم"
    )

    val currentStep = currentStatus.stepIndex

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        milestones.forEachIndexed { index, (milestoneStatus, title) ->
            val isPassed = currentStep >= milestoneStatus.stepIndex
            val isCurrent = currentStatus == milestoneStatus

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isPassed -> StatusGreen
                                isCurrent -> BrandPrimary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPassed) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.Bold,
                            color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = if (isCurrent) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            if (index < milestones.size - 1) {
                Box(
                    modifier = Modifier
                        .height(3.dp)
                        .weight(0.6f)
                        .background(
                            if (currentStep > milestoneStatus.stepIndex) StatusGreen else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }
    }
}
