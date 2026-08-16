package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.example.data.local.MerchantEntity
import com.example.data.local.OrderEntity
import com.example.data.local.TargetEntity
import com.example.domain.model.OrderStatus
import com.example.domain.model.RatingType
import com.example.ui.components.DecimalRatingDialog
import com.example.ui.components.InteractiveMapView
import com.example.ui.components.StatusStepper
import com.example.ui.components.TargetProgressBar
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandTertiary
import com.example.ui.theme.StatusGreen

/**
 * Modern Light Merchant Dashboard & Operations Management UI.
 */
@Composable
fun MerchantScreen(
    merchant: MerchantEntity?,
    orders: List<OrderEntity>,
    targets: List<TargetEntity>,
    onCreateDeliveryRequest: (
        merchantId: String,
        merchantName: String,
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        itemsSummary: String,
        orderAmount: Double,
        deliveryFee: Double,
        isPriority: Boolean,
        notes: String
    ) -> Unit,
    onSubmitRating: (orderId: String, raterName: String, rateeId: String, rateeName: String, score: Double, comment: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateRequestDialog by remember { mutableStateOf(false) }
    var ratingTargetOrder by remember { mutableStateOf<OrderEntity?>(null) }

    val merchantOrders = if (merchant != null) {
        orders.filter { it.merchantId == merchant.id || it.merchantName == merchant.storeName }
    } else orders

    val activeOrders = merchantOrders.filter { it.status != OrderStatus.COMPLETED && it.status != OrderStatus.CANCELLED }
    val completedOrders = merchantOrders.filter { it.status == OrderStatus.COMPLETED }
    val currentTarget = targets.firstOrNull { it.entityId == merchant?.id }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp, top = 8.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Merchant Store Profile Card
            item {
                MerchantHeaderCard(
                    merchant = merchant,
                    onRequestDriver = { showCreateRequestDialog = true }
                )
            }

            // Target Progress Widget
            if (currentTarget != null) {
                item {
                    TargetProgressBar(
                        title = "تارجت المتجر الشهري",
                        targetOrders = currentTarget.targetOrders,
                        completedOrders = currentTarget.completedOrders,
                        periodLabel = "أهداف النمو والتوزيع"
                    )
                }
            }

            // Active Deliveries (Incoming or On Route Drivers)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "طلبات التوصيل النشطة (${activeOrders.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandSecondary
                    )
                    Surface(
                        shape = CircleShape,
                        color = BrandSecondary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "متابعة الطيارين Live",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (activeOrders.isEmpty()) {
                item {
                    EmptyMerchantOrdersCard()
                }
            } else {
                items(activeOrders, key = { it.id }) { order ->
                    MerchantActiveOrderCard(
                        order = order,
                        onCallDriver = { /* Dial shortcut */ }
                    )
                }
            }

            // Completed Past Deliveries
            item {
                Text(
                    text = "سجل الطلبات المسلمة (${completedOrders.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (completedOrders.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("لا توجد طلبات سابقة مكتملة حتى الآن", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                }
            } else {
                items(completedOrders, key = { it.id }) { order ->
                    MerchantCompletedOrderCard(
                        order = order,
                        onRateDriver = { ratingTargetOrder = order }
                    )
                }
            }
        }

        // Floating Action Button to Request a Driver
        FloatingActionButton(
            onClick = { showCreateRequestDialog = true },
            containerColor = BrandSecondary,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.DirectionsBike, contentDescription = "طلب طيار", modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "طلب طيار فوري",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Rating Dialog for completed orders
    ratingTargetOrder?.let { targetOrder ->
        DecimalRatingDialog(
            orderNumber = targetOrder.orderNumber,
            targetName = targetOrder.driverName ?: "الكابتن",
            ratingType = RatingType.MERCHANT_TO_DRIVER,
            onDismiss = { ratingTargetOrder = null },
            onSubmit = { score, comment ->
                onSubmitRating(
                    targetOrder.id,
                    merchant?.storeName ?: "المتجر",
                    targetOrder.driverId ?: "",
                    targetOrder.driverName ?: "الكابتن",
                    score,
                    comment
                )
                ratingTargetOrder = null
            }
        )
    }

    // Create Delivery Request Dialog
    if (showCreateRequestDialog) {
        CreateMerchantDeliveryDialog(
            merchant = merchant,
            onDismiss = { showCreateRequestDialog = false },
            onConfirm = { custName, custPhone, address, items, amount, fee, priority, notes ->
                onCreateDeliveryRequest(
                    merchant?.id ?: "merchant_default",
                    merchant?.storeName ?: "المتجر",
                    custName,
                    custPhone,
                    address,
                    items,
                    amount,
                    fee,
                    priority,
                    notes
                )
                showCreateRequestDialog = false
            }
        )
    }
}

// -------------------------------------------------------------------------------------------------
// Sub-Composables
// -------------------------------------------------------------------------------------------------

@Composable
private fun MerchantHeaderCard(
    merchant: MerchantEntity?,
    onRequestDriver: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = BrandSecondary),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Store, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = merchant?.storeName ?: "لوحة تحكم المتجر",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = merchant?.category ?: "منفذ بيع مسجل",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                // Performance Rating Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = BrandTertiary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${merchant?.rating ?: 5.0} / 5.0",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onRequestDriver,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BrandSecondary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("طلب طيار لتسليم أوردر جديد", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MerchantActiveOrderCard(
    order: OrderEntity,
    onCallDriver: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "طلب ${order.orderNumber}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "العميل: ${order.customerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (order.status) {
                        OrderStatus.DRIVER_ARRIVED_AT_MERCHANT -> StatusGreen.copy(alpha = 0.15f)
                        OrderStatus.WAITING_FOR_ASSIGNMENT -> BrandTertiary.copy(alpha = 0.15f)
                        else -> BrandSecondary.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = order.status.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (order.status) {
                            OrderStatus.DRIVER_ARRIVED_AT_MERCHANT -> StatusGreen
                            OrderStatus.WAITING_FOR_ASSIGNMENT -> BrandTertiary
                            else -> BrandSecondary
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            StatusStepper(currentStatus = order.status)

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Real Map with GPS Driver Marker & Real Telemetry
            InteractiveMapView(
                pickupLat = order.pickupLat,
                pickupLng = order.pickupLng,
                pickupTitle = order.pickupAddress.take(24),
                deliveryLat = order.deliveryLat,
                deliveryLng = order.deliveryLng,
                deliveryTitle = order.deliveryAddress.take(24),
                driverLat = order.driverCurrentLat,
                driverLng = order.driverCurrentLng,
                driverName = order.driverName ?: "الكابتن",
                isDriverLive = order.isDriverLocationSharingActive,
                heightDp = 220
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("محتوى الطلب:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "التحصيل: ${order.collectionAmount} ج.م",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = BrandSecondary
                )

                if (order.driverName != null) {
                    Text(
                        text = "الطيار: ${order.driverName}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun MerchantCompletedOrderCard(
    order: OrderEntity,
    onRateDriver: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${order.orderNumber} - ${order.customerName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StatusGreen.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "تم التسليم",
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = order.itemsSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "قيمة الطلب: ${order.orderAmount} ج.م",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = BrandSecondary
                )

                OutlinedButton(
                    onClick = onRateDriver,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = BrandTertiary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تقييم الطيار")
                }
            }
        }
    }
}

@Composable
private fun EmptyMerchantOrdersCard() {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(BrandSecondary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Store, contentDescription = null, tint = BrandSecondary, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "لا توجد طلبات توصيل نشطة حالياً",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "اضغط على زر (طلب طيار فوري) لإرسال طلب جديد لأسطول التوصيل",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun CreateMerchantDeliveryDialog(
    merchant: MerchantEntity?,
    onDismiss: () -> Unit,
    onConfirm: (
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        itemsSummary: String,
        orderAmount: Double,
        deliveryFee: Double,
        isPriority: Boolean,
        notes: String
    ) -> Unit
) {
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }
    var itemsSummary by remember { mutableStateOf("") }
    var orderAmountText by remember { mutableStateOf("180") }
    var deliveryFeeText by remember { mutableStateOf("25") }
    var isPriority by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("طلب طيار لتسليم أوردر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("اسم العميل *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text("رقم هاتف العميل *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = deliveryAddress,
                        onValueChange = { deliveryAddress = it },
                        label = { Text("عنوان تسليم العميل *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = itemsSummary,
                        onValueChange = { itemsSummary = it },
                        label = { Text("محتويات الأوردر *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = orderAmountText,
                            onValueChange = { orderAmountText = it },
                            label = { Text("مبلغ الأوردر (ج.م)") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = deliveryFeeText,
                            onValueChange = { deliveryFeeText = it },
                            label = { Text("أجرة التوصيل") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("طلب عاجل (VIP)", style = MaterialTheme.typography.bodySmall)
                        Switch(checked = isPriority, onCheckedChange = { isPriority = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customerName.isNotBlank() && deliveryAddress.isNotBlank() && itemsSummary.isNotBlank()) {
                        val amount = orderAmountText.toDoubleOrNull() ?: 0.0
                        val fee = deliveryFeeText.toDoubleOrNull() ?: 25.0
                        onConfirm(customerName, customerPhone, deliveryAddress, itemsSummary, amount, fee, isPriority, notesText)
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary)
            ) {
                Text("تأكيد وطلب الطيار", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                Text("إلغاء")
            }
        }
    )
}
