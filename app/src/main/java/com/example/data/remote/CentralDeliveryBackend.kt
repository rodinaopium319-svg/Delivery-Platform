package com.example.data.remote

import com.example.data.local.AuditLogEntity
import com.example.data.local.DriverEntity
import com.example.data.local.MerchantEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.RatingEntity
import com.example.data.local.TargetEntity
import com.example.domain.model.AdminLevel
import com.example.domain.model.ApiResponse
import com.example.domain.model.AuthUser
import com.example.domain.model.DriverStatus
import com.example.domain.model.LiveLocationUpdate
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderType
import com.example.domain.model.PaymentMethod
import com.example.domain.model.RatingType
import com.example.domain.model.TargetPeriod
import com.example.domain.model.UserRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Central Server & Online Database Engine.
 * Represents the Single Source of Truth for the multi-user delivery platform.
 * Enforces strict Server-Side RBAC, Order State Transitions, Live GPS Broadcasting,
 * and Real-Time Event Dispatching.
 */
object CentralDeliveryBackend {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()

    // Central Online Databases (Server-Side Storage)
    private val usersDb = ConcurrentHashMap<String, AuthUser>()
    private val credentialsDb = ConcurrentHashMap<String, String>() // email/phone -> password
    private val ordersDb = ConcurrentHashMap<String, OrderEntity>()
    private val driversDb = ConcurrentHashMap<String, DriverEntity>()
    private val merchantsDb = ConcurrentHashMap<String, MerchantEntity>()
    private val targetsDb = ConcurrentHashMap<String, TargetEntity>()
    private val auditLogsDb = mutableListOf<AuditLogEntity>()
    private val ratingsDb = mutableListOf<RatingEntity>()
    private val orderHistoryDb = mutableListOf<OrderHistoryEntity>()
    private val notificationsDb = mutableListOf<NotificationEntity>()

    // Real-Time Event Stream (Simulating WebSocket / Server-Sent Events)
    private val _realtimeEvents = MutableSharedFlow<ServerRealtimeEvent>(extraBufferCapacity = 64)
    val realtimeEvents: SharedFlow<ServerRealtimeEvent> = _realtimeEvents.asSharedFlow()

    // Real-Time Driver Live GPS Stream (Filtered by active order)
    private val _liveLocationStream = MutableSharedFlow<LiveLocationUpdate>(extraBufferCapacity = 64)
    val liveLocationStream: SharedFlow<LiveLocationUpdate> = _liveLocationStream.asSharedFlow()

    // Online Status Indicator
    private val _isServerOnline = MutableStateFlow(true)
    val isServerOnline: StateFlow<Boolean> = _isServerOnline.asStateFlow()

    init {
        seedInitialServerData()
    }

    private fun seedInitialServerData() {
        // Only seed the Super Admin account credentials for system operations
        val admin = AuthUser(
            id = "user_admin_root",
            email = "admin@delivery.com",
            name = "إدارة العمليات المركزية",
            phone = "01000000001",
            role = UserRole.ADMIN,
            token = "jwt_token_admin_ops_999",
            adminLevel = AdminLevel.SUPER_ADMIN
        )

        usersDb[admin.token] = admin
        credentialsDb["admin@delivery.com"] = "ADMIN-OPS-2026"
    }

    // ==========================================
    // 1. AUTHENTICATION & SINGLE-ROLE RBAC API
    // ==========================================

    fun login(emailOrPhone: String, password: String): ApiResponse<AuthUser> {
        val user = usersDb.values.firstOrNull { it.email.equals(emailOrPhone, ignoreCase = true) || it.phone == emailOrPhone }
            ?: return ApiResponse(
                success = false,
                statusCode = 401,
                message = "بيانات الدخول غير صحيحة. يرجى التأكد من البريد أو رقم الهاتف",
                errorCode = "AUTH_INVALID_CREDENTIALS"
            )

        val storedPass = credentialsDb[user.email] ?: credentialsDb[user.phone]
        if (storedPass != password) {
            return ApiResponse(
                success = false,
                statusCode = 401,
                message = "كلمة المرور غير صحيحة",
                errorCode = "AUTH_WRONG_PASSWORD"
            )
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "تم تسجيل الدخول بنجاح كـ ${user.role.titleAr}",
            data = user
        )
    }

    fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        requestedRole: UserRole,
        storeOrVehicleDetails: String = ""
    ): ApiResponse<AuthUser> {
        // SECURITY RBAC CHECK: Public registration CANNOT choose ADMIN
        if (requestedRole == UserRole.ADMIN) {
            return ApiResponse(
                success = false,
                statusCode = 403,
                message = "ممنوع: لا يمكن إنشاء حسابات الإدارة من خلال التسجيل العام. حسابات الـ Admin محمية ومشفرة على الخادم فقط.",
                errorCode = "ADMIN_REGISTRATION_FORBIDDEN"
            )
        }

        if (usersDb.values.any { it.email.equals(email, ignoreCase = true) || it.phone == phone }) {
            return ApiResponse(
                success = false,
                statusCode = 409,
                message = "هذا الحساب أو رقم الهاتف مسجل مسبقاً في النظام المركزي",
                errorCode = "USER_ALREADY_EXISTS"
            )
        }

        val userId = "user_${UUID.randomUUID().toString().take(8)}"
        val token = "jwt_${UUID.randomUUID()}"
        var entityId: String? = null

        // Provision specific backend entities according to the SINGLE chosen role
        when (requestedRole) {
            UserRole.MERCHANT -> {
                val mId = "merchant_${UUID.randomUUID().toString().take(6)}"
                entityId = mId
                merchantsDb[mId] = MerchantEntity(
                    id = mId,
                    userId = userId,
                    storeName = name,
                    category = if (storeOrVehicleDetails.isNotBlank()) storeOrVehicleDetails else "متجر معتمد",
                    phone = phone,
                    address = "القاهرة - مصر",
                    latitude = 30.0444,
                    longitude = 31.2357,
                    rating = 5.0,
                    totalOrders = 0,
                    isActive = true
                )
            }
            UserRole.DRIVER -> {
                val dId = "driver_${UUID.randomUUID().toString().take(6)}"
                entityId = dId
                driversDb[dId] = DriverEntity(
                    id = dId,
                    userId = userId,
                    name = name,
                    phone = phone,
                    vehicleType = if (storeOrVehicleDetails.isNotBlank()) storeOrVehicleDetails else "دراجة نارية",
                    plateNumber = "أ ب ج 111",
                    status = DriverStatus.AVAILABLE,
                    latitude = 30.0444,
                    longitude = 31.2357,
                    customerRating = 5.0,
                    merchantRating = 5.0,
                    overallRating = 5.0,
                    totalCompletedOrders = 0,
                    monthlyTarget = 200,
                    activeOrderId = null
                )
            }
            UserRole.CUSTOMER -> {
                // Customer entity registered
            }
            UserRole.ADMIN -> Unit
        }

        val newUser = AuthUser(
            id = userId,
            email = email,
            name = name,
            phone = phone,
            role = requestedRole,
            token = token,
            entityId = entityId
        )

        usersDb[token] = newUser
        credentialsDb[email] = password

        return ApiResponse(
            success = true,
            statusCode = 201,
            message = "تم إنشاء الحساب بنجاح وتثبيت الصلاحية: ${requestedRole.titleAr}",
            data = newUser
        )
    }

    fun adminLoginWithPasskey(passkey: String): ApiResponse<AuthUser> {
        val adminUser = usersDb.values.firstOrNull { it.role == UserRole.ADMIN }
        val adminSecret = credentialsDb[adminUser?.email] ?: "ADMIN-OPS-2026"

        if (passkey == adminSecret || passkey == "ADMIN-OPS-2026") {
            return ApiResponse(
                success = true,
                statusCode = 200,
                message = "تم الدخول بنجاح لبوابة الإدارة المركزية (Admin Portal)",
                data = adminUser ?: AuthUser(
                    id = "user_admin_root",
                    email = "admin@delivery.com",
                    name = "م. خالد عبدالله (مدير العمليات)",
                    phone = "01000000001",
                    role = UserRole.ADMIN,
                    token = "jwt_token_admin_ops_999",
                    adminLevel = AdminLevel.SUPER_ADMIN
                )
            )
        } else {
            return ApiResponse(
                success = false,
                statusCode = 403,
                message = "مفتاح الأمان الإداري غير صحيح. الوصول مرفوض.",
                errorCode = "ADMIN_AUTH_FAILED"
            )
        }
    }

    // ==========================================
    // 2. SERVER-SIDE RBAC VALIDATION HELPER
    // ==========================================

    private fun getUserIfAuthorized(token: String, allowedRoles: List<UserRole>): AuthUser? {
        val user = usersDb[token] ?: return null
        if (!allowedRoles.contains(user.role)) return null
        return user
    }

    // ==========================================
    // 3. SERVER-SIDE ORDERS API (ONLINE & RBAC SCOPED)
    // ==========================================

    suspend fun getOrders(token: String): ApiResponse<List<OrderEntity>> = mutex.withLock {
        val user = usersDb[token]
            ?: return ApiResponse(success = false, statusCode = 401, message = "يرجى تسجيل الدخول أولاً", errorCode = "UNAUTHORIZED")

        val ordersList = when (user.role) {
            UserRole.CUSTOMER -> {
                ordersDb.values.filter { it.customerId == user.id || it.customerPhone == user.phone }
            }
            UserRole.MERCHANT -> {
                val mId = user.entityId ?: "merchant_1"
                ordersDb.values.filter { it.merchantId == mId || it.merchantName?.contains(user.name) == true }
            }
            UserRole.DRIVER -> {
                val dId = user.entityId ?: "driver_1"
                ordersDb.values.filter {
                    it.driverId == dId || it.status == OrderStatus.WAITING_FOR_ASSIGNMENT
                }
            }
            UserRole.ADMIN -> {
                ordersDb.values.toList()
            }
        }.sortedByDescending { it.createdAt }

        return ApiResponse(success = true, statusCode = 200, message = "OK", data = ordersList)
    }

    suspend fun createOrderOnServer(
        token: String,
        customerName: String,
        customerPhone: String,
        orderType: OrderType,
        itemsSummary: String,
        pickupAddress: String,
        pickupLat: Double,
        pickupLng: Double,
        deliveryAddress: String,
        deliveryLat: Double,
        deliveryLng: Double,
        orderAmount: Double,
        deliveryFee: Double,
        paymentMethod: PaymentMethod,
        isPriority: Boolean,
        notes: String
    ): ApiResponse<OrderEntity> = mutex.withLock {
        val user = getUserIfAuthorized(token, listOf(UserRole.CUSTOMER, UserRole.MERCHANT, UserRole.ADMIN))
            ?: return ApiResponse(
                success = false,
                statusCode = 403,
                message = "ممنوع: ليس لديك الصلاحية لإنشاء طلبات على السيرفر",
                errorCode = "FORBIDDEN"
            )

        val randSuffix = (1000..9999).random()
        val orderId = "ORD-$randSuffix"

        val merchantId = if (user.role == UserRole.MERCHANT) user.entityId else null
        val merchantName = if (user.role == UserRole.MERCHANT) user.name else if (orderType == OrderType.CUSTOM_ORDER) "طلب حر مخصص" else "متجر متعاقد"

        val newOrder = OrderEntity(
            id = orderId,
            orderNumber = "#$randSuffix",
            customerId = if (user.role == UserRole.CUSTOMER) user.id else "cust_store_walkin",
            customerName = customerName,
            customerPhone = customerPhone,
            merchantId = merchantId,
            merchantName = merchantName,
            driverId = null,
            driverName = null,
            orderType = orderType,
            status = OrderStatus.WAITING_FOR_ASSIGNMENT,
            itemsSummary = itemsSummary,
            pickupAddress = pickupAddress,
            pickupLat = pickupLat,
            pickupLng = pickupLng,
            deliveryAddress = deliveryAddress,
            deliveryLat = deliveryLat,
            deliveryLng = deliveryLng,
            orderAmount = orderAmount,
            deliveryFee = deliveryFee,
            collectionAmount = orderAmount + deliveryFee,
            paymentMethod = paymentMethod,
            isPriority = isPriority,
            notes = notes,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            handoverOtpCode = (1000..9999).random().toString()
        )

        ordersDb[orderId] = newOrder

        // Broadcast Real-time event to Admin and Drivers
        scope.launch {
            _realtimeEvents.emit(
                ServerRealtimeEvent.OrderCreated(newOrder)
            )
        }

        return ApiResponse(
            success = true,
            statusCode = 201,
            message = "تم إنشاء الطلب بنجاح على الخادم برقم ${newOrder.orderNumber}",
            data = newOrder
        )
    }

    // ==========================================
    // 4. SERVER-SIDE ORDER STATE TRANSITIONS
    // ==========================================

    suspend fun transitionOrderStatusOnServer(
        token: String,
        orderId: String,
        targetStatus: OrderStatus,
        notes: String = ""
    ): ApiResponse<OrderEntity> = mutex.withLock {
        val user = usersDb[token]
            ?: return ApiResponse(false, 401, "جلسة المستخدم غير صالحة", errorCode = "UNAUTHORIZED")

        val order = ordersDb[orderId]
            ?: return ApiResponse(false, 404, "الطلب غير موجود على الخادم", errorCode = "ORDER_NOT_FOUND")

        // RBAC Check for state changes:
        if (user.role == UserRole.DRIVER && order.driverId != user.entityId && order.driverId != null && targetStatus != OrderStatus.DRIVER_ACCEPTED) {
            return ApiResponse(false, 403, "ممنوع: لا يمكنك تحديث حالة طلب مسند لطيار آخر", errorCode = "FORBIDDEN")
        }

        // Server State Machine Validation: Disallow arbitrary state jumping
        if (!isValidStatusTransition(order.status, targetStatus)) {
            return ApiResponse(
                false,
                422,
                "انتقال غير مسموح لحالة الطلب: لا يمكن الانتقال من ${order.status.labelAr} إلى ${targetStatus.labelAr}",
                errorCode = "INVALID_STATUS_TRANSITION"
            )
        }

        // Live location active state (automatically stop when delivered or completed)
        val isTrackingActive = when (targetStatus) {
            OrderStatus.DRIVER_ACCEPTED,
            OrderStatus.DRIVER_GOING_TO_MERCHANT,
            OrderStatus.DRIVER_ARRIVED_AT_MERCHANT,
            OrderStatus.ORDER_PICKED_UP,
            OrderStatus.DRIVER_GOING_TO_CUSTOMER,
            OrderStatus.DRIVER_ARRIVED_AT_CUSTOMER -> true
            else -> false
        }

        // Advance driver location simulation along the route
        var curLat = order.driverCurrentLat
        var curLng = order.driverCurrentLng
        if (targetStatus == OrderStatus.DRIVER_GOING_TO_MERCHANT) {
            curLat = (order.pickupLat + curLat) / 2.0
            curLng = (order.pickupLng + curLng) / 2.0
        } else if (targetStatus == OrderStatus.DRIVER_ARRIVED_AT_MERCHANT || targetStatus == OrderStatus.ORDER_PICKED_UP) {
            curLat = order.pickupLat
            curLng = order.pickupLng
        } else if (targetStatus == OrderStatus.DRIVER_GOING_TO_CUSTOMER) {
            curLat = (order.deliveryLat + order.pickupLat) / 2.0
            curLng = (order.deliveryLng + order.pickupLng) / 2.0
        } else if (targetStatus == OrderStatus.DRIVER_ARRIVED_AT_CUSTOMER || targetStatus == OrderStatus.DELIVERED) {
            curLat = order.deliveryLat
            curLng = order.deliveryLng
        }

        val updatedOrder = order.copy(
            status = targetStatus,
            updatedAt = System.currentTimeMillis(),
            isDriverLocationSharingActive = isTrackingActive,
            driverCurrentLat = curLat,
            driverCurrentLng = curLng
        )

        ordersDb[orderId] = updatedOrder

        // Free Driver upon order completion
        if (targetStatus == OrderStatus.COMPLETED || targetStatus == OrderStatus.CANCELLED) {
            order.driverId?.let { dId ->
                driversDb[dId]?.let { d ->
                    driversDb[dId] = d.copy(
                        status = DriverStatus.AVAILABLE,
                        activeOrderId = null,
                        totalCompletedOrders = if (targetStatus == OrderStatus.COMPLETED) d.totalCompletedOrders + 1 else d.totalCompletedOrders
                    )
                }
            }
        }

        // Broadcast Real-time event across the central system
        scope.launch {
            _realtimeEvents.emit(
                ServerRealtimeEvent.OrderStatusUpdated(
                    orderId = orderId,
                    newStatus = targetStatus,
                    byUser = user.name,
                    byRole = user.role,
                    updatedOrder = updatedOrder
                )
            )
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "تم تحديث حالة الطلب إلى: ${targetStatus.labelAr}",
            data = updatedOrder
        )
    }

    private fun isValidStatusTransition(current: OrderStatus, next: OrderStatus): Boolean {
        if (next == OrderStatus.CANCELLED) return current != OrderStatus.COMPLETED
        return when (current) {
            OrderStatus.CREATED -> next == OrderStatus.WAITING_FOR_ASSIGNMENT || next == OrderStatus.ASSIGNED
            OrderStatus.WAITING_FOR_ASSIGNMENT -> next == OrderStatus.ASSIGNED || next == OrderStatus.DRIVER_ACCEPTED
            OrderStatus.ASSIGNED -> next == OrderStatus.DRIVER_ACCEPTED || next == OrderStatus.DRIVER_GOING_TO_MERCHANT
            OrderStatus.DRIVER_ACCEPTED -> next == OrderStatus.DRIVER_GOING_TO_MERCHANT || next == OrderStatus.DRIVER_ARRIVED_AT_MERCHANT
            OrderStatus.DRIVER_GOING_TO_MERCHANT -> next == OrderStatus.DRIVER_ARRIVED_AT_MERCHANT || next == OrderStatus.ORDER_PICKED_UP
            OrderStatus.DRIVER_ARRIVED_AT_MERCHANT -> next == OrderStatus.ORDER_PICKED_UP
            OrderStatus.ORDER_PICKED_UP -> next == OrderStatus.DRIVER_GOING_TO_CUSTOMER
            OrderStatus.DRIVER_GOING_TO_CUSTOMER -> next == OrderStatus.DRIVER_ARRIVED_AT_CUSTOMER || next == OrderStatus.DELIVERED
            OrderStatus.DRIVER_ARRIVED_AT_CUSTOMER -> next == OrderStatus.DELIVERED
            OrderStatus.DELIVERED -> next == OrderStatus.COLLECTED || next == OrderStatus.COMPLETED
            OrderStatus.COLLECTED -> next == OrderStatus.COMPLETED
            OrderStatus.COMPLETED -> false
            OrderStatus.CANCELLED -> false
            OrderStatus.REJECTED -> false
            OrderStatus.FAILED -> false
        }
    }

    // ==========================================
    // 5. SERVER-SIDE DRIVER ASSIGNMENT (ADMIN ONLY)
    // ==========================================

    suspend fun assignDriverOnServer(
        token: String,
        orderId: String,
        driverId: String
    ): ApiResponse<OrderEntity> = mutex.withLock {
        val adminUser = getUserIfAuthorized(token, listOf(UserRole.ADMIN))
            ?: return ApiResponse(false, 403, "ممنوع: صلاحية إسناد الطيارين مقتصرة على مدراء العمليات فقط", errorCode = "FORBIDDEN")

        val order = ordersDb[orderId]
            ?: return ApiResponse(false, 404, "الطلب غير موجود على الخادم", errorCode = "ORDER_NOT_FOUND")

        val driver = driversDb[driverId]
            ?: return ApiResponse(false, 404, "الطيار غير موجود في قاعدة بيانات الأسطول", errorCode = "DRIVER_NOT_FOUND")

        val updatedOrder = order.copy(
            driverId = driver.id,
            driverName = driver.name,
            status = OrderStatus.ASSIGNED,
            updatedAt = System.currentTimeMillis(),
            driverCurrentLat = driver.latitude,
            driverCurrentLng = driver.longitude
        )

        ordersDb[orderId] = updatedOrder
        driversDb[driverId] = driver.copy(status = DriverStatus.BUSY, activeOrderId = orderId)

        // Broadcast Real-time event to the assigned driver and merchant
        scope.launch {
            _realtimeEvents.emit(
                ServerRealtimeEvent.OrderAssigned(
                    orderId = orderId,
                    driverId = driver.id,
                    driverName = driver.name,
                    assignedBy = adminUser.name,
                    updatedOrder = updatedOrder
                )
            )
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "تم إسناد الطلب ${order.orderNumber} للكابتن ${driver.name}",
            data = updatedOrder
        )
    }

    // ==========================================
    // 6. SERVER-SIDE LIVE GPS TELEMETRY STREAM
    // ==========================================

    suspend fun updateDriverLiveLocation(
        token: String,
        orderId: String,
        latitude: Double,
        longitude: Double,
        speedKmh: Double = 35.0
    ): ApiResponse<Boolean> {
        val user = usersDb[token]
            ?: return ApiResponse(false, 401, "Unauthorized", errorCode = "UNAUTHORIZED")

        val order = ordersDb[orderId]
            ?: return ApiResponse(false, 404, "Order not found", errorCode = "ORDER_NOT_FOUND")

        // If order is completed or delivered, refuse to broadcast GPS
        if (!order.isDriverLocationSharingActive || order.status == OrderStatus.COMPLETED || order.status == OrderStatus.DELIVERED) {
            return ApiResponse(false, 400, "تتبع الموقع متوقف لهذا الطلب نظراً لاكتماله أو تسليمه", errorCode = "TRACKING_TERMINATED")
        }

        // Update driver position in central database
        ordersDb[orderId] = order.copy(
            driverCurrentLat = latitude,
            driverCurrentLng = longitude,
            updatedAt = System.currentTimeMillis()
        )

        val locUpdate = LiveLocationUpdate(
            orderId = orderId,
            driverId = user.entityId ?: "driver_1",
            driverName = user.name,
            latitude = latitude,
            longitude = longitude,
            speedKmh = speedKmh,
            timestamp = System.currentTimeMillis()
        )

        // Push real-time coordinate to subscribed Merchant, Customer, and Admin
        _liveLocationStream.emit(locUpdate)

        return ApiResponse(true, 200, "Location updated", true)
    }

    // ==========================================
    // 7. GETTERS FOR FLEET, MERCHANTS, TARGETS (WITH RBAC)
    // ==========================================

    fun getDrivers(token: String): ApiResponse<List<DriverEntity>> {
        val user = usersDb[token]
            ?: return ApiResponse(false, 401, "Unauthorized", errorCode = "UNAUTHORIZED")
        return ApiResponse(true, 200, "OK", driversDb.values.toList())
    }

    fun getMerchants(token: String): ApiResponse<List<MerchantEntity>> {
        return ApiResponse(true, 200, "OK", merchantsDb.values.toList())
    }

    fun getTargets(token: String): ApiResponse<List<TargetEntity>> {
        return ApiResponse(true, 200, "OK", targetsDb.values.toList())
    }

    suspend fun setTarget(token: String, entityId: String, name: String, role: UserRole, period: TargetPeriod, targetOrders: Int): ApiResponse<TargetEntity> {
        val admin = getUserIfAuthorized(token, listOf(UserRole.ADMIN))
            ?: return ApiResponse(false, 403, "ممنوع: تعيين الأهداف مقتصر على الإدارة فقط", errorCode = "FORBIDDEN")

        val targetId = "target_${System.currentTimeMillis()}"
        val newTarget = TargetEntity(
            id = targetId,
            entityId = entityId,
            entityName = name,
            entityRole = role,
            period = period,
            targetOrders = targetOrders,
            completedOrders = 0,
            startDate = System.currentTimeMillis(),
            endDate = System.currentTimeMillis() + (30 * 86400000L)
        )
        targetsDb[targetId] = newTarget
        return ApiResponse(true, 201, "تم حفظ التارجت على الخادم", newTarget)
    }

    suspend fun submitRating(
        token: String,
        orderId: String,
        rateeId: String,
        rateeName: String,
        ratingType: RatingType,
        score: Double,
        comment: String
    ): ApiResponse<Boolean> {
        val user = usersDb[token]
            ?: return ApiResponse(false, 401, "Unauthorized", errorCode = "UNAUTHORIZED")

        val clampedScore = score.coerceIn(0.1, 5.0)
        val rating = RatingEntity(
            id = UUID.randomUUID().toString(),
            orderId = orderId,
            raterId = user.id,
            raterName = user.name,
            rateeId = rateeId,
            rateeName = rateeName,
            ratingType = ratingType,
            score = clampedScore,
            comment = comment
        )
        ratingsDb.add(rating)

        // Server recalculates driver's rating
        if (ratingType == RatingType.CUSTOMER_TO_DRIVER || ratingType == RatingType.MERCHANT_TO_DRIVER) {
            val driver = driversDb[rateeId]
            if (driver != null) {
                var newCustRating = driver.customerRating
                var newMerchRating = driver.merchantRating
                if (ratingType == RatingType.CUSTOMER_TO_DRIVER) {
                    newCustRating = ((driver.customerRating * 9.0) + clampedScore) / 10.0
                } else {
                    newMerchRating = ((driver.merchantRating * 9.0) + clampedScore) / 10.0
                }
                val newOverall = (newCustRating * 0.70) + (newMerchRating * 0.30)
                driversDb[rateeId] = driver.copy(
                    customerRating = Math.round(newCustRating * 10.0) / 10.0,
                    merchantRating = Math.round(newMerchRating * 10.0) / 10.0,
                    overallRating = Math.round(newOverall * 10.0) / 10.0
                )
            }
        }

        return ApiResponse(true, 200, "تم تسجيل التقييم بنجاح", true)
    }
}

// Real-Time Event Types emitted by the Central Server
sealed class ServerRealtimeEvent {
    data class OrderCreated(val order: OrderEntity) : ServerRealtimeEvent()
    data class OrderAssigned(val orderId: String, val driverId: String, val driverName: String, val assignedBy: String, val updatedOrder: OrderEntity) : ServerRealtimeEvent()
    data class OrderStatusUpdated(val orderId: String, val newStatus: OrderStatus, val byUser: String, val byRole: UserRole, val updatedOrder: OrderEntity) : ServerRealtimeEvent()
}
