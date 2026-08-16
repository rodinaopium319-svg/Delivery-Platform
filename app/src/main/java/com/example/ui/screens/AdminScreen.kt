package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.ElectricBike
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AuditLogEntity
import com.example.data.local.DriverEntity
import com.example.data.local.MerchantEntity
import com.example.data.local.OrderEntity
import com.example.data.local.RatingEntity
import com.example.data.local.TargetEntity
import com.example.domain.model.DriverStatus
import com.example.domain.model.OrderStatus
import com.example.domain.model.RatingType
import com.example.domain.model.TargetPeriod
import com.example.domain.model.UserRole
import com.example.ui.components.InteractiveMapView
import com.example.ui.theme.BrandBackgroundLight
import com.example.ui.theme.BrandOutlineLight
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryContainer
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandSurfaceLight
import com.example.ui.theme.BrandSurfaceVariantLight
import com.example.ui.theme.BrandTertiary
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusBlueBg
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.StatusPurpleBg
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Production-Grade Enterprise Admin & Operations Dashboard.
 */
@Composable
fun AdminScreen(
    orders: List<OrderEntity>,
    drivers: List<DriverEntity>,
    merchants: List<MerchantEntity>,
    targets: List<TargetEntity>,
    ratings: List<RatingEntity> = emptyList(),
    auditLogs: List<AuditLogEntity>,
    onManualAssign: (orderId: String, driverId: String) -> Unit,
    onAutoAssign: (orderId: String) -> Unit,
    onToggleDriverStatus: (driverId: String, newStatus: DriverStatus) -> Unit,
    onSetTarget: (entityId: String, name: String, role: UserRole, period: TargetPeriod, target: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableIntStateOf(0) }
    var selectedOrderForAssign by remember { mutableStateOf<OrderEntity?>(null) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var selectedDriverForDetail by remember { mutableStateOf<DriverEntity?>(null) }

    // Calculated Real Operational KPIs
    val unassignedOrders = orders.filter { it.status == OrderStatus.WAITING_FOR_ASSIGNMENT }
    val activeOrders = orders.filter {
        it.status != OrderStatus.WAITING_FOR_ASSIGNMENT &&
                it.status != OrderStatus.COMPLETED &&
                it.status != OrderStatus.CANCELLED
    }
    val completedOrders = orders.filter { it.status == OrderStatus.COMPLETED }
    val cancelledOrders = orders.filter { it.status == OrderStatus.CANCELLED }

    val startOfDayMillis = remember {
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        cal.timeInMillis
    }
    val todayOrders = orders.filter { it.createdAt >= startOfDayMillis }

    val availableDrivers = drivers.filter { it.status == DriverStatus.AVAILABLE || it.status == DriverStatus.ONLINE }
    val busyDrivers = drivers.filter { it.status == DriverStatus.BUSY }
    val activeMerchants = merchants.filter { it.isActive }
    val totalCollections = completedOrders.sumOf { it.collectionAmount }

    val navSections = listOf(
        AdminNavSection("لوحة التحكم", Icons.Default.Dashboard, 0),
        AdminNavSection("الطلبات", Icons.Default.Assignment, orders.size),
        AdminNavSection("الخريطة الحية", Icons.Default.Map, activeOrders.size),
        AdminNavSection("الكباتن", Icons.Default.DirectionsBike, drivers.size),
        AdminNavSection("المتاجر", Icons.Default.Store, merchants.size),
        AdminNavSection("المستهدفات", Icons.Default.TrackChanges, targets.size),
        AdminNavSection("التقييمات", Icons.Default.Star, ratings.size),
        AdminNavSection("سجل التدقيق", Icons.Default.History, auditLogs.size)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BrandBackgroundLight)
    ) {
        // Modern Enterprise Header Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = BrandSurfaceLight,
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "مركز العمليات والتحكم",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight
                            )
                            Text(
                                text = "إدارة الأسطول • التوزيع الذكي • مراقبة الـ GPS",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryLight
                            )
                        }
                    }

                    // Real-Time Online Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StatusGreenBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusGreen.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(StatusGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "متصل سحابياً",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Clean Tab Navigation
                ScrollableTabRow(
                    selectedTabIndex = selectedSection,
                    containerColor = Color.Transparent,
                    contentColor = BrandPrimary,
                    edgePadding = 0.dp,
                    divider = {},
                    indicator = { tabPositions ->
                        if (selectedSection < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSection]),
                                color = BrandPrimary,
                                height = 3.dp
                            )
                        }
                    }
                ) {
                    navSections.forEachIndexed { index, section ->
                        val isSelected = selectedSection == index
                        Tab(
                            selected = isSelected,
                            onClick = { selectedSection = index },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (isSelected) BrandPrimary else TextSecondaryLight
                                    )
                                    Text(
                                        text = section.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) BrandPrimary else TextSecondaryLight
                                    )
                                    if (section.count > 0 && (index == 1 || index == 3 || index == 4)) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) BrandPrimaryContainer else BrandSurfaceVariantLight
                                        ) {
                                            Text(
                                                text = "${section.count}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                color = if (isSelected) BrandPrimary else TextSecondaryLight,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        // Active Section Content
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("admin_content_list"),
            contentPadding = PaddingValues(bottom = 96.dp, top = 16.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedSection) {
                0 -> {
                    // ==========================================
                    // 1. DASHBOARD OVERVIEW SECTION
                    // ==========================================
                    item {
                        AdminDashboardKPISection(
                            activeOrdersCount = activeOrders.size,
                            todayOrdersCount = todayOrders.size,
                            completedOrdersCount = completedOrders.size,
                            cancelledOrdersCount = cancelledOrders.size,
                            availableDriversCount = availableDrivers.size,
                            busyDriversCount = busyDrivers.size,
                            activeMerchantsCount = activeMerchants.size,
                            totalCollections = totalCollections
                        )
                    }

                    // Urgent Unassigned Orders Alert Banner
                    if (unassignedOrders.isNotEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = StatusRedBg,
                                border = androidx.compose.foundation.BorderStroke(1.dp, StatusRed.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = StatusRed,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "يوجد ${unassignedOrders.size} طلبات بانتظار التوزيع الفوري",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = StatusRed
                                            )
                                            Text(
                                                text = "يمكنك التوزيع الذكي الفوري أو التعيين اليدوي لكابتن متاح",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondaryLight
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { selectedSection = 1 },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                                    ) {
                                        Text("معالجة الآن", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Real-Time Fleet Quick Snapshot
                    item {
                        Text(
                            text = "نظرة سريعة على كفاءة الأسطول الميداني",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryLight
                        )
                    }

                    item {
                        AdminFleetQuickOverview(
                            drivers = drivers,
                            onInspectMap = { selectedSection = 2 },
                            onManageDrivers = { selectedSection = 3 }
                        )
                    }

                    // Target Completion Snapshot
                    if (targets.isNotEmpty()) {
                        item {
                            Text(
                                text = "مستهدفات التشغيل الحالية",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight
                            )
                        }
                        items(targets.take(3), key = { it.id }) { target ->
                            AdminTargetMiniCard(target = target)
                        }
                    }
                }

                1 -> {
                    // ==========================================
                    // 2. ORDER MANAGEMENT SECTION
                    // ==========================================
                    item {
                        AdminOrdersManagementView(
                            orders = orders,
                            drivers = drivers,
                            onAutoAssign = onAutoAssign,
                            onManualAssign = { order -> selectedOrderForAssign = order }
                        )
                    }
                }

                2 -> {
                    // ==========================================
                    // 3. LIVE OPERATIONS MAP SECTION
                    // ==========================================
                    item {
                        AdminLiveOperationsMapView(
                            orders = activeOrders,
                            drivers = drivers,
                            merchants = merchants,
                            onSelectDriver = { driver -> selectedDriverForDetail = driver }
                        )
                    }
                }

                3 -> {
                    // ==========================================
                    // 4. DRIVER MANAGEMENT SECTION
                    // ==========================================
                    item {
                        AdminDriversManagementView(
                            drivers = drivers,
                            orders = orders,
                            targets = targets,
                            onToggleStatus = onToggleDriverStatus,
                            onSelectDriver = { driver -> selectedDriverForDetail = driver }
                        )
                    }
                }

                4 -> {
                    // ==========================================
                    // 5. MERCHANT MANAGEMENT SECTION
                    // ==========================================
                    item {
                        AdminMerchantsManagementView(
                            merchants = merchants,
                            orders = orders,
                            targets = targets
                        )
                    }
                }

                5 -> {
                    // ==========================================
                    // 6. TARGETS & PERFORMANCE SECTION
                    // ==========================================
                    item {
                        AdminTargetsManagementView(
                            targets = targets,
                            drivers = drivers,
                            merchants = merchants,
                            onOpenAddDialog = { showTargetDialog = true }
                        )
                    }
                }

                6 -> {
                    // ==========================================
                    // 7. RATINGS SECTION
                    // ==========================================
                    item {
                        AdminRatingsInspectionView(
                            ratings = ratings,
                            drivers = drivers,
                            merchants = merchants
                        )
                    }
                }

                7 -> {
                    // ==========================================
                    // 8. AUDIT LOGS SECTION
                    // ==========================================
                    item {
                        AdminAuditLogsView(auditLogs = auditLogs)
                    }
                }
            }
        }
    }

    // Manual Driver Selector Dialog
    selectedOrderForAssign?.let { order ->
        AdminManualAssignDriverDialog(
            order = order,
            drivers = drivers.filter { it.status != DriverStatus.SUSPENDED },
            onDismiss = { selectedOrderForAssign = null },
            onAssign = { driverId ->
                onManualAssign(order.id, driverId)
                selectedOrderForAssign = null
            }
        )
    }

    // Set Target Dialog
    if (showTargetDialog) {
        AdminSetTargetDialog(
            drivers = drivers,
            merchants = merchants,
            onDismiss = { showTargetDialog = false },
            onSave = { entityId, name, role, period, targetVal ->
                onSetTarget(entityId, name, role, period, targetVal)
                showTargetDialog = false
            }
        )
    }

    // Driver Inspection Bottom Sheet Dialog
    selectedDriverForDetail?.let { driver ->
        val assignedOrder = orders.firstOrNull {
            it.driverId == driver.id &&
                    it.status != OrderStatus.COMPLETED &&
                    it.status != OrderStatus.CANCELLED
        }
        val driverTarget = targets.firstOrNull { it.entityId == driver.id }

        AdminDriverDetailsDialog(
            driver = driver,
            assignedOrder = assignedOrder,
            target = driverTarget,
            onDismiss = { selectedDriverForDetail = null },
            onToggleStatus = { newStatus ->
                onToggleDriverStatus(driver.id, newStatus)
                selectedDriverForDetail = null
            }
        )
    }
}

// -------------------------------------------------------------------------------------------------
// Sub-Components: Nav Data
// -------------------------------------------------------------------------------------------------

private data class AdminNavSection(
    val title: String,
    val icon: ImageVector,
    val count: Int
)

// -------------------------------------------------------------------------------------------------
// Section 1: Dashboard KPIs
// -------------------------------------------------------------------------------------------------

@Composable
private fun AdminDashboardKPISection(
    activeOrdersCount: Int,
    todayOrdersCount: Int,
    completedOrdersCount: Int,
    cancelledOrdersCount: Int,
    availableDriversCount: Int,
    busyDriversCount: Int,
    activeMerchantsCount: Int,
    totalCollections: Double
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "مؤشرات العمليات الحية (Live Operations KPIs)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryLight
        )

        // Row 1: Orders Activity
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminKPICard(
                title = "الطلبات النشطة",
                value = "$activeOrdersCount",
                subtitle = "قيد التوصيل والمتابعة",
                icon = Icons.Default.DirectionsBike,
                accentColor = BrandPrimary,
                bgColor = BrandPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            AdminKPICard(
                title = "طلبات اليوم",
                value = "$todayOrdersCount",
                subtitle = "إجمالي دورة اليوم",
                icon = Icons.Default.Assignment,
                accentColor = StatusBlue,
                bgColor = StatusBlueBg,
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: Status breakdown
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminKPICard(
                title = "الطلبات المكتملة",
                value = "$completedOrdersCount",
                subtitle = "تم التسليم بنجاح",
                icon = Icons.Default.CheckCircle,
                accentColor = StatusGreen,
                bgColor = StatusGreenBg,
                modifier = Modifier.weight(1f)
            )
            AdminKPICard(
                title = "الطلبات الملغاة",
                value = "$cancelledOrdersCount",
                subtitle = "نسبة الإلغاء الطبيعية",
                icon = Icons.Default.Cancel,
                accentColor = StatusRed,
                bgColor = StatusRedBg,
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: Fleet & Revenue
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminKPICard(
                title = "السائقون المتاحون",
                value = "$availableDriversCount",
                subtitle = "جاهزون لاستقبال الطلبات",
                icon = Icons.Default.ElectricBike,
                accentColor = StatusGreen,
                bgColor = StatusGreenBg,
                modifier = Modifier.weight(1f)
            )
            AdminKPICard(
                title = "السائقون في مهمة",
                value = "$busyDriversCount",
                subtitle = "يجرون توصيلات الآن",
                icon = Icons.Default.Speed,
                accentColor = StatusAmber,
                bgColor = StatusAmberBg,
                modifier = Modifier.weight(1f)
            )
        }

        // Row 4: Merchants & Total Collections
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminKPICard(
                title = "المتاجر النشطة",
                value = "$activeMerchantsCount",
                subtitle = "متاجر ومطاعم معتمدة",
                icon = Icons.Default.Store,
                accentColor = BrandSecondary,
                bgColor = BrandSurfaceVariantLight,
                modifier = Modifier.weight(1f)
            )
            AdminKPICard(
                title = "إجمالي التحصيلات",
                value = "${totalCollections.toInt()} ج.م",
                subtitle = "الطلبات المسلمة نقدياً",
                icon = Icons.Default.AttachMoney,
                accentColor = StatusPurple,
                bgColor = StatusPurpleBg,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AdminKPICard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = BrandSurfaceLight,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimaryLight
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryLight
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondaryLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminFleetQuickOverview(
    drivers: List<DriverEntity>,
    onInspectMap: () -> Unit,
    onManageDrivers: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = BrandSurfaceLight,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "الأسطول الميداني المباشر",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "إجمالي ${drivers.size} كابتن مسجل بالنظام",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryLight
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onInspectMap,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("الخريطة", fontSize = 11.sp)
                    }
                    Button(
                        onClick = onManageDrivers,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("إدارة الكباتن", fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Driver Status Distribution
            val onlineCount = drivers.count { it.status == DriverStatus.AVAILABLE || it.status == DriverStatus.ONLINE }
            val busyCount = drivers.count { it.status == DriverStatus.BUSY }
            val offlineCount = drivers.count { it.status == DriverStatus.OFFLINE }
            val suspendedCount = drivers.count { it.status == DriverStatus.SUSPENDED }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AdminStatusMiniBadge("متاح: $onlineCount", StatusGreen)
                AdminStatusMiniBadge("في مهمة: $busyCount", StatusAmber)
                AdminStatusMiniBadge("غير متصل: $offlineCount", Color.Gray)
                AdminStatusMiniBadge("موقوف: $suspendedCount", StatusRed)
            }
        }
    }
}

@Composable
private fun AdminStatusMiniBadge(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun AdminTargetMiniCard(target: TargetEntity) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = BrandSurfaceLight,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            val percentage = if (target.targetOrders > 0) {
                (target.completedOrders.toFloat() / target.targetOrders.toFloat()).coerceIn(0f, 1f)
            } else 0f

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${target.entityName} (${target.entityRole.titleAr})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${target.completedOrders} / ${target.targetOrders} طلب (${(percentage * 100).toInt()}%)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { percentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = BrandPrimary,
                trackColor = BrandSurfaceVariantLight
            )
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Section 2: Order Management
// -------------------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminOrdersManagementView(
    orders: List<OrderEntity>,
    drivers: List<DriverEntity>,
    onAutoAssign: (String) -> Unit,
    onManualAssign: (OrderEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf<OrderStatus?>(null) }

    val filteredOrders = orders.filter { order ->
        val matchesSearch = searchQuery.isBlank() ||
                order.orderNumber.contains(searchQuery, ignoreCase = true) ||
                order.customerName.contains(searchQuery, ignoreCase = true) ||
                order.customerPhone.contains(searchQuery, ignoreCase = true) ||
                (order.driverName?.contains(searchQuery, ignoreCase = true) == true) ||
                order.pickupAddress.contains(searchQuery, ignoreCase = true) ||
                order.deliveryAddress.contains(searchQuery, ignoreCase = true)

        val matchesStatus = selectedStatusFilter == null || order.status == selectedStatusFilter
        matchesSearch && matchesStatus
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("بحث برقم الطلب، العميل، الهاتف، العنوان أو الكابتن...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondaryLight) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "مسح")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        // Status Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedStatusFilter == null,
                    onClick = { selectedStatusFilter = null },
                    label = { Text("الكل (${orders.size})") },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
            OrderStatus.values().forEach { status ->
                val count = orders.count { it.status == status }
                item {
                    FilterChip(
                        selected = selectedStatusFilter == status,
                        onClick = { selectedStatusFilter = if (selectedStatusFilter == status) null else status },
                        label = { Text("${status.labelAr} ($count)") },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Header & Results Count
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "قائمة الطلبات (${filteredOrders.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryLight
            )
            if (filteredOrders.any { it.status == OrderStatus.WAITING_FOR_ASSIGNMENT }) {
                Text(
                    text = "يوجد طلبات تحتاج تعيين",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusRed,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (filteredOrders.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandSurfaceLight,
                modifier = Modifier.fillMaxWidth(),
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = null,
                        tint = TextMutedLight,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "لا توجد طلبات تطابق الفلتر الحالي",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryLight
                    )
                }
            }
        } else {
            filteredOrders.forEach { order ->
                AdminOrderCard(
                    order = order,
                    onAutoAssign = { onAutoAssign(order.id) },
                    onManualAssign = { onManualAssign(order) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: OrderEntity,
    onAutoAssign: () -> Unit,
    onManualAssign: () -> Unit
) {
    val statusColor = when (order.status) {
        OrderStatus.CREATED, OrderStatus.WAITING_FOR_ASSIGNMENT -> StatusRed
        OrderStatus.ASSIGNED, OrderStatus.DRIVER_ACCEPTED -> StatusAmber
        OrderStatus.DRIVER_GOING_TO_MERCHANT, OrderStatus.DRIVER_ARRIVED_AT_MERCHANT,
        OrderStatus.ORDER_PICKED_UP, OrderStatus.DRIVER_GOING_TO_CUSTOMER,
        OrderStatus.DRIVER_ARRIVED_AT_CUSTOMER -> StatusBlue
        OrderStatus.DELIVERED, OrderStatus.COLLECTED, OrderStatus.COMPLETED -> StatusGreen
        OrderStatus.CANCELLED, OrderStatus.REJECTED, OrderStatus.FAILED -> Color.Gray
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = BrandSurfaceLight,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = if (order.status == OrderStatus.WAITING_FOR_ASSIGNMENT) 1.5.dp else 1.dp,
            color = if (order.status == OrderStatus.WAITING_FOR_ASSIGNMENT) StatusRed.copy(alpha = 0.4f) else BrandOutlineLight
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = order.orderNumber,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryLight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BrandSurfaceVariantLight
                    ) {
                        Text(
                            text = order.orderType.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondaryLight,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (order.isPriority) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(shape = RoundedCornerShape(6.dp), color = StatusRedBg) {
                            Text(
                                text = "VIP",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusRed,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = order.status.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Details Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "العميل: ${order.customerName}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "الهاتف: ${order.customerPhone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryLight
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = "التحصيل: ${order.collectionAmount.toInt()} ج.م",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimary
                    )
                    Text(
                        text = order.paymentMethod.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondaryLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Addresses
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Store, contentDescription = null, tint = TextMutedLight, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "الاستلام: ${order.pickupAddress}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "التسليم: ${order.deliveryAddress}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Driver assignment info or dispatch action buttons
            if (order.status == OrderStatus.WAITING_FOR_ASSIGNMENT) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAutoAssign,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("توزيع ذكي فوري", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onManualAssign,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تعيين يدوي", fontSize = 12.sp)
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BrandSurfaceVariantLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "الكابتن: ${order.driverName ?: "معين"}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight
                            )
                        }
                        Text(
                            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(order.updatedAt)),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedLight
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Section 3: Live Operations Map
// -------------------------------------------------------------------------------------------------

@Composable
private fun AdminLiveOperationsMapView(
    orders: List<OrderEntity>,
    drivers: List<DriverEntity>,
    merchants: List<MerchantEntity>,
    onSelectDriver: (DriverEntity) -> Unit
) {
    val activeDriver = drivers.firstOrNull { it.status == DriverStatus.BUSY || it.status == DriverStatus.AVAILABLE || it.status == DriverStatus.ONLINE }
    val firstOrder = orders.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "خريطة العمليات المباشرة (Live Operations Map)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryLight
                )
                Text(
                    text = "تتبع فوري لمواقع الأسطول والطلبات عبر GPS و OpenStreetMap",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryLight
                )
            }
        }

        // Map View with MapLibre & Real GPS coordinates
        InteractiveMapView(
            pickupLat = firstOrder?.pickupLat ?: 30.0444,
            pickupLng = firstOrder?.pickupLng ?: 31.2357,
            deliveryLat = firstOrder?.deliveryLat ?: 30.0580,
            deliveryLng = firstOrder?.deliveryLng ?: 31.2590,
            driverLat = activeDriver?.latitude ?: 30.0512,
            driverLng = activeDriver?.longitude ?: 31.2473,
            driverName = activeDriver?.name ?: "الأسطول الميداني",
            isDriverLive = drivers.any { it.status == DriverStatus.BUSY || it.status == DriverStatus.AVAILABLE || it.status == DriverStatus.ONLINE },
            heightDp = 360
        )

        // Live Drivers Quick Inspection Horizontal List
        Text(
            text = "الكباتن المتاحين للتتبع المباشر (${drivers.size})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryLight
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(drivers, key = { it.id }) { driver ->
                AdminDriverMapChip(
                    driver = driver,
                    onClick = { onSelectDriver(driver) }
                )
            }
        }
    }
}

@Composable
private fun AdminDriverMapChip(
    driver: DriverEntity,
    onClick: () -> Unit
) {
    val statusColor = when (driver.status) {
        DriverStatus.AVAILABLE, DriverStatus.ONLINE -> StatusGreen
        DriverStatus.BUSY -> StatusAmber
        DriverStatus.SUSPENDED -> StatusRed
        DriverStatus.OFFLINE -> Color.Gray
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = BrandSurfaceLight,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = driver.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${driver.status.labelAr} • تقييم ${driver.overallRating}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondaryLight,
                    fontSize = 10.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Section 4: Driver Management
// -------------------------------------------------------------------------------------------------

@Composable
private fun AdminDriversManagementView(
    drivers: List<DriverEntity>,
    orders: List<OrderEntity>,
    targets: List<TargetEntity>,
    onToggleStatus: (driverId: String, newStatus: DriverStatus) -> Unit,
    onSelectDriver: (DriverEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "إدارة أسطول الكباتن (${drivers.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryLight
            )
        }

        if (drivers.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandSurfaceLight,
                modifier = Modifier.fillMaxWidth(),
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
            ) {
                Text(
                    text = "لا يوجد كباتن مسجلين حالياً",
                    modifier = Modifier.padding(24.dp),
                    color = TextSecondaryLight,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            drivers.forEach { driver ->
                val activeOrder = orders.firstOrNull {
                    it.driverId == driver.id &&
                            it.status != OrderStatus.COMPLETED &&
                            it.status != OrderStatus.CANCELLED
                }
                val driverTarget = targets.firstOrNull { it.entityId == driver.id }

                AdminDriverEnterpriseCard(
                    driver = driver,
                    activeOrder = activeOrder,
                    target = driverTarget,
                    onToggleStatus = { newStatus -> onToggleStatus(driver.id, newStatus) },
                    onInspect = { onSelectDriver(driver) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun AdminDriverEnterpriseCard(
    driver: DriverEntity,
    activeOrder: OrderEntity?,
    target: TargetEntity?,
    onToggleStatus: (DriverStatus) -> Unit,
    onInspect: () -> Unit
) {
    val statusColor = when (driver.status) {
        DriverStatus.AVAILABLE, DriverStatus.ONLINE -> StatusGreen
        DriverStatus.BUSY -> StatusAmber
        DriverStatus.SUSPENDED -> StatusRed
        DriverStatus.OFFLINE -> Color.Gray
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = BrandSurfaceLight,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BrandPrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsBike,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = driver.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${driver.vehicleType} • ${driver.plateNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryLight
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = driver.status.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Key Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "التقييم العام", style = MaterialTheme.typography.labelSmall, color = TextMutedLight)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "%.1f".format(driver.overallRating), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Column {
                    Text(text = "الطلبات المكتملة", style = MaterialTheme.typography.labelSmall, color = TextMutedLight)
                    Text(text = "${driver.totalCompletedOrders} طلب", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Column {
                    Text(text = "الطلب الحالي", style = MaterialTheme.typography.labelSmall, color = TextMutedLight)
                    Text(
                        text = activeOrder?.orderNumber ?: "لا يوجد",
                        fontWeight = FontWeight.Bold,
                        color = if (activeOrder != null) BrandPrimary else TextSecondaryLight,
                        fontSize = 13.sp
                    )
                }
            }

            // Target Progress if present
            target?.let { t ->
                Spacer(modifier = Modifier.height(10.dp))
                val pct = if (t.targetOrders > 0) (t.completedOrders.toFloat() / t.targetOrders.toFloat()).coerceIn(0f, 1f) else 0f
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "تارجت ${t.period.labelAr}", style = MaterialTheme.typography.labelSmall, color = TextSecondaryLight)
                        Text(text = "${(pct * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = BrandPrimary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = BrandPrimary,
                        trackColor = BrandSurfaceVariantLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onInspect,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("عرض التفاصيل", fontSize = 12.sp)
                }

                if (driver.status == DriverStatus.SUSPENDED) {
                    Button(
                        onClick = { onToggleStatus(DriverStatus.AVAILABLE) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusGreen)
                    ) {
                        Text("إلغاء الإيقاف", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = { onToggleStatus(DriverStatus.SUSPENDED) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed)
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إيقاف مؤقت", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Section 5: Merchant Management
// -------------------------------------------------------------------------------------------------

@Composable
private fun AdminMerchantsManagementView(
    merchants: List<MerchantEntity>,
    orders: List<OrderEntity>,
    targets: List<TargetEntity>
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "إدارة المتاجر والمطاعم المعتمدة (${merchants.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryLight
        )

        if (merchants.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandSurfaceLight,
                modifier = Modifier.fillMaxWidth(),
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
            ) {
                Text(
                    text = "لا يوجد متاجر مسجلة حالياً",
                    modifier = Modifier.padding(24.dp),
                    color = TextSecondaryLight,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            merchants.forEach { merchant ->
                val merchantOrders = orders.filter { it.merchantId == merchant.id }
                val activeCount = merchantOrders.count {
                    it.status != OrderStatus.COMPLETED && it.status != OrderStatus.CANCELLED
                }
                val completedCount = merchantOrders.count { it.status == OrderStatus.COMPLETED }
                val target = targets.firstOrNull { it.entityId == merchant.id }

                AdminMerchantEnterpriseCard(
                    merchant = merchant,
                    activeOrdersCount = activeCount,
                    completedOrdersCount = completedCount,
                    target = target
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun AdminMerchantEnterpriseCard(
    merchant: MerchantEntity,
    activeOrdersCount: Int,
    completedOrdersCount: Int,
    target: TargetEntity?
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = BrandSurfaceLight,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandSurfaceVariantLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = null,
                            tint = BrandSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = merchant.storeName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${merchant.category} • ${merchant.address}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (merchant.isActive) StatusGreenBg else StatusRedBg
                ) {
                    Text(
                        text = if (merchant.isActive) "معتمد ونشط" else "معلق",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (merchant.isActive) StatusGreen else StatusRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "التقييم", style = MaterialTheme.typography.labelSmall, color = TextMutedLight)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "%.1f".format(merchant.rating), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Column {
                    Text(text = "طلبات جارية", style = MaterialTheme.typography.labelSmall, color = TextMutedLight)
                    Text(text = "$activeOrdersCount طلب", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BrandPrimary)
                }

                Column {
                    Text(text = "إجمالي المكتمل", style = MaterialTheme.typography.labelSmall, color = TextMutedLight)
                    Text(text = "$completedOrdersCount طلب", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Column {
                    Text(text = "إجمالي الطلبات", style = MaterialTheme.typography.labelSmall, color = TextMutedLight)
                    Text(text = "${merchant.totalOrders} طلب", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            // Target Progress if available
            target?.let { t ->
                Spacer(modifier = Modifier.height(10.dp))
                val pct = if (t.targetOrders > 0) (t.completedOrders.toFloat() / t.targetOrders.toFloat()).coerceIn(0f, 1f) else 0f
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "تحقيق التارجت (${t.completedOrders} / ${t.targetOrders})", style = MaterialTheme.typography.labelSmall, color = TextSecondaryLight)
                        Text(text = "${(pct * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = BrandSecondary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = BrandSecondary,
                        trackColor = BrandSurfaceVariantLight
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Section 6: Targets & Goals
// -------------------------------------------------------------------------------------------------

@Composable
private fun AdminTargetsManagementView(
    targets: List<TargetEntity>,
    drivers: List<DriverEntity>,
    merchants: List<MerchantEntity>,
    onOpenAddDialog: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "متابعة المستهدفات والأداء (Targets & KPIs)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryLight
                )
                Text(
                    text = "تحديد ومراقبة أهداف الطلبات اليومية والأسبوعية والشهرية",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryLight
                )
            }
        }

        Button(
            onClick = onOpenAddDialog,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
        ) {
            Icon(Icons.Default.TrackChanges, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("+ تحديد تارجت ومستهدف جديد", fontWeight = FontWeight.Bold)
        }

        if (targets.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandSurfaceLight,
                modifier = Modifier.fillMaxWidth(),
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.TrackChanges, contentDescription = null, tint = TextMutedLight, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "لا توجد مستهدفات محددة حالياً",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryLight
                    )
                }
            }
        } else {
            targets.forEach { target ->
                AdminTargetDetailCard(target = target)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun AdminTargetDetailCard(target: TargetEntity) {
    val percentage = if (target.targetOrders > 0) {
        (target.completedOrders.toFloat() / target.targetOrders.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val remaining = (target.targetOrders - target.completedOrders).coerceAtLeast(0)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = BrandSurfaceLight,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (target.entityRole == UserRole.DRIVER) BrandPrimaryContainer else BrandSurfaceVariantLight
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (target.entityRole == UserRole.DRIVER) Icons.Default.DirectionsBike else Icons.Default.Store,
                            contentDescription = null,
                            tint = if (target.entityRole == UserRole.DRIVER) BrandPrimary else BrandSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = target.entityName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الدور: ${target.entityRole.titleAr} • الفترة: ${target.period.labelAr}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryLight
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (percentage >= 1f) StatusGreenBg else BrandPrimaryContainer
                ) {
                    Text(
                        text = "${(percentage * 100).toInt()}% منجز",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (percentage >= 1f) StatusGreen else BrandPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { percentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (percentage >= 1f) StatusGreen else BrandPrimary,
                trackColor = BrandSurfaceVariantLight
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "المنجز: ${target.completedOrders} طلب",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondaryLight
                )
                Text(
                    text = "المتبقي: $remaining طلب",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondaryLight
                )
                Text(
                    text = "المستهدف: ${target.targetOrders} طلب",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryLight
                )
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Section 7: Ratings Inspection
// -------------------------------------------------------------------------------------------------

@Composable
private fun AdminRatingsInspectionView(
    ratings: List<RatingEntity>,
    drivers: List<DriverEntity>,
    merchants: List<MerchantEntity>
) {
    val overallFleetRating = if (drivers.isNotEmpty()) {
        val rated = drivers.filter { it.totalCompletedOrders > 0 }
        if (rated.isNotEmpty()) rated.map { it.overallRating }.average() else 5.0
    } else 5.0

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "سجل التقييمات والجودة (Quality & Ratings)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryLight
        )

        // Rating Overview Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = BrandSurfaceLight,
            shadowElevation = 1.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "متوسط تقييم الأسطول العام",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "مبني على التقييمات الحقيقية للعملاء والتجار",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryLight
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "%.1f".format(overallFleetRating),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimaryLight
                    )
                    Text(
                        text = " / 5.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryLight
                    )
                }
            }
        }

        Text(
            text = "أحدث التقييمات والملاحظات (${ratings.size})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryLight
        )

        if (ratings.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandSurfaceLight,
                modifier = Modifier.fillMaxWidth(),
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = TextMutedLight, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "لا توجد تقييمات مسجلة حتى الآن",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryLight
                    )
                }
            }
        } else {
            ratings.forEach { rating ->
                AdminRatingItemCard(rating = rating)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun AdminRatingItemCard(rating: RatingEntity) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = BrandSurfaceLight,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "من: ${rating.raterName} ⬅ إلى: ${rating.rateeName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "نوع التقييم: ${rating.ratingType.name} • طلب #${rating.orderId.take(8)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondaryLight
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StatusAmberBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "%.1f".format(rating.score),
                            fontWeight = FontWeight.Bold,
                            color = StatusAmber,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (rating.comment.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = BrandSurfaceVariantLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"${rating.comment}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimaryLight,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Section 8: Audit Logs
// -------------------------------------------------------------------------------------------------

@Composable
private fun AdminAuditLogsView(auditLogs: List<AuditLogEntity>) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column {
            Text(
                text = "سجل التدقيق السحابي (Cloud Audit Trail)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryLight
            )
            Text(
                text = "تسجيل فوري مشفر لجميع القرارات، التعيينات، وتغييرات الصلاحيات",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryLight
            )
        }

        if (auditLogs.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandSurfaceLight,
                modifier = Modifier.fillMaxWidth(),
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
            ) {
                Text(
                    text = "سجل التدقيق فارغ حالياً",
                    modifier = Modifier.padding(24.dp),
                    color = TextSecondaryLight,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            auditLogs.forEach { log ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = BrandSurfaceLight,
                    shadowElevation = 1.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandOutlineLight)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = log.action,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight
                            )
                            Text(
                                text = log.adminName,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = log.details,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryLight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedLight,
                            fontSize = 10.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Dialogs
// -------------------------------------------------------------------------------------------------

@Composable
private fun AdminManualAssignDriverDialog(
    order: OrderEntity,
    drivers: List<DriverEntity>,
    onDismiss: () -> Unit,
    onAssign: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "تعيين كابتن للطلب ${order.orderNumber}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "اختر كابتن متاح لإسناد الطلب إليه فورياً:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryLight
                )

                if (drivers.isEmpty()) {
                    Text(
                        text = "لا يوجد كباتن متاحين حالياً",
                        color = StatusRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(drivers, key = { it.id }) { driver ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandSurfaceVariantLight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAssign(driver.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = driver.name,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "${driver.vehicleType} • تقييم ${driver.overallRating}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondaryLight
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (driver.status == DriverStatus.AVAILABLE) StatusGreenBg else BrandPrimaryContainer
                                    ) {
                                        Text(
                                            text = driver.status.labelAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (driver.status == DriverStatus.AVAILABLE) StatusGreen else BrandPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminSetTargetDialog(
    drivers: List<DriverEntity>,
    merchants: List<MerchantEntity>,
    onDismiss: () -> Unit,
    onSave: (entityId: String, name: String, role: UserRole, period: TargetPeriod, targetVal: Int) -> Unit
) {
    var targetCountText by remember { mutableStateOf("250") }
    var selectedRole by remember { mutableStateOf(UserRole.DRIVER) }
    var selectedPeriod by remember { mutableStateOf(TargetPeriod.MONTHLY) }
    var selectedEntityId by remember { mutableStateOf(drivers.firstOrNull()?.id ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "تحديد مستهدف جديد (Set Target)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Role Selector
                Text("نوع الكيان:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedRole == UserRole.DRIVER,
                        onClick = {
                            selectedRole = UserRole.DRIVER
                            selectedEntityId = drivers.firstOrNull()?.id ?: ""
                        },
                        label = { Text("كابتن توصيل") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedRole == UserRole.MERCHANT,
                        onClick = {
                            selectedRole = UserRole.MERCHANT
                            selectedEntityId = merchants.firstOrNull()?.id ?: ""
                        },
                        label = { Text("متجر / شريك") },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Target Period
                Text("فترة التارجت:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TargetPeriod.values().forEach { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = { Text(period.labelAr, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Target Orders Count
                OutlinedTextField(
                    value = targetCountText,
                    onValueChange = { targetCountText = it },
                    label = { Text("عدد الطلبات المستهدفة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = targetCountText.toIntOrNull() ?: 100
                    val entityName = if (selectedRole == UserRole.DRIVER) {
                        drivers.firstOrNull { it.id == selectedEntityId }?.name ?: drivers.firstOrNull()?.name ?: "الكابتن"
                    } else {
                        merchants.firstOrNull { it.id == selectedEntityId }?.storeName ?: merchants.firstOrNull()?.storeName ?: "المتجر"
                    }
                    val finalEntityId = if (selectedEntityId.isNotBlank()) selectedEntityId else "default_entity"
                    onSave(finalEntityId, entityName, selectedRole, selectedPeriod, count)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Text("حفظ المستهدف", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun AdminDriverDetailsDialog(
    driver: DriverEntity,
    assignedOrder: OrderEntity?,
    target: TargetEntity?,
    onDismiss: () -> Unit,
    onToggleStatus: (DriverStatus) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ملف الكابتن: ${driver.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "إغلاق")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Info rows
                AdminDetailItemRow("معرف الكابتن (ID)", driver.id)
                AdminDetailItemRow("الحالة التشغيلية", driver.status.labelAr)
                AdminDetailItemRow("التقييم العام", "%.1f / 5.0".format(driver.overallRating))
                AdminDetailItemRow("المركبة واللوحة", "${driver.vehicleType} • ${driver.plateNumber}")
                AdminDetailItemRow("إجمالي الطلبات المسلمة", "${driver.totalCompletedOrders} طلب")
                AdminDetailItemRow("إحداثيات الـ GPS الحالية", "Lat: %.4f, Lng: %.4f".format(driver.latitude, driver.longitude))

                assignedOrder?.let { order ->
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("الطلب المعين حالياً:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    Text("رقم الطلب: ${order.orderNumber} (${order.status.labelAr})", style = MaterialTheme.typography.bodySmall)
                    Text("العميل: ${order.customerName}", style = MaterialTheme.typography.bodySmall, color = TextSecondaryLight)
                }

                target?.let { t ->
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("المستهدف الحالي (${t.period.labelAr}):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    Text("${t.completedOrders} / ${t.targetOrders} طلب مكتمل", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            if (driver.status == DriverStatus.SUSPENDED) {
                Button(
                    onClick = { onToggleStatus(DriverStatus.AVAILABLE) },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusGreen)
                ) {
                    Text("تفعيل الحساب")
                }
            } else {
                OutlinedButton(
                    onClick = { onToggleStatus(DriverStatus.SUSPENDED) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed)
                ) {
                    Text("إيقاف مؤقت")
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
private fun AdminDetailItemRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondaryLight)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
    }
}
