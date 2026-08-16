package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.domain.model.DriverStatus
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderType
import com.example.domain.model.PaymentMethod
import com.example.domain.model.RatingType
import com.example.domain.model.TargetPeriod
import com.example.domain.model.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val role: UserRole,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "merchants")
data class MerchantEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val storeName: String,
    val category: String,
    val phone: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double = 4.8,
    val totalOrders: Int = 0,
    val isActive: Boolean = true
)

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val phone: String,
    val vehicleType: String,
    val plateNumber: String,
    val status: DriverStatus = DriverStatus.ONLINE,
    val latitude: Double = 30.0444,
    val longitude: Double = 31.2357,
    val customerRating: Double = 4.9,
    val merchantRating: Double = 4.7,
    val overallRating: Double = 4.8,
    val totalCompletedOrders: Int = 215,
    val monthlyTarget: Int = 300,
    val activeOrderId: String? = null
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val orderNumber: String,
    val customerId: String,
    val customerName: String,
    val customerPhone: String,
    val merchantId: String? = null,
    val merchantName: String? = null,
    val driverId: String? = null,
    val driverName: String? = null,
    val orderType: OrderType,
    val status: OrderStatus,
    val itemsSummary: String,
    val pickupAddress: String,
    val pickupLat: Double,
    val pickupLng: Double,
    val deliveryAddress: String,
    val deliveryLat: Double,
    val deliveryLng: Double,
    val orderAmount: Double,
    val deliveryFee: Double,
    val collectionAmount: Double,
    val paymentMethod: PaymentMethod,
    val isPriority: Boolean = false,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDriverLocationSharingActive: Boolean = false,
    val driverCurrentLat: Double = 30.0444,
    val driverCurrentLng: Double = 31.2357,
    val handoverOtpCode: String = "4829"
)

@Entity(tableName = "order_history")
data class OrderHistoryEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val previousStatus: OrderStatus?,
    val newStatus: OrderStatus,
    val changedBy: String,
    val role: UserRole,
    val timestamp: Long,
    val notes: String
)

@Entity(tableName = "ratings")
data class RatingEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val raterId: String,
    val raterName: String,
    val rateeId: String,
    val rateeName: String,
    val ratingType: RatingType,
    val score: Double, // 0.1 to 5.0
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "targets")
data class TargetEntity(
    @PrimaryKey val id: String,
    val entityId: String,
    val entityName: String,
    val entityRole: UserRole,
    val period: TargetPeriod,
    val targetOrders: Int,
    val completedOrders: Int,
    val startDate: Long,
    val endDate: Long
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val adminName: String,
    val action: String,
    val entityName: String,
    val entityId: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val recipientRole: UserRole,
    val recipientId: String? = null,
    val title: String,
    val message: String,
    val orderId: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

class Converters {
    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = enumValueOf(value)

    @TypeConverter
    fun fromOrderStatus(value: OrderStatus): String = value.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = enumValueOf(value)

    @TypeConverter
    fun fromOrderType(value: OrderType): String = value.name

    @TypeConverter
    fun toOrderType(value: String): OrderType = enumValueOf(value)

    @TypeConverter
    fun fromDriverStatus(value: DriverStatus): String = value.name

    @TypeConverter
    fun toDriverStatus(value: String): DriverStatus = enumValueOf(value)

    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod): String = value.name

    @TypeConverter
    fun toPaymentMethod(value: String): PaymentMethod = enumValueOf(value)

    @TypeConverter
    fun fromRatingType(value: RatingType): String = value.name

    @TypeConverter
    fun toRatingType(value: String): RatingType = enumValueOf(value)

    @TypeConverter
    fun fromTargetPeriod(value: TargetPeriod): String = value.name

    @TypeConverter
    fun toTargetPeriod(value: String): TargetPeriod = enumValueOf(value)
}
