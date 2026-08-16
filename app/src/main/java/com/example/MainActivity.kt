package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.ElectricBike
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.RatingType
import com.example.domain.model.UserRole
import com.example.ui.DeliveryViewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CustomerScreen
import com.example.ui.screens.DriverScreen
import com.example.ui.screens.MerchantScreen
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandTertiary
import com.example.ui.theme.DeliveryPlatformTheme
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusPurple

class MainActivity : ComponentActivity() {
    private val viewModel: DeliveryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeliveryPlatformTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    DeliveryMainApp(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryMainApp(viewModel: DeliveryViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val drivers by viewModel.drivers.collectAsStateWithLifecycle()
    val merchants by viewModel.merchants.collectAsStateWithLifecycle()
    val targets by viewModel.targets.collectAsStateWithLifecycle()
    val ratings by viewModel.ratings.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.uiFeedback.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (currentUser == null) {
        // Unauthenticated User: Render Auth Screen (Login / Register / Admin Portal)
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = Modifier.fillMaxSize()
        ) { paddingValues ->
            AuthScreen(
                isLoading = isLoading,
                onLogin = { email, pass -> viewModel.login(email, pass) },
                onRegister = { name, email, phone, pass, role, details ->
                    viewModel.register(name, email, phone, pass, role, details)
                },
                onAdminLogin = { passkey -> viewModel.adminLogin(passkey) },
                modifier = Modifier.padding(paddingValues)
            )
        }
    } else {
        // Authenticated User: Render Scoped Single-Role Application
        val user = currentUser!!
        val role = user.role

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (role) {
                                            UserRole.CUSTOMER -> BrandPrimary
                                            UserRole.MERCHANT -> BrandSecondary
                                            UserRole.DRIVER -> BrandTertiary
                                            UserRole.ADMIN -> StatusPurple
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (role) {
                                        UserRole.CUSTOMER -> Icons.Default.Person
                                        UserRole.MERCHANT -> Icons.Default.Store
                                        UserRole.DRIVER -> Icons.Default.DirectionsBike
                                        UserRole.ADMIN -> Icons.Default.ElectricBike
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = when (role) {
                                            UserRole.CUSTOMER -> BrandPrimary.copy(alpha = 0.15f)
                                            UserRole.MERCHANT -> BrandSecondary.copy(alpha = 0.15f)
                                            UserRole.DRIVER -> BrandTertiary.copy(alpha = 0.15f)
                                            UserRole.ADMIN -> StatusPurple.copy(alpha = 0.15f)
                                        }
                                    ) {
                                        Text(
                                            text = role.titleAr,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = when (role) {
                                                UserRole.CUSTOMER -> BrandPrimary
                                                UserRole.MERCHANT -> BrandSecondary
                                                UserRole.DRIVER -> BrandTertiary
                                                UserRole.ADMIN -> StatusPurple
                                            },
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (isOnline) StatusGreen else Color.Gray)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isOnline) "متصل بالسيرفر 🟢" else "أوفلاين 🟡",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showNotificationsSheet = true },
                            modifier = Modifier.testTag("notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (notifications.isNotEmpty()) {
                                        Badge { Text("${notifications.size}") }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = "الإشعارات"
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.testTag("logout_button")
                        ) {
                            Icon(
                                Icons.Default.ExitToApp,
                                contentDescription = "تسجيل الخروج",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Render the Scoped Dashboard matching the authenticated user's role
                AnimatedContent(
                    targetState = role,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "RoleScreenTransition"
                ) { currentRole ->
                    when (currentRole) {
                        UserRole.CUSTOMER -> {
                            CustomerScreen(
                                orders = orders,
                                userName = user.name,
                                userPhone = user.phone,
                                onCreateOrder = { name, phone, type, items, pickup, delivery, amt, fee, pay, pri, notes ->
                                    viewModel.createCustomerOrder(name, phone, type, items, pickup, delivery, amt, fee, pay, pri, notes)
                                },
                                onSubmitRating = { orderId, raterName, rateeId, rateeName, score, comment ->
                                    viewModel.submitRating(
                                        orderId = orderId,
                                        raterName = raterName,
                                        rateeId = rateeId,
                                        rateeName = rateeName,
                                        ratingType = RatingType.CUSTOMER_TO_DRIVER,
                                        score = score,
                                        comment = comment
                                    )
                                }
                            )
                        }
                        UserRole.MERCHANT -> {
                            val currentMerchant = merchants.firstOrNull { it.userId == user.id || it.id == user.entityId }
                                ?: merchants.firstOrNull()
                            MerchantScreen(
                                merchant = currentMerchant,
                                orders = orders,
                                targets = targets,
                                onCreateDeliveryRequest = { mId, mName, cName, cPhone, addr, items, amt, fee, pri, notes ->
                                    viewModel.createMerchantDelivery(mId, mName, cName, cPhone, addr, items, amt, fee, pri, notes)
                                },
                                onSubmitRating = { orderId, raterName, rateeId, rateeName, score, comment ->
                                    viewModel.submitRating(
                                        orderId = orderId,
                                        raterName = raterName,
                                        rateeId = rateeId,
                                        rateeName = rateeName,
                                        ratingType = RatingType.MERCHANT_TO_DRIVER,
                                        score = score,
                                        comment = comment
                                    )
                                }
                            )
                        }
                        UserRole.DRIVER -> {
                            val currentDriver = drivers.firstOrNull { it.userId == user.id || it.id == user.entityId }
                                ?: drivers.firstOrNull()
                            DriverScreen(
                                driver = currentDriver,
                                orders = orders,
                                onToggleDuty = { status ->
                                    // Duty status update
                                },
                                onAdvanceOrderStatus = { orderId, nextStatus ->
                                    viewModel.advanceOrderStatus(
                                        orderId = orderId,
                                        nextStatus = nextStatus,
                                        notes = "تم التحديث من كابتن التوصيل: ${user.name}"
                                    )
                                },
                                onLocationUpdate = { orderId, lat, lng ->
                                    viewModel.sendDriverGps(orderId, lat, lng)
                                }
                            )
                        }
                        UserRole.ADMIN -> {
                            AdminScreen(
                                orders = orders,
                                drivers = drivers,
                                merchants = merchants,
                                targets = targets,
                                ratings = ratings,
                                auditLogs = auditLogs,
                                onManualAssign = { orderId, driverId ->
                                    viewModel.manualAssignDriver(orderId, driverId)
                                },
                                onAutoAssign = { orderId ->
                                    viewModel.autoAssignDriver(orderId)
                                },
                                onToggleDriverStatus = { driverId, status ->
                                    viewModel.toggleDriverStatus(driverId, status)
                                },
                                onSetTarget = { entityId, name, targetRole, period, targetCount ->
                                    viewModel.setTarget(entityId, name, targetRole, period, targetCount)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Push Notifications Bottom Sheet
        if (showNotificationsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showNotificationsSheet = false },
                sheetState = rememberModalBottomSheetState()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = BrandPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "مركز الإشعارات الحية (${notifications.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    if (notifications.isEmpty()) {
                        Text(
                            text = "لا توجد إشعارات جديدة حالياً",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    } else {
                        notifications.forEach { notif ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(text = notif.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(text = notif.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
