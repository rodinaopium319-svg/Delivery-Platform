package com.example.data.repository

import com.example.data.local.AuditLogEntity
import com.example.data.local.DeliveryDao
import com.example.data.local.DriverEntity
import com.example.data.local.MerchantEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.RatingEntity
import com.example.data.local.TargetEntity
import com.example.data.remote.CentralDeliveryBackend
import com.example.data.remote.FirebaseCloudService
import com.example.data.remote.ServerRealtimeEvent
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Online-First Delivery Repository.
 *
 * Data Architecture:
 * 1. Backend Server + Online Database = Primary Source of Truth.
 * 2. Room Local Database = Local Cache & Offline Resilient Storage.
 * 3. Real-Time Synchronization Listener updates Local Cache automatically without manual polling.
 */
class DeliveryRepository(
    private val dao: DeliveryDao,
    private val backend: CentralDeliveryBackend = CentralDeliveryBackend
) {
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Current Authenticated User Session (Single Role per Account)
    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    // Network Connectivity & Online Sync State
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    // Reactive Data Streams (Read from Room Local Cache backed by Central Server)
    val cachedOrders: Flow<List<OrderEntity>> = dao.getAllOrders()
    val cachedDrivers: Flow<List<DriverEntity>> = dao.getAllDrivers()
    val cachedMerchants: Flow<List<MerchantEntity>> = dao.getAllMerchants()
    val cachedTargets: Flow<List<TargetEntity>> = dao.getAllTargets()
    val cachedRatings: Flow<List<RatingEntity>> = dao.getAllRatings()
    val cachedAuditLogs: Flow<List<AuditLogEntity>> = dao.getAllAuditLogs()
    val cachedNotifications: Flow<List<NotificationEntity>> = dao.getAllNotifications()

    // Real-Time GPS Stream from Backend
    val liveLocationStream: SharedFlow<LiveLocationUpdate> = backend.liveLocationStream

    init {
        // Start listening to real-time events from Central Backend
        observeRealtimeServerEvents()
        // Start real-time Firestore Snapshot streams for online multi-device synchronization
        observeFirestoreCloudStreams()
    }

    private fun observeFirestoreCloudStreams() {
        repositoryScope.launch {
            try {
                FirebaseCloudService.streamOrders().collect { cloudOrders ->
                    cloudOrders.forEach { dao.insertOrder(it) }
                }
            } catch (e: Exception) {
                // Keep local cache if offline
            }
        }
        repositoryScope.launch {
            try {
                FirebaseCloudService.streamDrivers().collect { cloudDrivers ->
                    cloudDrivers.forEach { dao.insertDriver(it) }
                }
            } catch (e: Exception) {
                // Keep local cache
            }
        }
        repositoryScope.launch {
            try {
                FirebaseCloudService.streamMerchants().collect { cloudMerchants ->
                    cloudMerchants.forEach { dao.insertMerchant(it) }
                }
            } catch (e: Exception) {
                // Keep local cache
            }
        }
    }

    private fun observeRealtimeServerEvents() {
        repositoryScope.launch {
            backend.realtimeEvents.collect { event ->
                when (event) {
                    is ServerRealtimeEvent.OrderCreated -> {
                        dao.insertOrder(event.order)
                        dao.insertNotification(
                            NotificationEntity(
                                id = UUID.randomUUID().toString(),
                                recipientRole = UserRole.ADMIN,
                                title = "طلب جديد متاح للتوزيع",
                                message = "الطلب ${event.order.orderNumber} من ${event.order.customerName} بقيمة ${event.order.collectionAmount} ج.م",
                                orderId = event.order.id
                            )
                        )
                    }
                    is ServerRealtimeEvent.OrderAssigned -> {
                        dao.insertOrder(event.updatedOrder)
                        dao.insertNotification(
                            NotificationEntity(
                                id = UUID.randomUUID().toString(),
                                recipientRole = UserRole.DRIVER,
                                recipientId = event.driverId,
                                title = "تم إسناد طلب جديد لك ⚡",
                                message = "الطلب ${event.updatedOrder.orderNumber} بانتظار قبولك وبدء الرحلة",
                                orderId = event.orderId
                            )
                        )
                    }
                    is ServerRealtimeEvent.OrderStatusUpdated -> {
                        dao.insertOrder(event.updatedOrder)
                        dao.insertNotification(
                            NotificationEntity(
                                id = UUID.randomUUID().toString(),
                                recipientRole = UserRole.CUSTOMER,
                                title = "تحديث الطلب ${event.updatedOrder.orderNumber}",
                                message = "حالة الطلب الآن: ${event.newStatus.labelAr} (بواسطة ${event.byUser})",
                                orderId = event.orderId
                            )
                        )
                    }
                }
            }
        }
    }

    // ==========================================
    // AUTHENTICATION & SINGLE-ROLE SESSION
    // ==========================================

    suspend fun login(emailOrPhone: String, pass: String): ApiResponse<AuthUser> {
        // Try Firebase Authentication first if email format is provided
        if (emailOrPhone.contains("@")) {
            val firebaseResp = FirebaseCloudService.loginUser(emailOrPhone, pass)
            if (firebaseResp.success && firebaseResp.data != null) {
                _currentUser.value = firebaseResp.data
                syncServerDataToLocalCache(firebaseResp.data.token)
                return firebaseResp
            }
        }

        val response = backend.login(emailOrPhone, pass)
        if (response.success && response.data != null) {
            _currentUser.value = response.data
            // Sync server data to local cache upon login
            syncServerDataToLocalCache(response.data.token)
        }
        return response
    }

    suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole,
        storeOrVehicleDetails: String
    ): ApiResponse<AuthUser> {
        // Try Firebase Cloud Registration
        if (email.contains("@")) {
            val firebaseResp = FirebaseCloudService.registerUser(
                name = name,
                email = email,
                phone = phone,
                password = password,
                role = role,
                storeOrVehicleDetails = storeOrVehicleDetails
            )
            if (firebaseResp.success && firebaseResp.data != null) {
                _currentUser.value = firebaseResp.data
                backend.register(name, email, phone, password, role, storeOrVehicleDetails)
                syncServerDataToLocalCache(firebaseResp.data.token)
                return firebaseResp
            }
        }

        val response = backend.register(name, email, phone, password, role, storeOrVehicleDetails)
        if (response.success && response.data != null) {
            _currentUser.value = response.data
            syncServerDataToLocalCache(response.data.token)
        }
        return response
    }

    suspend fun adminLogin(passkey: String): ApiResponse<AuthUser> {
        val response = backend.adminLoginWithPasskey(passkey)
        if (response.success && response.data != null) {
            _currentUser.value = response.data
            syncServerDataToLocalCache(response.data.token)
        }
        return response
    }

    fun logout() {
        _currentUser.value = null
    }

    // ==========================================
    // SERVER SYNCHRONIZATION TO ROOM LOCAL CACHE
    // ==========================================

    suspend fun syncServerDataToLocalCache(token: String) {
        try {
            val ordersResp = backend.getOrders(token)
            if (ordersResp.success && ordersResp.data != null) {
                ordersResp.data.forEach { dao.insertOrder(it) }
            }

            val driversResp = backend.getDrivers(token)
            if (driversResp.success && driversResp.data != null) {
                driversResp.data.forEach { dao.insertDriver(it) }
            }

            val merchantsResp = backend.getMerchants(token)
            if (merchantsResp.success && merchantsResp.data != null) {
                merchantsResp.data.forEach { dao.insertMerchant(it) }
            }

            val targetsResp = backend.getTargets(token)
            if (targetsResp.success && targetsResp.data != null) {
                targetsResp.data.forEach { dao.insertTarget(it) }
            }
        } catch (e: Exception) {
            // Keep existing Room cache if network fails
        }
    }

    // ==========================================
    // ORDER CREATION & STATE MACHINE (SERVER-SIDE)
    // ==========================================

    suspend fun createOrder(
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
    ): ApiResponse<OrderEntity> {
        val user = _currentUser.value
            ?: return ApiResponse(false, 401, "يجب تسجيل الدخول لإنشاء الطلب", errorCode = "UNAUTHORIZED")

        val response = backend.createOrderOnServer(
            token = user.token,
            customerName = customerName,
            customerPhone = customerPhone,
            orderType = orderType,
            itemsSummary = itemsSummary,
            pickupAddress = pickupAddress,
            pickupLat = pickupLat,
            pickupLng = pickupLng,
            deliveryAddress = deliveryAddress,
            deliveryLat = deliveryLat,
            deliveryLng = deliveryLng,
            orderAmount = orderAmount,
            deliveryFee = deliveryFee,
            paymentMethod = paymentMethod,
            isPriority = isPriority,
            notes = notes
        )

        if (response.success && response.data != null) {
            dao.insertOrder(response.data)
            repositoryScope.launch {
                try {
                    FirebaseCloudService.saveOrder(response.data)
                } catch (e: Exception) {
                    // Handled
                }
            }
        }
        return response
    }

    suspend fun transitionOrderStatus(
        orderId: String,
        nextStatus: OrderStatus,
        notes: String = ""
    ): ApiResponse<OrderEntity> {
        val user = _currentUser.value
            ?: return ApiResponse(false, 401, "يجب تسجيل الدخول", errorCode = "UNAUTHORIZED")

        val response = backend.transitionOrderStatusOnServer(
            token = user.token,
            orderId = orderId,
            targetStatus = nextStatus,
            notes = notes
        )

        if (response.success && response.data != null) {
            dao.insertOrder(response.data)
            repositoryScope.launch {
                try {
                    FirebaseCloudService.saveOrder(response.data)
                    if (nextStatus == OrderStatus.DELIVERED || nextStatus == OrderStatus.CANCELLED) {
                        FirebaseCloudService.clearLiveLocation(orderId)
                    }
                } catch (e: Exception) {
                    // Handled
                }
            }
        }
        return response
    }

    suspend fun assignDriver(orderId: String, driverId: String): ApiResponse<OrderEntity> {
        val user = _currentUser.value
            ?: return ApiResponse(false, 401, "يجب تسجيل الدخول", errorCode = "UNAUTHORIZED")

        val response = backend.assignDriverOnServer(
            token = user.token,
            orderId = orderId,
            driverId = driverId
        )

        if (response.success && response.data != null) {
            dao.insertOrder(response.data)
            repositoryScope.launch {
                try {
                    FirebaseCloudService.saveOrder(response.data)
                } catch (e: Exception) {
                    // Handled
                }
            }
        }
        return response
    }

    suspend fun autoAssignOrder(orderId: String): ApiResponse<OrderEntity> {
        val user = _currentUser.value
            ?: return ApiResponse(false, 401, "Unauthorized", errorCode = "UNAUTHORIZED")

        val drivers = backend.getDrivers(user.token).data ?: emptyList()
        val available = drivers.firstOrNull { it.status == DriverStatus.AVAILABLE || it.status == DriverStatus.ONLINE }
            ?: return ApiResponse(false, 400, "لا يوجد طيارين متاحين حالياً للتوزيع الآلي")

        return assignDriver(orderId, available.id)
    }

    // ==========================================
    // LIVE GPS STREAM (SERVER-CONTROLLED)
    // ==========================================

    suspend fun sendDriverLiveGps(orderId: String, lat: Double, lng: Double): ApiResponse<Boolean> {
        val user = _currentUser.value ?: return ApiResponse(false, 401, "Unauthorized")
        repositoryScope.launch {
            try {
                FirebaseCloudService.publishLiveLocation(
                    LiveLocationUpdate(
                        orderId = orderId,
                        driverId = user.id,
                        driverName = user.name,
                        latitude = lat,
                        longitude = lng,
                        timestamp = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                // Handled
            }
        }
        return backend.updateDriverLiveLocation(user.token, orderId, lat, lng)
    }

    suspend fun submitRating(
        orderId: String,
        rateeId: String,
        rateeName: String,
        ratingType: RatingType,
        score: Double,
        comment: String
    ): ApiResponse<Boolean> {
        val user = _currentUser.value ?: return ApiResponse(false, 401, "Unauthorized")
        val ratingEntity = RatingEntity(
            id = UUID.randomUUID().toString(),
            orderId = orderId,
            raterId = user.id,
            raterName = user.name,
            rateeId = rateeId,
            rateeName = rateeName,
            ratingType = ratingType,
            score = score,
            comment = comment,
            createdAt = System.currentTimeMillis()
        )
        repositoryScope.launch {
            try {
                FirebaseCloudService.saveRating(ratingEntity)
            } catch (e: Exception) {
                // Handled
            }
        }
        return backend.submitRating(
            token = user.token,
            orderId = orderId,
            rateeId = rateeId,
            rateeName = rateeName,
            ratingType = ratingType,
            score = score,
            comment = comment
        )
    }

    suspend fun updateDriverStatus(driverId: String, newStatus: DriverStatus): ApiResponse<Boolean> {
        val driver = dao.getDriverById(driverId) ?: return ApiResponse(false, 404, "السائق غير موجود")
        val updatedDriver = driver.copy(status = newStatus)
        dao.updateDriver(updatedDriver)
        repositoryScope.launch {
            try {
                FirebaseCloudService.saveDriver(updatedDriver)
            } catch (e: Exception) {
                // Handled
            }
        }
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminName = _currentUser.value?.name ?: "مدير العمليات",
                action = if (newStatus == DriverStatus.SUSPENDED) "إيقاف حساب كابتن" else "تفعيل حالة كابتن",
                entityName = driver.name,
                entityId = driverId,
                details = "تم تغيير الحالة إلى: ${newStatus.labelAr}"
            )
        )
        return ApiResponse(true, 200, "تم تحديث حالة الكابتن بنجاح", data = true)
    }

    suspend fun setTarget(entityId: String, name: String, role: UserRole, period: TargetPeriod, targetOrders: Int): ApiResponse<TargetEntity> {
        val user = _currentUser.value ?: return ApiResponse(false, 401, "Unauthorized")
        val resp = backend.setTarget(user.token, entityId, name, role, period, targetOrders)
        if (resp.success && resp.data != null) {
            dao.insertTarget(resp.data)
        }
        return resp
    }
}
