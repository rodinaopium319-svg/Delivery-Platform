package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AuditLogEntity
import com.example.data.local.DeliveryDatabase
import com.example.data.local.DriverEntity
import com.example.data.local.MerchantEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.RatingEntity
import com.example.data.local.TargetEntity
import com.example.data.repository.DeliveryRepository
import com.example.domain.model.AuthUser
import com.example.domain.model.DriverStatus
import com.example.domain.model.LiveLocationUpdate
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderType
import com.example.domain.model.PaymentMethod
import com.example.domain.model.RatingType
import com.example.domain.model.TargetPeriod
import com.example.domain.model.UserRole
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DeliveryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DeliveryRepository

    // Auth & Single-Role Session
    val currentUser: StateFlow<AuthUser?>
    val isOnline: StateFlow<Boolean>

    // Cached Reactive Data (Room backed by Central Server)
    val orders: StateFlow<List<OrderEntity>>
    val drivers: StateFlow<List<DriverEntity>>
    val merchants: StateFlow<List<MerchantEntity>>
    val targets: StateFlow<List<TargetEntity>>
    val ratings: StateFlow<List<RatingEntity>>
    val auditLogs: StateFlow<List<AuditLogEntity>>
    val notifications: StateFlow<List<NotificationEntity>>
    val liveLocationStream: SharedFlow<LiveLocationUpdate>

    // UI Toast/Feedback events
    private val _uiFeedback = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val uiFeedback: SharedFlow<String> = _uiFeedback.asSharedFlow()

    // Loading State
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        val db = DeliveryDatabase.getDatabase(application)
        repository = DeliveryRepository(db.deliveryDao())

        currentUser = repository.currentUser
        isOnline = repository.isOnline
        liveLocationStream = repository.liveLocationStream

        orders = repository.cachedOrders.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
        drivers = repository.cachedDrivers.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
        merchants = repository.cachedMerchants.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
        targets = repository.cachedTargets.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
        ratings = repository.cachedRatings.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
        auditLogs = repository.cachedAuditLogs.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
        notifications = repository.cachedNotifications.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    }

    // ==========================================
    // AUTHENTICATION FLOWS (SINGLE-ROLE BINDING)
    // ==========================================

    fun login(emailOrPhone: String, pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.login(emailOrPhone, pass)
            _isLoading.value = false
            _uiFeedback.emit(response.message)
        }
    }

    fun register(
        name: String,
        email: String,
        phone: String,
        pass: String,
        role: UserRole,
        storeOrVehicleDetails: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.register(name, email, phone, pass, role, storeOrVehicleDetails)
            _isLoading.value = false
            _uiFeedback.emit(response.message)
        }
    }

    fun adminLogin(passkey: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.adminLogin(passkey)
            _isLoading.value = false
            _uiFeedback.emit(response.message)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiFeedback.emit("تم تسجيل الخروج بنجاح")
        }
    }

    // ==========================================
    // ORDER CREATION & DISPATCH
    // ==========================================

    fun createCustomerOrder(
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
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.createOrder(
                customerName = name,
                customerPhone = phone,
                orderType = type,
                itemsSummary = items,
                pickupAddress = pickup,
                pickupLat = 30.0450,
                pickupLng = 31.2370,
                deliveryAddress = delivery,
                deliveryLat = 30.0510,
                deliveryLng = 31.2410,
                orderAmount = amount,
                deliveryFee = fee,
                paymentMethod = payment,
                isPriority = priority,
                notes = notes
            )
            _isLoading.value = false
            _uiFeedback.emit(response.message)
        }
    }

    fun createMerchantDelivery(
        merchantId: String,
        merchantName: String,
        custName: String,
        custPhone: String,
        address: String,
        items: String,
        amount: Double,
        fee: Double,
        priority: Boolean,
        notes: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.createOrder(
                customerName = custName,
                customerPhone = custPhone,
                orderType = OrderType.RESTAURANT,
                itemsSummary = items,
                pickupAddress = "مقر المتجر: $merchantName",
                pickupLat = 29.9602,
                pickupLng = 31.2569,
                deliveryAddress = address,
                deliveryLat = 30.0520,
                deliveryLng = 31.2400,
                orderAmount = amount,
                deliveryFee = fee,
                paymentMethod = PaymentMethod.CASH_ON_DELIVERY,
                isPriority = priority,
                notes = notes
            )
            _isLoading.value = false
            _uiFeedback.emit(response.message)
        }
    }

    fun advanceOrderStatus(orderId: String, nextStatus: OrderStatus, notes: String = "") {
        viewModelScope.launch {
            val response = repository.transitionOrderStatus(orderId, nextStatus, notes)
            _uiFeedback.emit(response.message)
        }
    }

    fun manualAssignDriver(orderId: String, driverId: String) {
        viewModelScope.launch {
            val response = repository.assignDriver(orderId, driverId)
            _uiFeedback.emit(response.message)
        }
    }

    fun autoAssignDriver(orderId: String) {
        viewModelScope.launch {
            val response = repository.autoAssignOrder(orderId)
            _uiFeedback.emit(response.message)
        }
    }

    fun sendDriverGps(orderId: String, lat: Double, lng: Double) {
        viewModelScope.launch {
            repository.sendDriverLiveGps(orderId, lat, lng)
        }
    }

    fun submitRating(
        orderId: String,
        raterName: String,
        rateeId: String,
        rateeName: String,
        ratingType: RatingType,
        score: Double,
        comment: String
    ) {
        viewModelScope.launch {
            val resp = repository.submitRating(
                orderId = orderId,
                rateeId = rateeId,
                rateeName = rateeName,
                ratingType = ratingType,
                score = score,
                comment = comment
            )
            _uiFeedback.emit(resp.message)
        }
    }

    fun toggleDriverStatus(driverId: String, newStatus: DriverStatus) {
        viewModelScope.launch {
            val resp = repository.updateDriverStatus(driverId, newStatus)
            _uiFeedback.emit(resp.message)
        }
    }

    fun setTarget(entityId: String, name: String, role: UserRole, period: TargetPeriod, targetOrders: Int) {
        viewModelScope.launch {
            val resp = repository.setTarget(
                entityId = entityId,
                name = name,
                role = role,
                period = period,
                targetOrders = targetOrders
            )
            _uiFeedback.emit(resp.message)
        }
    }
}
