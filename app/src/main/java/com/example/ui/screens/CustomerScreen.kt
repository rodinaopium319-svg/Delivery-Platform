package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.ElectricBike
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OrderEntity
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderType
import com.example.domain.model.PaymentMethod
import com.example.domain.model.RatingType
import com.example.ui.components.DecimalRatingDialog
import com.example.ui.components.InteractiveMapView
import com.example.ui.components.LocationPermissionCard
import com.example.ui.components.StatusStepper
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandTertiary
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed

/**
 * Modern, Premium Light Customer Dashboard & Live Real Map Tracking UI.
 * Pure Arabic RTL First design with zero fake data.
 */
@Composable
fun CustomerScreen(
    orders: List<OrderEntity>,
    userName: String = "العميل",
    userPhone: String = "",
    onCreateOrder: (
        name: String,
        phone: String,
        type: OrderType,
        items: String,
        pickup: String,
        delivery: String,
        amount: Double,
        fee: Double,
        payment: PaymentMethod,
        priority: Boolean,
        notes: String
    ) -> Unit,
    onSubmitRating: (orderId: String, raterName: String, rateeId: String, rateeName: String, score: Double, comment: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedCategoryForOrder by remember { mutableStateOf(OrderType.CUSTOM_ORDER) }
    var ratingOrderTarget by remember { mutableStateOf<OrderEntity?>(null) }

    val activeOrders = orders.filter { it.status != OrderStatus.COMPLETED && it.status != OrderStatus.CANCELLED }
    val completedOrders = orders.filter { it.status == OrderStatus.COMPLETED }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp, top = 10.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Location Permission Card if needed
            item {
                LocationPermissionCard(onPermissionGranted = {})
            }

            // Customer Welcome Banner & Header
            item {
                CustomerWelcomeCard(
                    userName = userName,
                    onNewCustomOrder = {
                        selectedCategoryForOrder = OrderType.CUSTOM_ORDER
                        showCreateDialog = true
                    }
                )
            }

            // Categories Selector ("عايز تطلب إيه؟")
            item {
                Text(
                    text = "عايز تطلب إيه النهاردة؟",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                QuickCategoryRow(
                    onCategoryClick = { category ->
                        selectedCategoryForOrder = category
                        showCreateDialog = true
                    }
                )
            }

            // Active Live Orders Section (With Interactive Real Map & Live GPS Telemetry)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الطلبات الجارية والتتبع المباشر (${activeOrders.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimary
                    )
                    if (activeOrders.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = StatusGreen.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(StatusGreen, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "تتبع GPS حي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (activeOrders.isEmpty()) {
                item {
                    EmptyActiveOrdersCard()
                }
            } else {
                items(activeOrders, key = { it.id }) { order ->
                    CustomerActiveOrderCard(
                        order = order,
                        onCallDriver = { /* Dial intent */ }
                    )
                }
            }

            // Completed Past Orders Section (With Real Database Ratings)
            item {
                Text(
                    text = "سجل الطلبات المكتملة (${completedOrders.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (completedOrders.isEmpty()) {
                item {
                    EmptyPastOrdersCard()
                }
            } else {
                items(completedOrders, key = { it.id }) { order ->
                    CustomerCompletedOrderCard(
                        order = order,
                        onRateDriver = { ratingOrderTarget = order }
                    )
                }
            }
        }

        // Large Floating Action Button to create a new order
        FloatingActionButton(
            onClick = {
                selectedCategoryForOrder = OrderType.CUSTOM_ORDER
                showCreateDialog = true
            },
            containerColor = BrandPrimary,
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
                Icon(Icons.Default.Add, contentDescription = "طلب جديد", modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "طلب جديد",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Rating Dialog for completed orders
    ratingOrderTarget?.let { targetOrder ->
        DecimalRatingDialog(
            orderNumber = targetOrder.orderNumber,
            targetName = targetOrder.driverName ?: "الكابتن",
            ratingType = RatingType.CUSTOMER_TO_DRIVER,
            onDismiss = { ratingOrderTarget = null },
            onSubmit = { score, comment ->
                onSubmitRating(
                    targetOrder.id,
                    targetOrder.customerName,
                    targetOrder.driverId ?: "",
                    targetOrder.driverName ?: "الكابتن",
                    score,
                    comment
                )
                ratingOrderTarget = null
            }
        )
    }

    // Create New Custom Order Dialog
    if (showCreateDialog) {
        CreateCustomOrderDialog(
            defaultUserName = userName,
            defaultUserPhone = userPhone,
            initialCategory = selectedCategoryForOrder,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, phone, type, items, pickup, delivery, amount, fee, payment, priority, notes ->
                onCreateOrder(name, phone, type, items, pickup, delivery, amount, fee, payment, priority, notes)
                showCreateDialog = false
            }
        )
    }
}

// -------------------------------------------------------------------------------------------------
// Sub-Composables & Cards
// -------------------------------------------------------------------------------------------------

@Composable
private fun CustomerWelcomeCard(
    userName: String,
    onNewCustomOrder: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = BrandPrimary),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "أهلاً بك، $userName 👋",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "منصة التوصيل السريع والأولى في منطقتك",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.DirectionsBike,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onNewCustomOrder,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = BrandPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "اكتب طلبك دلوقتي وأقرب طيار هيوصله",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QuickCategoryRow(onCategoryClick: (OrderType) -> Unit) {
    val categories = listOf(
        Triple(OrderType.RESTAURANT, "🍔 مطاعم", BrandPrimary),
        Triple(OrderType.SUPERMARKET, "🛒 سوبر ماركت", BrandSecondary),
        Triple(OrderType.PHARMACY, "💊 صيدلية", StatusGreen),
        Triple(OrderType.CUSTOM_ORDER, "🥬 خضار وفاكهة", BrandTertiary),
        Triple(OrderType.CUSTOM_ORDER, "📦 طلب مخصص", Color(0xFF7C3AED))
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(categories) { (type, label, accentColor) ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onCategoryClick(type) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(accentColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomerActiveOrderCard(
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
            // Header with Order # and Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(BrandPrimary.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.ShoppingBag,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "طلب ${order.orderNumber}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = order.orderType.labelAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (order.status) {
                        OrderStatus.DRIVER_GOING_TO_CUSTOMER, OrderStatus.DRIVER_ARRIVED_AT_CUSTOMER -> StatusGreen.copy(alpha = 0.15f)
                        OrderStatus.WAITING_FOR_ASSIGNMENT -> BrandTertiary.copy(alpha = 0.15f)
                        else -> BrandPrimary.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = order.status.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (order.status) {
                            OrderStatus.DRIVER_GOING_TO_CUSTOMER, OrderStatus.DRIVER_ARRIVED_AT_CUSTOMER -> StatusGreen
                            OrderStatus.WAITING_FOR_ASSIGNMENT -> BrandTertiary
                            else -> BrandPrimary
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Visual Status Stepper
            StatusStepper(currentStatus = order.status)

            Spacer(modifier = Modifier.height(14.dp))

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
                heightDp = 240
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Items Summary
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "الأصناف المطلوبة:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = order.itemsSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Driver details & Handover Security PIN Code
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (order.driverName != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(BrandTertiary.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = BrandTertiary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = order.driverName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text(text = "كابتن التوصيل المعين", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.Gray)
                        }
                    }
                } else {
                    Text(
                        text = "جاري تعيين أقرب طيار متاح...",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandTertiary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Security Handover OTP Code
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BrandPrimary.copy(alpha = 0.1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "رمز التسليم: ${order.handoverOtpCode}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerCompletedOrderCard(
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
                    text = "${order.orderNumber} - ${order.orderType.labelAr}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StatusGreen.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "تم التسليم بنجاح",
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

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الإجمالي: ${order.collectionAmount} ج.م",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimary
                )

                OutlinedButton(
                    onClick = onRateDriver,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = BrandTertiary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تقييم الخدمة (0.1 - 5.0)")
                }
            }
        }
    }
}

@Composable
private fun EmptyActiveOrdersCard() {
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
                    .background(BrandPrimary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "لا توجد طلبات جارية حالياً",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "اختر أحد الأقسام أعلاه أو اضغط (طلب جديد) لإرسال طلبك",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun EmptyPastOrdersCard() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "لا توجد طلبات سابقة مكتملة حتى الآن",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun CreateCustomOrderDialog(
    defaultUserName: String,
    defaultUserPhone: String,
    initialCategory: OrderType,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        phone: String,
        type: OrderType,
        items: String,
        pickup: String,
        delivery: String,
        amount: Double,
        fee: Double,
        payment: PaymentMethod,
        priority: Boolean,
        notes: String
    ) -> Unit
) {
    var customerName by remember { mutableStateOf(defaultUserName) }
    var customerPhone by remember { mutableStateOf(defaultUserPhone) }
    var selectedType by remember { mutableStateOf(initialCategory) }
    var itemsSummary by remember { mutableStateOf("") }
    var pickupAddress by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }
    var orderAmountText by remember { mutableStateOf("150") }
    var deliveryFeeText by remember { mutableStateOf("25") }
    var isPriority by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.CASH_ON_DELIVERY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "إنشاء طلب جديد (${selectedType.labelAr})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = itemsSummary,
                        onValueChange = { itemsSummary = it },
                        label = { Text("المنتجات والكميات المطلوبة *") },
                        placeholder = { Text("مثال: وجبة عائلية، أو علاج من الصيدلية") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        minLines = 2
                    )
                }

                item {
                    OutlinedTextField(
                        value = pickupAddress,
                        onValueChange = { pickupAddress = it },
                        label = { Text("عنوان المتجر / الاستلام *") },
                        placeholder = { Text("مثال: مطعم الشرق - شارع التحرير") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = deliveryAddress,
                        onValueChange = { deliveryAddress = it },
                        label = { Text("عنوان التوصيل الخاص بك *") },
                        placeholder = { Text("مثال: شارع النيل، عمارة 14، الدور الخامس") },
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
                            label = { Text("قيمة المشتريات (ج.م)") },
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
                        Text("طلب عاجل / أولوية قصوى (VIP)", style = MaterialTheme.typography.bodySmall)
                        Switch(checked = isPriority, onCheckedChange = { isPriority = it })
                    }
                }

                item {
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("ملاحظات إضافية للطيار") },
                        placeholder = { Text("أي تعليمات خاصة للتسليم") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (itemsSummary.isNotBlank() && deliveryAddress.isNotBlank()) {
                        val amount = orderAmountText.toDoubleOrNull() ?: 0.0
                        val fee = deliveryFeeText.toDoubleOrNull() ?: 25.0
                        onConfirm(
                            customerName,
                            customerPhone,
                            selectedType,
                            itemsSummary,
                            if (pickupAddress.isBlank()) "الفرع الأقرب" else pickupAddress,
                            deliveryAddress,
                            amount,
                            fee,
                            selectedPayment,
                            isPriority,
                            notesText
                        )
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Text("إرسال الطلب للطيارين", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("إلغاء")
            }
        }
    )
}
