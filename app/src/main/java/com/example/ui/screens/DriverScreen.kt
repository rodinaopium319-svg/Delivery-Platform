package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ElectricBike
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DriverEntity
import com.example.data.local.OrderEntity
import com.example.data.location.RealDeviceLocationManager
import com.example.domain.model.DriverStatus
import com.example.domain.model.OrderStatus
import com.example.domain.model.UserRole
import com.example.ui.components.InteractiveMapView
import com.example.ui.components.LocationPermissionCard
import com.example.ui.components.StatusStepper
import com.example.ui.components.TargetProgressBar
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandTertiary
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import kotlinx.coroutines.flow.collect

/**
 * High-Efficiency Driver Cockpit UI with Real GPS Tracking & Large Tactile Action Controls.
 */
@Composable
fun DriverScreen(
    driver: DriverEntity?,
    orders: List<OrderEntity>,
    onToggleDuty: (DriverStatus) -> Unit,
    onAdvanceOrderStatus: (orderId: String, nextStatus: OrderStatus) -> Unit,
    onLocationUpdate: ((orderId: String, lat: Double, lng: Double) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locationManager = remember { RealDeviceLocationManager(context) }

    val activeAssignedOrder = orders.firstOrNull {
        (it.driverId == (driver?.id ?: "") || (driver?.status == DriverStatus.AVAILABLE && it.status == OrderStatus.WAITING_FOR_ASSIGNMENT)) &&
                it.status != OrderStatus.COMPLETED &&
                it.status != OrderStatus.CANCELLED
    }

    val isOnline = driver?.status != DriverStatus.OFFLINE && driver?.status != DriverStatus.SUSPENDED

    // Real Hardware GPS Location Streaming: active only when order is live and not finished/cancelled
    LaunchedEffect(activeAssignedOrder?.id, activeAssignedOrder?.status, isOnline) {
        val order = activeAssignedOrder
        if (order != null && isOnline && 
            order.status != OrderStatus.COMPLETED && 
            order.status != OrderStatus.DELIVERED && 
            order.status != OrderStatus.CANCELLED) {
            
            if (locationManager.hasLocationPermission()) {
                locationManager.streamLocationUpdates().collect { location: android.location.Location ->
                    onLocationUpdate?.invoke(order.id, location.latitude, location.longitude)
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp, top = 8.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Location Permission Check
        item {
            LocationPermissionCard(onPermissionGranted = {})
        }

        // Driver Duty Switch & Performance Card
        item {
            DriverHeaderCard(
                driver = driver,
                isOnline = isOnline,
                onDutyChange = { online ->
                    val newStatus = if (online) DriverStatus.AVAILABLE else DriverStatus.OFFLINE
                    onToggleDuty(newStatus)
                }
            )
        }

        // Driver Performance Ratings Breakdown
        item {
            DriverRatingsCard(driver = driver)
        }

        // Monthly Target Progress
        if ((driver?.monthlyTarget ?: 0) > 0) {
            item {
                TargetProgressBar(
                    title = "تارجت الكابتن الشهري",
                    targetOrders = driver?.monthlyTarget ?: 0,
                    completedOrders = driver?.totalCompletedOrders ?: 0,
                    periodLabel = "الطلبات المكتملة للشهر الحالي"
                )
            }
        }

        // Active Delivery Cockpit
        item {
            Text(
                text = "كابينة قيادة الطلب النشط (Cockpit)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BrandTertiary
            )
        }

        if (activeAssignedOrder != null) {
            item {
                DriverActiveCockpitCard(
                    order = activeAssignedOrder,
                    driver = driver,
                    onNextStep = { nextStatus ->
                        onAdvanceOrderStatus(activeAssignedOrder.id, nextStatus)
                    }
                )
            }
        } else {
            item {
                DriverWaitingForOrderCard(isOnline = isOnline)
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Sub-Composables
// -------------------------------------------------------------------------------------------------

@Composable
private fun DriverHeaderCard(
    driver: DriverEntity?,
    isOnline: Boolean,
    onDutyChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = BrandTertiary),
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
                        Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = driver?.name ?: "كابتن التوصيل",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${driver?.vehicleType ?: "مركبة توصيل"} • ${driver?.plateNumber ?: "لوحة مسجلة"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                // Duty Toggle Switch
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isOnline) "متاح" else "أوفلاين",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = isOnline,
                        onCheckedChange = onDutyChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = StatusGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color.White.copy(alpha = 0.4f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun DriverRatingsCard(driver: DriverEntity?) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "تقييمات الأداء الحقيقية",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DriverScoreItem(
                    label = "تقييم العملاء",
                    score = driver?.customerRating ?: 5.0,
                    modifier = Modifier.weight(1f)
                )
                DriverScoreItem(
                    label = "تقييم المتاجر",
                    score = driver?.merchantRating ?: 5.0,
                    modifier = Modifier.weight(1f)
                )
                DriverScoreItem(
                    label = "التقييم الإجمالي",
                    score = driver?.overallRating ?: 5.0,
                    isMain = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DriverScoreItem(
    label: String,
    score: Double,
    isMain: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isMain) BrandTertiary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = BrandTertiary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "%.1f".format(score),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isMain) BrandTertiary else MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.Gray,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DriverActiveCockpitCard(
    order: OrderEntity,
    driver: DriverEntity?,
    onNextStep: (OrderStatus) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Order Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "الطلب ${order.orderNumber}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimary
                    )
                    Text(
                        text = order.orderType.labelAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BrandTertiary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = order.status.labelAr,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandTertiary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Map Navigation with Real Telemetry & Route
            InteractiveMapView(
                pickupLat = order.pickupLat,
                pickupLng = order.pickupLng,
                pickupTitle = order.pickupAddress.take(24),
                deliveryLat = order.deliveryLat,
                deliveryLng = order.deliveryLng,
                deliveryTitle = order.deliveryAddress.take(24),
                driverLat = driver?.latitude ?: order.driverCurrentLat,
                driverLng = driver?.longitude ?: order.driverCurrentLng,
                driverName = driver?.name ?: "موقعي الحالي",
                isDriverLive = true,
                heightDp = 240
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Pickup & Delivery Route Info
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Storefront, contentDescription = null, tint = BrandSecondary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("مكان الاستلام:", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(order.pickupAddress, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = StatusRed, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("مكان التسليم للعميل:", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(order.deliveryAddress, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Large Tactile Action Buttons for Driving ergonomics
            when (order.status) {
                OrderStatus.WAITING_FOR_ASSIGNMENT, OrderStatus.ASSIGNED -> {
                    Button(
                        onClick = { onNextStep(OrderStatus.DRIVER_ACCEPTED) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusGreen)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("قبول الطلب والبدء فوراً", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                OrderStatus.DRIVER_ACCEPTED, OrderStatus.DRIVER_GOING_TO_MERCHANT -> {
                    Button(
                        onClick = { onNextStep(OrderStatus.DRIVER_ARRIVED_AT_MERCHANT) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                    ) {
                        Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("وصلت لمكان الاستلام / المحل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                OrderStatus.DRIVER_ARRIVED_AT_MERCHANT -> {
                    Button(
                        onClick = { onNextStep(OrderStatus.ORDER_PICKED_UP) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary)
                    ) {
                        Icon(Icons.Default.DirectionsBike, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("استلمت الأوردر وجاري التحرك للعميل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                OrderStatus.ORDER_PICKED_UP, OrderStatus.DRIVER_GOING_TO_CUSTOMER -> {
                    Button(
                        onClick = { onNextStep(OrderStatus.DRIVER_ARRIVED_AT_CUSTOMER) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandTertiary)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("وصلت لموقع العميل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                OrderStatus.DRIVER_ARRIVED_AT_CUSTOMER -> {
                    Button(
                        onClick = { onNextStep(OrderStatus.DELIVERED) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusGreen)
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تم تسليم الطلب وتحصيل ${order.collectionAmount} ج.م", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                else -> {}
            }
        }
    }
}

@Composable
private fun DriverWaitingForOrderCard(isOnline: Boolean) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(if (isOnline) StatusGreen.copy(alpha = 0.12f) else Color.Gray.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.DirectionsBike,
                    contentDescription = null,
                    tint = if (isOnline) StatusGreen else Color.Gray,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isOnline) "أنت متاح لاستقبال الطلبات الجديدة 🟢" else "أنت حالياً غير متصل (أوفلاين) 🔴",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isOnline) "بمجرد إرسال طلب جديد من عميل أو متجر في نطاقك، ستظهر كابينة التوجيه فوراً" else "قم بتفعيل زر (متاح) بالأعلى لاستقبال طلبات التوصيل",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = Color.Gray
            )
        }
    }
}
